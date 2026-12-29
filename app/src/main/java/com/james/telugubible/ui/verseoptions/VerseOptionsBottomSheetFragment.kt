package com.james.telugubible.ui.verseoptions

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.james.telugubible.R
import com.james.telugubible.data.account.AccountRepository
import com.james.telugubible.databinding.BottomSheetVerseOptionsBinding
import com.james.telugubible.ui.books.ChapterDisplayViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class VerseOptionsBottomSheetFragment : BottomSheetDialogFragment() {

    @Inject
    lateinit var accountRepository: AccountRepository

    private val chapterViewModel: ChapterDisplayViewModel by viewModels({ requireParentFragment() })

    private var _binding: BottomSheetVerseOptionsBinding? = null
    private val binding get() = _binding!!

    var onDismissListener: (() -> Unit)? = null

    // Arguments passed to the bottom sheet
    private var verseText: String? = null
    private var verseReference: String? = null
    private var bookId: Int = 0
    private var chapterNumber: Int = 0
    private var verseNumber: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AppBottomSheetDialogTheme)
        arguments?.let {
            verseText = it.getString(ARG_VERSE_TEXT)
            verseReference = it.getString(ARG_VERSE_REFERENCE)
            bookId = it.getInt(ARG_BOOK_ID)
            chapterNumber = it.getInt(ARG_CHAPTER_NUMBER)
            verseNumber = it.getInt(ARG_VERSE_NUMBER)
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismissListener?.invoke()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetVerseOptionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupActionButtons()
        checkExistingHighlight()
        displayCrossReferences(null) // Initially hide cross-references
    }

    private fun setupActionButtons() {
        val fullVerse = "$verseText ($verseReference)"

        binding.buttonCopy.setOnClickListener { 
            val clipboard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Bible Verse", fullVerse)
            clipboard.setPrimaryClip(clip)
            showToast("Verse copied to clipboard")
        }

        binding.buttonShare.setOnClickListener { 
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, fullVerse)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Share Verse")
            startActivity(shareIntent)
        }

        binding.buttonHighlight.setOnClickListener {
            val isVisible = !binding.scrollColorPalette.isVisible
            binding.scrollColorPalette.isVisible = isVisible
            if (isVisible) {
                binding.buttonHighlight.setBackgroundColor(Color.argb(40, 0, 120, 215))
            } else {
                binding.buttonHighlight.background = null
            }
        }

        val applyColorToView = { view: View, hex: String ->
            val color = Color.parseColor(hex)
            view.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(color)
                cornerRadius = 12f
            }
        }

        applyColorToView(binding.btnColorYellow, "#FFF59D")
        applyColorToView(binding.btnColorGreen, "#A5D6A7")
        applyColorToView(binding.btnColorBlue, "#90CAF9")
        applyColorToView(binding.btnColorPink, "#F48FB1")
        applyColorToView(binding.btnColorOrange, "#FFCC80")

        binding.btnColorYellow.setOnClickListener { handleSaveHighlight("#FFF59D") }
        binding.btnColorGreen.setOnClickListener { handleSaveHighlight("#A5D6A7") }
        binding.btnColorBlue.setOnClickListener { handleSaveHighlight("#90CAF9") }
        binding.btnColorPink.setOnClickListener { handleSaveHighlight("#F48FB1") }
        binding.btnColorOrange.setOnClickListener { handleSaveHighlight("#FFCC80") }

        binding.btnColorClear.setOnClickListener {
            if (accountRepository.currentUser.value == null) {
                showPromptToLogin()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val result = accountRepository.removeHighlight(bookId, chapterNumber, verseNumber)
                if (result.isSuccess) {
                    chapterViewModel.loadChapterVerses()
                    showToast("Highlight removed")
                    dismiss()
                } else {
                    showToast(result.exceptionOrNull()?.message ?: "Failed to remove highlight")
                }
            }
        }

        binding.buttonBookmark.setOnClickListener {
            handleSaveBookmark()
        }

        binding.buttonAddNote.setOnClickListener {
            handleSaveNote()
        }

        binding.buttonCompare.setOnClickListener {
            val bundle = bundleOf(
                "bookId" to bookId,
                "chapterNumber" to chapterNumber,
                "verseNumber" to verseNumber
            )
            findNavController().navigate(R.id.action_global_compareVerseFragment, bundle)
            dismiss() // Dismiss the bottom sheet after navigating
        }
    }

    private fun checkExistingHighlight() {
        lifecycleScope.launch {
            val highlights = accountRepository.getHighlights()
            val currentHighlight = highlights.find {
                it.bookId == bookId && it.chapterNumber == chapterNumber && it.verseNumber == verseNumber
            }

            if (currentHighlight != null) {
                binding.btnColorClear.isVisible = true
                val activeHex = currentHighlight.colorHex.lowercase()

                val swatches = mapOf(
                    "#fff59d" to binding.btnColorYellow,
                    "#a5d6a7" to binding.btnColorGreen,
                    "#90caf9" to binding.btnColorBlue,
                    "#f48fb1" to binding.btnColorPink,
                    "#ffcc80" to binding.btnColorOrange
                )

                swatches.forEach { (hex, view) ->
                    if (hex == activeHex) {
                        view.scaleX = 1.25f
                        view.scaleY = 1.25f
                        view.elevation = 8f
                        view.alpha = 1.0f
                    } else {
                        view.scaleX = 1.0f
                        view.scaleY = 1.0f
                        view.elevation = 0f
                        view.alpha = 0.7f
                    }
                }
            } else {
                binding.btnColorClear.isVisible = false
            }
        }
    }

    private fun handleSaveHighlight(colorHex: String) {
        if (accountRepository.currentUser.value == null) {
            showPromptToLogin()
            return
        }
        lifecycleScope.launch {
            val result = accountRepository.addHighlight(bookId, chapterNumber, verseNumber, colorHex, verseText = verseText.orEmpty())
            if (result.isSuccess) {
                chapterViewModel.loadChapterVerses()
                showToast("Verse highlighted and saved to My Account!")
                dismiss()
            } else {
                showToast(result.exceptionOrNull()?.message ?: "Failed to save highlight")
            }
        }
    }

    private fun handleSaveBookmark() {
        if (accountRepository.currentUser.value == null) {
            showPromptToLogin()
            return
        }
        lifecycleScope.launch {
            val result = accountRepository.addBookmark(bookId, chapterNumber, verseNumber, label = verseReference.orEmpty(), verseText = verseText.orEmpty())
            if (result.isSuccess) {
                showToast("Bookmark saved to My Account!")
                dismiss()
            } else {
                showToast(result.exceptionOrNull()?.message ?: "Failed to save bookmark")
            }
        }
    }

    private fun handleSaveNote() {
        if (accountRepository.currentUser.value == null) {
            showPromptToLogin()
            return
        }
        val noteSheet = NoteEditorBottomSheetFragment.newInstance(
            bookId = bookId,
            chapterNumber = chapterNumber,
            verseNumber = verseNumber,
            verseText = verseText.orEmpty(),
            verseReference = verseReference.orEmpty()
        )
        noteSheet.show(parentFragmentManager, NoteEditorBottomSheetFragment.TAG)
        dismiss()
    }

    private fun showPromptToLogin() {
        val ctx = context ?: return
        AlertDialog.Builder(ctx)
            .setTitle("Sign In Required")
            .setMessage("Please sign in or create an account under 'My Account' to save highlights, notes, and bookmarks.")
            .setPositiveButton("Go to My Account") { _, _ ->
                findNavController().navigate(R.id.nav_my_account)
                dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun displayCrossReferences(crossRefs: String?) {
        val hasCrossReferences = !crossRefs.isNullOrBlank()
        binding.crossReferenceDivider.isVisible = hasCrossReferences
        binding.textViewCrossReferencesLabel.isVisible = hasCrossReferences
        binding.textViewCrossReferencesContent.isVisible = hasCrossReferences
        if (hasCrossReferences) {
            binding.textViewCrossReferencesContent.text = crossRefs
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "VerseOptionsBottomSheet"
        private const val ARG_VERSE_TEXT = "verse_text"
        private const val ARG_VERSE_REFERENCE = "verse_reference"
        private const val ARG_BOOK_ID = "book_id"
        private const val ARG_CHAPTER_NUMBER = "chapter_number"
        private const val ARG_VERSE_NUMBER = "verse_number"

        fun newInstance(verseText: String, verseReference: String, bookId: Int, chapterNumber: Int, verseNumber: Int): VerseOptionsBottomSheetFragment {
            return VerseOptionsBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_VERSE_TEXT, verseText)
                    putString(ARG_VERSE_REFERENCE, verseReference)
                    putInt(ARG_BOOK_ID, bookId)
                    putInt(ARG_CHAPTER_NUMBER, chapterNumber)
                    putInt(ARG_VERSE_NUMBER, verseNumber)
                }
            }
        }
    }
}
