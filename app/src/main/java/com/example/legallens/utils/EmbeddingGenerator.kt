package com.example.legallens.utils

import android.content.Context
import android.util.Log
import org.pytorch.IValue
import org.pytorch.Module
import org.pytorch.Tensor
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class EmbeddingGenerator(private val context: Context) {

    private var model: Module? = null
    private val TAG = "EmbeddingGenerator"

    init {
        loadModel()
    }

    private fun loadModel() {
        try {
            val modelPath = assetFilePath(context, "embedding_model.pt")
            if (modelPath != null) {
                model = Module.load(modelPath)
                Log.d(TAG, "Model loaded successfully from $modelPath")
            } else {
                Log.e(TAG, "Could not load model: assetFilePath returned null")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading PyTorch model: ${e.message}")
            e.printStackTrace()
        }
    }

    fun generateEmbedding(text: String): FloatArray {
        if (model == null) {
            Log.w(TAG, "Model not loaded, returning zero embedding")
            return FloatArray(384)
        }

        try {
            val tokens = tokenize(text)
            val inputTensor = Tensor.fromBlob(tokens, longArrayOf(1, tokens.size.toLong()))
            val outputTensor = model?.forward(IValue.from(inputTensor))?.toTensor()
            return outputTensor?.dataAsFloatArray ?: FloatArray(384)
        } catch (e: Exception) {
            Log.e(TAG, "Error during inference: ${e.message}")
            return FloatArray(384)
        }
    }

    private fun tokenize(text: String): IntArray {
        return text.lowercase()
            .split(" ")
            .filter { it.isNotBlank() }
            .map { it.hashCode() }
            .toIntArray()
    }

    private fun assetFilePath(context: Context, assetName: String): String? {
        val file = File(context.filesDir, assetName)
        if (file.exists() && file.length() > 0) return file.absolutePath

        return try {
            context.assets.open(assetName).use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Log.d(TAG, "Asset $assetName copied to ${file.absolutePath}")
            file.absolutePath
        } catch (e: IOException) {
            Log.e(TAG, "Asset $assetName not found in assets folder: ${e.message}")
            null
        }
    }
}
