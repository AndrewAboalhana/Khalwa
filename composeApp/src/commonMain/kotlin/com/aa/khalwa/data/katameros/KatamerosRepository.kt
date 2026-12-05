package com.aa.khalwa.data.katameros

import com.aa.khalwa.data.UserRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Shape of https://api.katameros.app/readings/gregorian/{dd-MM-yyyy}?languageId=3 (Arabic, Van Dyck with diacritics).
@Serializable data class KatamerosResponse(val copticDate: String? = null, val sections: List<KSection> = emptyList())
@Serializable data class KSection(val id: Int = 0, val title: String = "", val subSections: List<KSubSection> = emptyList())
@Serializable data class KSubSection(val id: Int = 0, val title: String? = null, val introduction: String? = null, val readings: List<KReading> = emptyList())
@Serializable data class KReading(
    val id: Int = 0,
    val title: String? = null,
    val introduction: String? = null,
    val conclusion: String? = null,
    val passages: List<KPassage>? = null,
    val html: String? = null,
)
@Serializable data class KPassage(
    val bookId: Int = 0,
    val bookTranslation: String? = null,
    val chapter: Int = 0,
    val ref: String? = null,
    val verses: List<KVerse> = emptyList(),
)
@Serializable data class KVerse(val number: Int = 0, val text: String = "")

class LectionaryUnavailable(cause: Throwable? = null) : Exception("Lectionary unavailable", cause)

/** Church readings for a day. Cached per date in the settings table, so a day read once works offline. */
class KatamerosRepository(private val client: HttpClient, private val user: UserRepository) {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true }

    suspend fun readings(date: LocalDate): KatamerosResponse {
        val iso = date.toString() // yyyy-MM-dd
        val cacheKey = "lect_$iso"
        user.setting(cacheKey)?.let { cached ->
            runCatching { json.decodeFromString<KatamerosResponse>(cached) }.getOrNull()?.let { return it }
        }
        val (y, m, d) = iso.split("-")
        val body = try {
            val res = client.get("https://api.katameros.app/readings/gregorian/$d-$m-$y") { parameter("languageId", 3) }
            if (!res.status.isSuccess()) throw LectionaryUnavailable()
            res.bodyAsText()
        } catch (e: LectionaryUnavailable) {
            throw e
        } catch (e: Exception) {
            throw LectionaryUnavailable(e)
        }
        val parsed = try { json.decodeFromString<KatamerosResponse>(body) } catch (e: Exception) { throw LectionaryUnavailable(e) }
        if (parsed.sections.isEmpty()) throw LectionaryUnavailable()
        user.putSetting(cacheKey, body)
        user.pruneLectionaryCache("lect_$iso")
        return parsed
    }
}

/** Plain text from the small HTML snippets the API uses for the Synaxarium. */
fun stripHtml(html: String): String =
    html.replace(Regex("<br\\s*/?>|</p>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")
        .lines().joinToString("\n") { it.trim() }.replace(Regex("\n{3,}"), "\n\n").trim()
