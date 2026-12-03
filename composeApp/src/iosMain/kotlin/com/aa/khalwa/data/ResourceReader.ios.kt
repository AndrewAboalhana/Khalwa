package com.aa.khalwa.data

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile

@OptIn(ExperimentalForeignApi::class)
actual suspend fun readResourceFile(path: String): ByteArray {
    val name = path.substringBeforeLast(".")
    val ext = path.substringAfterLast(".", "")
    val filePath = NSBundle.mainBundle.pathForResource(name, ext)
        ?: error("Resource not found: $path")
    val data = NSData.dataWithContentsOfFile(filePath)
        ?: error("Could not read resource: $path")
    return ByteArray(data.length.toInt()).also { bytes ->
        bytes.usePinned { pinned ->
            platform.Foundation.memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
    }
}
