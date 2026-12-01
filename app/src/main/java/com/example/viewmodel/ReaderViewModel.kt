package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PaperSoundPlayer
import com.example.data.PdfBookRepository
import com.example.model.BookCatalog
import com.example.model.ViewMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val currentPage: Int = 1,
    val direction: Int = 1,
    val preferredViewMode: ViewMode = ViewMode.SINGLE,
    val zoom: Float = 1f,
    val isDark: Boolean = false,
    val soundEnabled: Boolean = false,
    val isContentsOpen: Boolean = false,
    val isFullscreen: Boolean = false,
    val numPages: Int = BookCatalog.sections.size,
    val aspectRatio: Float = 0.707f,
    val isLoadingDoc: Boolean = true,
    val docError: String? = null,
    val pageBitmaps: Map<Int, ImageBitmap> = emptyMap(),
    val thumbBitmaps: Map<Int, ImageBitmap> = emptyMap(),
)

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PdfBookRepository(application.applicationContext)
    private val soundPlayer = PaperSoundPlayer()

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private var thumbsJob: Job? = null

    init {
        loadDocument()
    }

    private fun loadDocument() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDoc = true, docError = null) }
            val result = repository.openDocument()
            result.fold(
                onSuccess = { (count, ratio) ->
                    _uiState.update {
                        it.copy(
                            numPages = count,
                            aspectRatio = ratio,
                            isLoadingDoc = false,
                            docError = null,
                        )
                    }
                    prefetchPages(listOf(1, 2, 3))
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingDoc = false,
                            docError = err.localizedMessage
                                ?: "Gagal memuat berkas PDF Sholawat KSM. Pastikan file tersedia.",
                        )
                    }
                },
            )
        }
    }

    fun onSpreadPagesChanged(spreadPages: List<Int>) {
        if (_uiState.value.isLoadingDoc || _uiState.value.docError != null) return
        val total = _uiState.value.numPages
        val queue = linkedSetOf<Int>()
        for (p in spreadPages) {
            if (p in 1..total) queue.add(p)
        }
        for (p in spreadPages) {
            if (p + 1 <= total) queue.add(p + 1)
            if (p - 1 >= 1) queue.add(p - 1)
            if (p + 2 <= total) queue.add(p + 2)
        }
        prefetchPages(queue.toList())
    }

    private fun prefetchPages(pages: List<Int>) {
        viewModelScope.launch {
            for (pageNum in pages) {
                if (repository.getCachedPage(pageNum) != null) continue
                val bmp = repository.renderHighResPage(pageNum)
                if (bmp != null) {
                    _uiState.update { state ->
                        if (state.pageBitmaps[pageNum] === bmp) state
                        else state.copy(pageBitmaps = state.pageBitmaps + (pageNum to bmp))
                    }
                }
            }
        }
    }

    fun goToPage(targetPage: Int, explicitDirection: Int? = null) {
        val state = _uiState.value
        val clamped = targetPage.coerceIn(1, state.numPages)
        if (clamped == state.currentPage) return

        val dir = explicitDirection ?: if (clamped > state.currentPage) 1 else -1
        _uiState.update {
            it.copy(
                currentPage = clamped,
                direction = dir,
            )
        }
        if (state.soundEnabled) {
            soundPlayer.play()
        }
    }

    fun prevPage(effectiveMode: ViewMode) {
        val state = _uiState.value
        val spread = BookCatalog.getSpreadPages(state.currentPage, effectiveMode, state.numPages)
        val firstVisible = spread.firstOrNull() ?: 1
        if (firstVisible <= 1) return

        val target = if (effectiveMode == ViewMode.SINGLE) {
            firstVisible - 1
        } else {
            if (firstVisible <= 2) 1 else firstVisible - 2
        }
        goToPage(target, -1)
    }

    fun nextPage(effectiveMode: ViewMode) {
        val state = _uiState.value
        val spread = BookCatalog.getSpreadPages(state.currentPage, effectiveMode, state.numPages)
        val lastVisible = spread.lastOrNull() ?: 1
        if (lastVisible >= state.numPages) return

        val target = lastVisible + 1
        goToPage(target, 1)
    }

    fun setViewMode(mode: ViewMode) {
        _uiState.update { it.copy(preferredViewMode = mode) }
    }

    fun zoomOut() {
        _uiState.update { state ->
            val next = ((state.zoom - 0.25f).coerceAtLeast(1f) * 100).toInt() / 100f
            state.copy(zoom = next)
        }
    }

    fun zoomIn() {
        _uiState.update { state ->
            val next = ((state.zoom + 0.25f).coerceAtMost(2f) * 100).toInt() / 100f
            state.copy(zoom = next)
        }
    }

    fun resetZoom() {
        _uiState.update { it.copy(zoom = 1f) }
    }

    fun updateZoom(newZoom: Float) {
        _uiState.update { it.copy(zoom = newZoom.coerceIn(1f, 2f)) }
    }

    fun toggleSound() {
        _uiState.update { it.copy(soundEnabled = !it.soundEnabled) }
    }

    fun toggleDark() {
        _uiState.update { it.copy(isDark = !it.isDark) }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun openContents() {
        _uiState.update { it.copy(isContentsOpen = true) }
        ensureAllThumbs()
    }

    fun closeContents() {
        _uiState.update { it.copy(isContentsOpen = false) }
    }

    private fun ensureAllThumbs() {
        if (thumbsJob?.isActive == true) return
        thumbsJob = viewModelScope.launch {
            val total = _uiState.value.numPages
            for (pageNum in 1..total) {
                if (repository.getCachedThumb(pageNum) != null) continue
                val bmp = repository.renderThumbnail(pageNum)
                if (bmp != null) {
                    _uiState.update { state ->
                        state.copy(thumbBitmaps = state.thumbBitmaps + (pageNum to bmp))
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}
