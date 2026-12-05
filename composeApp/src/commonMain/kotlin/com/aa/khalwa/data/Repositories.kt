package com.aa.khalwa.data

import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase
import kotlinx.datetime.daysUntil

class BibleRepository(private val db: ContentDatabase) {
    fun books() = db.contentQueries.selectBooks().executeAsList()
    fun chapter(bookId: Long, chapter: Long) = db.contentQueries.selectChapter(bookId, chapter).executeAsList()
    fun search(query: String) = db.contentQueries.searchVerses(normalizeArabic(query.trim())).executeAsList()
    fun bookName(bookId: Long): String = books().firstOrNull { it.id == bookId }?.name_ar ?: ""
}

class UserRepository(private val db: UserDatabase) {
    fun days() = db.userQueries.selectDays().executeAsList()
    fun reflections() = db.userQueries.selectReflections().executeAsList()

    fun countAllDays(): Long = db.userQueries.countAllDays().executeAsOne()

    fun isDayDone(day: String): Boolean =
        db.userQueries.getDayEntry(day).executeAsOneOrNull() != null

    fun markDay(day: String, bookId: Long, chapter: Long, completedAt: Long) =
        db.userQueries.markDay(day, bookId, chapter, completedAt)

    fun weekGoal(): Int {
        val v = db.userQueries.getSetting("weekly_goal").executeAsOneOrNull()
        return v?.toIntOrNull() ?: 3
    }

    fun completedDays(): List<String> = db.userQueries.selectDays().executeAsList().map { it.day }

    fun fontSize(): Float = db.userQueries.getSetting("font_size").executeAsOneOrNull()?.toFloatOrNull() ?: 24f
    fun setFontSize(v: Float) = db.userQueries.putSetting("font_size", v.toString())

    fun marks(bookId: Long, chapter: Long) = db.userQueries.selectMarks(bookId, chapter).executeAsList()
    fun notes() = db.userQueries.selectNotes().executeAsList()
    fun saveMark(bookId: Long, chapter: Long, verse: Long, highlighted: Boolean, note: String?) {
        if (!highlighted && note.isNullOrBlank()) db.userQueries.deleteMark(bookId, chapter, verse)
        else db.userQueries.upsertMark(bookId, chapter, verse, if (highlighted) 1L else 0L, note?.takeIf { it.isNotBlank() })
    }

    fun addReflection(createdAt: Long, ref: String, audioPath: String?, text: String?) =
        db.userQueries.insertReflection(createdAt, ref, audioPath, text)

    /** Days since the most recent completed reading day, or null if there are none. */
    fun daysSinceLastReading(today: kotlinx.datetime.LocalDate): Int? {
        val last = completedDays().firstOrNull()?.let { runCatching { kotlinx.datetime.LocalDate.parse(it) }.getOrNull() } ?: return null
        return last.daysUntil(today)
    }

    fun setting(key: String): String? = db.userQueries.getSetting(key).executeAsOneOrNull()
    fun putSetting(key: String, value: String) = db.userQueries.putSetting(key, value)

    fun isOnboarded(): Boolean = setting("onboarded") == "1"
    fun setWeekGoal(goal: Int) = putSetting("weekly_goal", goal.toString())
    fun reminderEnabled(): Boolean = setting("reminder_enabled") == "1"
    fun reminderHour(): Int = setting("reminder_hour")?.toIntOrNull() ?: 21
    fun reminderMinute(): Int = setting("reminder_minute")?.toIntOrNull() ?: 0
    fun saveReminder(enabled: Boolean, hour: Int, minute: Int) {
        putSetting("reminder_enabled", if (enabled) "1" else "0")
        putSetting("reminder_hour", hour.toString())
        putSetting("reminder_minute", minute.toString())
    }

    /** Deletes everything the user created. Returns audio file paths so the caller can remove the files. */
    fun wipeAll(): List<String> {
        val audio = db.userQueries.selectReflections().executeAsList().mapNotNull { it.audio_path }
        db.userQueries.transaction {
            db.userQueries.deleteAllDays()
            db.userQueries.deleteAllReflections()
            db.userQueries.deleteAllMarks()
            db.userQueries.deleteAllSettings()
        }
        return audio
    }

    fun themeMode(): String = setting("theme_mode") ?: "system"
    fun setThemeMode(mode: String) = putSetting("theme_mode", mode)

    /** Drops cached church readings older than [keepFrom] (cache keys sort by date). */
    fun pruneLectionaryCache(keepFrom: String) = db.userQueries.pruneLectionaryCache(keepFrom)

    /** "mark" = fixed Mark plan, "church" = daily church lectionary. */
    fun planMode(): String = setting("plan_mode") ?: "mark"
    fun setPlanMode(mode: String) = putSetting("plan_mode", mode)

    /** Marks a church-readings day complete. */
    fun markDayDone(day: String, bookId: Long, chapter: Long, completedAt: Long) = markDay(day, bookId, chapter, completedAt)

    fun analyticsEnabled(): Boolean = setting("analytics") != "0"
    fun setAnalyticsEnabled(on: Boolean) = putSetting("analytics", if (on) "1" else "0")

    /** How many stops of [plan] are done. Mark falls back to the day count for installs that predate per-plan progress. */
    fun planPos(plan: String, legacy: Int): Int =
        setting("plan_pos_$plan")?.toIntOrNull() ?: if (plan == "mark") legacy else 0

    /** Records that stop number [order] (1-based) of [plan] is complete. Never moves backwards. */
    fun advancePlan(plan: String, order: Int) {
        val cur = setting("plan_pos_$plan")?.toIntOrNull() ?: 0
        if (order > cur) putSetting("plan_pos_$plan", order.toString())
    }
}
