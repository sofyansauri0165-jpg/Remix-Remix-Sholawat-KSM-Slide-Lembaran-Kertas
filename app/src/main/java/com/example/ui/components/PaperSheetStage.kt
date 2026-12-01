package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.BookCatalog
import com.example.model.ViewMode
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSholawatColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private enum class LeafSide {
    LEFT,
    RIGHT,
    CENTER,
}

private enum class DragTurnMode {
    NONE,
    NEXT,
    PREV,
}

private data class ActiveTurnState(
    val fromPages: List<Int>,
    val toPages: List<Int>,
    val direction: Int,
    val mode: ViewMode,
)

@Composable
fun PaperSheetStage(
    currentSpreadPages: List<Int>,
    direction: Int,
    viewMode: ViewMode,
    zoom: Float,
    aspectRatio: Float,
    numPages: Int,
    pageBitmaps: Map<Int, ImageBitmap>,
    isLoadingDoc: Boolean,
    docError: String?,
    canPrev: Boolean,
    canNext: Boolean,
    showFloatingArrows: Boolean,
    showCaptionSubtitle: Boolean,
    darkPaperTint: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onZoomChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSholawatColors.current
    val scope = rememberCoroutineScope()

    var activeTurn by remember { mutableStateOf<ActiveTurnState?>(null) }
    val curlProgress = remember { Animatable(0f) }

    var prevSpread by remember { mutableStateOf(currentSpreadPages) }
    var prevMode by remember { mutableStateOf(viewMode) }
    var skipNextAutoCurl by remember { mutableStateOf(false) }

    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(zoom) {
        if (zoom <= 1.02f) {
            panOffset = Offset.Zero
        }
    }

    // Trigger automated 3D page curl when currentSpreadPages changes from buttons/chapters/TOC
    LaunchedEffect(currentSpreadPages, direction, viewMode) {
        val pagesChanged = prevSpread != currentSpreadPages
        val modeChanged = prevMode != viewMode
        val oldPages = prevSpread
        prevSpread = currentSpreadPages
        prevMode = viewMode

        if (!pagesChanged || modeChanged) {
            activeTurn = null
            curlProgress.snapTo(0f)
            return@LaunchedEffect
        }

        if (skipNextAutoCurl) {
            skipNextAutoCurl = false
            activeTurn = null
            curlProgress.snapTo(0f)
            return@LaunchedEffect
        }

        activeTurn = ActiveTurnState(
            fromPages = oldPages,
            toPages = currentSpreadPages,
            direction = direction,
            mode = viewMode,
        )
        curlProgress.snapTo(0f)
        curlProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 520,
                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
            ),
        )
        activeTurn = null
        curlProgress.snapTo(0f)
    }

    val firstVisiblePage = currentSpreadPages.firstOrNull() ?: 1
    val activeMeta = BookCatalog.getSectionMeta(firstVisiblePage)

    val displayedPages = activeTurn?.toPages ?: currentSpreadPages
    val isSpreadTwo = (activeTurn?.mode ?: viewMode) == ViewMode.SPREAD && (
        if (activeTurn != null) {
            activeTurn!!.fromPages.size == 2 && activeTurn!!.toPages.size == 2
        } else {
            currentSpreadPages.size == 2
        }
        )

    val firstPage = displayedPages.firstOrNull() ?: 1
    val lastPage = displayedPages.lastOrNull() ?: 1
    val remainingSheets = (numPages - lastPage).coerceAtLeast(0)
    val stackDepth = when {
        remainingSheets >= 8 -> 3
        remainingSheets >= 3 -> 2
        remainingSheets >= 1 -> 1
        else -> 0
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = colors.deskMatBackground)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.deskGlow.copy(alpha = if (colors.isDark) 0.55f else 0.68f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.35f),
                        radius = size.maxDimension * 0.68f,
                    ),
                )
            },
    ) {
        // Quiet Editorial Sheet Caption above stage
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = activeMeta.title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showCaptionSubtitle) {
                    Text(
                        text = "  ·  ${activeMeta.subtitle}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            val counterText = if (currentSpreadPages.size == 2) {
                stringResource(
                    R.string.sheet_spread_format,
                    currentSpreadPages[0],
                    currentSpreadPages[1],
                    numPages,
                )
            } else {
                stringResource(
                    R.string.sheet_single_format,
                    firstVisiblePage,
                    numPages,
                )
            }
            Text(
                text = counterText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }

        // Main Desk Stage
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            if (docError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.chromeBackground,
                    border = BorderStroke(1.dp, colors.chromeBorder),
                    modifier = Modifier
                        .padding(24.dp)
                        .width(360.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.error_title),
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = docError,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                return@BoxWithConstraints
            }

            if (isLoadingDoc) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.chromeBackground,
                        border = BorderStroke(1.dp, colors.controlBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = colors.accentColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.loading_title),
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.loading_subtitle),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted,
                    )
                }
                return@BoxWithConstraints
            }

            val effectiveAspect = if ((activeTurn?.toPages?.size ?: currentSpreadPages.size) == 2) {
                aspectRatio * 2f
            } else {
                aspectRatio
            }

            val horizontalMargin = if (showFloatingArrows) 112.dp else 28.dp
            val verticalMargin = 28.dp
            val availWidthDp = (maxWidth - horizontalMargin).coerceAtLeast(160.dp)
            val availHeightDp = (maxHeight - verticalMargin).coerceAtLeast(180.dp)

            val density = LocalDensity.current
            val baseSheetHeightDp = min(
                availHeightDp.value,
                availWidthDp.value / effectiveAspect,
            ).dp
            val baseSheetWidthDp = baseSheetHeightDp * effectiveAspect
            val sheetWidthPx = with(density) { baseSheetWidthDp.toPx() }
            val sheetHeightPx = with(density) { baseSheetHeightDp.toPx() }

            val cameraDistancePx = with(density) { 1800.dp.toPx() }

            // Interactive Drag-to-Curl State
            var dragMode by remember { mutableStateOf(DragTurnMode.NONE) }
            var totalDragX by remember { mutableFloatStateOf(0f) }

            val stageGestureModifier = if (zoom <= 1.05f) {
                Modifier.pointerInput(currentSpreadPages, viewMode, canPrev, canNext, numPages) {
                    val velocityTracker = VelocityTracker()
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragMode = DragTurnMode.NONE
                            totalDragX = 0f
                            velocityTracker.resetTracking()
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (activeTurn != null && dragMode == DragTurnMode.NONE) return@detectHorizontalDragGestures
                            change.consume()
                            totalDragX += dragAmount
                            velocityTracker.addPosition(change.uptimeMillis, change.position)

                            if (dragMode == DragTurnMode.NONE && abs(totalDragX) > 12f) {
                                if (totalDragX < 0f && canNext) {
                                    dragMode = DragTurnMode.NEXT
                                    val nextPages = if (viewMode == ViewMode.SPREAD) {
                                        if (lastPage + 1 == numPages) listOf(numPages)
                                        else listOf(lastPage + 1, min(numPages, lastPage + 2))
                                    } else {
                                        listOf(min(numPages, lastPage + 1))
                                    }
                                    activeTurn = ActiveTurnState(
                                        fromPages = currentSpreadPages,
                                        toPages = nextPages,
                                        direction = 1,
                                        mode = viewMode,
                                    )
                                } else if (totalDragX > 0f && canPrev) {
                                    dragMode = DragTurnMode.PREV
                                    val prevPages = if (viewMode == ViewMode.SPREAD) {
                                        if (firstPage <= 2) listOf(1)
                                        else listOf((firstPage - 2).coerceAtLeast(1), firstPage - 1)
                                    } else {
                                        listOf((firstPage - 1).coerceAtLeast(1))
                                    }
                                    activeTurn = ActiveTurnState(
                                        fromPages = currentSpreadPages,
                                        toPages = prevPages,
                                        direction = -1,
                                        mode = viewMode,
                                    )
                                }
                            }

                            if (dragMode != DragTurnMode.NONE) {
                                val dragSpan = (sheetWidthPx * 0.65f).coerceAtLeast(220f)
                                val raw = if (dragMode == DragTurnMode.NEXT) {
                                    (-totalDragX / dragSpan).coerceIn(0f, 1f)
                                } else {
                                    (totalDragX / dragSpan).coerceIn(0f, 1f)
                                }
                                scope.launch { curlProgress.snapTo(raw) }
                            }
                        },
                        onDragEnd = {
                            val activeDrag = dragMode
                            dragMode = DragTurnMode.NONE
                            if (activeDrag == DragTurnMode.NONE) return@detectHorizontalDragGestures

                            val currentP = curlProgress.value
                            val vx = abs(velocityTracker.calculateVelocity().x)
                            val shouldCommit = currentP > 0.22f || (vx > 700f && currentP > 0.08f)

                            scope.launch {
                                if (shouldCommit) {
                                    val durationMs = ((1f - currentP) * 340f).toInt().coerceIn(150, 340)
                                    curlProgress.animateTo(
                                        1f,
                                        tween(durationMs, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                                    )
                                    skipNextAutoCurl = true
                                    activeTurn = null
                                    curlProgress.snapTo(0f)
                                    if (activeDrag == DragTurnMode.NEXT) onNext() else onPrev()
                                } else {
                                    curlProgress.animateTo(
                                        0f,
                                        tween(220, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
                                    )
                                    activeTurn = null
                                }
                            }
                        },
                        onDragCancel = {
                            if (dragMode != DragTurnMode.NONE) {
                                dragMode = DragTurnMode.NONE
                                scope.launch {
                                    curlProgress.animateTo(0f, tween(200))
                                    activeTurn = null
                                }
                            }
                        },
                    )
                }
            } else {
                Modifier.pointerInput(zoom) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(1f, 2f)
                        if (abs(nextZoom - zoom) > 0.01f) {
                            onZoomChange(nextZoom)
                        }
                        val maxPanX = (sheetWidthPx * (nextZoom - 1f)) * 0.55f
                        val maxPanY = (sheetHeightPx * (nextZoom - 1f)) * 0.55f
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                            y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY),
                        )
                    }
                }
            }

            // Paper Sheet Box with Stack Depth & 3D Curl
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(stageGestureModifier),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = baseSheetWidthDp, height = baseSheetHeightDp)
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = panOffset.x
                            translationY = panOffset.y
                        },
                ) {
                    // Physical Underlying Stacked Paper Edges
                    if (stackDepth >= 3) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = 9.dp, y = 9.dp)
                                .shadow(2.dp, RoundedCornerShape(4.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.stackLayer3)
                                .border(1.dp, colors.stackBorder, RoundedCornerShape(4.dp)),
                        )
                    }
                    if (stackDepth >= 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = 6.dp, y = 6.dp)
                                .shadow(2.dp, RoundedCornerShape(4.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.stackLayer2)
                                .border(1.dp, colors.stackBorder, RoundedCornerShape(4.dp)),
                        )
                    }
                    if (stackDepth >= 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = 3.dp, y = 3.dp)
                                .shadow(2.dp, RoundedCornerShape(4.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.stackLayer1)
                                .border(1.dp, colors.stackBorder, RoundedCornerShape(4.dp)),
                        )
                    }

                    // Active Paper Sheet(s) Frame
                    val p = curlProgress.value
                    val turn = activeTurn
                    val isDualStatic = currentSpreadPages.size == 2

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(
                                elevation = if (colors.isDark) 18.dp else 14.dp,
                                shape = RoundedCornerShape(4.dp),
                                ambientColor = Color.Black.copy(alpha = 0.25f),
                                spotColor = Color.Black.copy(alpha = 0.35f),
                            ),
                    ) {
                        if (turn == null) {
                            // SETTLED STATE
                            if (isDualStatic) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    SinglePaperLeaf(
                                        pageNum = currentSpreadPages[0],
                                        bitmap = pageBitmaps[currentSpreadPages[0]],
                                        side = LeafSide.LEFT,
                                        darkPaperTint = darkPaperTint,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                    SinglePaperLeaf(
                                        pageNum = currentSpreadPages[1],
                                        bitmap = pageBitmaps[currentSpreadPages[1]],
                                        side = LeafSide.RIGHT,
                                        darkPaperTint = darkPaperTint,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                }
                            } else {
                                SinglePaperLeaf(
                                    pageNum = currentSpreadPages.firstOrNull() ?: 1,
                                    bitmap = pageBitmaps[currentSpreadPages.firstOrNull() ?: 1],
                                    side = LeafSide.CENTER,
                                    darkPaperTint = darkPaperTint,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        } else if (isSpreadTwo) {
                            // ACTIVE 2-PAGE SPREAD DOUBLE-SIDED SPINE FLIP
                            if (turn.direction >= 0) {
                                // Left Base: Old Left Page
                                Row(modifier = Modifier.fillMaxSize()) {
                                    SinglePaperLeaf(
                                        pageNum = turn.fromPages[0],
                                        bitmap = pageBitmaps[turn.fromPages[0]],
                                        side = LeafSide.LEFT,
                                        darkPaperTint = darkPaperTint,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                    // Right Base: Revealed New Right Page
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    ) {
                                        SinglePaperLeaf(
                                            pageNum = turn.toPages[1],
                                            bitmap = pageBitmaps[turn.toPages[1]],
                                            side = LeafSide.RIGHT,
                                            darkPaperTint = darkPaperTint,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        val underAlpha = when {
                                            p < 0.5f -> 0.32f - (p / 0.5f) * 0.06f
                                            p < 0.55f -> 0.26f - ((p - 0.5f) / 0.05f) * 0.18f
                                            else -> 0.08f * (1f - (p - 0.55f) / 0.45f)
                                        }.coerceIn(0f, 0.35f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            Color.Black.copy(alpha = 0.45f * underAlpha / 0.32f),
                                                            Color.Black.copy(alpha = 0.15f * underAlpha / 0.32f),
                                                            Color.Transparent,
                                                        ),
                                                    ),
                                                ),
                                        )
                                    }
                                }

                                // Turning Middle Leaf (Right -> Left around center spine)
                                val deg = -180f * p
                                val flipShade = (kotlin.math.sin(Math.PI * p).toFloat() * 0.28f).coerceIn(0f, 0.28f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.5f)
                                        .fillMaxHeight()
                                        .align(Alignment.CenterEnd)
                                        .zIndex(2f)
                                        .graphicsLayer {
                                            rotationY = deg
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                            cameraDistance = cameraDistancePx
                                        },
                                ) {
                                    if (deg > -90f) {
                                        // Front Face: Old Right Page
                                        SinglePaperLeaf(
                                            pageNum = turn.fromPages[1],
                                            bitmap = pageBitmaps[turn.fromPages[1]],
                                            side = LeafSide.RIGHT,
                                            darkPaperTint = darkPaperTint,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            Color.Black.copy(alpha = 0.15f * flipShade / 0.28f),
                                                            Color.White.copy(alpha = 0.25f * flipShade / 0.28f),
                                                            Color.Black.copy(alpha = 0.35f * flipShade / 0.28f),
                                                        ),
                                                    ),
                                                ),
                                        )
                                    } else {
                                        // Back Face: New Left Page (counter-rotated 180deg)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer { rotationY = 180f },
                                        ) {
                                            SinglePaperLeaf(
                                                pageNum = turn.toPages[0],
                                                bitmap = pageBitmaps[turn.toPages[0]],
                                                side = LeafSide.LEFT,
                                                darkPaperTint = darkPaperTint,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                Color.Black.copy(alpha = 0.35f * flipShade / 0.28f),
                                                                Color.White.copy(alpha = 0.25f * flipShade / 0.28f),
                                                                Color.Black.copy(alpha = 0.15f * flipShade / 0.28f),
                                                            ),
                                                        ),
                                                    ),
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Backward Spread Flip (Left -> Right around center spine)
                                Row(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    ) {
                                        SinglePaperLeaf(
                                            pageNum = turn.toPages[0],
                                            bitmap = pageBitmaps[turn.toPages[0]],
                                            side = LeafSide.LEFT,
                                            darkPaperTint = darkPaperTint,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        val underAlpha = when {
                                            p < 0.45f -> (p / 0.45f) * 0.08f
                                            p < 0.5f -> 0.08f + ((p - 0.45f) / 0.05f) * 0.18f
                                            else -> 0.26f + ((p - 0.5f) / 0.5f) * 0.06f
                                        }.coerceIn(0f, 0.35f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            Color.Transparent,
                                                            Color.Black.copy(alpha = 0.15f * underAlpha / 0.32f),
                                                            Color.Black.copy(alpha = 0.45f * underAlpha / 0.32f),
                                                        ),
                                                    ),
                                                ),
                                        )
                                    }
                                    SinglePaperLeaf(
                                        pageNum = turn.fromPages[1],
                                        bitmap = pageBitmaps[turn.fromPages[1]],
                                        side = LeafSide.RIGHT,
                                        darkPaperTint = darkPaperTint,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                }

                                val deg = 180f * p
                                val flipShade = (kotlin.math.sin(Math.PI * p).toFloat() * 0.28f).coerceIn(0f, 0.28f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.5f)
                                        .fillMaxHeight()
                                        .align(Alignment.CenterStart)
                                        .zIndex(2f)
                                        .graphicsLayer {
                                            rotationY = deg
                                            transformOrigin = TransformOrigin(1f, 0.5f)
                                            cameraDistance = cameraDistancePx
                                        },
                                ) {
                                    if (deg < 90f) {
                                        SinglePaperLeaf(
                                            pageNum = turn.fromPages[0],
                                            bitmap = pageBitmaps[turn.fromPages[0]],
                                            side = LeafSide.LEFT,
                                            darkPaperTint = darkPaperTint,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            Color.Black.copy(alpha = 0.35f * flipShade / 0.28f),
                                                            Color.White.copy(alpha = 0.25f * flipShade / 0.28f),
                                                            Color.Black.copy(alpha = 0.15f * flipShade / 0.28f),
                                                        ),
                                                    ),
                                                ),
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer { rotationY = 180f },
                                        ) {
                                            SinglePaperLeaf(
                                                pageNum = turn.toPages[1],
                                                bitmap = pageBitmaps[turn.toPages[1]],
                                                side = LeafSide.RIGHT,
                                                darkPaperTint = darkPaperTint,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                Color.Black.copy(alpha = 0.15f * flipShade / 0.28f),
                                                                Color.White.copy(alpha = 0.25f * flipShade / 0.28f),
                                                                Color.Black.copy(alpha = 0.35f * flipShade / 0.28f),
                                                            ),
                                                        ),
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // ACTIVE SINGLE-SHEET 3D PEEL & CURL
                            if (turn.direction >= 0) {
                                // Underneath Layer: Next Sheet
                                SpreadOrSingleContent(
                                    pages = turn.toPages,
                                    pageBitmaps = pageBitmaps,
                                    darkPaperTint = darkPaperTint,
                                )

                                // Cast Shadow Sweep on Revealed Sheet
                                val shadowAlpha = when {
                                    p < 0.35f -> (p / 0.35f) * 0.36f
                                    p < 0.75f -> 0.36f - ((p - 0.35f) / 0.4f) * 0.20f
                                    else -> 0.16f * (1f - (p - 0.75f) / 0.25f)
                                }.coerceIn(0f, 0.38f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(4.dp))
                                        .zIndex(1f)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = shadowAlpha),
                                                    Color.Black.copy(alpha = shadowAlpha * 0.35f),
                                                    Color.Transparent,
                                                ),
                                                startX = sheetWidthPx * (0.65f - p * 1.15f),
                                                endX = sheetWidthPx * (1.25f - p * 0.85f),
                                            ),
                                        ),
                                )

                                // Outgoing Curling Leaf
                                val rotY = if (p <= 0.55f) {
                                    -78f * (p / 0.55f)
                                } else {
                                    -78f - 54f * ((p - 0.55f) / 0.45f)
                                }
                                val shiftX = if (p <= 0.5f) {
                                    -0.06f * (p / 0.5f)
                                } else {
                                    -0.06f - 0.16f * ((p - 0.5f) / 0.5f)
                                }
                                val leafAlpha = when {
                                    p <= 0.72f -> 1f
                                    p <= 0.94f -> 1f - 0.65f * ((p - 0.72f) / 0.22f)
                                    else -> 0.35f * (1f - (p - 0.94f) / 0.06f)
                                }.coerceIn(0f, 1f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .zIndex(2f)
                                        .graphicsLayer {
                                            rotationY = rotY
                                            translationX = sheetWidthPx * shiftX
                                            alpha = leafAlpha
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                            cameraDistance = cameraDistancePx
                                        },
                                ) {
                                    if (rotY > -90f) {
                                        SpreadOrSingleContent(
                                            pages = turn.fromPages,
                                            pageBitmaps = pageBitmaps,
                                            darkPaperTint = darkPaperTint,
                                        )
                                        val crestAlpha = kotlin.math.sin(Math.PI * p).toFloat().coerceIn(0f, 0.85f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            Color.Transparent,
                                                            Color.White.copy(alpha = 0.52f * crestAlpha),
                                                            Color.Black.copy(alpha = 0.15f * crestAlpha),
                                                        ),
                                                        startX = sheetWidthPx * (0.75f - p * 1f),
                                                        endX = sheetWidthPx * (1.30f - p * 1f),
                                                    ),
                                                ),
                                        )
                                    } else {
                                        // Warm paper backside past 90 deg
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.paperBackside)
                                                .border(1.dp, colors.controlBorder, RoundedCornerShape(4.dp)),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                Color.White.copy(alpha = 0.22f),
                                                                Color.Transparent,
                                                                Color.Black.copy(alpha = 0.12f),
                                                            ),
                                                        ),
                                                    ),
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Backward Single-Sheet Returning Curl
                                SpreadOrSingleContent(
                                    pages = turn.fromPages,
                                    pageBitmaps = pageBitmaps,
                                    darkPaperTint = darkPaperTint,
                                )

                                val shadowAlpha = when {
                                    p < 0.35f -> (p / 0.35f) * 0.36f
                                    p < 0.75f -> 0.36f - ((p - 0.35f) / 0.4f) * 0.20f
                                    else -> 0.16f * (1f - (p - 0.75f) / 0.25f)
                                }.coerceIn(0f, 0.38f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(4.dp))
                                        .zIndex(1f)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color.Black.copy(alpha = shadowAlpha),
                                                    Color.Black.copy(alpha = shadowAlpha * 0.28f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                )

                                val rotY = if (p <= 0.45f) {
                                    -132f + 58f * (p / 0.45f)
                                } else {
                                    -74f * (1f - (p - 0.45f) / 0.55f)
                                }
                                val shiftX = if (p <= 0.5f) {
                                    -0.22f + 0.16f * (p / 0.5f)
                                } else {
                                    -0.06f * (1f - (p - 0.5f) / 0.5f)
                                }
                                val leafAlpha = when {
                                    p <= 0.08f -> (p / 0.08f) * 0.45f
                                    p <= 0.30f -> 0.45f + 0.55f * ((p - 0.08f) / 0.22f)
                                    else -> 1f
                                }.coerceIn(0f, 1f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .zIndex(2f)
                                        .graphicsLayer {
                                            rotationY = rotY
                                            translationX = sheetWidthPx * shiftX
                                            alpha = leafAlpha
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                            cameraDistance = cameraDistancePx
                                        },
                                ) {
                                    if (rotY > -90f) {
                                        SpreadOrSingleContent(
                                            pages = turn.toPages,
                                            pageBitmaps = pageBitmaps,
                                            darkPaperTint = darkPaperTint,
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.paperBackside)
                                                .border(1.dp, colors.controlBorder, RoundedCornerShape(4.dp)),
                                        )
                                    }
                                }
                            }
                        }

                        // Clickable Margins & Interactive Bottom Corner Curls (at 100% zoom, settled)
                        if (zoom <= 1.05f && turn == null) {
                            if (canPrev) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.14f)
                                        .align(Alignment.CenterStart)
                                        .zIndex(3f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            role = Role.Button,
                                            onClick = onPrev,
                                        )
                                        .testTag("margin_prev_zone"),
                                )
                            }

                            if (canNext) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.14f)
                                        .align(Alignment.CenterEnd)
                                        .zIndex(3f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            role = Role.Button,
                                            onClick = onNext,
                                        )
                                        .testTag("margin_next_zone"),
                                )
                            }

                            if (canPrev) {
                                val prevPeekPage = (firstPage - 1).coerceAtLeast(1)
                                CornerCurlButton(
                                    isRight = false,
                                    peekBitmap = pageBitmaps[prevPeekPage],
                                    darkPaperTint = darkPaperTint,
                                    contentDesc = stringResource(R.string.cd_corner_prev),
                                    onClick = onPrev,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .zIndex(4f)
                                        .testTag("corner_curl_prev"),
                                )
                            }

                            if (canNext) {
                                val nextPeekPage = (lastPage + 1).coerceAtMost(numPages)
                                CornerCurlButton(
                                    isRight = true,
                                    peekBitmap = pageBitmaps[nextPeekPage],
                                    darkPaperTint = darkPaperTint,
                                    contentDesc = stringResource(R.string.cd_corner_next),
                                    onClick = onNext,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .zIndex(4f)
                                        .testTag("corner_curl_next"),
                                )
                            }
                        }
                    }
                }

                // Floating Left/Right Circular Turn Buttons on Medium/Expanded Screens
                if (showFloatingArrows) {
                    if (canPrev) {
                        Surface(
                            onClick = onPrev,
                            shape = CircleShape,
                            color = colors.chromeBackground.copy(alpha = 0.92f),
                            contentColor = colors.textPrimary,
                            border = BorderStroke(1.dp, colors.controlBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 16.dp)
                                .size(48.dp)
                                .testTag("floating_prev_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronLeft,
                                    contentDescription = stringResource(R.string.cd_prev_sheet),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    if (canNext) {
                        Surface(
                            onClick = onNext,
                            shape = CircleShape,
                            color = colors.chromeBackground.copy(alpha = 0.92f),
                            contentColor = colors.textPrimary,
                            border = BorderStroke(1.dp, colors.controlBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp)
                                .size(48.dp)
                                .testTag("floating_next_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = stringResource(R.string.cd_next_sheet),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpreadOrSingleContent(
    pages: List<Int>,
    pageBitmaps: Map<Int, ImageBitmap>,
    darkPaperTint: Boolean,
) {
    if (pages.size == 2) {
        Row(modifier = Modifier.fillMaxSize()) {
            SinglePaperLeaf(
                pageNum = pages[0],
                bitmap = pageBitmaps[pages[0]],
                side = LeafSide.LEFT,
                darkPaperTint = darkPaperTint,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            SinglePaperLeaf(
                pageNum = pages[1],
                bitmap = pageBitmaps[pages[1]],
                side = LeafSide.RIGHT,
                darkPaperTint = darkPaperTint,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    } else {
        val page = pages.firstOrNull() ?: 1
        SinglePaperLeaf(
            pageNum = page,
            bitmap = pageBitmaps[page],
            side = LeafSide.CENTER,
            darkPaperTint = darkPaperTint,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun SinglePaperLeaf(
    pageNum: Int,
    bitmap: ImageBitmap?,
    side: LeafSide,
    darkPaperTint: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSholawatColors.current
    val meta = BookCatalog.getSectionMeta(pageNum)

    val shape = when (side) {
        LeafSide.LEFT -> RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 1.dp, bottomEnd = 1.dp)
        LeafSide.RIGHT -> RoundedCornerShape(topStart = 1.dp, bottomStart = 1.dp, topEnd = 4.dp, bottomEnd = 4.dp)
        LeafSide.CENTER -> RoundedCornerShape(4.dp)
    }

    val nightPaperFilter = remember(darkPaperTint) {
        if (!darkPaperTint) {
            null
        } else {
            // Warm dimmed sepia-parchment filter reducing eye strain at night
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.88f, 0.04f, 0.0f, 0f, 0f,
                        0.02f, 0.84f, 0.0f, 0f, 0f,
                        0.0f, 0.02f, 0.72f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.paperSurface)
            .border(1.dp, colors.controlBorder, shape),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "${meta.title} (Lembar $pageNum)",
                contentScale = ContentScale.Fit,
                colorFilter = nightPaperFilter,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.chromeBackground)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = colors.accentColor,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.preparing_sheet_format, pageNum),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = colors.textMuted,
                )
            }
        }

        // Subtle tactile paper grain overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 16.dp.toPx()
            val dotColor = if (colors.isDark) {
                Color(0xFFFFFAF0).copy(alpha = 0.03f)
            } else {
                Color(0xFF1C1917).copy(alpha = 0.025f)
            }
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = 0.8f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        // Inner book gutter / spine shadow in 2-page spread mode
        if (side == LeafSide.LEFT) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(34.dp)
                    .align(Alignment.CenterEnd)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.04f),
                                Color.Black.copy(alpha = 0.14f),
                            ),
                        ),
                    ),
            )
        } else if (side == LeafSide.RIGHT) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(34.dp)
                    .align(Alignment.CenterStart)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.04f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun CornerCurlButton(
    isRight: Boolean,
    peekBitmap: ImageBitmap?,
    darkPaperTint: Boolean,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val curlSize = 28.dp
    val revealedShape = remember(isRight) {
        GenericShape { size, _ ->
            if (isRight) {
                moveTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            } else {
                moveTo(0f, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
        }
    }
    val flapShape = remember(isRight) {
        GenericShape { size, _ ->
            if (isRight) {
                moveTo(0f, size.height)
                lineTo(size.width, 0f)
                lineTo(0f, 0f)
                close()
            } else {
                moveTo(size.width, size.height)
                lineTo(size.width, 0f)
                lineTo(0f, 0f)
                close()
            }
        }
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = contentDesc },
        contentAlignment = if (isRight) Alignment.BottomEnd else Alignment.BottomStart,
    ) {
        Box(modifier = Modifier.size(curlSize)) {
            // Revealed adjacent corner underneath
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(revealedShape)
                    .background(if (darkPaperTint) Color(0xFF2A2520) else Color(0xFFF7F3EA)),
            ) {
                if (peekBitmap != null) {
                    Image(
                        bitmap = peekBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1C1917).copy(alpha = 0.28f),
                                    Color(0xFF1C1917).copy(alpha = 0.06f),
                                    Color.Transparent,
                                ),
                                start = if (isRight) Offset.Zero else Offset(100f, 0f),
                                end = if (isRight) Offset(100f, 100f) else Offset(0f, 100f),
                            ),
                        ),
                )
            }

            // Curled Paper Underside Flap
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(3.dp, flapShape)
                    .clip(flapShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (darkPaperTint) {
                                listOf(
                                    Color(0xFFCFC7B8),
                                    Color(0xFFEFE9DC),
                                    Color(0xFFD7CEBE),
                                    Color(0xFFB8AE9C),
                                )
                            } else {
                                listOf(
                                    Color(0xFFE2DACB),
                                    Color(0xFFFDFBF7),
                                    Color(0xFFEFE8D9),
                                    Color(0xFFD3C9B6),
                                )
                            },
                            start = if (isRight) Offset.Zero else Offset(100f, 0f),
                            end = if (isRight) Offset(100f, 100f) else Offset(0f, 100f),
                        ),
                    ),
            )
        }
    }
}
