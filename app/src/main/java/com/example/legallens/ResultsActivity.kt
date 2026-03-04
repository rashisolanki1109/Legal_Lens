package com.example.legallens


import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.legallens.adapter.ResultsAdapter
import com.example.legallens.databinding.ActivityResultBinding
import com.example.legallens.models.SearchResult

class ResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var adapter: ResultsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        val query = intent.getStringExtra("query") ?: ""
        val results = intent.getParcelableArrayListExtra<SearchResult>("results") ?: arrayListOf()

        binding.apply {
            tvQuery.text = "Search results for: $query"
            tvResultCount.text = "${results.size} results found"

            adapter = ResultsAdapter(results) { result ->
                // Map the source name back to the actual asset filename
                val assetName = when (result.source) {
                    "BNS" -> "bhartiya_nyay_sanhita.pdf"
                    "IT Acts" -> "IT-acts.pdf"
                    "Constitution" -> "ConstitutionAct.pdf"
                    else -> "bhartiya_nyay_sanhita.pdf" // Default fallback
                }

                Log.d("ResultsActivity", "Opening PDF: $assetName at page: ${result.pageNumber}")

                val intent = Intent(this@ResultsActivity, PDFViewerActivity::class.java).apply {
                    putExtra("pageNumber", result.pageNumber - 1)
                    putExtra("assetName", assetName)
                }
                startActivity(intent)
            }

            rvResults.layoutManager = LinearLayoutManager(this@ResultsActivity)
            rvResults.adapter = adapter

            btnBack.setOnClickListener {
                finish()
            }
        }
    }
}