package com.example.legallens

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.legallens.adapter.HistoryAdapter
import com.example.legallens.databinding.ActivityHistoryBinding
import com.example.legallens.utils.HistoryManager

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var historyManager: HistoryManager
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        historyManager = HistoryManager(this)
        setupToolbar()
        setupRecyclerView()
        loadHistory()

        binding.btnClearAllHistory.setOnClickListener {
            historyManager.clearHistory()
            loadHistory()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter(
            emptyList(),
            onItemClick = { query ->
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("history_query", query)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            },
            onDeleteClick = { id ->
                historyManager.deleteHistoryItem(id)
                loadHistory()
            }
        )
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter
    }

    private fun loadHistory() {
        val history = historyManager.getHistory()
        if (history.isEmpty()) {
            binding.tvEmptyHistory.visibility = View.VISIBLE
            binding.rvHistory.visibility = View.GONE
            binding.btnClearAllHistory.visibility = View.GONE
        } else {
            binding.tvEmptyHistory.visibility = View.GONE
            binding.rvHistory.visibility = View.VISIBLE
            binding.btnClearAllHistory.visibility = View.VISIBLE
            adapter.updateData(history)
        }
    }
}
