package com.james.telugubible.ui.compare

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.data.network.BibleVerse
import com.james.telugubible.databinding.ItemCompareVerseBinding

class CompareVerseAdapter(private var verses: List<Pair<String, BibleVerse>>) : RecyclerView.Adapter<CompareVerseAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCompareVerseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(verses[position])
    }

    override fun getItemCount() = verses.size

    fun updateData(newVerses: List<Pair<String, BibleVerse>>) {
        verses = newVerses
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemCompareVerseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(verseData: Pair<String, BibleVerse>) {
            binding.textViewLanguageName.text = verseData.first
            val verse = verseData.second

            // Extract verse number from reference string (e.g., "John 3:16" -> "16")
            val verseNumber = verse.reference.substringAfterLast(':', "")
            
            // Clean the incoming text to remove any leading numbers and spaces
            val cleanedText = verse.text.replaceFirst(Regex("^\\d+\\s*"), "")

            // Prepend the verse number and a space to the cleaned verse text
            binding.textViewVerseText.text = "$verseNumber $cleanedText"
        }
    }
}
