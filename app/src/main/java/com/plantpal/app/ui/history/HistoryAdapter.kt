package com.plantpal.app.ui.history

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.plantpal.app.R
import com.plantpal.app.data.model.ScanHistory
import com.plantpal.app.databinding.ItemHistoryCardBinding
import java.io.File

/**
 * HistoryAdapter: Displays list of historical scans with diffing.
 */
class HistoryAdapter(
    private val onItemClick: (ScanHistory) -> Unit
) : ListAdapter<ScanHistory, HistoryAdapter.HistoryViewHolder>(DiffCallback) {

    inner class HistoryViewHolder(val binding: ItemHistoryCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(scan: ScanHistory) {
            val displayName = scan.classKey.replace("_", " ").split(" ")
                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

            binding.tvHistoryName.text = displayName
            binding.tvHistoryConfidence.text = "${scan.confidencePercent}%"
            binding.tvHistoryTimestamp.text = scan.formattedDate

            val tempStr = scan.temperature?.let { "${it.toInt()}°C" } ?: "--°C"
            val humStr = scan.humidity?.let { "${it.toInt()}% RH" } ?: "--% RH"
            binding.tvHistoryWeatherMeta.text = "$tempStr • $humStr"

            // Load local thumbnail
            try {
                val file = File(scan.imagePath)
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    binding.ivHistoryThumbnail.setImageBitmap(bitmap)
                } else {
                    binding.ivHistoryThumbnail.setImageResource(R.drawable.ic_leaf)
                }
            } catch (e: Exception) {
                binding.ivHistoryThumbnail.setImageResource(R.drawable.ic_leaf)
            }

            binding.root.setOnClickListener {
                onItemClick(scan)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<ScanHistory>() {
        override fun areItemsTheSame(oldItem: ScanHistory, newItem: ScanHistory): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ScanHistory, newItem: ScanHistory): Boolean =
            oldItem == newItem
    }
}
