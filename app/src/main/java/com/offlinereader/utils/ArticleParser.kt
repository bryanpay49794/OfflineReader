package com.offlinereader.utils

import android.content.Context
import com.google.gson.Gson
import com.offlinereader.models.Article
import java.io.IOException

class ArticleParser(private val context: Context) {

    fun loadArticles(): List<Article> {
        val articles = mutableListOf<Article>()
        
        try {
            val articleFiles = context.assets.list("articles") ?: return articles
            val gson = Gson()
            
            for (file in articleFiles) {
                if (file.endsWith(".json")) {
                    val json = context.assets.open("articles/$file")
                        .bufferedReader().use { it.readText() }
                    
                    val article = gson.fromJson(json, Article::class.java)
                    articles.add(article)
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        
        return articles
    }

    fun loadArticle(fileName: String): Article? {
        return try {
            val json = context.assets.open("articles/$fileName")
                .bufferedReader().use { it.readText() }
            
            Gson().fromJson(json, Article::class.java)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
}
