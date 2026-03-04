package com.example.legallens.utils

import android.content.Context
import com.example.legallens.models.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Lightweight stub: PDF search is handled by preprocessed `document_chunks.json`
// and loaded by `FAISSHelper`. This stub avoids compile-time PDF library deps.
class PDFSearchHelper(private val context: Context, private val assetName: String = "bhartiya nyay sanhita.pdf") {
    suspend fun search(query: String, topK: Int = 5): List<SearchResult> {
        return withContext(Dispatchers.Default) {
            emptyList<SearchResult>()
        }
    }
}
