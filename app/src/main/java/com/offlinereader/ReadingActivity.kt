package com.offlinereader

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.offlinereader.models.Article
import com.offlinereader.models.Sentence
import com.offlinereader.utils.ArticleParser
import com.offlinereader.utils.DictionaryManager

class ReadingActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var switchBilingual: SwitchMaterial
    private lateinit var wordDefinitionLayout: LinearLayout
    private lateinit var wordDefinitionText: TextView
    private lateinit var dictionaryManager: DictionaryManager
    private lateinit var article: Article
    private var isBilingualMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reading)

        recyclerView = findViewById(R.id.recyclerViewSentences)
        switchBilingual = findViewById(R.id.switchBilingual)
        wordDefinitionLayout = findViewById(R.id.wordDefinitionLayout)
        wordDefinitionText = findViewById(R.id.wordDefinitionText)

        recyclerView.layoutManager = LinearLayoutManager(this)

        dictionaryManager = DictionaryManager(this)
        dictionaryManager.loadDictionaries()

        val articleTitle = intent.getStringExtra("article_title") ?: return
        
        // 根据标题找到对应的文章
        val articleParser = ArticleParser(this)
        val allArticles = articleParser.loadArticles()
        article = allArticles.find { it.title == articleTitle } ?: return

        supportActionBar?.title = article.title

        setupRecyclerView()
        setupSwitch()
    }

    private fun setupRecyclerView() {
        recyclerView.adapter = SentenceAdapter(article.sentences, isBilingualMode)
    }

    private fun setupSwitch() {
        switchBilingual.setOnCheckedChangeListener { _, isChecked ->
            isBilingualMode = isChecked
            recyclerView.adapter = SentenceAdapter(article.sentences, isBilingualMode)
        }
    }

    private fun showWordDefinition(word: String) {
        val wordData = dictionaryManager.findWord(word)
        if (wordData != null) {
            wordDefinitionText.text = buildString {
                append("📖 ")
                append(wordData.english)
                append("\n")
                append(wordData.chinese)
                if (!wordData.example.isNullOrEmpty()) {
                    append("\n\n例句: ")
                    append(wordData.example)
                }
            }
            wordDefinitionLayout.visibility = View.VISIBLE
        } else {
            wordDefinitionLayout.visibility = View.GONE
        }
    }

    inner class SentenceAdapter(
        private val sentences: List<Sentence>,
        private val bilingual: Boolean
    ) : RecyclerView.Adapter<SentenceAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val englishText: TextView = view.findViewById(R.id.sentenceEnglish)
            val chineseText: TextView = view.findViewById(R.id.sentenceChinese)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_sentence, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val sentence = sentences[position]
            
            // 处理英文文本，添加可点击的标记词
            val spannableString = SpannableString(sentence.english)
            
            for (markedWord in sentence.markedWords) {
                val startIndex = sentence.english.indexOf(markedWord, ignoreCase = true)
                if (startIndex != -1) {
                    val endIndex = startIndex + markedWord.length
                    
                    val clickableSpan = object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            showWordDefinition(markedWord)
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            super.updateDrawState(ds)
                            ds.color = Color.parseColor("#2196F3")
                            ds.isUnderlineText = true
                            ds.isFakeBoldText = true
                        }
                    }
                    
                    spannableString.setSpan(
                        clickableSpan,
                        startIndex,
                        endIndex,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }
            
            holder.englishText.text = spannableString
            holder.englishText.movementMethod = LinkMovementMethod.getInstance()
            
            // 中英对照模式
            if (bilingual) {
                holder.chineseText.visibility = View.VISIBLE
                holder.chineseText.text = sentence.chinese
            } else {
                holder.chineseText.visibility = View.GONE
            }
        }

        override fun getItemCount() = sentences.size
    }
}
