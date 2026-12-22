package com.example.data.remote

import com.example.model.NewsArticle
import com.example.model.NewsSourceTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class IslamicNewsRepository {

    private data class CacheEntry(val timestampMs: Long, val articles: List<NewsArticle>)

    private val cache = ConcurrentHashMap<NewsSourceTab, CacheEntry>()
    private val cacheTtlMs = 10 * 60 * 1000L // 10 minutes
    private val maxResponseBytes = 1_500_000 // 1.5 MB limit
    private val maxRedirects = 3
    private val concurrencySemaphore = Semaphore(4)

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    suspend fun fetchNews(tab: NewsSourceTab, forceRefresh: Boolean = false): List<NewsArticle> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            if (!forceRefresh) {
                cache[tab]?.takeIf { now - it.timestampMs < cacheTtlMs }?.let {
                    return@withContext it.articles
                }
            }

            val parsed = mutableListOf<NewsArticle>()
            for (feedUrl in tab.feedUrls) {
                val xml = safeHttpGet(feedUrl) ?: continue
                parsed.addAll(parseRssOrAtom(xml, tab))
                if (parsed.size >= 14) break
            }

            val deduped = parsed.distinctBy { it.articleUrl.ifBlank { it.title } }.take(14)

            // Resolve real og:image / twitter:image from article pages with bounded concurrency
            val enriched = coroutineScope {
                deduped.map { article ->
                    async {
                        if (!article.imageUrl.isNullOrBlank()) {
                            article
                        } else {
                            val img = concurrencySemaphore.withPermit {
                                extractArticleOgImage(article.articleUrl)
                            }
                            article.copy(imageUrl = img)
                        }
                    }
                }.awaitAll()
            }

            val finalList = enriched.ifEmpty { curatedFallbackNotice(tab) }
            cache[tab] = CacheEntry(now, finalList)
            finalList
        }

    private fun extractArticleOgImage(articleUrl: String): String? {
        val html = safeHttpGet(articleUrl) ?: return null
        val ogRegex = Regex(
            """<meta[^>]+(?:property|name)\s*=\s*["'](?:og:image|twitter:image)["'][^>]+content\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val revRegex = Regex(
            """<meta[^>]+content\s*=\s*["']([^"']+)["'][^>]+(?:property|name)\s*=\s*["'](?:og:image|twitter:image)["']""",
            RegexOption.IGNORE_CASE
        )
        val match = ogRegex.find(html)?.groupValues?.getOrNull(1)
            ?: revRegex.find(html)?.groupValues?.getOrNull(1)
            ?: return null
        val decoded = decodeHtmlEntities(match.trim())
        return if (isSafePublicUrl(decoded)) decoded else null
    }

    private fun safeHttpGet(rawUrl: String): String? {
        var currentUrl = rawUrl
        repeat(maxRedirects + 1) {
            if (!isSafePublicUrl(currentUrl)) return null
            try {
                val request = Request.Builder()
                    .url(currentUrl)
                    .header("User-Agent", "YaqeenIslamicReader/1.0")
                    .header("Accept", "application/rss+xml, application/xml, text/html;q=0.9")
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.isRedirect) {
                        val location = resp.header("Location") ?: return null
                        currentUrl = URI(currentUrl).resolve(location).toString()
                        return@repeat
                    }
                    if (!resp.isSuccessful) return null
                    val body = resp.body ?: return null
                    val contentLength = body.contentLength()
                    if (contentLength > maxResponseBytes) return null
                    val source = body.source()
                    source.request(maxResponseBytes.toLong())
                    val bytes = source.buffer.snapshot().toByteArray()
                    val capped = if (bytes.size > maxResponseBytes) bytes.copyOf(maxResponseBytes) else bytes
                    return String(capped, Charsets.UTF_8)
                }
            } catch (_: Exception) {
                return null
            }
        }
        return null
    }

    private fun isSafePublicUrl(url: String): Boolean {
        return try {
            val uri = URI(url)
            val scheme = uri.scheme?.lowercase() ?: return false
            if (scheme != "https" && scheme != "http") return false
            val host = uri.host?.lowercase() ?: return false
            if (host == "localhost" || host.endsWith(".local") || host.endsWith(".internal")) return false
            // Block literal private/internal IP ranges
            val addrs = InetAddress.getAllByName(host)
            addrs.none { addr ->
                addr.isLoopbackAddress ||
                    addr.isSiteLocalAddress ||
                    addr.isLinkLocalAddress ||
                    addr.isAnyLocalAddress ||
                    addr.isMulticastAddress
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun parseRssOrAtom(xml: String, tab: NewsSourceTab): List<NewsArticle> {
        val result = mutableListOf<NewsArticle>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = false
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var inItem = false
            var title = ""
            var link = ""
            var desc = ""
            var pubDate = ""
            var imageUrl: String? = null
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                val tag = parser.name?.lowercase().orEmpty()
                when (event) {
                    XmlPullParser.START_TAG -> {
                        if (tag == "item" || tag == "entry") {
                            inItem = true
                            title = ""
                            link = ""
                            desc = ""
                            pubDate = ""
                            imageUrl = null
                        } else if (inItem) {
                            when (tag) {
                                "title" -> title = cleanText(safeNextText(parser))
                                "link" -> {
                                    val href = parser.getAttributeValue(null, "href")
                                    link = if (!href.isNullOrBlank()) href.trim() else safeNextText(parser).trim()
                                }
                                "description", "summary", "content:encoded", "content" -> {
                                    val rawDesc = safeNextText(parser)
                                    if (imageUrl == null) {
                                        val imgMatch = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                                            .find(rawDesc)?.groupValues?.getOrNull(1)
                                        if (imgMatch != null && isSafePublicUrl(imgMatch)) {
                                            imageUrl = decodeHtmlEntities(imgMatch)
                                        }
                                    }
                                    if (desc.isBlank()) desc = cleanText(rawDesc).take(260)
                                }
                                "pubdate", "published", "updated" -> pubDate = cleanText(safeNextText(parser))
                                "enclosure", "media:content", "media:thumbnail" -> {
                                    val u = parser.getAttributeValue(null, "url")
                                    if (!u.isNullOrBlank() && isSafePublicUrl(u)) imageUrl = u
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (inItem && (tag == "item" || tag == "entry")) {
                            inItem = false
                            if (title.isNotBlank() && link.isNotBlank() && isSafePublicUrl(link)) {
                                val host = try { URI(link).host?.removePrefix("www.").orEmpty() } catch (_: Exception) { tab.arabicName }
                                val label = when {
                                    host.contains("islamweb") -> "إسلام ويب"
                                    host.contains("islamonline") -> "إسلام أون لاين"
                                    host.contains("dar-alifta") -> "دار الإفتاء المصرية"
                                    host.contains("azhar") -> "الأزهر الشريف"
                                    host.contains("islamqa") -> "الإسلام سؤال وجواب"
                                    else -> tab.arabicName
                                }
                                result.add(
                                    NewsArticle(
                                        id = "${tab.key}_${result.size}_${title.hashCode()}",
                                        tab = tab,
                                        title = title,
                                        summary = desc.ifBlank { "اضغط لقراءة التفاصيل الكاملة من المصدر الرسمي." },
                                        sourceName = label,
                                        articleUrl = link,
                                        imageUrl = imageUrl,
                                        publishedAt = pubDate
                                    )
                                )
                            }
                        }
                    }
                }
                event = parser.next()
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText()
        } catch (_: Exception) {
            ""
        }
    }

    private fun cleanText(raw: String): String {
        val noTags = raw.replace(Regex("<[^>]*>"), " ")
        return decodeHtmlEntities(decodeHtmlEntities(noTags))
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace("&laquo;", "«")
            .replace("&raquo;", "»")
    }

    private fun curatedFallbackNotice(tab: NewsSourceTab): List<NewsArticle> {
        return listOf(
            NewsArticle(
                id = "${tab.key}_offline_1",
                tab = tab,
                title = when (tab) {
                    NewsSourceTab.ISLAMIC_NEWS -> "بوابة الأخبار الإسلامية الموثوقة"
                    NewsSourceTab.AZHAR -> "متابعة إصدارات الأزهر الشريف ودار الإفتاء"
                    NewsSourceTab.HARAMAIN -> "أخبار الحرمين الشريفين ومبادرات القرآن"
                },
                summary = "تعذر الاتصال بمصدر الخلاصة حالياً. تأكد من اتصال الإنترنت ثم اضغط زر التحديث لإعادة جلب المقالات وصورها الأصلية من صفحاتها الرسمية.",
                sourceName = tab.arabicName,
                articleUrl = when (tab) {
                    NewsSourceTab.ISLAMIC_NEWS -> "https://www.islamweb.net/ar/"
                    NewsSourceTab.AZHAR -> "https://www.dar-alifta.org/ar/"
                    NewsSourceTab.HARAMAIN -> "https://www.islamqa.info/ar"
                },
                imageUrl = null,
                publishedAt = "تحديث مباشر عند الاتصال"
            )
        )
    }
}
