package com.james.telugubible.ui.verseoptions

import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.james.telugubible.R
import com.james.telugubible.data.account.AccountRepository
import com.james.telugubible.databinding.FragmentNoteEditorBinding
import com.james.telugubible.ui.books.ChapterDisplayViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NoteEditorBottomSheetFragment : BottomSheetDialogFragment() {

    @Inject
    lateinit var accountRepository: AccountRepository

    private val chapterViewModel: ChapterDisplayViewModel by viewModels({ requireParentFragment() })

    private var _binding: FragmentNoteEditorBinding? = null
    private val binding get() = _binding!!

    private var bookId: Int = 0
    private var chapterNumber: Int = 0
    private var verseNumber: Int = 0
    private var verseText: String? = null
    private var verseReference: String? = null
    private var initialNoteText: String = ""
    private var existingNoteId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AppBottomSheetDialogTheme)
        arguments?.let {
            bookId = it.getInt(ARG_BOOK_ID)
            chapterNumber = it.getInt(ARG_CHAPTER_NUMBER)
            verseNumber = it.getInt(ARG_VERSE_NUMBER)
            verseText = it.getString(ARG_VERSE_TEXT)
            verseReference = it.getString(ARG_VERSE_REFERENCE)
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener { setupBottomSheet(it) }
        return dialog
    }

    private fun setupBottomSheet(dialog: DialogInterface) {
        val bottomSheetDialog = dialog as BottomSheetDialog
        val bottomSheet = bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val behavior = BottomSheetBehavior.from(bottomSheet)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.skipCollapsed = true
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteEditorBinding.inflate(inflater, container, false)
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.textViewNoteHeader.text = "Note for ${verseReference.orEmpty()}"
        binding.textViewVerseSnippet.text = verseText.orEmpty()

        // Make cursor visible with primary accent color
        val primaryColor = android.util.TypedValue().apply {
            requireContext().theme.resolveAttribute(androidx.appcompat.R.attr.colorPrimary, this, true)
        }.data
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            binding.editTextNoteContent.textCursorDrawable?.setTint(primaryColor)
        }

        updateSaveButtonState("")
        loadExistingNote()

        // Auto-focus and pop keyboard
        binding.editTextNoteContent.post {
            binding.editTextNoteContent.requestFocus()
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.editTextNoteContent, InputMethodManager.SHOW_IMPLICIT)
        }

        binding.editTextNoteContent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateSaveButtonState(s?.toString().orEmpty())
            }
        })

        binding.buttonCloseNote.setOnClickListener {
            checkUnsavedChangesAndClose()
        }

        binding.buttonDeleteNote.setOnClickListener {
            confirmAndDeleteNote()
        }

        binding.buttonSaveNote.setOnClickListener {
            val noteText = binding.editTextNoteContent.text?.toString().orEmpty()
            if (noteText.isBlank()) {
                Toast.makeText(context, "Note cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = accountRepository.addNote(bookId, chapterNumber, verseNumber, noteText)
                if (result.isSuccess) {
                    Toast.makeText(context, "Note saved successfully!", Toast.LENGTH_SHORT).show()
                    chapterViewModel.loadChapterVerses()
                    dismiss()
                } else {
                    Toast.makeText(context, result.exceptionOrNull()?.message ?: "Failed to save note", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateSaveButtonState(text: String) {
        val primaryColor = android.util.TypedValue().apply {
            requireContext().theme.resolveAttribute(androidx.appcompat.R.attr.colorPrimary, this, true)
        }.data

        if (text.isBlank()) {
            binding.buttonSaveNote.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
            binding.buttonSaveNote.setTextColor(Color.parseColor("#757575"))
        } else {
            binding.buttonSaveNote.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.buttonSaveNote.setTextColor(Color.WHITE)
        }
    }

    private fun loadExistingNote() {
        lifecycleScope.launch {
            val notes = accountRepository.getNotes()
            val existing = notes.find { it.bookId == bookId && it.chapterNumber == chapterNumber && it.verseNumber == verseNumber }
            if (existing != null) {
                existingNoteId = existing.id
                initialNoteText = existing.noteText
                binding.editTextNoteContent.setText(existing.noteText)
                binding.editTextNoteContent.setSelection(existing.noteText.length)
                updateSaveButtonState(existing.noteText)
                binding.buttonSaveNote.text = "UPDATE NOTE"
                binding.buttonDeleteNote.isVisible = true
            } else {
                existingNoteId = null
                binding.buttonSaveNote.text = "SAVE NOTE"
                binding.buttonDeleteNote.isVisible = false
            }
        }
    }

    private fun confirmAndDeleteNote() {
        val ctx = context ?: return
        AlertDialog.Builder(ctx)
            .setTitle("Delete note?")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->
                existingNoteId?.let { id ->
                    lifecycleScope.launch {
                        val result = accountRepository.deleteNote(id)
                        if (result.isSuccess) {
                            Toast.makeText(context, "Note deleted", Toast.LENGTH_SHORT).show()
                            chapterViewModel.loadChapterVerses()
                            dismiss()
                        } else {
                            Toast.makeText(context, "Failed to delete note", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkUnsavedChangesAndClose() {
        val currentText = binding.editTextNoteContent.text?.toString().orEmpty()
        if (currentText != initialNoteText && currentText.isNotBlank()) {
            val ctx = context ?: return
            AlertDialog.Builder(ctx)
                .setTitle("Discard note?")
                .setMessage("You have unsaved changes. Do you want to discard them?")
                .setPositiveButton("Discard") { _, _ -> dismiss() }
                .setNegativeButton("Keep editing", null)
                .show()
        } else {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "NoteEditorBottomSheet"
        private const val ARG_BOOK_ID = "book_id"
        private const val ARG_CHAPTER_NUMBER = "chapter_number"
        private const val ARG_VERSE_NUMBER = "verse_number"
        private const val ARG_VERSE_TEXT = "verse_text"
        private const val ARG_VERSE_REFERENCE = "verse_reference"

        fun newInstance(bookId: Int, chapterNumber: Int, verseNumber: Int, verseText: String, verseReference: String): NoteEditorBottomSheetFragment {
            return NoteEditorBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_BOOK_ID, bookId)
                    putInt(ARG_CHAPTER_NUMBER, chapterNumber)
                    putInt(ARG_VERSE_NUMBER, verseNumber)
                    putString(ARG_VERSE_TEXT, verseText)
                    putString(ARG_VERSE_REFERENCE, verseReference)
                }
            }
        }
    }
}
