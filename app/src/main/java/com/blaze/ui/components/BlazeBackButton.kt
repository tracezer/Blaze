package com.blaze.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.blaze.R
import com.blaze.ui.theme.Dimens
import com.blaze.ui.theme.BlazeHeaderTokens
import com.blaze.ui.theme.BlazeMotionTokens
import com.blaze.ui.theme.LocalAmoledMode
import com.blaze.ui.theme.LocalReduceMotion
import com.blaze.ui.theme.liquidButtonIconMotion
import dev.chrisbanes.haze.HazeState

/**
 * Canonical design tokens for Blaze's glass Back button — extracted from
 * the Media Details Back Orb (`MediaDetailsBackSearchOrb` / `MediaDetailsGlassIconButton`)
 * so every screen shares identical geometry, glass materiality, and tactile motion.
 */
object BlazeBackButtonTokens {
    val VisualSize: Dp = 40.dp
    val TouchTargetSize: Dp = Dimens.minTouchTarget
    val CornerRadius: Dp = 20.dp
    val IconSize: Dp = 18.dp
    val IconTint: Color = Color.White.copy(alpha = 0.96f)
    val IconPressNudgeX: Dp = (-2).dp
    const val IconPressScaleBoost: Float = 0.16f
    const val LiquidSwellScale: Float = BlazeMotionTokens.LiquidButtonSwellScaleCircle
    const val FrostedPressScale: Float = BlazeMotionTokens.PressScaleCompact
    val ArtworkElevationAlpha: Float = BlazeHeaderTokens.ActionButtonElevationAlpha
    const val SurfaceElevationAlpha: Float = 0.05f
}

/**
 * Reusable Blaze Glass Back button powered by [BlazeBackButtonTokens],
 * [HeaderGlassActionButton] (`adaptiveGlassSurface`, `glassElevationShadow`,
 * `adaptiveGlassPressable`), and [liquidButtonIconMotion] (matching Media Details).
 */
@Composable
fun BlazeBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    isOverArtwork: Boolean = false,
    isAmoled: Boolean = LocalAmoledMode.current,
    reduceMotion: Boolean = LocalReduceMotion.current,
    enabled: Boolean = true,
    scrollDockFraction: Float? = null,
    contentDescription: String = stringResource(R.string.onboarding_back)
) {
    val haptic = LocalHapticFeedback.current
    HeaderGlassActionButton(
        onClickLabel = contentDescription,
        onClick = {
            try {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            } catch (_: Exception) {}
            onClick()
        },
        modifier = modifier,
        floatingOverArtwork = isOverArtwork,
        hazeState = hazeState,
        isAmoled = isAmoled,
        reduceMotion = reduceMotion,
        enabled = enabled,
        size = BlazeBackButtonTokens.VisualSize,
        cornerRadius = BlazeBackButtonTokens.CornerRadius,
        scrollDockFraction = scrollDockFraction
    ) { pressProgress ->
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = contentDescription,
            tint = BlazeBackButtonTokens.IconTint,
            modifier = Modifier
                .size(BlazeBackButtonTokens.IconSize)
                .liquidButtonIconMotion(
                    pressProgress = pressProgress,
                    nudgeX = BlazeBackButtonTokens.IconPressNudgeX,
                    scaleBoost = BlazeBackButtonTokens.IconPressScaleBoost,
                    reduceMotion = reduceMotion
                )
        )
    }
}
