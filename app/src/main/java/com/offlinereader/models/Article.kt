package com.offlinereader.models
data class Article(
    val title: String,
    val titleChinese: String,
    val sentences: List<Sentence>
)