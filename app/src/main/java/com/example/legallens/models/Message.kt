package com.example.legallens.models

data class Message(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val pdfSource: String? = null,
    val pageNumber: Int? = null
)
