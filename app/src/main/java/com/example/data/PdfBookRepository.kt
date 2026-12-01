package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.BookCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap

private data class ChapterThemeStyle(
    @DrawableRes val bgDrawableRes: Int,
    val primaryColor: Int,
    val goldColor: Int,
    val softTintColor: Int,
)

class PdfBookRepository(private val context: Context) {
    private val renderMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null

    private val pageCache = ConcurrentHashMap<Int, ImageBitmap>()
    private val thumbCache = ConcurrentHashMap<Int, ImageBitmap>()

    var numPages: Int = BookCatalog.sections.size
        private set
    var aspectRatio: Float = 0.707f
        private set

    suspend fun openDocument(): Result<Pair<Int, Float>> = withContext(Dispatchers.IO) {
        runCatching {
            renderMutex.withLock {
                if (pdfRenderer == null) {
                    val pdfFile = ensurePdfFile()
                    val fd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                    val renderer = PdfRenderer(fd)
                    fileDescriptor = fd
                    pdfRenderer = renderer
                    numPages = renderer.pageCount.coerceAtLeast(1)

                    renderer.openPage(0).use { firstPage ->
                        if (firstPage.height > 0) {
                            aspectRatio = firstPage.width.toFloat() / firstPage.height.toFloat()
                        }
                    }
                }
                numPages to aspectRatio
            }
        }
    }

    suspend fun renderHighResPage(pageNum: Int): ImageBitmap? {
        pageCache[pageNum]?.let { return it }
        return renderPageInternal(pageNum = pageNum, scale = 2.3f, isThumb = false)
    }

    suspend fun renderThumbnail(pageNum: Int): ImageBitmap? {
        thumbCache[pageNum]?.let { return it }
        return renderPageInternal(pageNum = pageNum, scale = 0.45f, isThumb = true)
    }

    fun getCachedPage(pageNum: Int): ImageBitmap? = pageCache[pageNum]

    fun getCachedThumb(pageNum: Int): ImageBitmap? = thumbCache[pageNum]

    private suspend fun renderPageInternal(
        pageNum: Int,
        scale: Float,
        isThumb: Boolean,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val cache = if (isThumb) thumbCache else pageCache
        cache[pageNum]?.let { return@withContext it }

        renderMutex.withLock {
            cache[pageNum]?.let { return@withLock it }
            if (pageNum == 1 && !isThumb) {
                val coverBitmap = decodeDrawableBitmap(R.drawable.sampul_ksm)
                if (coverBitmap != null) {
                    val imageBitmap = coverBitmap.asImageBitmap()
                    cache[1] = imageBitmap
                    return@withLock imageBitmap
                }
            }
            val renderer = pdfRenderer ?: return@withLock null
            val pageIndex = pageNum - 1
            if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withLock null

            renderer.openPage(pageIndex).use { page ->
                val targetWidth = (page.width * scale).toInt().coerceAtLeast(64)
                val targetHeight = (page.height * scale).toInt().coerceAtLeast(64)
                val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(android.graphics.Color.WHITE)

                page.render(
                    bitmap,
                    null,
                    null,
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY,
                )

                val imageBitmap = bitmap.asImageBitmap()
                cache[pageNum] = imageBitmap
                imageBitmap
            }
        }
    }

    fun close() {
        try {
            pdfRenderer?.close()
        } catch (_: Throwable) {
        }
        try {
            fileDescriptor?.close()
        } catch (_: Throwable) {
        }
        pdfRenderer = null
        fileDescriptor = null
    }

    private fun ensurePdfFile(): File {
        for (oldName in listOf("sholawat_ksm_kitab_v1.pdf", "sholawat_ksm_kitab_v2.pdf")) {
            val oldFile = File(context.filesDir, oldName)
            if (oldFile.exists()) {
                oldFile.delete()
            }
        }

        val outFile = File(context.filesDir, "sholawat_ksm_kitab_v3.pdf")
        if (outFile.exists() && outFile.length() > 1024L) {
            return outFile
        }

        try {
            val assetsList = context.assets.list("") ?: emptyArray()
            if (assetsList.contains("sholawat_ksm.pdf")) {
                context.assets.open("sholawat_ksm.pdf").use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                return outFile
            }
        } catch (_: Throwable) {
        }

        generateKitabPdf(outFile)
        return outFile
    }

