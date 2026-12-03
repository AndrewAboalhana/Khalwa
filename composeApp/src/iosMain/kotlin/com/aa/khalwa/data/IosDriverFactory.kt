package com.aa.khalwa.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase

class IosDriverFactory : DriverFactory {
    override fun content(): SqlDriver = NativeSqliteDriver(ContentDatabase.Schema, "content.db")
    override fun user(): SqlDriver = NativeSqliteDriver(UserDatabase.Schema, "user.db")
}
