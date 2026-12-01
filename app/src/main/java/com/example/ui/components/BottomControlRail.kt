package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ViewMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSholawatColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.roundToInt

@Composable
fun BottomControlRail(
    firstVisiblePage: Int,
    numPages: Int,
    canPrev: Boolean,
    canNext: Boolean,
    viewMode: ViewMode,
    canUseSpread: Boolean,
    showSlider: Boolean,
    showCompactLabels: Boolean,
    zoom: Float,
    soundEnabled: Boolean,
    isDark: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onScrubPage: (Int) -> Unit,
    onSetViewMode: (ViewMode) -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onZoomIn: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleDark: () -> Unit,
    onOpenContents: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSholawatColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.chromeBackground)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.chromeBorder)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = if (showCompactLabels) 16.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Prev / Next Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RailButton(
                    onClick = onPrev,
                    enabled = canPrev,
                    contentDesc = stringResource(R.string.cd_prev_sheet),
                    testTag = "prev_button",
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronLeft,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    if (showCompactLabels) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_prev),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                    }
                }

                RailButton(
                    onClick = onNext,
                    enabled = canNext,
                    contentDesc = stringResource(R.string.cd_next_sheet),
                    testTag = "next_button",
                ) {
                    if (showCompactLabels) {
                        Text(
                            text = stringResource(R.string.action_next),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Center: Page Scrubber (Expanded) + View Mode Segmented Control (Tablet/Wide)
            if (canUseSpread || showSlider) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (showSlider) {
                        Slider(
                            value = firstVisiblePage.toFloat(),
                            onValueChange = { value ->
                                onScrubPage(value.roundToInt().coerceIn(1, numPages))
                            },
                            valueRange = 1f..numPages.coerceAtLeast(2).toFloat(),
                            steps = (numPages - 2).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accentColor,
                                activeTrackColor = colors.accentColor,
                                inactiveTrackColor = colors.chromeBorder,
                            ),
                            modifier = Modifier
                                .width(170.dp)
                                .testTag("page_slider"),
                        )
                    }

                    if (canUseSpread) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.segmentBackground)
                                .border(1.dp, colors.segmentBorder, RoundedCornerShape(6.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            SegmentPillButton(
                                selected = viewMode == ViewMode.SINGLE,
                                label = stringResource(R.string.mode_single),
                                icon = Icons.Filled.Description,
                                onClick = { onSetViewMode(ViewMode.SINGLE) },
                                testTag = "mode_single_button",
                            )
                            SegmentPillButton(
                                selected = viewMode == ViewMode.SPREAD,
                                label = stringResource(R.string.mode_spread),
                                icon = Icons.Filled.ViewColumn,
                                onClick = { onSetViewMode(ViewMode.SPREAD) },
                                testTag = "mode_spread_button",
                            )
                        }
                    }
                }
            }

            // Right: Zoom, Sound, Theme, Contents
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Zoom Control Strip
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.controlBackground)
                        .border(1.dp, colors.controlBorder, RoundedCornerShape(6.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val zoomOutCd = stringResource(R.string.cd_zoom_out)
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 40.dp)
                            .alpha(if (zoom > 1f) 1f else 0.35f)
                            .clickable(
                                enabled = zoom > 1f,
                                role = Role.Button,
                                onClick = onZoomOut,
                            )
                            .semantics { contentDescription = zoomOutCd }
                            .testTag("zoom_out_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomOut,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(colors.controlBorder),
                    )

                    val zoomResetCd = stringResource(R.string.cd_zoom_reset)
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clickable(
                                role = Role.Button,
                                onClick = onResetZoom,
                            )
                            .padding(horizontal = 8.dp)
                            .semantics { contentDescription = zoomResetCd }
                            .testTag("zoom_reset_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${(zoom * 100).roundToInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(colors.controlBorder),
                    )

                    val zoomInCd = stringResource(R.string.cd_zoom_in)
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 40.dp)
                            .alpha(if (zoom < 2f) 1f else 0.35f)
                            .clickable(
                                enabled = zoom < 2f,
                                role = Role.Button,
                                onClick = onZoomIn,
                            )
                            .semantics { contentDescription = zoomInCd }
                            .testTag("zoom_in_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Paper Turn Sound Toggle
                RailButton(
                    onClick = onToggleSound,
                    active = soundEnabled,
                    contentDesc = stringResource(
                        if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                    ),
                    testTag = "sound_toggle_button",
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Day / Night Reading Mode Toggle
                RailButton(
                    onClick = onToggleDark,
                    contentDesc = stringResource(
                        if (isDark) R.string.cd_theme_light else R.string.cd_theme_dark
                    ),
                    testTag = "theme_toggle_button",
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Contents / Daftar Isi Drawer Button
                RailButton(
                    onClick = onOpenContents,
                    contentDesc = stringResource(R.string.action_contents),
                    testTag = "contents_button",
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(
                        imageVector = if (showCompactLabels) {
                            Icons.AutoMirrored.Filled.FormatListBulleted
                        } else {
                            Icons.AutoMirrored.Filled.MenuBook
                        },
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    if (showCompactLabels) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_contents),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RailButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    active: Boolean = false,
    contentDesc: String,
    testTag: String,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp),
    content: @Composable () -> Unit,
) {
    val colors = LocalSholawatColors.current
    val bgColor = if (active) colors.accentColor.copy(alpha = 0.12f) else colors.controlBackground
    val borderColor = if (active) colors.accentColor.copy(alpha = 0.45f) else colors.controlBorder
    val fgColor = if (active) colors.accentColor else colors.textPrimary

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        contentColor = fgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(40.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .semantics { contentDescription = contentDesc }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun SegmentPillButton(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalSholawatColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        color = if (selected) colors.chromeBackground else Color.Transparent,
        contentColor = if (selected) colors.textPrimary else colors.textSecondary,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = Modifier
            .height(32.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
    }
}
