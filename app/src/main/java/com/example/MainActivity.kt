package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BookCatalog
import com.example.model.ViewMode
import com.example.ui.components.BottomControlRail
import com.example.ui.components.ContentsDrawer
import com.example.ui.components.PaperSheetStage
import com.example.ui.components.TopHeaderBar
import com.example.ui.theme.LocalSholawatColors
import com.example.ui.theme.SholawatKsmTheme
import com.example.viewmodel.ReaderViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isFullscreen, uiState.isDark) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.isAppearanceLightStatusBars = !uiState.isDark
                controller.isAppearanceLightNavigationBars = !uiState.isDark
                if (uiState.isFullscreen) {
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
            }

            SholawatKsmTheme(darkTheme = uiState.isDark) {
                SholawatReaderScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SholawatReaderScreen(viewModel: ReaderViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalSholawatColors.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.appBackground),
    ) {
        val canUseSpread = maxWidth >= 600.dp
        val showChapterLinks = maxWidth >= 840.dp
        val showSlider = maxWidth >= 900.dp
        val showCompactLabels = maxWidth >= 520.dp

        val effectiveMode = if (canUseSpread) uiState.preferredViewMode else ViewMode.SINGLE
        val finalSpreadPages = BookCatalog.getSpreadPages(
            page = uiState.currentPage,
            mode = effectiveMode,
            numPages = uiState.numPages,
        )

        LaunchedEffect(finalSpreadPages, uiState.isLoadingDoc) {
            viewModel.onSpreadPagesChanged(finalSpreadPages)
        }

        val firstVisiblePage = finalSpreadPages.firstOrNull() ?: 1
        val lastVisiblePage = finalSpreadPages.lastOrNull() ?: 1
        val canPrev = firstVisiblePage > 1
        val canNext = lastVisiblePage < uiState.numPages

        Column(modifier = Modifier.fillMaxSize()) {
            TopHeaderBar(
                firstVisiblePage = firstVisiblePage,
                lastVisiblePage = lastVisiblePage,
                numPages = uiState.numPages,
                showChapterLinks = showChapterLinks,
                isFullscreen = uiState.isFullscreen,
                onWordmarkClick = { viewModel.goToPage(1) },
                onSelectChapter = { page -> viewModel.goToPage(page) },
                onToggleFullscreen = { viewModel.toggleFullscreen() },
            )

            PaperSheetStage(
                currentSpreadPages = finalSpreadPages,
                direction = uiState.direction,
                viewMode = effectiveMode,
                zoom = uiState.zoom,
                aspectRatio = uiState.aspectRatio,
                numPages = uiState.numPages,
                pageBitmaps = uiState.pageBitmaps,
                isLoadingDoc = uiState.isLoadingDoc,
                docError = uiState.docError,
                canPrev = canPrev,
                canNext = canNext,
                showFloatingArrows = canUseSpread,
                showCaptionSubtitle = canUseSpread,
                darkPaperTint = uiState.isDark,
                onPrev = { viewModel.prevPage(effectiveMode) },
                onNext = { viewModel.nextPage(effectiveMode) },
                onZoomChange = { viewModel.updateZoom(it) },
                modifier = Modifier.weight(1f),
            )

            BottomControlRail(
                firstVisiblePage = firstVisiblePage,
                numPages = uiState.numPages,
                canPrev = canPrev,
                canNext = canNext,
                viewMode = effectiveMode,
                canUseSpread = canUseSpread,
                showSlider = showSlider,
                showCompactLabels = showCompactLabels,
                zoom = uiState.zoom,
                soundEnabled = uiState.soundEnabled,
                isDark = uiState.isDark,
                onPrev = { viewModel.prevPage(effectiveMode) },
                onNext = { viewModel.nextPage(effectiveMode) },
                onScrubPage = { page -> viewModel.goToPage(page) },
                onSetViewMode = { mode -> viewModel.setViewMode(mode) },
                onZoomOut = { viewModel.zoomOut() },
                onResetZoom = { viewModel.resetZoom() },
                onZoomIn = { viewModel.zoomIn() },
                onToggleSound = { viewModel.toggleSound() },
                onToggleDark = { viewModel.toggleDark() },
                onOpenContents = { viewModel.openContents() },
            )
        }

        ContentsDrawer(
            isOpen = uiState.isContentsOpen,
            activePages = finalSpreadPages,
            numPages = uiState.numPages,
            thumbBitmaps = uiState.thumbBitmaps,
            onSelectPage = { page -> viewModel.goToPage(page) },
            onClose = { viewModel.closeContents() },
        )
    }
}
