package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BookCatalog
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalSholawatColors
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun TopHeaderBar(
    firstVisiblePage: Int,
    lastVisiblePage: Int,
    numPages: Int,
    showChapterLinks: Boolean,
    isFullscreen: Boolean,
    onWordmarkClick: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSholawatColors.current
    val progressFraction by animateFloatAsState(
        targetValue = (lastVisiblePage.toFloat() / numPages.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "reading_progress",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.chromeBackground)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Zone 1: Editorial Wordmark
            val wordmarkCd = stringResource(R.string.wordmark_cd)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(
                        role = Role.Button,
                        onClick = onWordmarkClick,
                    )
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .semantics { contentDescription = wordmarkCd }
                    .testTag("wordmark_button"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = stringResource(R.string.wordmark_title),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = colors.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Zone 2: 5 Concise Section Links (Medium / Expanded screens)
            if (showChapterLinks) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BookCatalog.quickChapters.forEachIndexed { idx, chapter ->
                        val nextChapPage = BookCatalog.quickChapters.getOrNull(idx + 1)?.page ?: (numPages + 1)
                        val isCurrentChapter = firstVisiblePage >= chapter.page && firstVisiblePage < nextChapPage

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelectChapter(chapter.page) },
                                )
                                .padding(horizontal = 4.dp)
                                .testTag("chapter_tab_${chapter.page}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = chapter.label,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = if (isCurrentChapter) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (isCurrentChapter) colors.accentColor else colors.textSecondary,
                                maxLines = 1,
                            )
                            if (isCurrentChapter) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(colors.accentColor),
                                )
                            }
                        }
                    }
                }
            }

            // Zone 3: Primary Fullscreen Action
            Button(
                onClick = onToggleFullscreen,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBackground,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("fullscreen_button"),
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (isFullscreen) R.string.action_exit_fullscreen else R.string.action_fullscreen
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }

        // Bottom hairline border + progress indicator
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = colors.chromeBorder)
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(2.dp)
                    .align(Alignment.BottomStart)
                    .background(colors.accentColor.copy(alpha = 0.5f)),
            )
        }
    }
}
