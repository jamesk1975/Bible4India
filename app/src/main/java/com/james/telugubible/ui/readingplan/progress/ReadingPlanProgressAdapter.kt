package com.james.telugubible.ui.readingplan.progress

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.R
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.databinding.ReadingPlanProgressItemBinding

class ReadingPlanProgressAdapter(private val onClick: (Int) -> Unit) : ListAdapter<ReadingPlanProgress, ReadingPlanProgressAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            ViewHolder {
        val binding = ReadingPlanProgressItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val progress = getItem(position)
        holder.itemView.setOnClickListener { onClick(progress.day) }
        holder.bind(progress)
    }

    inner class ViewHolder(private val binding: ReadingPlanProgressItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(progress: ReadingPlanProgress) {
            binding.dayNumber.text = progress.day.toString()
            if (progress.completed) {
                binding.completionStatus.visibility = View.VISIBLE
                binding.completionStatus.text = "Completed"
            } else {
                binding.completionStatus.visibility = View.GONE
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ReadingPlanProgress>() {
        override fun areItemsTheSame(oldItem: ReadingPlanProgress, newItem: ReadingPlanProgress): Boolean {
            return oldItem.day == newItem.day
        }

        override fun areContentsTheSame(oldItem: ReadingPlanProgress, newItem: ReadingPlanProgress): Boolean {
            return oldItem == newItem
        }
    }
}
