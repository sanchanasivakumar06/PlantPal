package com.plantpal.app.ui.guide

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.plantpal.app.PlantPalApp
import com.plantpal.app.databinding.FragmentGuideBinding
import kotlinx.coroutines.launch

/**
 * GuideFragment: Displays complete pathology profile, symptoms, causes,
 * precautions via RecyclerView, and targeted organic/chemical treatment regimens.
 */
class GuideFragment : Fragment() {

    private var _binding: FragmentGuideBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val classKey = arguments?.getString("classKey") ?: "tomato_early_blight"

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.rvPrecautions.layoutManager = LinearLayoutManager(requireContext())

        val app = requireActivity().application as PlantPalApp
        lifecycleScope.launch {
            val details = app.plantRepository.getPlantDetails(classKey)
            if (details != null) {
                binding.tvGuideTitle.text = details.name
                binding.tvBadgeCrop.text = "${details.crop} Crop"
                binding.tvBadgeSeverity.text = "Severity: ${details.severity}"
                binding.tvBadgeContagious.text = if (details.contagious) "Contagious: Yes ⚠️" else "Contagious: No"

                binding.tvDescription.text = details.description
                binding.tvSymptoms.text = details.symptoms
                binding.tvCauses.text = details.causes
                binding.tvOrganicTreatment.text = details.treatmentOrganic
                binding.tvChemicalTreatment.text = details.treatmentChemical

                // Split precautions text into bulleted list items for RecyclerView
                val precautionList = details.precautions
                    .split(". ")
                    .map { it.trim().trimEnd('.') }
                    .filter { it.isNotEmpty() }

                binding.rvPrecautions.adapter = PrecautionAdapter(precautionList)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
