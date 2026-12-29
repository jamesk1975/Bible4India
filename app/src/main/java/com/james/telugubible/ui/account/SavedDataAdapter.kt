package com.james.telugubible.ui.account

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.databinding.ItemUserSavedDataBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavedDataAdapter(
    private var items: List<SavedItem>,
    private val onItemClick: (SavedItem) -> Unit,
    private val onEditClick: ((SavedItem) -> Unit)? = null,
    private val onShareClick: ((SavedItem) -> Unit)? = null,
    private val onDeleteClick: (SavedItem) -> Unit
) : RecyclerView.Adapter<SavedDataAdapter.SavedDataViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    fun updateItems(newItems: List<SavedItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedDataViewHolder {
        val binding = ItemUserSavedDataBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SavedDataViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavedDataViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class SavedDataViewHolder(private val binding: ItemUserSavedDataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SavedItem) {
            binding.viewColorIndicator.isVisible = false

            when (item) {
                is SavedItem.HighlightItem -> {
                    binding.textViewReference.text = item.referenceStr
                    binding.textViewContent.isVisible = !item.highlight.verseText.isNullOrBlank()
                    binding.textViewContent.text = item.highlight.verseText
                    binding.textViewDate.text = dateFormat.format(Date(item.timestamp))

                    binding.viewColorIndicator.isVisible = true
                    try {
                        val color = Color.parseColor(item.highlight.colorHex)
                        val drawable = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            setColor(color)
                            cornerRadius = 4f
                        }
                        binding.viewColorIndicator.background = drawable
                    } catch (_: Exception) {
                        binding.viewColorIndicator.setBackgroundColor(Color.YELLOW)
                    }
                }
                is SavedItem.NoteItem -> {
                    binding.textViewReference.text = item.referenceStr
                    binding.textViewContent.isVisible = true
                    binding.textViewContent.text = item.note.noteText
                    binding.textViewDate.text = dateFormat.format(Date(item.timestamp))
                }
                is SavedItem.BookmarkItem -> {
                    binding.textViewReference.text = item.referenceStr
                    binding.textViewContent.isVisible = !item.bookmark.verseText.isNullOrBlank()
                    binding.textViewContent.text = item.bookmark.verseText
                    binding.textViewDate.text = dateFormat.format(Date(item.timestamp))
                }
            }

            binding.root.setOnClickListener { onItemClick(item) }

            binding.buttonMore.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menu.add(0, 1, 0, "View")
                if (item is SavedItem.NoteItem) {
                    popup.menu.add(0, 2, 1, "Edit")
                }
                popup.menu.add(0, 3, 2, "Share")
                popup.menu.add(0, 4, 3, "Delete")

                popup.setOnMenuItemClickListener { menuIt ->
                    when (menuIt.itemId) {
                        1 -> {
                            onItemClick(item)
                            true
                        }
                        2 -> {
                            onEditClick?.invoke(item)
                            true
                        }
                        3 -> {
                            onShareClick?.invoke(item)
                            true
                        }
                        4 -> {
                            onDeleteClick(item)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }
}
