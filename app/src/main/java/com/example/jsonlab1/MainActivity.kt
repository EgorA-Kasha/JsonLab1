package com.example.jsonlab1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.httplab1.R
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class MainActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etId = findViewById<EditText>(R.id.etId)
        val btnLoad = findViewById<Button>(R.id.btnLoad)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnLoad.setOnClickListener {
            val id = etId.text.toString().trim()
            if (id.isEmpty()) {
                etId.error = "Введите ID"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                tvStatus.text = "Загрузка..."
                tvResult.text = ""
                try {
                    val (code, body) = loadPost(id)
                    if (code == 200) {
                        val post = gson.fromJson(body, Post::class.java)
                        tvStatus.text = "Код ответа: $code"
                        tvResult.text = """
                            ID: ${post.id}
                            UserId: ${post.userId}
                            
                            Title:
                            ${post.title}
                            
                            Body:
                            ${post.body}
                        """.trimIndent()
                    } else {
                        tvStatus.text = "Ошибка HTTP: $code"
                        tvResult.text = body
                    }
                } catch (e: Exception) {
                    tvStatus.text = "Ошибка сети: ${e.message}"
                }
            }
        }
    }

    private suspend fun loadPost(id: String): Pair<Int, String> = withContext(Dispatchers.IO) {
        val url = "https://jsonplaceholder.typicode.com/posts/$id"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            response.code to (response.body?.string() ?: "")
        }
    }
}