    private fun themeStyleForChapter(chapter: String): ChapterThemeStyle {
        return when (chapter) {
            "Surah Yasin" -> ChapterThemeStyle(
                bgDrawableRes = R.drawable.img_bg_yasin,
                primaryColor = android.graphics.Color.rgb(30, 80, 154),
                goldColor = android.graphics.Color.rgb(194, 150, 62),
                softTintColor = android.graphics.Color.argb(24, 30, 80, 154),
            )
            "Tahlil" -> ChapterThemeStyle(
                bgDrawableRes = R.drawable.img_bg_tahlil,
                primaryColor = android.graphics.Color.rgb(17, 94, 70),
                goldColor = android.graphics.Color.rgb(194, 150, 62),
                softTintColor = android.graphics.Color.argb(24, 17, 94, 70),
            )
            "Sholawat Nariyah" -> ChapterThemeStyle(
                bgDrawableRes = R.drawable.img_bg_nariyah,
                primaryColor = android.graphics.Color.rgb(30, 58, 138),
                goldColor = android.graphics.Color.rgb(217, 119, 6),
                softTintColor = android.graphics.Color.argb(24, 30, 58, 138),
            )
            else -> ChapterThemeStyle(
                bgDrawableRes = R.drawable.img_bg_qiyam,
                primaryColor = android.graphics.Color.rgb(15, 92, 110),
                goldColor = android.graphics.Color.rgb(180, 83, 9),
                softTintColor = android.graphics.Color.argb(24, 15, 92, 110),
            )
        }
    }

