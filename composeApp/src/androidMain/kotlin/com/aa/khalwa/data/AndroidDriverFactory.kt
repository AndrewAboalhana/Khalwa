package com.aa.khalwa.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase

class AndroidDriverFactory(private val context: Context) : DriverFactory {
    // TODO: ship a prefilled content.db from assets and copy it on first launch.
    override fun content(): SqlDriver = AndroidSqliteDriver(ContentDatabase.Schema, context, "content.db")
    override fun user(): SqlDriver = AndroidSqliteDriver(UserDatabase.Schema, context, "user.db")
}
