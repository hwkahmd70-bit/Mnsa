package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import android.graphics.BitmapFactory

data class PdfMetadata(
    val fileName: String,
    val pageCount: Int,
)

data class RenderedPdfPage(
    val pageNumber: Int, // 1-indexed
    val bitmap: Bitmap,
    val approxBytes: Int,
)

/**
 * Zero-permission PDF helper operating exclusively on Android SAF (OpenDocument) URIs.
 * Renders small page batches as compact RGB_565/JPEG bitmaps kept well below the 20MB Gemini inline payload limit.
 */
object PdfBatchRenderer {
    private const val MAX_WIDTH_PX = 1024
    private const val JPEG_QUALITY = 78
    private const val MAX_TOTAL_BYTES = 12 * 1024 * 1024 // Safety margin under 20MB limit

    suspend fun inspectPdf(context: Context, uri: Uri): Result<PdfMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = resolveDisplayName(context, uri) ?: "document.pdf"
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: error("تعذر فتح ملف PDF المحدد.")
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val count = renderer.pageCount
                    require(count > 0) { "ملف PDF لا يحتوي على صفحات." }
                    PdfMetadata(fileName = fileName, pageCount = count)
                }
            }
        }
    }

    suspend fun renderPageRange(
        context: Context,
        uri: Uri,
        startPageOneIndexed: Int,
        endPageOneIndexed: Int,
    ): Result<List<RenderedPdfPage>> = withContext(Dispatchers.IO) {
        runCatching {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: error("تعذر قراءة ملف PDF المحدد.")
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val total = renderer.pageCount
                    require(total > 0) { "ملف PDF فارغ." }
                    val start = startPageOneIndexed.coerceIn(1, total)
                    val end = endPageOneIndexed.coerceIn(start, total)
                    val pages = mutableListOf<RenderedPdfPage>()
                    var runningBytes = 0

                    for (pageNum in start..end) {
                        renderer.openPage(pageNum - 1).use { page ->
                            val scale = if (page.width > MAX_WIDTH_PX) {
                                MAX_WIDTH_PX.toFloat() / page.width.toFloat()
                            } else {
                                1.5f.coerceAtMost(MAX_WIDTH_PX.toFloat() / page.width.coerceAtLeast(1))
                            }
                            val targetW = (page.width * scale).toInt().coerceIn(320, MAX_WIDTH_PX)
                            val targetH = (page.height * scale).toInt().coerceIn(320, 1800)

                            val rawBitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(rawBitmap)
                            canvas.drawColor(Color.WHITE)
                            page.render(rawBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            val baos = ByteArrayOutputStream()
                            rawBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
                            val jpegBytes = baos.toByteArray()
                            rawBitmap.recycle()

                            if (runningBytes + jpegBytes.size > MAX_TOTAL_BYTES) {
                                error("حجم الصفحات المختارة كبير جداً. قلل عدد الصفحات في الدفعة الواحدة (مثلاً صفحتان).")
                            }
                            val decoded = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
                                ?: error("تعذر معالجة صورة الصفحة $pageNum.")
                            runningBytes += jpegBytes.size
                            pages.add(RenderedPdfPage(pageNum, decoded, jpegBytes.size))
                        }
                    }
                    pages
                }
            }
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }
}
