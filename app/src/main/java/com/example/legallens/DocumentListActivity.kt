package com.example.legallens

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.legallens.databinding.ActivityDocumentListBinding
import com.example.legallens.databinding.ItemDocumentBinding

class DocumentListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDocumentListBinding

    data class LegalDocument(val name: String, val fileName: String)

    private val documents = listOf(
        LegalDocument("Bharatiya Nyaya Sanhita", "bhartiya_nyay_sanhita.pdf"),
        LegalDocument("Information Technology Act", "IT-acts.pdf"),
        LegalDocument("Constitution of India", "ConstitutionAct.pdf")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDocumentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Full Documents"
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        binding.rvDocuments.layoutManager = LinearLayoutManager(this)
        binding.rvDocuments.adapter = DocumentAdapter(documents) { doc ->
            val intent = Intent(this, PDFViewerActivity::class.java).apply {
                putExtra("assetName", doc.fileName)
                putExtra("pageNumber", 0)
            }
            startActivity(intent)
        }
    }

    inner class DocumentAdapter(
        private val docList: List<LegalDocument>,
        private val onClick: (LegalDocument) -> Unit
    ) : RecyclerView.Adapter<DocumentAdapter.DocViewHolder>() {

        inner class DocViewHolder(val itemBinding: ItemDocumentBinding) : 
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocViewHolder {
            val itemBinding = ItemDocumentBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return DocViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: DocViewHolder, position: Int) {
            val doc = docList[position]
            holder.itemBinding.apply {
                tvDocName.text = doc.name
                tvDocFileName.text = doc.fileName
                root.setOnClickListener { onClick(doc) }
            }
        }

        override fun getItemCount() = docList.size
    }
}