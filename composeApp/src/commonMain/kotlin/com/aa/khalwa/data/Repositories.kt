package com.aa.khalwa.data

import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase

class BibleRepository(private val db: ContentDatabase) {
    fun books() = db.contentQueries.selectBooks().executeAsList()
    fun chapter(bookId: Long, chapter: Long) = db.contentQueries.selectChapter(bookId, chapter).executeAsList()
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
    fun saveMark(bookId: Long, chapter: Long, verse: Long, highlighted: Boolean, note: String?) {
        if (!highlighted && note.isNullOrBlank()) db.userQueries.deleteMark(bookId, chapter, verse)
        else db.userQueries.upsertMark(bookId, chapter, verse, if (highlighted) 1L else 0L, note?.takeIf { it.isNotBlank() })
    }

    fun addReflection(createdAt: Long, ref: String, audioPath: String?, text: String?) =
        db.userQueries.insertReflection(createdAt, ref, audioPath, text)
}
