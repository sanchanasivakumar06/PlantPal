package com.plantpal.app.ui.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.plantpal.app.R
import com.plantpal.app.data.model.PlantDetails
import com.plantpal.app.databinding.ItemLibraryCardBinding

class LibraryAdapter(
    private val onItemClick: (PlantDetails) -> Unit
) : ListAdapter<PlantDetails, LibraryAdapter.LibraryViewHolder>(DiffCallback) {

    inner class LibraryViewHolder(val binding: ItemLibraryCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PlantDetails) {
            binding.tvCardName.text = item.name
            binding.tvCardDescription.text = item.description
            binding.tvCardCropBadge.text = item.crop
            binding.tvCardTypeBadge.text = item.type

            val context = binding.root.context
            when (item.type) {
                "Disease" -> {
                    binding.tvCardTypeBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_disease_bg))
                    binding.tvCardTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.status_disease))
                }
                "Pest" -> {
                    binding.tvCardTypeBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pest_bg))
                    binding.tvCardTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.status_pest))
                }
                else -> {
                    binding.tvCardTypeBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_healthy_bg))
                    binding.tvCardTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.status_healthy))
                }
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibraryViewHolder {
        val binding = ItemLibraryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LibraryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LibraryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<PlantDetails>() {
        override fun areItemsTheSame(oldItem: PlantDetails, newItem: PlantDetails): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: PlantDetails, newItem: PlantDetails): Boolean =
            oldItem == newItem
    }
}
