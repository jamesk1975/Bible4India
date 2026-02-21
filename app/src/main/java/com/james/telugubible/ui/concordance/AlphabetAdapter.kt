package com.james.telugubible.ui.concordance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.james.telugubible.databinding.ItemAlphabetBinding

class AlphabetAdapter(private val alphabet: List<String>, private val onLetterClicked: (String) -> Unit) :
    RecyclerView.Adapter<AlphabetAdapter.AlphabetViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlphabetViewHolder {
        return AlphabetViewHolder(
            ItemAlphabetBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: AlphabetViewHolder, position: Int) {
        val letter = alphabet[position]
        holder.itemView.setOnClickListener {
            onLetterClicked(letter)
        }
        holder.bind(letter)
    }

    override fun getItemCount() = alphabet.size

    class AlphabetViewHolder(private var binding: ItemAlphabetBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(letter: String) {
            binding.letter.text = letter
        }
    }
}
