package com.james.telugubible.ui.verseoftheday

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.james.telugubible.databinding.FragmentVerseOfTheDayBinding

class VerseOfTheDayFragment : Fragment() {

    private var _binding: FragmentVerseOfTheDayBinding? = null
    private val binding get() = _binding!!

    private val verseText by lazy { arguments?.getString("verseText") ?: "" }
    private val verseReference by lazy { arguments?.getString("verseReference") ?: "" }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVerseOfTheDayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.textViewVotdText.text = verseText
        binding.textViewVotdReference.text = verseReference

        binding.buttonShareVotd.setOnClickListener {
            shareVerse()
        }
    }

    private fun shareVerse() {
        val shareText = "\"$verseText\" - $verseReference"
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, null)
        startActivity(shareIntent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
