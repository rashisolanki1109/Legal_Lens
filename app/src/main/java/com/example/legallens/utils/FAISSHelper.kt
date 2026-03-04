package com.example.legallens.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.legallens.models.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import kotlin.math.sqrt

class FAISSHelper(private val context: Context) {

    private val embeddingGenerator = EmbeddingGenerator(context)
    private var documentChunks: List<DocumentChunk> = listOf()
    private var embeddings: List<FloatArray> = listOf()

    data class DocumentChunk(
        val text: String,
        val section: String,
        val pageNumber: Int,
        val embedding: FloatArray,
        val source: String
    )

    init {
        loadIndex()
    }

    private fun loadIndex() {
        try {
            val chunks = mutableListOf<DocumentChunk>()
            
            // List of chunk files to load
            val chunkFiles = listOf(
                "document_chunks.json" to "BNS",
                "it_acts_chunks.json" to "IT Acts",
                "constitution_chunks.json" to "Constitution"
            )

            for ((fileName, sourceName) in chunkFiles) {
                try {
                    chunks.addAll(loadChunksFromAsset(fileName, sourceName))
                } catch (e: Exception) {
                    // Skip if file doesn't exist yet
                }
            }
            
            if (chunks.isEmpty()) {
                createSampleData()
            } else {
                documentChunks = chunks
                embeddings = documentChunks.map { it.embedding }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            createSampleData()
        }
    }

    private fun loadChunksFromAsset(assetName: String, source: String): List<DocumentChunk> {
        val result = mutableListOf<DocumentChunk>()
        try {
            val jsonFile = context.assets.open(assetName)
            val reader = InputStreamReader(jsonFile)
            val typeList = object : TypeToken<List<Map<String, Any>>>() {}.type
            val raw = Gson().fromJson<List<Map<String, Any>>>(reader, typeList)
            reader.close()

            for (item in raw) {
                val text = item["text"] as? String ?: ""
                val section = item["section"] as? String ?: ""
                val pageNumber = (item["pageNumber"] as? Double)?.toInt() ?: (item["page"] as? Double)?.toInt() ?: 0
                val embAny = item["embedding"]
                val emb = when (embAny) {
                    is List<*> -> {
                        val floats = FloatArray(embAny.size)
                        for (i in embAny.indices) {
                            val v = embAny[i]
                            floats[i] = (v as? Number)?.toFloat() ?: 0f
                        }
                        floats
                    }
                    else -> FloatArray(384)
                }
                result.add(DocumentChunk(text, section, pageNumber, emb, source))
            }
        } catch (e: Exception) {
            // Silently fail if asset not found
        }
        return result
    }

    private fun createSampleData() {
        documentChunks = listOf(
            DocumentChunk(
                text = "Whoever commits murder shall be punished with death or imprisonment for life...",
                section = "Section 103: Murder",
                pageNumber = 34,
                embedding = FloatArray(384) { 0.1f },
                source = "BNS"
            )
        )
        embeddings = documentChunks.map { it.embedding }
    }

    suspend fun search(query: String, topK: Int = 5): List<SearchResult> {
        return withContext(Dispatchers.Default) {
            val queryEmbedding = embeddingGenerator.generateEmbedding(query)

            val similarities: List<Pair<Int, Float>> = if (isZeroVector(queryEmbedding)) {
                val qTokens = tokenizeForMatch(query)
                embeddings.mapIndexed { index, _ ->
                    val chunkTokens = tokenizeForMatch(documentChunks[index].text)
                    val common = qTokens.intersect(chunkTokens).size
                    val score = if (chunkTokens.isEmpty()) 0f else common.toFloat() / (qTokens.size + chunkTokens.size).toFloat()
                    index to score
                }
            } else {
                embeddings.mapIndexed { index, embedding ->
                    index to cosineSimilarity(queryEmbedding, embedding)
                }
            }

            similarities
                .sortedByDescending { it.second }
                .take(topK)
                .map { (index, score) ->
                    val chunk = documentChunks[index]
                    SearchResult(
                        text = chunk.text,
                        section = chunk.section,
                        score = score,
                        pageNumber = chunk.pageNumber,
                        source = chunk.source
                    )
                }
        }
    }

    private fun isZeroVector(vec: FloatArray): Boolean {
        for (v in vec) if (v != 0f) return false
        return true
    }

    private fun tokenizeForMatch(text: String): Set<String> {
        return text.lowercase().replace(Regex("[^a-z0-9\\s]"), " ").split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        var dotProduct = 0f
        var normA = 0f
        var normB = 0f
        for (i in a.indices) {
            dotProduct += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        normA = sqrt(normA)
        normB = sqrt(normB)
        return if (normA == 0f || normB == 0f) 0f else dotProduct / (normA * normB)
    }
}
