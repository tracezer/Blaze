package com.blaze.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.blaze.core.registry.PluginRegistry
import com.blaze.data.preferences.GlassStyle
import com.blaze.ui.icons.LucideIcons
import com.blaze.ui.splash.AppLaunchCoordinator
import com.blaze.ui.theme.AppFontFamily
import com.blaze.ui.theme.AppTypography
import com.blaze.ui.theme.Dimens
import com.blaze.ui.theme.BlazeColors
import com.blaze.ui.theme.BlazeGlassTokens
import com.blaze.ui.theme.BlazeHeaderHazeTokens
import com.blaze.ui.theme.BlazeHeaderTokens
import com.blaze.ui.theme.BlazeMotionTokens
import com.blaze.ui.theme.GoldAccent
import com.blaze.ui.theme.LiquidBackdropController
import com.blaze.ui.theme.LiquidGlassBackdropLayer
import com.blaze.ui.theme.LiquidGlassPreset
import com.blaze.ui.theme.LocalAmoledMode
import com.blaze.ui.theme.LocalGlassStyle
import com.blaze.ui.theme.LocalReduceMotion
import com.blaze.ui.theme.LocalUiBlurEnabled
import com.blaze.ui.theme.ShapeFull
import com.blaze.ui.theme.adaptiveGlassPressable
import com.blaze.ui.theme.adaptiveGlassSurface
import com.blaze.ui.theme.adaptiveHorizontalSafePadding
import com.blaze.ui.theme.animateHeaderVisibilityProgress
import com.blaze.ui.theme.animateLiquidPressProgress
import com.blaze.ui.theme.appleFrostedEdgeIllumination
import com.blaze.ui.theme.glassElevationShadow
import com.blaze.ui.theme.headerBottomEdgeIllumination
import com.blaze.ui.theme.headerMotionGraphics
import com.blaze.ui.theme.headerScrollRevealTransform
import com.blaze.ui.theme.isLowEndHardware
import com.blaze.ui.theme.liquidButtonIconMotion
import com.blaze.ui.theme.liquidGlassPressable
import com.blaze.ui.theme.rememberLiquidPressState
import com.blaze.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Shared Top Header Bar surface implementing Blaze's canonical Home Header design tokens:
 * - Supports both **Frosted Glass** ([BlazeHeaderHazeTokens]: 36dp diffusion blur, smoked cool-grey tint, bottom-only edge glow & hairline)
 *   and **Liquid Glass** ([LiquidGlassPreset.HEADER_BAR]: optical AGSL backdrop bending along the bottom meniscus, smoked cool-grey rim).
 * - Drives continuous scroll activation & distinct Frosted vs Liquid appear/disappear transforms.
 */
