package com.james.telugubible.ui.verseoptions

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.james.telugubible.R
import com.james.telugubible.databinding.BottomSheetVerseOptionsBinding

class VerseOptionsBottomSheetFragment : BottomSheetDialogFragment() {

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

        binding.buttonBookmark.setOnClickListener { showToast("Bookmark clicked") }
        binding.buttonAddNote.setOnClickListener { showToast("Add Note clicked") }
        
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
