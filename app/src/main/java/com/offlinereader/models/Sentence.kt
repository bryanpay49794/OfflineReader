package com.offlinereader.models
data class Sentence(
    val english: String,
    val chinese: String,
    val markedWords: List<String> = emptyList()
)