@Composable
fun BoxScope.BlazeHeaderBackdrop(
    glassFraction: () -> Float,
    hazeState: HazeState?,
    liquidBackdropController: LiquidBackdropController? = null,
    showArtworkScrim: Boolean = false,
    pixelBannerKey: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAmoled = LocalAmoledMode.current
    val uiBlurEnabled = LocalUiBlurEnabled.current
    val reduceMotion = LocalReduceMotion.current
    val glassStyle = LocalGlassStyle.current
    val isLiquidGlass = glassStyle == GlassStyle.LIQUID
    val isLowEnd = remember(context) { context.isLowEndHardware() }
    val fallbackColor = BlazeHeaderHazeTokens.fallbackColor(isAmoled)

    val canUseHeaderLiquidGpu = isLiquidGlass &&
        uiBlurEnabled &&
        !isLowEnd &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        liquidBackdropController != null
    val isUsingHaze = uiBlurEnabled && !isLowEnd && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val isBarGlassActive by remember(glassFraction) {
        derivedStateOf { glassFraction().coerceIn(0f, 1f) > BlazeHeaderTokens.GlassActivationThreshold }
    }

    if (showArtworkScrim) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val currentFraction = glassFraction().coerceIn(0f, 1f)
                    val topScrimAlpha = (1f - currentFraction).coerceIn(0f, 1f) * BlazeHeaderTokens.ArtworkScrimMaxAlpha
                    if (topScrimAlpha > 0.002f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = topScrimAlpha),
                                BlazeHeaderTokens.ArtworkScrimMidStop to Color.Black.copy(
                                    alpha = topScrimAlpha * BlazeHeaderTokens.ArtworkScrimMidAlphaFactor
                                ),
                                1.0f to Color.Transparent
                            )
                        )
                    }
                }
        )
    }

    if (isBarGlassActive) {
        Box(
            modifier = modifier
                .matchParentSize()
                .clipToBounds()
                .headerScrollRevealTransform(
                    fractionProvider = glassFraction,
                    glassStyle = glassStyle,
                    reduceMotion = reduceMotion
                )
        ) {
            if (canUseHeaderLiquidGpu) {
                LiquidGlassBackdropLayer(
                    shape = RectangleShape,
                    cornerRadius = 1.dp,
                    hazeState = hazeState,
                    preset = LiquidGlassPreset.HEADER_BAR,
                    backdropControllerOverride = liquidBackdropController,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                // Extend 1px past top/left (clipped cleanly by outer clipToBounds) so Haze 1.7.2 never sees
                // effect.positionOnScreen == Offset.Zero and skips the area draw loop.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .layout { measurable, constraints ->
                            val w = if (constraints.hasBoundedWidth) constraints.maxWidth + 2 else constraints.minWidth + 2
                            val h = if (constraints.hasBoundedHeight) constraints.maxHeight + 2 else constraints.minHeight + 2
                            val placeable = measurable.measure(
                                androidx.compose.ui.unit.Constraints.fixed(w.coerceAtLeast(2), h.coerceAtLeast(2))
                            )
                            layout(constraints.maxWidth, constraints.maxHeight) {
                                placeable.place(-1, -1)
                            }
                        }
                        .clip(RectangleShape)
                        .then(
                            if (isUsingHaze) {
                                Modifier.hazeEffect(state = hazeState!!) {
                                    backgroundColor = BlazeGlassTokens.backdropBaseColor(isAmoled)
                                    blurRadius = BlazeHeaderHazeTokens.BlurRadius
                                    tints = BlazeHeaderHazeTokens.tints(isAmoled)
                                    noiseFactor = BlazeHeaderHazeTokens.NoiseFactor
                                    fallbackTint = HazeTint(fallbackColor)
                                }
                            } else {
                                Modifier.background(fallbackColor)
                            }
                        )
                )
            }
            if (!pixelBannerKey.isNullOrBlank()) {
                com.blaze.ui.gifts.PixelArtBannerBackdrop(
                    bannerKey = pixelBannerKey,
                    topScrimAlpha = 0.56f,
                    bottomScrimAlpha = 0.36f,
                    horizontalLeftScrimAlpha = 0.78f,
                    showBottomAccentHairline = true,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = 0.46f }
                )
            }
            if (!canUseHeaderLiquidGpu) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .headerBottomEdgeIllumination(
                            glowColor = BlazeHeaderHazeTokens.BottomGlowColor,
                            glowAlpha = BlazeHeaderHazeTokens.BottomGlowAlpha,
                            glowHeight = BlazeHeaderHazeTokens.BottomGlowHeight,
                            rimBrush = BlazeHeaderHazeTokens.bottomRimBrush(isAmoled),
                            rimWidth = BlazeHeaderHazeTokens.BottomRimWidth
                        )
                )
            }
        }
    }
}

/**
 * Canonical Sticky Screen Header Container matching Home Header geometry, status bar inset,
 * optional toggle appear/disappear physics (Frosted matte vs Liquid meniscus), and adaptive bottom-edge lighting.
 */
