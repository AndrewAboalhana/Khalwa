package com.aa.khalwa.data

import com.aa.khalwa.resources.Res

/** Reads a file from composeResources/files/ on every platform. */
suspend fun readResourceFile(path: String): ByteArray = Res.readBytes("files/$path")
