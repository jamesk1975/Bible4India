package com.james.telugubible.ui.concordance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.data.local.Concordance
import com.james.telugubible.databinding.ItemConcordanceBinding

class ConcordanceAdapter(private val language: String, private val onItemClicked: (Concordance) -> Unit) :
    ListAdapter<Concordance, ConcordanceAdapter.ConcordanceViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConcordanceViewHolder {
        return ConcordanceViewHolder(
            ItemConcordanceBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ConcordanceViewHolder, position: Int) {
        val current = getItem(position)
        holder.itemView.setOnClickListener {
            onItemClicked(current)
        }
        holder.bind(current, language)
    }

    class ConcordanceViewHolder(private var binding: ItemConcordanceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(concordance: Concordance, language: String) {
            val topicText = when (language) {
                "te" -> "${concordance.telugu} (${concordance.englishSource})"
                "hi" -> "${concordance.hindi} (${concordance.englishSource})"
                else -> concordance.englishSource
            }
            binding.topic.text = topicText
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Concordance>() {
            override fun areItemsTheSame(oldItem: Concordance, newItem: Concordance): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Concordance, newItem: Concordance): Boolean {
                return oldItem == newItem
            }
        }
    }
}
