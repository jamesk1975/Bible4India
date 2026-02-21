package com.james.telugubible.ui.concordance

import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.data.local.Concordance
import com.james.telugubible.databinding.ItemConcordanceSubTopicBinding
import com.james.telugubible.utils.VerseReferenceUtils

class ConcordanceSubTopicAdapter(private val language: String) :
    ListAdapter<Concordance, ConcordanceSubTopicAdapter.ConcordanceSubTopicViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConcordanceSubTopicViewHolder {
        return ConcordanceSubTopicViewHolder(
            ItemConcordanceSubTopicBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ConcordanceSubTopicViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current, language)
    }

    class ConcordanceSubTopicViewHolder(private var binding: ItemConcordanceSubTopicBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(concordance: Concordance, language: String) {
            val subTopicText = when (language) {
                "te" -> "${concordance.telugu} (${concordance.englishSource})"
                "hi" -> "${concordance.hindi} (${concordance.englishSource})"
                else -> concordance.englishSource
            }
            binding.subTopic.text = subTopicText
            binding.verseIds.text = VerseReferenceUtils.formatVerseReferences(itemView.context, concordance.verseIds, language)
            binding.verseIds.movementMethod = LinkMovementMethod.getInstance()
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
