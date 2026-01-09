package com.james.telugubible.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.data.network.BibleVerse
import com.james.telugubible.databinding.ItemSearchResultBinding

class SearchAdapter(private var verses: List<BibleVerse>) : RecyclerView.Adapter<SearchAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchResultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(verses[position])
    }

    override fun getItemCount() = verses.size

    fun updateData(newVerses: List<BibleVerse>) {
        verses = newVerses
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemSearchResultBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(verse: BibleVerse) {
            binding.textViewReference.text = verse.reference
            binding.textViewText.text = verse.text
        }
    }
}
