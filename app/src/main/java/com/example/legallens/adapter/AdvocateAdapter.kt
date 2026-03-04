package com.example.legallens.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.legallens.databinding.ItemAdvocateBinding
import com.example.legallens.models.Advocate

class AdvocateAdapter(
    private val advocates: List<Advocate>,
    private val onAdvocateClick: (Advocate) -> Unit
) : RecyclerView.Adapter<AdvocateAdapter.AdvocateViewHolder>() {

    inner class AdvocateViewHolder(
        private val binding: ItemAdvocateBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(advocate: Advocate) {
            binding.apply {
                tvName.text = advocate.name
                tvSpecialization.text = advocate.specialization
                tvExperience.text = "Experience: ${advocate.experience}"
                tvLocation.text = advocate.location
                tvContact.text = advocate.contact

                root.setOnClickListener {
                    onAdvocateClick(advocate)
                }

                btnCall.setOnClickListener {
                    onAdvocateClick(advocate)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdvocateViewHolder {
        val binding = ItemAdvocateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AdvocateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdvocateViewHolder, position: Int) {
        holder.bind(advocates[position])
    }

    override fun getItemCount() = advocates.size
}