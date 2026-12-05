package com.aa.khalwa.data

import kotlinx.serialization.json.Json

class PlanRepository {
    private var cache: List<Stop>? = null
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun stops(): List<Stop> = cache ?: run {
        val bytes = readResourceFile("stops_mark.json")
        json.decodeFromString<StopsJson>(bytes.decodeToString()).stops
            .sortedBy { it.order }
            .also { cache = it }
    }

    suspend fun stopById(id: String): Stop? = stops().firstOrNull { it.id == id }

    suspend fun stopAt(completedCount: Int): Stop? {
        val list = stops()
        return if (list.isEmpty()) null else list[completedCount % list.size]
    }
}
