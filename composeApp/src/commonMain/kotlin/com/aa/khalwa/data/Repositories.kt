package com.aa.khalwa.data

import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase

class BibleRepository(private val db: ContentDatabase) {
    fun books() = db.contentQueries.selectBooks().executeAsList()
    fun chapter(bookId: Long, chapter: Long) = db.contentQueries.selectChapter(bookId, chapter).executeAsList()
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
}
