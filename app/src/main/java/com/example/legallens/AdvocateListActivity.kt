package com.example.legallens


import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.legallens.adapter.AdvocateAdapter
import com.example.legallens.databinding.ActivityAdvocateListBinding
import com.example.legallens.models.Advocate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class AdvocateListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdvocateListBinding
    private lateinit var adapter: AdvocateAdapter
    private val advocates = mutableListOf<Advocate>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdvocateListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Avoid calling setupToolbar to prevent conflicts with themes that supply an ActionBar
        try {
            binding.toolbar.title = "Advocate Directory"
            binding.toolbar.setNavigationOnClickListener { finish() }
        } catch (e: Exception) {
            // ignore
        }
        setupRecyclerView()
        loadAdvocates()
    }

    private fun setupToolbar() {
        // If the theme already provides an ActionBar, avoid calling setSupportActionBar
        try {
            if (supportActionBar == null) {
                setSupportActionBar(binding.toolbar)
                supportActionBar?.apply {
                    setDisplayHomeAsUpEnabled(true)
                    title = "Advocate Directory"
                }
            } else {
                // Theme provided an action bar; use toolbar as a title fallback
                binding.toolbar.title = "Advocate Directory"
            }
        } catch (e: Exception) {
            // Defensive fallback to prevent startup crash
            binding.toolbar.title = "Advocate Directory"
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = AdvocateAdapter(advocates) { advocate ->
            // Handle advocate click - show details or dial
            showAdvocateDetails(advocate)
        }

        binding.rvAdvocates.layoutManager = LinearLayoutManager(this)
        binding.rvAdvocates.adapter = adapter
    }

    private fun loadAdvocates() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val loadedAdvocates = readAdvocatesFromCSV()

                withContext(Dispatchers.Main) {
                    advocates.clear()
                    advocates.addAll(loadedAdvocates)
                    adapter.notifyDataSetChanged()

                    binding.progressBar.visibility = android.view.View.GONE
                    binding.tvCount.text = "${advocates.size} advocates found"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(
                        this@AdvocateListActivity,
                        "Error loading advocates: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun readAdvocatesFromCSV(): List<Advocate> {
        val advocateList = mutableListOf<Advocate>()

        try {
            val inputStream = assets.open("advocates.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))

            // Skip header line
            reader.readLine()

            var line: String?
            while (reader.readLine().also { line = it } != null) {
                line?.let {
                    val parts = it.split(",")
                    if (parts.size >= 5) {
                        advocateList.add(
                            Advocate(
                                name = parts[0].trim(),
                                specialization = parts[1].trim(),
                                experience = parts[2].trim(),
                                location = parts[3].trim(),
                                contact = parts[4].trim(),
                                email = if (parts.size > 5) parts[5].trim() else ""
                            )
                        )
                    }
                }
            }

            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return advocateList
    }

    private fun showAdvocateDetails(advocate: Advocate) {
        val details = """
            Name: ${advocate.name}
            Specialization: ${advocate.specialization}
            Experience: ${advocate.experience}
            Location: ${advocate.location}
            Contact: ${advocate.contact}
            Email: ${advocate.email}
        """.trimIndent()

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Advocate Details")
            .setMessage(details)
            .setPositiveButton("Call") { _, _ ->
                // Implement call functionality
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                    data = android.net.Uri.parse("tel:${advocate.contact}")
                }
                startActivity(intent)
            }
            .setNegativeButton("Close", null)
            .show()
    }
}