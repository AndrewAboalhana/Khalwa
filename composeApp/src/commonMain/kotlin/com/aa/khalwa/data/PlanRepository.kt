package com.aa.khalwa.data

import kotlinx.serialization.json.Json

/** A selectable reading plan. [id] is stored in the "plan_mode" setting; "church" is handled by the lectionary screen. */
data class PlanInfo(val id: String, val title: String, val subtitle: String)

val ReadingPlans = listOf(
    PlanInfo("mark", "إنجيل مرقس", "٦١ وقفة"),
    PlanInfo("matthew", "إنجيل متى", "٦٣ وقفة"),
    PlanInfo("luke", "إنجيل لوقا", "٦٢ وقفة"),
    PlanInfo("john", "إنجيل يوحنا", "٥٠ وقفة"),
    PlanInfo("church", "قراءات الكنيسة اليومية", "من القطمارس، محتاجة إنترنت أول مرة في اليوم"),
)

/** Fixed reading plans shipped in the app (one Gospel each, whole book, in order). */
class PlanRepository {
    private val cache = mutableMapOf<String, List<Stop>>()
    private val json = Json { ignoreUnknownKeys = true }

    private fun fileOf(plan: String) = when (plan) {
        "matthew" -> "stops_matthew.json"
        "luke" -> "stops_luke.json"
        "john" -> "stops_john.json"
        else -> "stops_mark.json"
    }

    suspend fun stops(plan: String = "mark"): List<Stop> = cache[plan] ?: run {
        val bytes = readResourceFile(fileOf(plan))
        json.decodeFromString<StopsJson>(bytes.decodeToString()).stops
            .sortedBy { it.order }
            .also { cache[plan] = it }
    }

    /** Stop ids are prefixed by plan ("mrk-", "mat-", "luk-", "jhn-"), so a stop is found without knowing the active plan. */
    suspend fun stopById(id: String): Stop? = stops(planOfStopId(id)).firstOrNull { it.id == id }

    suspend fun stopAt(completedCount: Int, plan: String = "mark"): Stop? {
        val list = stops(plan)
        return if (list.isEmpty()) null else list[completedCount % list.size]
    }

    companion object {
        fun planOfStopId(id: String): String = when {
            id.startsWith("mat-") -> "matthew"
            id.startsWith("luk-") -> "luke"
            id.startsWith("jhn-") -> "john"
            else -> "mark"
        }
    }
}
