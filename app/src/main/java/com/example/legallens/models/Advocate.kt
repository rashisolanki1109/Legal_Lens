package com.example.legallens.models


data class Advocate(
    val name: String,
    val specialization: String,
    val experience: String,
    val location: String,
    val contact: String,
    val email: String = ""
)