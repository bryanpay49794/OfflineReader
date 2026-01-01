// app/src/main/java/com/offlinereader/utils/DictionaryManager.kt
package com.offlinereader.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.offlinereader.models.Word
import java.io.IOException

class DictionaryManager(private val context: Context) {
    private val dictionary = mutableMapOf<String, Word>()

    fun loadDictionaries() {
        try {
            val dictionaryFiles = context.assets.list("dictionaries") ?: return
            
            val gson = Gson()
            for (file in dictionaryFiles) {
                if (file.endsWith(".json")) {
                    val json = context.assets.open("dictionaries/$file")
                        .bufferedReader().use { it.readText() }
                    
                    val type = object : TypeToken<List<Word>>() {}.type
                    val words: List<Word> = gson.fromJson(json, type)
                    
                    // 存储时使用小写key便于查找
                    words.forEach { word ->
                        dictionary[word.english.lowercase().trim()] = word
                    }
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun findWord(word: String): Word? {
        return dictionary[word.lowercase().trim()]
    }

    fun getDictionarySize(): Int = dictionary.size
}
