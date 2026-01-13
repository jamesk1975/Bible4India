package com.james.telugubible.ui.readingplan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.data.local.ReadingPortion
import com.james.telugubible.databinding.ReadingPlanItemBinding

class ReadingPlanAdapter(private val onClick: (ReadingPortion) -> Unit) : ListAdapter<ReadingPortion, ReadingPlanAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            ViewHolder {
        val binding = ReadingPlanItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val reading = getItem(position)
        holder.itemView.setOnClickListener { onClick(reading) }
        holder.bind(reading)
    }

    inner class ViewHolder(private val binding: ReadingPlanItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(reading: ReadingPortion) {
            binding.reading = reading
            binding.executePendingBindings()
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ReadingPortion>() {
        override fun areItemsTheSame(oldItem: ReadingPortion, newItem: ReadingPortion): Boolean {
            return oldItem.display == newItem.display
        }

        override fun areContentsTheSame(oldItem: ReadingPortion, newItem: ReadingPortion): Boolean {
            return oldItem == newItem
        }
    }
}