    private fun generateKitabPdf(targetFile: File) {
        val pageWidth = 595
        val pageHeight = 842
        val document = PdfDocument()

        val displayFont = ResourcesCompat.getFont(context, R.font.cormorant_garamond) ?: Typeface.SERIF
        val sansFont = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
        val monoFont = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

        val bgCache = mutableMapOf<Int, Bitmap>()
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        val paperBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(253, 251, 247)
            style = Paint.Style.FILL
        }
        val pillTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 9.2f
            typeface = Typeface.create(monoFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(28, 25, 23)
            textSize = 19f
            typeface = Typeface.create(displayFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10.5f
            typeface = Typeface.create(sansFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val arabicHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 19.5f
            typeface = Typeface.SERIF
        }
        val arabicBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(28, 25, 23)
            textSize = 18.5f
            typeface = Typeface.SERIF
        }
        val translitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(68, 64, 60)
            textSize = 10f
            typeface = Typeface.create(sansFont, Typeface.ITALIC)
        }
        val notesPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(100, 94, 88)
            textSize = 9.8f
            typeface = sansFont
        }
        val folioPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(monoFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        try {
            BookCatalog.sections.forEach { section ->
                val sheet = KitabPageContent.forPage(section.page)
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, section.page).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paperBgPaint)

                if (section.page == 1) {
                    val coverBitmap = decodeDrawableBitmap(R.drawable.sampul_ksm)
                    if (coverBitmap != null) {
                        val srcRect = Rect(0, 0, coverBitmap.width, coverBitmap.height)
                        val dstRect = RectF(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat())
                        canvas.drawBitmap(coverBitmap, srcRect, dstRect, bitmapPaint)
                        coverBitmap.recycle()
                    }
                    document.finishPage(page)
                    return@forEach
                }

                // Draw chapter-specific illuminated Islamic frame artwork
                val chapterTheme = themeStyleForChapter(section.chapter)
                val bgBitmap = bgCache.getOrPut(chapterTheme.bgDrawableRes) {
                    decodeDrawableBitmap(chapterTheme.bgDrawableRes) ?: Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                }
                if (bgBitmap.width > 1) {
                    val srcRect = Rect(0, 0, bgBitmap.width, bgBitmap.height)
                    val dstRect = RectF(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat())
                    canvas.drawBitmap(bgBitmap, srcRect, dstRect, bitmapPaint)
                }

                val centerX = pageWidth / 2f
                val safeLeft = 136f
                val safeRight = pageWidth - 136f
                val safeWidth = (safeRight - safeLeft).toInt()

                val accentFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = chapterTheme.primaryColor
                    style = Paint.Style.FILL
                }
                val goldStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = chapterTheme.goldColor
                    style = Paint.Style.STROKE
                    strokeWidth = 1.15f
                }
                val softBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = chapterTheme.softTintColor
                    style = Paint.Style.FILL
                }
                val centerBackdropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(235, 253, 251, 247)
                    style = Paint.Style.FILL
                }
                val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = chapterTheme.goldColor
                    style = Paint.Style.FILL
                }

                // Soft luminous center veil so text remains crisp over subtle lattice
                val veilRect = RectF(130f, 208f, pageWidth - 130f, 692f)
                canvas.drawRoundRect(veilRect, 14f, 14f, centerBackdropPaint)

                // Top colored chapter & sheet badge pill
                val pillText = "${section.chapter.uppercase()}  ·  LEMBAR ${section.page.toString().padStart(2, '0')}"
                val pillWidth = (pillTextPaint.measureText(pillText) + 28f).coerceAtMost(260f)
                val pillRect = RectF(centerX - pillWidth / 2f, 218f, centerX + pillWidth / 2f, 239f)
                canvas.drawRoundRect(pillRect, 10.5f, 10.5f, accentFillPaint)
                canvas.drawRoundRect(pillRect, 10.5f, 10.5f, goldStrokePaint)
                canvas.drawText(pillText, centerX, 232f, pillTextPaint)

                // Section Title & Subtitle
                canvas.drawText(
                    ellipsizeText(section.title, titlePaint, safeWidth.toFloat()),
                    centerX,
                    262f,
                    titlePaint,
                )
                subtitlePaint.color = chapterTheme.primaryColor
                canvas.drawText(
                    ellipsizeText(section.subtitle, subtitlePaint, safeWidth.toFloat()),
                    centerX,
                    279f,
                    subtitlePaint,
                )

                // Illuminated Arabic Header Cartouche
                val cartouche = RectF(146f, 290f, pageWidth - 146f, 336f)
                canvas.drawRoundRect(cartouche, 10f, 10f, softBoxPaint)
                canvas.drawRoundRect(cartouche, 10f, 10f, goldStrokePaint)
                arabicHeaderPaint.color = chapterTheme.primaryColor
                drawCenteredStaticText(
                    canvas = canvas,
                    text = sheet.arabicHeader,
                    paint = arabicHeaderPaint,
                    x = 154f,
                    y = 299f,
                    width = pageWidth - 308,
                )

                // Main Arabic Verses inside safe illuminated center
                var cursorY = 352f
                val lineCount = sheet.arabicLines.size.coerceAtLeast(1)
                arabicBodyPaint.textSize = if (lineCount >= 4) 17.5f else 19.2f
                for ((idx, line) in sheet.arabicLines.withIndex()) {
                    val layout = StaticLayout.Builder.obtain(
                        line,
                        0,
                        line.length,
                        arabicBodyPaint,
                        safeWidth,
                    )
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setLineSpacing(6f, 1.24f)
                        .build()

                    canvas.save()
                    canvas.translate(safeLeft, cursorY)
                    layout.draw(canvas)
                    canvas.restore()

                    cursorY += layout.height + 12f
                    if (idx < sheet.arabicLines.lastIndex) {
                        // Colored ornamental divider with gold diamond center
                        val lineY = cursorY + 2f
                        canvas.drawLine(centerX - 64f, lineY, centerX - 10f, lineY, goldStrokePaint)
                        canvas.drawLine(centerX + 10f, lineY, centerX + 64f, lineY, goldStrokePaint)
                        canvas.save()
                        canvas.rotate(45f, centerX, lineY)
                        canvas.drawRect(centerX - 3.5f, lineY - 3.5f, centerX + 3.5f, lineY + 3.5f, diamondPaint)
                        canvas.restore()
                        cursorY += 16f
                    }
                }

                // Tinted Transliteration & Devotional Guide Card
                val guideBox = RectF(142f, 574f, pageWidth - 142f, 656f)
                canvas.drawRoundRect(guideBox, 8f, 8f, softBoxPaint)
                canvas.drawRoundRect(guideBox, 8f, 8f, goldStrokePaint)

                drawCenteredStaticText(
                    canvas = canvas,
                    text = sheet.transliteration,
                    paint = translitPaint,
                    x = 152f,
                    y = 586f,
                    width = pageWidth - 304,
                )

                drawCenteredStaticText(
                    canvas = canvas,
                    text = sheet.notes,
                    paint = notesPaint,
                    x = 152f,
                    y = 620f,
                    width = pageWidth - 304,
                )

                // Colored Folio Pill
                val folioRect = RectF(centerX - 24f, 666f, centerX + 24f, 684f)
                canvas.drawRoundRect(folioRect, 9f, 9f, accentFillPaint)
                canvas.drawRoundRect(folioRect, 9f, 9f, goldStrokePaint)
                canvas.drawText(
                    section.page.toString().padStart(2, '0'),
                    centerX,
                    678.5f,
                    folioPaint,
                )

                document.finishPage(page)
            }

            FileOutputStream(targetFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            bgCache.values.forEach { bmp ->
                if (!bmp.isRecycled) bmp.recycle()
            }
            document.close()
        }
    }

    private fun ellipsizeText(text: String, paint: TextPaint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 3 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun decodeDrawableBitmap(@DrawableRes resId: Int): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inScaled = false }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        } catch (_: Throwable) {
            null
        }
    }

    private fun drawCenteredStaticText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int,
    ) {
        if (text.isBlank()) return
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(3f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
