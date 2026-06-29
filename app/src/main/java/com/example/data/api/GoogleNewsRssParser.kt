package com.example.data.api

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request

data class SoccerNewsItem(
    val title: String,
    val link: String,
    val pubDate: String,
    val source: String
)

object GoogleNewsRssParser {
    private val client = OkHttpClient()

    fun fetchSoccerNews(): List<SoccerNewsItem> {
        val url = "https://news.google.com/rss/search?q=futbol+OR+soccer&hl=es-419&gl=US&ceid=US:es-419"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w("GoogleNewsRssParser", "HTTP response not successful: ${response.code}")
                    return emptyList()
                }
                val xml = response.body?.string() ?: return emptyList()
                return parseRssXml(xml)
            }
        } catch (e: Exception) {
            Log.e("GoogleNewsRssParser", "Failed to fetch soccer news", e)
            return emptyList()
        }
    }

    private fun parseRssXml(xml: String): List<SoccerNewsItem> {
        val items = mutableListOf<SoccerNewsItem>()
        val itemRegex = "<item>(.*?)</item>".toRegex(RegexOption.DOT_MATCHES_ALL)
        val titleRegex = "<title>(.*?)</title>".toRegex()
        val linkRegex = "<link>(.*?)</link>".toRegex()
        val pubDateRegex = "<pubDate>(.*?)</pubDate>".toRegex()
        val sourceRegex = "<source[^>]*>(.*?)</source>".toRegex()

        itemRegex.findAll(xml).forEach { matchResult ->
            val itemContent = matchResult.groupValues[1]
            val title = titleRegex.find(itemContent)?.groupValues?.get(1)?.cleanXml() ?: ""
            val link = linkRegex.find(itemContent)?.groupValues?.get(1)?.cleanXml() ?: ""
            val pubDate = pubDateRegex.find(itemContent)?.groupValues?.get(1)?.cleanXml() ?: ""
            val source = sourceRegex.find(itemContent)?.groupValues?.get(1)?.cleanXml() ?: "Google News"

            if (title.isNotBlank()) {
                items.add(SoccerNewsItem(title, link, pubDate, source))
            }
        }
        return items
    }

    private fun String.cleanXml(): String {
        return this.replace("<![CDATA[", "")
            .replace("]]>", "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .trim()
    }
}
