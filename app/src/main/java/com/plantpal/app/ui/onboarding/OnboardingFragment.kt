package com.plantpal.app.ui.onboarding

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.plantpal.app.PlantPalApp
import com.plantpal.app.R
import com.plantpal.app.databinding.FragmentOnboardingBinding
import kotlinx.coroutines.launch

/**
 * OnboardingFragment: 3-step walkthrough introducing Scan, Understand, and Treat,
 * with runtime notification permission request.
 */
class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    private val requestNotificationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Continue regardless of permission grant
        completeOnboarding()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pages = listOf(
            OnboardingPage(
                R.drawable.ic_scan,
                "Scan Any Leaf",
                "Point your camera at affected tomato, potato, or pepper foliage to detect blights, pests, and nutrient stress in milliseconds offline."
            ),
            OnboardingPage(
                R.drawable.ic_leaf,
                "Understand Pathogens",
                "Get instant top-3 differential diagnoses with confidence ratings, severity metrics, and high-humidity spread risk warnings."
            ),
            OnboardingPage(
                R.drawable.ic_check_circle,
                "Treat Effectively",
                "Follow scientifically verified organic solutions, bio-pesticides, and safe chemical treatments to safeguard your harvest."
            )
        )

        val adapter = OnboardingAdapter(pages)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabDots, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == pages.size - 1) {
                    binding.btnNext.text = "Get Started"
                } else {
                    binding.btnNext.text = "Continue"
                }
            }
        })

        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < pages.size - 1) {
                binding.viewPager.currentItem = current + 1
            } else {
                // Request notification permission on Android 13+ (Tiramisu)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    completeOnboarding()
                }
            }
        }
    }

    private fun completeOnboarding() {
        lifecycleScope.launch {
            val app = requireActivity().application as PlantPalApp
            app.settingsStore.setOnboardingCompleted(true)
            findNavController().navigate(R.id.action_onboarding_to_home)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
