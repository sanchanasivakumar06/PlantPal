package com.plantpal.app.ui.library

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.plantpal.app.R
import com.plantpal.app.databinding.FragmentLibraryBinding
import com.plantpal.app.util.hide
import com.plantpal.app.util.show

/**
 * LibraryFragment: Searchable botanical encyclopedia backed by Room SQLite database.
 */
class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LibraryViewModel by viewModels()

    private lateinit var adapter: LibraryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupFilterChips()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = LibraryAdapter { item ->
            val bundle = Bundle().apply {
                putString("classKey", item.classKey)
            }
            findNavController().navigate(R.id.action_library_to_guide, bundle)
        }
        binding.rvLibrary.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLibrary.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearch(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilterChips() {
        binding.chipGroupFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            when (checkedIds.first()) {
                R.id.chipAll -> viewModel.setTypeFilter("All")
                R.id.chipDisease -> viewModel.setTypeFilter("Disease")
                R.id.chipPest -> viewModel.setTypeFilter("Pest")
                R.id.chipHealthy -> viewModel.setTypeFilter("Healthy")
            }
        }
    }

    private fun observeViewModel() {
        viewModel.filteredItems.observe(viewLifecycleOwner) { items ->
            if (items.isNullOrEmpty()) {
                binding.rvLibrary.hide()
                binding.tvEmptyLibrary.show()
            } else {
                binding.tvEmptyLibrary.hide()
                binding.rvLibrary.show()
                adapter.submitList(items)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