@Composable
fun BlazeStickyHeaderBar(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    glassFraction: () -> Float = { 1f },
    hazeState: HazeState? = null,
    liquidBackdropController: LiquidBackdropController? = null,
    showArtworkScrim: Boolean = false,
    pixelBannerKey: String? = null,
    horizontalBasePadding: Dp? = null,
    includeRailClearance: Boolean = true,
    maxContentWidth: Dp = Dp.Unspecified,
    extraBottomContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.(isFloatingOverArtwork: Boolean) -> Unit
) {
    val windowDimensions = rememberWindowDimensions()
    val reduceMotion = LocalReduceMotion.current
    val glassStyle = LocalGlassStyle.current

    val visibilityProgress = animateHeaderVisibilityProgress(
        visible = visible,
        glassStyle = glassStyle,
        reduceMotion = reduceMotion
    )

    if (!visible && visibilityProgress <= BlazeHeaderTokens.GlassActivationThreshold) return

    val resolvedHorizontalMargin = horizontalBasePadding ?: windowDimensions.horizontalMargin
    val isFloatingOverArtwork by remember(glassFraction) {
        derivedStateOf { glassFraction().coerceIn(0f, 1f) < BlazeHeaderTokens.FloatingButtonsThreshold }
    }
    val resolvedBarHeight = BlazeHeaderTokens.barHeight(windowDimensions.isCompactHeight)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .headerMotionGraphics(
                progress = visibilityProgress,
                isAppearing = visible,
                glassStyle = glassStyle,
                reduceMotion = reduceMotion
            )
    ) {
        BlazeHeaderBackdrop(
            glassFraction = glassFraction,
            hazeState = hazeState,
            liquidBackdropController = liquidBackdropController,
            showArtworkScrim = showArtworkScrim,
            pixelBannerKey = pixelBannerKey
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.statusBars.union(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Top)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(resolvedBarHeight)
                    .adaptiveHorizontalSafePadding(
                        baseStart = resolvedHorizontalMargin,
                        baseEnd = resolvedHorizontalMargin,
                        includeRailClearance = includeRailClearance
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = if (maxContentWidth != Dp.Unspecified) {
                        Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    contentAlignment = Alignment.Center
                ) {
                    content(isFloatingOverArtwork)
                }
            }

            if (extraBottomContent != null) {
                extraBottomContent()
            }
        }
    }
}

/**
 * Top Header Bar over the Home feed.
 */
