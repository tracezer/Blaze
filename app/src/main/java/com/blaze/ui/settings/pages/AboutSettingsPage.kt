package com.blaze.ui.settings.pages

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.blaze.R
import com.blaze.data.update.AppUpdateConfig
import com.blaze.ui.settings.components.*
import com.blaze.ui.theme.AppGlassTypography
import com.blaze.ui.theme.AppTypography
import com.blaze.ui.theme.ApplyWindowBlurEffect
import com.blaze.ui.theme.Dimens
import com.blaze.ui.theme.BlazeColors
import com.blaze.ui.theme.BlazeGlassTokens
import com.blaze.ui.theme.BlazeMotionTokens
import com.blaze.ui.theme.LocalAmoledMode
import com.blaze.ui.theme.LocalReduceMotion
import com.blaze.ui.theme.Motion
import com.blaze.ui.theme.ShapeDialog
import com.blaze.ui.theme.blazeGlassCard
import com.blaze.ui.theme.rememberWindowDimensions
import com.blaze.ui.theme.tabularNumbers

/**
 * "About Blaze" Settings Screen.
 */
@Composable
fun AboutSettingsPage(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToUpdates: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val versionName = remember(context) {
        try {
            val name = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
            "v$name (Production)"
        } catch (_: Exception) {
            "v1.0.0 (Production)"
        }
    }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    SettingsScaffold(
        title = "About Blaze",
        onBack = onBack,
        modifier = modifier
    ) { hazeState ->

        // Hero Brand Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 22.dp)
                .drawBehind {
                    drawLine(
                        color = SettingsTokens.HairlineDivider,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = SettingsTokens.HairlineWidth.toPx()
                    )
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(SettingsTokens.RadiusTileEmblem))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Blaze",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing4),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Blaze",
                        style = AppTypography.titleLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = BlazeColors.TextWhite96
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Abinav B",
                        style = AppTypography.bodySmall.copy(
                            color = BlazeColors.TextWhite54
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimens.spacing12))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsMetadataChip(
                    text = versionName,
                    hazeState = hazeState
                )
                SettingsMetadataChip(
                    text = "Build 2026.10",
                    hazeState = hazeState
                )
            }
        }

        // Creator
        OpenSettingsSectionHeader(title = "Creator")

        OpenSettingsRow(
            title = "Abinav B",
            subtitle = "@abinavh.b on Instagram",
            onClick = { openUrl("https://www.instagram.com/abinavh.b/") },
            trailingContent = {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = SettingsTokens.TextWhite42,
                    modifier = Modifier.size(16.dp)
                )
            }
        )

        // About
        OpenSettingsSectionHeader(title = "About")

        OpenSettingsRow(
            title = "Application Updates",
            subtitle = "Check for newer releases and view changelog",
            onClick = { onNavigateToUpdates?.invoke() },
            trailingContent = {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = SettingsTokens.TextWhite42,
                    modifier = Modifier.size(16.dp)
                )
            }
        )

        OpenSettingsRow(
            title = "GitHub Repository",
            subtitle = "Source code, issue tracking & release notes",
            onClick = { openUrl(AppUpdateConfig.GITHUB_REPO_URL) },
            trailingContent = {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = SettingsTokens.TextWhite42,
                    modifier = Modifier.size(16.dp)
                )
            }
        )

        OpenSettingsRow(
            title = "Privacy Architecture",
            subtitle = "Zero-telemetry, on-device encrypted keys, no central logs",
            onClick = { showPrivacyDialog = true },
            trailingContent = {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = SettingsTokens.TextWhite42,
                    modifier = Modifier.size(16.dp)
                )
            }
        )

        // In-App Privacy Architecture Glass Dialog
        if (showPrivacyDialog) {
            AboutGlassInfoDialog(
                icon = Icons.Outlined.Security,
                title = "Privacy Architecture",
                subtitle = "Zero telemetry & local storage",
                intro = "Built around local-first data isolation:",
                items = listOf(
                    "Zero Telemetry" to "No tracking SDKs, analytics events, or remote crash loggers.",
                    "Local-Only Database" to "Watch history, bookmarks, and playlists stay on your device.",
                    "Direct Cloud Auth" to "Credentials connect point-to-point to Trakt, Simkl, and Debrid over HTTPS.",
                    "On-Device Isolated Storage" to "API keys and preferences stay in sandboxed DataStore storage."
                ),
                primaryActionText = "Got it",
                onDismiss = { showPrivacyDialog = false },
                reduceMotion = reduceMotion
            )
        }
    }
}

@Composable
private fun AboutGlassInfoDialog(
    icon: ImageVector,
    title: String,
    subtitle: String,
    intro: String,
    items: List<Pair<String, String>>,
    primaryActionText: String,
    onDismiss: () -> Unit,
    reduceMotion: Boolean
) {
    val isAmoled = LocalAmoledMode.current
    val windowDims = rememberWindowDimensions()
    var dialogVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { dialogVisible = true }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (dialogVisible) BlazeGlassTokens.ScrimAlpha else 0f,
        animationSpec = if (reduceMotion) snap() else tween(Motion.DurationPopoverEnter),
        label = "aboutDialogScrim"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else BlazeMotionTokens.DialogInitialScale,
        animationSpec = if (reduceMotion) snap() else BlazeMotionTokens.SpringDialogScale,
        label = "aboutDialogScale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(Motion.DurationPopoverEnter),
        label = "aboutDialogAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ApplyWindowBlurEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = Dimens.spacing24),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = Dimens.maxDialogWidth)
                    .fillMaxWidth()
                    .heightIn(max = windowDims.dialogMaxHeight())
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .blazeGlassCard(shape = ShapeDialog, isAmoled = isAmoled)
                    .padding(Dimens.spacing24)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing16)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dimens.spacing40)
                                .clip(com.blaze.ui.theme.ShapeM)
                                .background(BlazeColors.SurfaceLow)
                                .border(Dimens.HairlineWidth, BlazeColors.HairlineBorder, com.blaze.ui.theme.ShapeM),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = BlazeColors.TextWhite96,
                                modifier = Modifier.size(Dimens.iconM)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = AppGlassTypography.sectionTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(Dimens.spacing2))
                            Text(
                                text = subtitle,
                                style = AppGlassTypography.caption,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = intro,
                        style = AppTypography.bodySmall.copy(color = BlazeColors.TextWhite72)
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        items.forEachIndexed { index, (heading, desc) ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Dimens.spacing8),
                                verticalArrangement = Arrangement.spacedBy(Dimens.spacing2)
                            ) {
                                Text(
                                    text = heading,
                                    style = AppTypography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = BlazeColors.TextWhite96
                                    ).tabularNumbers()
                                )
                                Text(
                                    text = desc,
                                    style = AppTypography.labelSmall.copy(
                                        color = BlazeColors.TextWhite54
                                    )
                                )
                            }
                            if (index < items.lastIndex) {
                                HorizontalDivider(
                                    thickness = Dimens.HairlineWidth,
                                    color = BlazeColors.HairlineDividerSubtle
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsPillButton(
                            text = primaryActionText,
                            isSolidWhite = true,
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
    }
}
