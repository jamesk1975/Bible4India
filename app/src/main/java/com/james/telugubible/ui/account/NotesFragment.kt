package com.james.telugubible.ui.account

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.james.telugubible.R
import com.james.telugubible.databinding.FragmentUserSavedListBinding
import com.james.telugubible.ui.books.ChapterDisplayFragmentDirections
import com.james.telugubible.ui.verseoptions.NoteEditorBottomSheetFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotesFragment : Fragment() {
    private val viewModel: AccountViewModel by viewModels()
    private var _binding: FragmentUserSavedListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: SavedDataAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUserSavedListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = SavedDataAdapter(
            items = emptyList(),
            onItemClick = { item ->
                val action = ChapterDisplayFragmentDirections.actionGlobalChapterDisplayFragment(
                    bookId = item.bookId,
                    chapterNumber = item.chapterNumber,
                    autoPlay = false,
                    languageToPlay = null,
                    verseToScrollTo = item.verseNumber
                )
                findNavController().navigate(action)
            },
            onEditClick = { item ->
                if (item is SavedItem.NoteItem) {
                    val noteSheet = NoteEditorBottomSheetFragment.newInstance(
                        bookId = item.note.bookId,
                        chapterNumber = item.note.chapterNumber,
                        verseNumber = item.note.verseNumber,
                        verseText = item.referenceStr,
                        verseReference = item.referenceStr
                    )
                    noteSheet.show(childFragmentManager, NoteEditorBottomSheetFragment.TAG)
                }
            },
            onShareClick = { item ->
                if (item is SavedItem.NoteItem) {
                    val shareText = "Note on ${item.referenceStr}: ${item.note.noteText}"
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    startActivity(Intent.createChooser(sendIntent, "Share Note"))
                }
            },
            onDeleteClick = { item -> viewModel.deleteItem(item) }
        )
        binding.recyclerViewSavedData.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewSavedData.adapter = adapter

        viewModel.savedItems.observe(viewLifecycleOwner) { items ->
            adapter.updateItems(items ?: emptyList())
            val isEmpty = items.isNullOrEmpty()
            binding.textViewEmptyState.isVisible = isEmpty
            binding.recyclerViewSavedData.isVisible = !isEmpty
            binding.textViewEmptyState.text = getString(R.string.no_notes)
        }

        viewModel.loadNotes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
