package com.blaze.ui.library.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.blaze.data.preferences.GlassStyle
import com.blaze.download.DownloadItem
import com.blaze.download.DownloadState
import com.blaze.ui.icons.LucideIcons
import com.blaze.ui.library.LibraryDimens
import com.blaze.ui.theme.Dimens
import com.blaze.ui.theme.BlazeColors
import com.blaze.ui.theme.BlazeGlassTokens
import com.blaze.ui.theme.BlazeLiquidGlassTokens
import com.blaze.ui.theme.LocalAmoledMode
import com.blaze.ui.theme.LocalGlassStyle
import com.blaze.ui.theme.LocalReduceMotion
import com.blaze.ui.theme.Motion
import com.blaze.ui.theme.ShapeS
import com.blaze.ui.theme.appleFrostedEdgeIllumination
import com.blaze.ui.theme.liquidGlassButtonEdgeOverlay

/**
 * Offline status badge overlaid on posters:
 * Calm monochrome glass chip at the poster corner with crisp outline icons.
 */
@Composable
fun OfflinePosterBadge(
    downloadItem: DownloadItem?,
    modifier: Modifier = Modifier
) {
    if (downloadItem == null) return

    val reduceMotion = LocalReduceMotion.current
    val isAmoled = LocalAmoledMode.current
    val isLiquidGlass = LocalGlassStyle.current == GlassStyle.LIQUID
    val badgeFill = if (isLiquidGlass) {
        BlazeLiquidGlassTokens.glazeFill(isAmoled).copy(alpha = 0.62f)
    } else {
        BlazeGlassTokens.chromeFill(isAmoled)
    }
    val edgeModifier = if (isLiquidGlass) {
        Modifier.liquidGlassButtonEdgeOverlay(shape = ShapeS, isAmoled = isAmoled)
    } else {
        Modifier.appleFrostedEdgeIllumination(
            shape = ShapeS,
            isAmoled = isAmoled,
            borderWidth = BlazeGlassTokens.HairlineWidth,
            borderColorOverride = BlazeGlassTokens.HairlineBorder,
            showBodySheen = true,
            showInnerTopGlow = true
        )
    }
    val progressTarget = (downloadItem.progressPercentage / 100f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = if (reduceMotion) snap() else tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
        label = "offlineBadgeProgress"
    )

    val a11yDesc = when (downloadItem.state) {
        DownloadState.QUEUED -> "Download queued"
        DownloadState.DOWNLOADING -> "Downloading, ${downloadItem.progressPercentage.toInt()} percent"
        DownloadState.PAUSED -> "Download paused, ${downloadItem.progressPercentage.toInt()} percent"
        DownloadState.COMPLETED -> "Downloaded and ready offline"
        DownloadState.FAILED -> "Download failed"
    }

    Box(
        modifier = modifier
            .size(LibraryDimens.badgeDiscSize)
            .clip(ShapeS)
            .background(badgeFill)
            .then(edgeModifier)
            .semantics { contentDescription = a11yDesc },
        contentAlignment = Alignment.Center
    ) {
        when (downloadItem.state) {
            DownloadState.QUEUED -> {
                Box(
                    modifier = Modifier
                        .size(Dimens.iconS)
                        .clip(CircleShape)
                        .border(BlazeGlassTokens.HairlineWidth, Color.White.copy(alpha = 0.45f), CircleShape)
                )
            }
            DownloadState.DOWNLOADING -> {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(Dimens.iconS),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    strokeWidth = 1.5.dp,
                    strokeCap = StrokeCap.Round
                )
            }
            DownloadState.PAUSED -> {
                Icon(
                    imageVector = LucideIcons.Pause,
                    contentDescription = null,
                    tint = BlazeColors.TextWhite72,
                    modifier = Modifier.size(Dimens.iconXS)
                )
            }
            DownloadState.COMPLETED -> {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(Dimens.iconS)
                )
            }
            DownloadState.FAILED -> {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = BlazeColors.DestructiveText,
                    modifier = Modifier.size(Dimens.iconS)
                )
            }
        }
    }
}
