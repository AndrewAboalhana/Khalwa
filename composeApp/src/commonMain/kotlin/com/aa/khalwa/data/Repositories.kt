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
}
