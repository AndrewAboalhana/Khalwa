package com.aa.khalwa.data

/** Bump when the shipped content.db changes. Installs with an older copy get the new one on next launch. */
const val CONTENT_DB_VERSION = 2

/** Copies content.db from bundled resources to the platform DB directory when missing or outdated.
 *  Returns true if a copy happened. */
expect suspend fun initContentDb(): Boolean
