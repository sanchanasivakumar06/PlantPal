package com.plantpal.app.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.plantpal.app.R
import com.plantpal.app.databinding.FragmentHistoryBinding
import com.plantpal.app.util.hide
import com.plantpal.app.util.show

/**
 * HistoryFragment: Displays chronological scan history with swipe-to-delete support.
 */
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistoryViewModel by viewModels()

    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSwipeToDelete()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter { scan ->
            val bundle = Bundle().apply {
                putString("imagePath", scan.imagePath)
                putString("classKey", scan.classKey)
                putFloat("confidence", scan.confidence)
                putString("top3Json", scan.top3Json)
            }
            findNavController().navigate(R.id.action_history_to_result, bundle)
        }
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter
    }

    private fun setupSwipeToDelete() {
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val item = adapter.currentList[position]
                viewModel.deleteScan(item)

                Snackbar.make(binding.root, R.string.item_deleted, Snackbar.LENGTH_LONG)
                    .setBackgroundTint(resources.getColor(R.color.surface_elevated, null))
                    .setTextColor(resources.getColor(R.color.text_primary, null))
                    .show()
            }
        }

        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.rvHistory)
    }

    private fun observeViewModel() {
        viewModel.allScans.observe(viewLifecycleOwner) { scans ->
            if (scans.isNullOrEmpty()) {
                binding.rvHistory.hide()
                binding.tvEmptyHistory.show()
            } else {
                binding.tvEmptyHistory.hide()
                binding.rvHistory.show()
                adapter.submitList(scans)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
