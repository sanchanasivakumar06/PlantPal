package com.plantpal.app.ui.guide

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.plantpal.app.databinding.ItemPrecautionBinding

class PrecautionAdapter(
    private val precautions: List<String>
) : RecyclerView.Adapter<PrecautionAdapter.PrecautionViewHolder>() {

    inner class PrecautionViewHolder(val binding: ItemPrecautionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrecautionViewHolder {
        val binding = ItemPrecautionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PrecautionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PrecautionViewHolder, position: Int) {
        holder.binding.tvPrecautionText.text = precautions[position]
    }

    override fun getItemCount(): Int = precautions.size
}
