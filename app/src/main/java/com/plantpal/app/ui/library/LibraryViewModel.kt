package com.plantpal.app.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import com.plantpal.app.PlantPalApp
import com.plantpal.app.data.model.PlantDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/**
 * LibraryViewModel: Manages search query and filter chips (Type & Crop) over SQLite botanical database.
 */
class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PlantPalApp
    private val repo = app.plantRepository

    val searchQuery = MutableStateFlow("")
    val selectedType = MutableStateFlow("All")
    val selectedCrop = MutableStateFlow("All")

    val filteredItems = combine(
        repo.getAllDetails(),
        searchQuery,
        selectedType,
        selectedCrop
    ) { allItems, query, type, crop ->
        allItems.filter { item ->
            val matchesQuery = query.isEmpty() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.crop.contains(query, ignoreCase = true) ||
                    item.symptoms.contains(query, ignoreCase = true)

            val matchesType = type == "All" || item.type.equals(type, ignoreCase = true)
            val matchesCrop = crop == "All" || item.crop.contains(crop, ignoreCase = true)

            matchesQuery && matchesType && matchesCrop
        }
    }.asLiveData()

    fun setSearch(query: String) {
        searchQuery.value = query
    }

    fun setTypeFilter(type: String) {
        selectedType.value = type
    }

    fun setCropFilter(crop: String) {
        selectedCrop.value = crop
    }
}
