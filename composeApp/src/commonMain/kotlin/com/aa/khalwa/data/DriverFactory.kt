package com.aa.khalwa.data

import app.cash.sqldelight.db.SqlDriver

/** Platform supplies the drivers; commonMain builds the databases on top. */
interface DriverFactory {
    fun content(): SqlDriver
    fun user(): SqlDriver
}
