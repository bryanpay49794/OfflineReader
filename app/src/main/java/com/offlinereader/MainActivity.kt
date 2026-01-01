// app/src/main/java/com/offlinereader/MainActivity.kt
package com.offlinereader

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.offlinereader.models.Article
import com.offlinereader.utils.ArticleParser

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var articleParser: ArticleParser
    private val articles = mutableListOf<Article>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        articleParser = ArticleParser(this)
        
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        loadArticles()
    }

    private fun loadArticles() {
        articles.clear()
        articles.addAll(articleParser.loadArticles())
        
        recyclerView.adapter = ArticleAdapter(articles) { article ->
            val intent = Intent(this, ReadingActivity::class.java)
            intent.putExtra("article_title", article.title)
            startActivity(intent)
        }
    }

    inner class ArticleAdapter(
        private val articles: List<Article>,
        private val onItemClick: (Article) -> Unit
    ) : RecyclerView.Adapter<ArticleAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val titleEn: TextView = view.findViewById(R.id.titleEnglish)
            val titleCn: TextView = view.findViewById(R.id.titleChinese)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_article, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val article = articles[position]
            holder.titleEn.text = article.title
            holder.titleCn.text = article.titleChinese
            holder.itemView.setOnClickListener { onItemClick(article) }
        }

        override fun getItemCount() = articles.size
    }
}
