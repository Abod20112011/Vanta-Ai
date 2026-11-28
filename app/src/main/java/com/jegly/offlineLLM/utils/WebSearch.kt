package com.jegly.offlineLLM.utils

import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

/** Lightweight opt-in web search. It runs only when the user starts a message with "ابحث عن". */
object WebSearch {
    fun search(query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val connection = (URL("https://html.duckduckgo.com/html/?q=$encoded").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("استخدامr-Agent", "Mozilla/5.0 (Android) VantaAI/1.0")
        }
        return try {
            val html = connection.inputStream.bufferedReader().use { it.readText() }
            val blocks = Regex("(?is)<a[^>]*class=\"result__a\"[^>]*>(.*?)</a>.*?<a[^>]*class=\"result__snippet\"[^>]*>(.*?)</a>")
                .findAll(html).take(5).mapIndexed { index, match ->
                    val title = clean(match.groupValues[1])
                    val snippet = clean(match.groupValues[2])
                    "${index + 1}. $title\n$snippet"
                }.toList()
            if (blocks.isEmpty()) "لم أتمكن من استخراج نتائج واضحة. حاول صياغة البحث بطريقة أخرى." else blocks.joinToString("\n\n")
        } finally { connection.disconnect() }
    }

    private fun clean(value: String): String = value
        .replace(Regex("<[^>]+>"), " ")
        .replace("&amp;", "&").replace("&quot;", "\"")
        .replace("&#x27;", "'").replace("&lt;", "<").replace("&gt;", ">")
        .replace(Regex("\\s+"), " ").trim()
}
