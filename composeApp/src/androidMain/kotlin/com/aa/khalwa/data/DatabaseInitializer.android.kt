package com.aa.khalwa.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.java.KoinJavaComponent.getKoin

// CMP packages composeResources/files/ as Android assets under this path.
private const val ASSET_PATH = "composeResources/com.aa.khalwa.resources/files/content.db"

actual suspend fun initContentDb(): Boolean = withContext(Dispatchers.IO) {
    val context: Context = getKoin().get()
    val dbFile = context.getDatabasePath("content.db")
    if (dbFile.exists()) return@withContext false
    dbFile.parentFile?.mkdirs()
    context.assets.open(ASSET_PATH).use { input ->
        dbFile.outputStream().use { output -> input.copyTo(output) }
    }
    true
}
