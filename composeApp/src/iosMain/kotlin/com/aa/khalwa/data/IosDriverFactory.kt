package com.aa.khalwa.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import co.touchlab.sqliter.DatabaseConfiguration
import com.aa.khalwa.data.content.ContentDatabase
import com.aa.khalwa.data.user.UserDatabase

class IosDriverFactory : DriverFactory {
    private fun inDir(config: DatabaseConfiguration): DatabaseConfiguration =
        config.copy(extendedConfig = config.extendedConfig.copy(basePath = iosDbDir()))

    override fun content(): SqlDriver = NativeSqliteDriver(ContentDatabase.Schema, "content.db", onConfiguration = ::inDir)
    override fun user(): SqlDriver = NativeSqliteDriver(UserDatabase.Schema, "user.db", onConfiguration = ::inDir)
}
