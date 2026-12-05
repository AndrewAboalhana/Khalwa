package com.aa.khalwa.data

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fwrite

/** Directory that holds both databases on iOS. Created on demand. */
@OptIn(ExperimentalForeignApi::class)
fun iosDbDir(): String {
    val base = NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true).first() as String
    val dir = "$base/khalwa"
    NSFileManager.defaultManager.createDirectoryAtPath(dir, true, null, null)
    return dir
}

@OptIn(ExperimentalForeignApi::class)
actual suspend fun initContentDb(): Boolean {
    val path = "${iosDbDir()}/content.db"
    val defaults = NSUserDefaults.standardUserDefaults
    if (NSFileManager.defaultManager.fileExistsAtPath(path) &&
        defaults.integerForKey("content_version") >= CONTENT_DB_VERSION.toLong()
    ) return false

    val bytes = readResourceFile("content.db")
    for (suffix in listOf("-wal", "-shm", "-journal")) NSFileManager.defaultManager.removeItemAtPath(path + suffix, null)
    val file = fopen(path, "wb") ?: error("Cannot write $path")
    try {
        bytes.usePinned { fwrite(it.addressOf(0), 1uL, bytes.size.toULong(), file) }
    } finally {
        fclose(file)
    }
    defaults.setInteger(CONTENT_DB_VERSION.toLong(), forKey = "content_version")
    return true
}
