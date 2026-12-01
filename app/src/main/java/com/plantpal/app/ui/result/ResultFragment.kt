package com.plantpal.app.ui.result

import android.animation.ObjectAnimator
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.plantpal.app.PlantPalApp
import com.plantpal.app.R
import com.plantpal.app.data.model.Prediction
import com.plantpal.app.databinding.FragmentResultBinding
import com.plantpal.app.databinding.ItemTopPredictionBinding
import com.plantpal.app.util.hide
import com.plantpal.app.util.show
import kotlinx.coroutines.launch
import java.io.File

/**
 * ResultFragment: Visualizes leaf photo, animated confidence bar, top-3 differential hypotheses,
 * contagion banners, and routes to Guide.
 */
class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imagePath = arguments?.getString("imagePath") ?: ""
        val classKey = arguments?.getString("classKey") ?: "tomato_healthy"
        val confidence = arguments?.getFloat("confidence") ?: 0.90f
        val top3Json = arguments?.getString("top3Json") ?: ""

        setupTopBar()
        loadLeafImage(imagePath)
        bindDiagnosisData(classKey, confidence, top3Json)
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnScanAgain.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_scan)
        }
    }

    private fun loadLeafImage(path: String) {
        try {
            val file = File(path)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.ivResultLeaf.setImageBitmap(bitmap)
            } else {
                binding.ivResultLeaf.setImageResource(R.drawable.ic_leaf)
            }
        } catch (e: Exception) {
            binding.ivResultLeaf.setImageResource(R.drawable.ic_leaf)
        }
    }

    private fun bindDiagnosisData(classKey: String, confidence: Float, top3Json: String) {
        val app = requireActivity().application as PlantPalApp
        val confPercent = (confidence * 100).toInt().coerceIn(0, 100)

        lifecycleScope.launch {
            val details = app.plantRepository.getPlantDetails(classKey)
            val name = details?.name ?: classKey.replace("_", " ").split(" ")
                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            val crop = details?.crop ?: "Plant"
            val type = details?.type ?: "Diagnosis"

            binding.tvDiagnosisName.text = name
            binding.tvCropTag.text = "$crop Crop"
            binding.chipType.text = type

            when (type) {
                "Disease" -> {
                    binding.chipType.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_disease_bg))
                    binding.chipType.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_disease))
                }
                "Pest" -> {
                    binding.chipType.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_pest_bg))
                    binding.chipType.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_pest))
                }
                else -> {
                    binding.chipType.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_healthy_bg))
                    binding.chipType.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_healthy))
                }
            }

            // Animate confidence progress bar
            binding.tvConfidenceValue.text = "$confPercent%"
            binding.pbConfidence.progress = 0
            val animator = ObjectAnimator.ofInt(binding.pbConfidence, "progress", 0, confPercent)
            animator.duration = 900
            animator.interpolator = DecelerateInterpolator()
            animator.start()

            // Contagion warning if contagious & high confidence
            if (details?.contagious == true && confidence >= 0.75f) {
                binding.cardContagionAlert.show()
            } else {
                binding.cardContagionAlert.hide()
            }

            // Low confidence handling (< 60%)
            if (confidence < 0.60f) {
                binding.cardLowConfidence.show()
                binding.tvDiagnosisName.text = "Inconclusive Foliage"
            } else {
                binding.cardLowConfidence.hide()
            }

            // Top-3 differential predictions
            if (top3Json.isNotEmpty()) {
                val listType = object : TypeToken<List<Prediction>>() {}.type
                val predictions: List<Prediction>? = try {
                    Gson().fromJson(top3Json, listType)
                } catch (e: Exception) {
                    null
                }

                predictions?.forEachIndexed { index, pred ->
                    val itemBinding = ItemTopPredictionBinding.inflate(
                        layoutInflater,
                        binding.layoutTop3Container,
                        false
                    )
                    itemBinding.tvPredictionName.text = "${index + 1}. ${pred.displayName} (${pred.crop})"
                    itemBinding.tvPredictionConfidence.text = "${pred.confidencePercent}%"
                    itemBinding.pbPrediction.progress = pred.confidencePercent
                    binding.layoutTop3Container.addView(itemBinding.root)
                }
            }

            binding.btnViewGuide.setOnClickListener {
                val bundle = Bundle().apply {
                    putString("classKey", classKey)
                }
                findNavController().navigate(R.id.action_result_to_guide, bundle)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
