package com.blaze.ui.gifts

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable

internal fun openSupportUrlWithClipboardFallback(
    @Suppress("UNUSED_PARAMETER") context: Context,
    @Suppress("UNUSED_PARAMETER") url: String,
    @Suppress("UNUSED_PARAMETER") clipboardLabel: String,
    @Suppress("UNUSED_PARAMETER") onMessage: (String) -> Unit,
) {
    // Support/creator links removed from this build.
}

/**
 * Delegates directly to the unified fixed-height Glass V2 [PremiereSupportDialog]
 * so every support entry point shares identical visuals and real payment verification.
 */
@Composable
fun SupportProviderChooserDialog(
    userEmail: String? = null,
    onDismiss: () -> Unit,
    onProviderOpened: (() -> Unit)? = null,
    onShowMessage: ((String) -> Unit)? = null,
) {
    PremiereSupportDialog(
        isReminderMode = false,
        userEmailOverride = userEmail,
        onDismiss = onDismiss,
        onProviderOpened = onProviderOpened,
        onShowMessage = onShowMessage,
    )
}

