package com.james.telugubible.ui.devotion

import android.os.Bundle
import android.text.Html
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.james.telugubible.R
import com.james.telugubible.databinding.FragmentDevotionBinding
import com.james.telugubible.utils.BookAbbreviationUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class DevotionFragment : Fragment() {

    private var _binding: FragmentDevotionBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var okHttpClient: OkHttpClient

    private val TAG = "DevotionFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDevotionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadDevotionals()
    }

    private fun loadDevotionals() {
        binding.progressBarDevotion.isVisible = true
        binding.textViewDate.text = SimpleDateFormat("MMMM dd, yyyy", Locale.ENGLISH).format(Date())

        lifecycleScope.launch {
            val date = SimpleDateFormat("MMdd", Locale.ENGLISH).format(Date())
            val morningUrl = "https://www.ccel.org/ccel/spurgeon/morneve/morneve.d${date}am.html?html=true"
            val eveningUrl = "https://www.ccel.org/ccel/spurgeon/morneve/morneve.d${date}pm.html?html=true"

            val morningHtml = fetchDevotional(morningUrl)
            val eveningHtml = fetchDevotional(eveningUrl)

            if (morningHtml != null) {
                setDevotionalText(binding.textViewMorningContent, morningHtml)
            } else {
                binding.textViewMorningContent.text = "Could not load morning devotional."
            }

            if (eveningHtml != null) {
                setDevotionalText(binding.textViewEveningContent, eveningHtml)
            } else {
                binding.textViewEveningContent.text = "Could not load evening devotional."
            }

            binding.progressBarDevotion.isVisible = false
        }
    }

    private fun setDevotionalText(textView: android.widget.TextView, html: String) {
        val sequence = Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT)
        val strBuilder = SpannableStringBuilder(sequence)
        val spans = strBuilder.getSpans(0, sequence.length, android.text.style.StyleSpan::class.java)
        for (span in spans) {
            if (span.style == android.graphics.Typeface.BOLD) {
                val start = strBuilder.getSpanStart(span)
                val end = strBuilder.getSpanEnd(span)
                val reference = strBuilder.subSequence(start, end).toString()
                val clickableSpan = object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        val (bookId, chapter, verse) = parseReference(reference)
                        if (bookId != null && chapter != null && verse != null) {
                            val action = DevotionFragmentDirections.actionDevotionFragmentToChapterDisplayFragment(
                                bookId = bookId,
                                chapterNumber = chapter,
                                verseToScrollTo = verse,
                                languageToPlay = null
                            )
                            findNavController().navigate(action)
                        }
                    }
                }
                strBuilder.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        textView.text = strBuilder
        textView.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun parseReference(reference: String): Triple<Int?, Int?, Int?> {
        val apiId = BookAbbreviationUtil.convertReferenceToApiId(reference)
        if (apiId == null) {
            Log.e(TAG, "Could not convert reference to API ID: $reference")
            return Triple(null, null, null)
        }

        val parts = apiId.split('.')
        if (parts.size != 3) {
            Log.e(TAG, "Invalid API ID format: $apiId")
            return Triple(null, null, null)
        }

        val bookAbbr = parts[0]
        val chapter = parts[1].toIntOrNull()
        val verse = parts[2].toIntOrNull()

        val bookId = BookAbbreviationUtil.getBookIdFromAbbreviation(bookAbbr)

        return Triple(bookId, chapter, verse)
    }

    private suspend fun fetchDevotional(url: String): String? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(url).build()
            Log.d(TAG, "Fetching URL: $url")
            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val html = response.body?.string() ?: ""
                val document = Jsoup.parse(html)
                val mainBody = document.select("div.book-content").first()
                if (mainBody == null) {
                    Log.e(TAG, "Could not find div.book-content in response from $url")
                    return@withContext null
                }
                val passage = mainBody.select("p.passage").first()
                val reference = mainBody.select("h3.scripPassage a").first()
                mainBody.select("h2").remove()
                mainBody.select("p.crossref").remove()
                mainBody.select("h3.scripPassage").remove()
                passage?.remove()
                if (passage != null && reference != null) {
                    mainBody.prepend("<p><i>${passage.text()}</i> — <b>${reference.text()}</b></p>")
                }
                mainBody.html()
            } else {
                Log.e(TAG, "Failed to fetch devotional from $url. HTTP status: ${response.code}")
                null
            }
        } catch (e: IOException) {
            Log.e(TAG, "IOException fetching devotional from $url", e)
            null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