@Composable
fun TopHeaderBar(
    registry: PluginRegistry = PluginRegistry.Default,
    modifier: Modifier = Modifier,
    isScrolled: Boolean = false,
    scrollFraction: () -> Float = { if (isScrolled) 1f else 0f },
    hazeState: HazeState? = null,
    hasUpdateAvailable: Boolean = false,
    onUpdateBadgeClick: (() -> Unit)? = null,
    liquidBackdropController: LiquidBackdropController? = null
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val profileManager = remember { com.blaze.data.profile.ProfileManager.getInstance(context) }
    val activeProfile by profileManager.activeProfile.collectAsState()
    val isIgnitionActive by AppLaunchCoordinator.isIgnitionActive.collectAsState()
    val isHeaderRevealReady by AppLaunchCoordinator.isHeaderRevealReady.collectAsState()

    val isAmoled = LocalAmoledMode.current
    val reduceMotion = LocalReduceMotion.current
    val headerRevealTarget = !isIgnitionActive || isHeaderRevealReady || reduceMotion
    val headerRevealAnim = remember { Animatable(if (headerRevealTarget) 1f else 0f) }

    LaunchedEffect(headerRevealTarget, reduceMotion) {
        if (!headerRevealTarget) {
            headerRevealAnim.snapTo(0f)
        } else if (reduceMotion || !isIgnitionActive) {
            headerRevealAnim.snapTo(1f)
        } else {
            headerRevealAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
            )
        }
    }

    BlazeStickyHeaderBar(
        modifier = modifier,
        visible = true,
        glassFraction = scrollFraction,
        hazeState = hazeState,
        liquidBackdropController = liquidBackdropController,
        showArtworkScrim = true,
        pixelBannerKey = activeProfile.equippedPixelBannerKey()
    ) { isButtonsFloatingOverArtwork ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "BLAZE",
                style = AppTypography.titleMedium.copy(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.5.sp,
                    letterSpacing = 0.2.em
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        AppLaunchCoordinator.reportWordmarkTarget(pos)
                    }
                    .graphicsLayer {
                        val hp = headerRevealAnim.value
                        alpha = hp
                        translationY = if (!reduceMotion && hp < 0.999f) {
                            (1f - hp) * with(density) { -3.dp.toPx() }
                        } else {
                            0f
                        }
                    }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                modifier = if (isIgnitionActive && !reduceMotion) {
                    Modifier.graphicsLayer {
                        val hp = headerRevealAnim.value
                        alpha = hp
                        translationY = if (hp < 0.999f) {
                            (1f - hp) * with(density) { -3.dp.toPx() }
                        } else {
                            0f
                        }
                    }
                } else {
                    Modifier
                }
            ) {
                if (hasUpdateAvailable && onUpdateBadgeClick != null) {
                    HeaderGlassActionButton(
                        onClickLabel = "Update available",
                        onClick = onUpdateBadgeClick,
                        floatingOverArtwork = isButtonsFloatingOverArtwork,
                        hazeState = hazeState,
                        isAmoled = isAmoled,
                        reduceMotion = reduceMotion
                    ) { pressProgress ->
                        Icon(
                            imageVector = LucideIcons.Download,
                            contentDescription = "Update available",
                            tint = Color.White,
                            modifier = Modifier
                                .size(Dimens.iconS)
                                .liquidButtonIconMotion(
                                    pressProgress = pressProgress,
                                    nudgeY = 2.dp,
                                    scaleBoost = 0.16f,
                                    reduceMotion = reduceMotion
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Canonical header action button extracted from the Home Header.
 * Renders a 48dp accessible hit target housing an adaptive 40dp glass circle (or custom shape)
 * with crisp hold-only pure-white fill and dark icon contrast inversion.
 */
@Composable
fun HeaderGlassActionButton(
    onClickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    floatingOverArtwork: Boolean = false,
    hazeState: HazeState? = null,
    isAmoled: Boolean = LocalAmoledMode.current,
    reduceMotion: Boolean = LocalReduceMotion.current,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    cornerRadius: Dp = BlazeHeaderTokens.ActionButtonCornerRadius,
    size: Dp = BlazeHeaderTokens.ActionButtonSize,
    innerPadding: Dp = 0.dp,
    scrollDockFraction: Float? = null,
    content: @Composable BoxScope.(Float) -> Unit
) {
    val pressState = rememberLiquidPressState()
    val pressProgress = animateLiquidPressProgress(
        isPressed = pressState.isPressed,
        enabled = enabled
    )
    val clampedDock = scrollDockFraction?.coerceIn(0f, 1f)
    val resolvedElevation = if (clampedDock != null) {
        BlazeHeaderTokens.ActionButtonElevationAlpha +
            (0.05f - BlazeHeaderTokens.ActionButtonElevationAlpha) * clampedDock
    } else if (floatingOverArtwork) {
        BlazeHeaderTokens.ActionButtonElevationAlpha
    } else {
        0.05f
    }
    val resolvedCustomFill = clampedDock?.let { frac ->
        lerp(
            BlazeGlassTokens.appleDarkFillColor(BlazeGlassTokens.AppleHazeMaterial.ULTRA_THIN, isAmoled),
            BlazeGlassTokens.appleDarkFillColor(BlazeGlassTokens.AppleHazeMaterial.THIN, isAmoled),
            frac
        )
    }

    val buttonSurface = Modifier
        .glassElevationShadow(
            cornerRadius = cornerRadius,
            elevationAlpha = resolvedElevation
        )
        .adaptiveGlassSurface(
            shape = shape,
            cornerRadius = cornerRadius,
            hazeState = hazeState,
            appleHazeMaterial = if (floatingOverArtwork) {
                BlazeGlassTokens.AppleHazeMaterial.ULTRA_THIN
            } else {
                BlazeGlassTokens.AppleHazeMaterial.THIN
            },
            pressProgress = pressProgress,
            isAmoled = isAmoled,
            touchPointNormalized = pressState.touchNormalized,
            pressState = pressState,
            customFillColor = resolvedCustomFill
        )

    Box(
        modifier = modifier
            .size(Dimens.minTouchTarget)
            .aspectRatio(1f)
            .adaptiveGlassPressable(
                pressState = pressState,
                enabled = enabled,
                liquidSwellScale = BlazeMotionTokens.LiquidButtonSwellScaleCircle,
                frostedScaleDown = BlazeMotionTokens.PressScaleCompact,
                onClickLabel = onClickLabel,
                onClick = onClick
            )
            .tvFocusable(shape = ShapeFull),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .aspectRatio(1f)
                .then(buttonSurface)
                .let { if (innerPadding > 0.dp) it.padding(innerPadding) else it },
            contentAlignment = Alignment.Center,
            content = { content(pressProgress) }
        )
    }
}
