package com.example.legallens.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.legallens.databinding.ItemSearchResultBinding
import com.example.legallens.models.SearchResult

class ResultsAdapter(
    private val results: List<SearchResult>,
    private val onResultClick: (SearchResult) -> Unit
) : RecyclerView.Adapter<ResultsAdapter.ResultViewHolder>() {

    inner class ResultViewHolder(
        private val binding: ItemSearchResultBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(result: SearchResult, position: Int) {
            binding.apply {
                tvResultNumber.text = "${position + 1}"
                tvSection.text = result.section
                tvContent.text = result.text
                tvScore.text = "Relevance: ${String.format("%.2f%%", result.score * 100)}"
                tvPageNumber.text = "Page ${result.pageNumber}"

                root.setOnClickListener {
                    onResultClick(result)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val binding = ItemSearchResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ResultViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        holder.bind(results[position], position)
    }

    override fun getItemCount() = results.size
}