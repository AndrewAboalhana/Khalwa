package com.aa.khalwa.data

import kotlinx.serialization.json.Json

/** Fixed reading plans shipped in the app. Plan ids match the "plan_mode" setting ("mark", "john"). */
class PlanRepository {
    private val cache = mutableMapOf<String, List<Stop>>()
    private val json = Json { ignoreUnknownKeys = true }

    private fun fileOf(plan: String) = if (plan == "john") "stops_john.json" else "stops_mark.json"

    suspend fun stops(plan: String = "mark"): List<Stop> = cache[plan] ?: run {
        val bytes = readResourceFile(fileOf(plan))
        json.decodeFromString<StopsJson>(bytes.decodeToString()).stops
            .sortedBy { it.order }
            .also { cache[plan] = it }
    }

    /** Stop ids are prefixed by plan ("mrk-", "jhn-"), so a stop can be found without knowing the active plan. */
    suspend fun stopById(id: String): Stop? =
        stops(if (id.startsWith("jhn-")) "john" else "mark").firstOrNull { it.id == id }

    suspend fun stopAt(completedCount: Int, plan: String = "mark"): Stop? {
        val list = stops(plan)
        return if (list.isEmpty()) null else list[completedCount % list.size]
    }
}
