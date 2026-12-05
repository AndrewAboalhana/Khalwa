package com.aa.khalwa.core.network

import androidx.compose.runtime.Composable

/** True while the device has a usable network. Starts as true so the banner never flashes at launch. */
@Composable
expect fun rememberIsOnline(): Boolean
