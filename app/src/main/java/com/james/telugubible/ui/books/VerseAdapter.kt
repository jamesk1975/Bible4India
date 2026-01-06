package com.james.telugubible.ui.books

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.R
import com.james.telugubible.databinding.ItemVerseDualLanguageBinding

class VerseAdapter(private val verses: List<DisplayVerse>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_VERSE = 0
        private const val VIEW_TYPE_FOOTER = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < verses.size) VIEW_TYPE_VERSE else VIEW_TYPE_FOOTER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_VERSE) {
            val binding = ItemVerseDualLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            VerseViewHolder(binding)
        } else {
            FooterViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_chapter_footer, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is VerseViewHolder) {
            holder.bind(verses[position])
        }
    }

    override fun getItemCount() = verses.size + 1

    class VerseViewHolder(private val binding: ItemVerseDualLanguageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(verse: DisplayVerse) {
            binding.textViewVerseNumberEnglish.text = verse.verseNumber.toString()
            binding.textViewEnglish.text = verse.englishText
            binding.textViewVerseNumberPrimary.text = verse.verseNumber.toString()

            if (verse.primaryText.isNotBlank()) {
                binding.primaryVerseContainer.visibility = View.VISIBLE
                binding.textViewPrimary.text = verse.primaryText
            } else {
                binding.primaryVerseContainer.visibility = View.GONE
            }
        }
    }

    class FooterViewHolder(view: View) : RecyclerView.ViewHolder(view)
}
