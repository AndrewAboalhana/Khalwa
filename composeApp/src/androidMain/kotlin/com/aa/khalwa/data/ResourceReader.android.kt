package com.aa.khalwa.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.java.KoinJavaComponent.getKoin

// CMP packages composeResources/files/ as Android assets under this prefix.
private const val ASSETS_BASE = "composeResources/com.aa.khalwa.resources/files"

actual suspend fun readResourceFile(path: String): ByteArray = withContext(Dispatchers.IO) {
    val ctx: Context = getKoin().get()
    ctx.assets.open("$ASSETS_BASE/$path").use { it.readBytes() }
}
