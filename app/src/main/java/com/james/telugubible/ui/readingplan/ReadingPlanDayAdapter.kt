package com.james.telugubible.ui.readingplan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.R
import com.james.telugubible.data.local.ReadingPlanProgress
import com.james.telugubible.databinding.ReadingPlanDayItemBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayItem(val progress: ReadingPlanProgress, val isSelected: Boolean)

class ReadingPlanDayAdapter(private val onClick: (Int) -> Unit) : ListAdapter<DayItem, ReadingPlanDayAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            ViewHolder {
        val binding = ReadingPlanDayItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dayItem = getItem(position)
        holder.itemView.setOnClickListener { onClick(dayItem.progress.day) }
        holder.bind(dayItem)
    }

    inner class ViewHolder(private val binding: ReadingPlanDayItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(dayItem: DayItem) {
            val progress = dayItem.progress
            binding.dayNumberText.text = "Day ${progress.day}"

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_YEAR, progress.day)
            val sdf = SimpleDateFormat("MMM d", Locale.ENGLISH)
            binding.dateText.text = sdf.format(calendar.time)

            if (progress.completed) {
                binding.completedCheck.visibility = View.VISIBLE
            } else {
                binding.completedCheck.visibility = View.GONE
            }

            if (dayItem.isSelected) {
                binding.root.setBackgroundResource(R.drawable.day_item_background)
            } else {
                binding.root.background = null
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<DayItem>() {
        override fun areItemsTheSame(oldItem: DayItem, newItem: DayItem): Boolean {
            return oldItem.progress.day == newItem.progress.day
        }

        override fun areContentsTheSame(oldItem: DayItem, newItem: DayItem): Boolean {
            return oldItem == newItem
        }
    }
}
