package com.blaze.ui.library.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blaze.data.repository.Playlist
import com.blaze.ui.components.BlazeSlideUpSheet
import com.blaze.ui.navigation.LocalNavbarVisible
import com.blaze.ui.theme.AppFontFamily
import com.blaze.ui.theme.AppGlassTypography
import com.blaze.ui.theme.Dimens
import com.blaze.ui.theme.BlazeColors
import com.blaze.ui.theme.BlazeDialogTokens
import com.blaze.ui.theme.BlazeGlassTokens
import com.blaze.ui.theme.BlazeMotionTokens
import com.blaze.ui.theme.BlazeSlideUpTokens
import com.blaze.ui.theme.LocalReduceMotion
import com.blaze.ui.theme.ShapeCard
import com.blaze.ui.theme.pressable
import com.blaze.ui.theme.tabularNumbers
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Frosted Glass Bottom Sheet for creating a new playlist:
 * - 28dp top rounded frosted glass panel with 36x4dp handle
 * - GPU-only slide, drag, and shake transforms (`graphicsLayer`)
 * - Honors [LocalUiBlurEnabled], [LocalAmoledMode], low-end RAM fallback, and [LocalReduceMotion]
 */
@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    existingPlaylists: List<Playlist> = emptyList(),
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    var title by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val navbarVisible = LocalNavbarVisible.current

    DisposableEffect(Unit) {
        navbarVisible.value = false
        onDispose {
            navbarVisible.value = true
        }
    }

    LaunchedEffect(Unit) {
        delay(120)
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }

    val shakeOffset = remember { Animatable(0f) }
    val trimmed = title.trim()
    val isDuplicate = remember(trimmed, existingPlaylists) {
        trimmed.isNotEmpty() && existingPlaylists.any { it.title.equals(trimmed, ignoreCase = true) }
    }

    val shakeAmplitudePx = with(density) { BlazeDialogTokens.ErrorShakeAmplitudeDp.toPx() }

    fun triggerShake() {
        if (!reduceMotion) {
            try {
                haptic.performHapticFeedback(HapticFeedbackType.Reject)
            } catch (_: Exception) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            scope.launch {
                shakeOffset.snapTo(0f)
                shakeOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = BlazeDialogTokens.errorShakeSpec(shakeAmplitudePx, reduceMotion = false)
                )
            }
        }
    }

    BlazeSlideUpSheet(
        onDismiss = onDismiss,
        modifier = modifier,
        heightRatio = 0.85f,
        hazeState = hazeState,
        paneTitleText = "New playlist"
    ) { sheetScope ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = BlazeSlideUpTokens.HorizontalPadding)
                .padding(bottom = BlazeSlideUpTokens.BottomContentPadding)
        ) {
            Text(
                text = "New playlist",
                style = AppGlassTypography.sheetTitle
            )

            Spacer(modifier = Modifier.height(Dimens.spacing16))

            // Glass Text Field (48dp tall, 16dp radius, 0.5dp hairline border)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = shakeOffset.value }
                    .height(Dimens.buttonHeight)
                    .clip(ShapeCard)
                    .background(BlazeColors.SurfaceSubtle)
                    .border(
                        width = BlazeGlassTokens.HairlineWidth,
                        color = if (errorMessage != null) BlazeColors.DestructiveText else BlazeGlassTokens.HairlineBorder,
                        shape = ShapeCard
                    )
                    .padding(horizontal = Dimens.spacing16),
                contentAlignment = Alignment.CenterStart
            ) {
                if (title.isEmpty()) {
                    Text(
                        text = "Playlist name",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.5.sp,
                            color = BlazeColors.TextWhite42
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = title,
                    onValueChange = {
                        if (it.length <= 40) {
                            title = it
                            errorMessage = null
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.5.sp,
                        color = Color.White
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }

            // Inline error message and live tabular character counter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.spacing8, start = Dimens.spacing4, end = Dimens.spacing4),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 12.sp,
                            color = BlazeColors.DestructiveText
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Spacer(modifier = Modifier.width(Dimens.spacing8))

                Text(
                    text = "${title.length}/40",
                    style = AppGlassTypography.caption.copy(
                        fontSize = 11.sp,
                        color = BlazeColors.TextWhite45
                    ).tabularNumbers()
                )
            }

            Spacer(modifier = Modifier.height(Dimens.spacing20))

            // Primary Action Button: 48dp Solid White Pill with press recoil
            val isButtonActive = trimmed.isNotEmpty() && !isDuplicate
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.buttonHeight)
                    .pressable(
                        scaleDown = BlazeMotionTokens.PressScaleLarge,
                        role = Role.Button,
                        onClick = {
                            if (trimmed.isEmpty()) {
                                errorMessage = "Enter a name"
                                triggerShake()
                            } else if (isDuplicate) {
                                errorMessage = "You already have a playlist with that name"
                                triggerShake()
                            } else {
                                sheetScope.dismiss {
                                    onConfirm(trimmed)
                                    onDismiss()
                                }
                            }
                        }
                    )
                    .clip(CircleShape)
                    .background(if (isButtonActive) Color.White else Color.White.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create playlist",
                    style = AppGlassTypography.primaryButton,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
