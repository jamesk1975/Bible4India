package com.james.telugubible.ui.books

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.R
import com.james.telugubible.databinding.ItemVerseDualLanguageBinding

class VerseAdapter(
    verses: List<DisplayVerse>,
    private val onVerseClickListener: (DisplayVerse, String) -> Unit,
    private val onNoteClickListener: ((DisplayVerse) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val verseList: MutableList<DisplayVerse> = verses.toMutableList()
    private var selectedPosition = -1
    private var selectedViewId = -1

    companion object {
        private const val VIEW_TYPE_VERSE = 0
        private const val VIEW_TYPE_FOOTER = 1
    }

    fun updateData(newVerses: List<DisplayVerse>) {
        verseList.clear()
        verseList.addAll(newVerses)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < verseList.size) VIEW_TYPE_VERSE else VIEW_TYPE_FOOTER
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
            holder.bind(verseList[position])
        }
    }

    override fun getItemCount() = verseList.size + 1

    fun clearSelection() {
        val previouslySelected = selectedPosition
        selectedPosition = -1
        selectedViewId = -1
        if (previouslySelected != -1) {
            notifyItemChanged(previouslySelected)
        }
    }

    inner class VerseViewHolder(private val binding: ItemVerseDualLanguageBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.textViewEnglish.setOnClickListener { handleVerseClick(it, verseList[adapterPosition].englishText) }
            binding.textViewPrimary.setOnClickListener { handleVerseClick(it, verseList[adapterPosition].primaryText) }
            binding.imageViewNoteIndicator.setOnClickListener {
                val pos = adapterPosition
                if (pos >= 0 && pos < verseList.size) {
                    onNoteClickListener?.invoke(verseList[pos])
                }
            }
        }

        private fun handleVerseClick(view: View, verseText: String) {
            val previousSelectedPosition = selectedPosition
            selectedPosition = adapterPosition
            selectedViewId = view.id

            if (previousSelectedPosition != -1) {
                notifyItemChanged(previousSelectedPosition)
            }
            notifyItemChanged(selectedPosition)

            onVerseClickListener(verseList[adapterPosition], verseText)
        }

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

            binding.imageViewNoteIndicator.visibility = if (verse.hasNote) View.VISIBLE else View.GONE

            val highlightBg = if (!verse.highlightColorHex.isNullOrBlank()) {
                try { Color.parseColor(verse.highlightColorHex) } catch (_: Exception) { Color.TRANSPARENT }
            } else {
                Color.TRANSPARENT
            }

            val selectionColor = Color.LTGRAY
            binding.textViewEnglish.setBackgroundColor(if (selectedPosition == adapterPosition && selectedViewId == binding.textViewEnglish.id) selectionColor else highlightBg)
            binding.textViewPrimary.setBackgroundColor(if (selectedPosition == adapterPosition && selectedViewId == binding.textViewPrimary.id) selectionColor else highlightBg)
        }
    }

    class FooterViewHolder(view: View) : RecyclerView.ViewHolder(view)
}
