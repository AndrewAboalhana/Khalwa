package com.aa.khalwa.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard
import platform.UIKit.UIWindow

@Composable
actual fun rememberCopyText(): (String) -> Unit = remember {
    { text: String -> UIPasteboard.generalPasteboard.string = text }
}

@Composable
actual fun rememberShareText(): (String) -> Unit = remember {
    { text: String ->
        val vc = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        val root = (UIApplication.sharedApplication.windows.firstOrNull() as? UIWindow)?.rootViewController
        root?.presentViewController(vc, animated = true, completion = null)
    }
}

@Composable
actual fun rememberOpenAppSettings(): () -> Unit = remember {
    {
        val url = platform.Foundation.NSURL.URLWithString(platform.UIKit.UIApplicationOpenSettingsURLString)
        if (url != null) {
            UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
        }
    }
}
