package com.example.legallens.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SearchResult(
    val text: String,
    val section: String,
    val score: Float,
    val pageNumber: Int,
    val source: String = ""
) : Parcelable
