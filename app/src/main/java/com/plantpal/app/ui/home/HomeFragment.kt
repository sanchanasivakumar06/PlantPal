package com.plantpal.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.LocationServices
import com.plantpal.app.R
import com.plantpal.app.databinding.FragmentHomeBinding
import com.plantpal.app.ui.history.HistoryAdapter
import com.plantpal.app.util.PermissionHelper
import com.plantpal.app.util.hide
import com.plantpal.app.util.show

/**
 * HomeFragment: Dashboard displaying real-time microclimate weather, scan CTA, tip of day, and recent scans.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
        checkLocationForWeather()
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter { scan ->
            val bundle = Bundle().apply {
                putString("imagePath", scan.imagePath)
                putString("classKey", scan.classKey)
                putFloat("confidence", scan.confidence)
                putString("top3Json", scan.top3Json)
            }
            findNavController().navigate(R.id.action_home_to_result, bundle)
        }
        binding.rvRecentScans.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentScans.adapter = historyAdapter
    }

    private fun setupListeners() {
        binding.cardScanAction.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_scan)
        }
    }

    private fun observeViewModel() {
        viewModel.recentScans.observe(viewLifecycleOwner) { scans ->
            if (scans.isNullOrEmpty()) {
                binding.rvRecentScans.hide()
                binding.tvEmptyRecent.show()
            } else {
                binding.tvEmptyRecent.hide()
                binding.rvRecentScans.show()
                historyAdapter.submitList(scans)
            }
        }

        viewModel.weatherState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeViewModel.WeatherUiState.Loading -> {
                    binding.tvWeatherStatus.text = getString(R.string.weather_loading)
                }
                is HomeViewModel.WeatherUiState.Success -> {
                    val current = state.response.current
                    if (current != null) {
                        binding.tvWeatherTemp.text = "${current.temperature.toInt()}°C"
                        binding.tvWeatherHumidity.text = "${current.relativeHumidity.toInt()}% RH"

                        if (current.isHighFungalRisk) {
                            binding.tvWeatherStatus.text = getString(R.string.humidity_risk_high)
                            binding.tvWeatherStatus.setTextColor(resources.getColor(R.color.status_disease, null))
                        } else {
                            binding.tvWeatherStatus.text = getString(R.string.humidity_risk_normal)
                            binding.tvWeatherStatus.setTextColor(resources.getColor(R.color.text_secondary, null))
                        }
                    }
                }
                is HomeViewModel.WeatherUiState.Error -> {
                    binding.tvWeatherStatus.text = getString(R.string.weather_error)
                }
            }
        }
    }

    private fun checkLocationForWeather() {
        if (PermissionHelper.hasLocationPermission(requireContext())) {
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(requireActivity())
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.loadWeather(loc.latitude, loc.longitude)
                    }
                }
            } catch (e: SecurityException) {
                // Handled if permission state changed
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
