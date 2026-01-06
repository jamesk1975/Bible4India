package com.james.telugubible.ui.books

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.james.telugubible.R
import com.james.telugubible.data.CrossReference
import com.james.telugubible.databinding.BottomSheetCrossReferencesBinding
import com.james.telugubible.databinding.ItemCrossReferenceBinding

class CrossReferenceBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetCrossReferencesBinding? = null
    private val binding get() = _binding!!

    private var crossReferences: List<CrossReference>? = null

    // Disable dimming
    override fun getTheme(): Int = R.style.AppBottomSheetDialogTheme

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            crossReferences = it.getParcelableArrayList(ARG_CROSS_REFERENCES)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetCrossReferencesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!crossReferences.isNullOrEmpty()) {
            binding.crossReferencesContainer.visibility = View.VISIBLE
            binding.divider.visibility = View.VISIBLE
            binding.recyclerViewCrossReferences.adapter = CrossReferenceAdapter(crossReferences!!)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CROSS_REFERENCES = "cross_references"

        fun newInstance(crossReferences: List<CrossReference>) = CrossReferenceBottomSheet().apply {
            arguments = Bundle().apply {
                putParcelableArrayList(ARG_CROSS_REFERENCES, ArrayList(crossReferences))
            }
        }
    }
    
    private class CrossReferenceAdapter(private val items: List<CrossReference>) : RecyclerView.Adapter<CrossReferenceAdapter.ViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemCrossReferenceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount() = items.size

        class ViewHolder(private val binding: ItemCrossReferenceBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bind(crossRef: CrossReference) {
                binding.textViewReference.text = crossRef.reference
            }
        }
    }
}
