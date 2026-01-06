package com.james.telugubible.ui.books

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.R
import com.james.telugubible.models.BibleNavItem

// In a new file, e.g., BibleNavAdapter.kt
class BibleNavAdapter(
    private var items: List<BibleNavItem>, // This will be a flattened list
    private val listener: OnBibleNavItemClickListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    interface OnBibleNavItemClickListener {
        fun onTestamentClick(testament: BibleNavItem.Testament, position: Int)
        fun onBookClick(book: BibleNavItem.Book, position: Int)
        fun onChapterClick(chapter: BibleNavItem.Chapter, position: Int)
        fun onVerseNumberClick(verseNumber: BibleNavItem.VerseNumber)
    }

    companion object {
        private const val TYPE_TESTAMENT = 0
        private const val TYPE_BOOK = 1
        const val TYPE_CHAPTER = 2
        private const val TYPE_VERSE_NUMBER = 3
    }

    // --- ViewHolders for each type ---
    class TestamentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.textViewTestamentName)
        // Add expansion indicator if needed
    }

    class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.textViewBookName)
    }

    class ChapterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val number: TextView = itemView.findViewById(R.id.textViewChapterNumber)
    }

    class VerseNumberViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val number: TextView = itemView.findViewById(R.id.textViewVerseNum)
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is BibleNavItem.Testament -> TYPE_TESTAMENT
            is BibleNavItem.Book -> TYPE_BOOK
            is BibleNavItem.Chapter -> TYPE_CHAPTER
            is BibleNavItem.VerseNumber -> TYPE_VERSE_NUMBER
            else -> throw IllegalArgumentException("Invalid type of data $position")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_TESTAMENT -> TestamentViewHolder(
                inflater.inflate(
                    R.layout.item_nav_testament,
                    parent,
                    false
                )
            )

            TYPE_BOOK -> BookViewHolder(inflater.inflate(R.layout.item_nav_book, parent, false))
            TYPE_CHAPTER -> ChapterViewHolder(
                inflater.inflate(
                    R.layout.item_nav_chapter,
                    parent,
                    false
                )
            )

            TYPE_VERSE_NUMBER -> VerseNumberViewHolder(
                inflater.inflate(
                    R.layout.item_nav_verse_number,
                    parent,
                    false
                )
            )

            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val currentItem = items[position]
        when (holder) {
            is TestamentViewHolder -> {
                val testamentItem = currentItem as BibleNavItem.Testament
                holder.name.text = testamentItem.displayName
                // Update expansion indicator icon based on testamentItem.isExpanded
                holder.itemView.setOnClickListener {
                    listener.onTestamentClick(
                        testamentItem,
                        position
                    )
                }
            }

            is BookViewHolder -> {
                val bookItem = currentItem as BibleNavItem.Book
                holder.name.text = bookItem.displayName
                holder.itemView.setOnClickListener { listener.onBookClick(bookItem, position) }
            }

            is ChapterViewHolder -> {
                val chapterItem = currentItem as BibleNavItem.Chapter
                holder.number.text =
                    "${chapterItem.chapterNumber}" // Or "అధ్యాయము ${chapterItem.chapterNumber}"
                holder.itemView.setOnClickListener {
                    listener.onChapterClick(
                        chapterItem,
                        position
                    )
                }
            }

            is VerseNumberViewHolder -> {
                val verseItem = currentItem as BibleNavItem.VerseNumber
                holder.number.text =
                    "Verse ${verseItem.verseNum}" // Or "వచనము ${verseItem.verseNum}"
                holder.itemView.setOnClickListener { listener.onVerseNumberClick(verseItem) }
            }
        }
    }

    // This is crucial: update the list and notify adapter
    fun updateData(newItems: List<BibleNavItem>) {
        val diffCallback = BibleNavDiffCallback(this.items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}

// DiffUtil for better performance on updates
class BibleNavDiffCallback(
    private val oldList: List<BibleNavItem>,
    private val newList: List<BibleNavItem>
) : DiffUtil.Callback() {
    override fun getOldListSize(): Int = oldList.size
    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val old = oldList[oldItemPosition]
        val new = newList[newItemPosition]
        return when {
            old is BibleNavItem.Testament && new is BibleNavItem.Testament -> old.id == new.id
            old is BibleNavItem.Book && new is BibleNavItem.Book -> old.bookId == new.bookId
            old is BibleNavItem.Chapter && new is BibleNavItem.Chapter -> old.bookId == new.bookId && old.chapterNumber == new.chapterNumber
            old is BibleNavItem.VerseNumber && new is BibleNavItem.VerseNumber -> old.bookId == new.bookId && old.chapterNumber == new.chapterNumber && old.verseNum == new.verseNum
            else -> false
        }
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        // For simplicity, we can assume if items are the same, contents are too,
        // or implement a more detailed check (e.g., isExpanded state)
        return oldList[oldItemPosition] == newList[newItemPosition]
    }
}