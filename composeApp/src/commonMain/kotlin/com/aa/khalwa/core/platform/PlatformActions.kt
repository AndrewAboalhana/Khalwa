package com.aa.khalwa.core.platform

import androidx.compose.runtime.Composable

/** Copies plain text to the system clipboard. */
@Composable
expect fun rememberCopyText(): (String) -> Unit

/** Opens the system share sheet with plain text. */
@Composable
expect fun rememberShareText(): (String) -> Unit

/** Opens this app's page in the system Settings. */
@Composable
expect fun rememberOpenAppSettings(): () -> Unit
