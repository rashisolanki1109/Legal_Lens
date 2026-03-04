package com.example.legallens


import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.legallens.databinding.ActivityMainBinding
import com.example.legallens.utils.FAISSHelper
import com.example.legallens.utils.HistoryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var faissHelper: FAISSHelper
    private lateinit var historyManager: HistoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        historyManager = HistoryManager(this)
        initializeFAISS()
        setupUI()
        applyAnimations()
        
        // Handle query from history
        val historyQuery = intent.getStringExtra("history_query")
        if (historyQuery != null) {
            binding.etSearchQuery.setText(historyQuery)
            performSearch(historyQuery)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val historyQuery = intent.getStringExtra("history_query")
        if (historyQuery != null) {
            binding.etSearchQuery.setText(historyQuery)
            performSearch(historyQuery)
        }
    }

    private fun initializeFAISS() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                faissHelper = FAISSHelper(this@MainActivity)
                withContext(Dispatchers.Main) {
                    // Index loaded
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Error loading search index: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setupUI() {
        binding.apply {
            btnSearch.setOnClickListener {
                val query = etSearchQuery.text.toString().trim()
                if (query.isEmpty()) {
                    etSearchQuery.error = "Please enter a search query"
                    return@setOnClickListener
                }
                historyManager.saveSearch(query)
                performSearch(query)
            }

            btnViewDocumentCard.setOnClickListener {
                startActivity(Intent(this@MainActivity, DocumentListActivity::class.java))
            }

            btnAdvocateDirectoryCard.setOnClickListener {
                startActivity(Intent(this@MainActivity, AdvocateListActivity::class.java))
            }

            btnChatbotCard.setOnClickListener {
                startActivity(Intent(this@MainActivity, ChatbotActivity::class.java))
            }

            // Added history button click listener
            btnHistory.setOnClickListener {
                startActivity(Intent(this@MainActivity, HistoryActivity::class.java))
            }
        }
    }

    private fun applyAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, androidx.appcompat.R.anim.abc_slide_in_bottom)
        
        binding.tvAppTitle.startAnimation(fadeIn)
        binding.tvAppSubtitle.startAnimation(fadeIn)
        binding.cardSearch.startAnimation(slideUp)
    }

    private fun performSearch(query: String) {
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnSearch.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val results = faissHelper.search(query, topK = 5)

                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.btnSearch.isEnabled = true

                    val intent = Intent(this@MainActivity, ResultsActivity::class.java)
                    intent.putExtra("query", query)
                    intent.putParcelableArrayListExtra("results", ArrayList(results))
                    startActivity(intent)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.btnSearch.isEnabled = true
                    Toast.makeText(
                        this@MainActivity,
                        "Search error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
