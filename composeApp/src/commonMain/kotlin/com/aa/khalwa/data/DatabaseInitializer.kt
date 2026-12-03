package com.aa.khalwa.data

/** Copies content.db from bundled resources to the platform DB directory on first launch.
 *  Returns true if this was the first launch (copy happened). */
expect suspend fun initContentDb(): Boolean
