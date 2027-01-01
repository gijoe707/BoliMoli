package com.openpaperlabs.bolimoli.feature.parent

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.print.WorksheetPlan
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

// A4 in PDF points
private const val WIDTH = 595
private const val HEIGHT = 842
private const val MARGIN = 40f

/** Makes the printed pages. The phone's own fonts shape every script, so nothing is bundled for this. */
object PrintablePdf {

    private fun paint(size: Float, shade: Int = Color.BLACK) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        color = shade
        textAlign = Paint.Align.CENTER
    }

    private fun line(shade: Int = Color.GRAY, dashed: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
        color = shade
        if (dashed) pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
    }

    /** [text] centred in a box, made smaller until it fits. */
    private fun Canvas.fitted(text: String, cx: Float, cy: Float, width: Float, paint: Paint) {
        val size = paint.textSize
        while (paint.measureText(text) > width && paint.textSize > 8f) paint.textSize -= 1f
        drawText(text, cx, cy - (paint.ascent() + paint.descent()) / 2, paint)
        paint.textSize = size
    }

    private fun PdfDocument.page(number: Int, title: String, draw: Canvas.() -> Unit) {
        val page = startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, number).create())
        page.canvas.fitted(title, WIDTH / 2f, 56f, WIDTH - 2 * MARGIN, paint(20f))
        page.canvas.draw()
        page.canvas.fitted("BoliMoli", WIDTH / 2f, HEIGHT - 24f, 200f, paint(10f, Color.GRAY))
        finishPage(page)
    }

    private fun Canvas.grid(columns: Int, rows: Int, top: Float, height: Float, paint: Paint, cell: (Int, Float, Float, Float, Float) -> Unit) {
        val w = (WIDTH - 2 * MARGIN) / columns
        val h = height / rows
        for (r in 0 until rows) for (c in 0 until columns) {
            val x = MARGIN + c * w
            val y = top + r * h
            drawRect(x, y, x + w, y + h, paint)
            cell(r * columns + c, x + w / 2, y + h / 2, w, h)
        }
    }

    /** Tracing, cut-out cards, find-and-circle and a bingo mat. */
    fun worksheets(context: Context, letters: List<String>, alphabet: List<String>): File {
        val doc = PdfDocument()
        val name = context.getString(R.string.ui_sheet_name)
        doc.page(1, context.getString(R.string.ui_sheet_trace)) {
            fitted(name, WIDTH / 2f, 84f, WIDTH - 2 * MARGIN, paint(12f))
            val rowHeight = 108f
            letters.forEachIndexed { row, letter ->
                val y = 104f + row * rowHeight
                drawPath(Path().apply { moveTo(MARGIN, y + 92f); lineTo(WIDTH - MARGIN, y + 92f) }, line(dashed = true))
                // The first is solid to look at; the rest are faint, to write over
                for (i in 0 until 5) {
                    fitted(letter, MARGIN + 52f + i * 103f, y + 48f, 90f, paint(64f, if (i == 0) Color.BLACK else Color.LTGRAY))
                }
            }
        }
        doc.page(2, context.getString(R.string.ui_sheet_cards)) {
            grid(2, 3, 90f, 700f, line(dashed = true)) { i, cx, cy, w, _ ->
                letters.getOrNull(i)?.let { fitted(it, cx, cy, w - 20f, paint(110f)) }
            }
        }
        val target = letters.first()
        doc.page(3, context.getString(R.string.ui_sheet_find, target)) {
            val found = WorksheetPlan.findGrid(target, alphabet, target.hashCode())
            grid(WorksheetPlan.GRID_COLUMNS, WorksheetPlan.GRID_ROWS, 90f, 700f, line(Color.LTGRAY)) { i, cx, cy, w, _ ->
                fitted(found[i], cx, cy, w - 10f, paint(34f))
            }
        }
        doc.page(4, context.getString(R.string.ui_sheet_bingo)) {
            val squares = List(16) { letters[it % letters.size] }.shuffled(java.util.Random(letters.hashCode().toLong()))
            grid(4, 4, 160f, WIDTH - 2 * MARGIN, line()) { i, cx, cy, w, _ -> fitted(squares[i], cx, cy, w - 16f, paint(52f)) }
        }
        return save(context, doc, "boli-practice.pdf")
    }

    /** Four housie tickets a page, three letters across, to cut apart. */
    fun tickets(context: Context, title: String, tickets: List<List<String>>): File {
        val doc = PdfDocument()
        tickets.chunked(4).forEachIndexed { number, page ->
            doc.page(number + 1, title) {
                page.forEachIndexed { n, letters ->
                    val top = 96f + n * 176f
                    grid(3, 3, top, 156f, line()) { i, cx, cy, w, _ ->
                        letters.getOrNull(i)?.let { fitted(it, cx, cy, w - 16f, paint(32f)) }
                    }
                }
            }
        }
        return save(context, doc, "boli-housie.pdf")
    }

    fun certificate(context: Context, childName: String, learned: Int, languageName: String, date: String): File {
        val doc = PdfDocument()
        doc.page(1, "") {
            drawRect(20f, 20f, WIDTH - 20f, HEIGHT - 20f, line(Color.rgb(91, 63, 214)).apply { strokeWidth = 6f })
            drawRect(34f, 34f, WIDTH - 34f, HEIGHT - 34f, line(Color.rgb(255, 197, 49)).apply { strokeWidth = 2f })
            val width = WIDTH - 2 * MARGIN - 40f
            fitted(context.getString(R.string.ui_cert_title), WIDTH / 2f, 200f, width, paint(40f, Color.rgb(91, 63, 214)))
            fitted(childName, WIDTH / 2f, 320f, width, paint(48f))
            fitted(context.getString(R.string.ui_cert_body, learned), WIDTH / 2f, 400f, width, paint(22f))
            fitted(languageName, WIDTH / 2f, 450f, width, paint(28f))
            fitted("★ ★ ★", WIDTH / 2f, 540f, width, paint(40f, Color.rgb(255, 197, 49)))
            fitted(date, WIDTH / 2f, 660f, width, paint(16f, Color.GRAY))
        }
        return save(context, doc, "boli-certificate.pdf")
    }

    private fun save(context: Context, doc: PdfDocument, name: String): File {
        val folder = File(context.cacheDir, "printables").apply { mkdirs() }
        val file = File(folder, name)
        try {
            file.outputStream().use { doc.writeTo(it) }
        } finally {
            doc.close()
        }
        return file
    }

    /** The system's print screen, which can also save the pages as a PDF. */
    fun print(context: Context, file: File) {
        val manager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        manager.print(file.nameWithoutExtension, FileAdapter(file), null)
    }

    /** False when no app on the phone can take a PDF. */
    fun share(context: Context, file: File): Boolean {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType("application/pdf")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return try {
            context.startActivity(Intent.createChooser(send, null))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private class FileAdapter(private val file: File) : PrintDocumentAdapter() {
        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancel: CancellationSignal,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancel.isCanceled) return callback.onLayoutCancelled()
            val info = PrintDocumentInfo.Builder(file.name).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancel: CancellationSignal,
            callback: WriteResultCallback
        ) {
            try {
                file.inputStream().use { input -> FileOutputStream(destination.fileDescriptor).use { input.copyTo(it) } }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: IOException) {
                callback.onWriteFailed(e.message)
            }
        }
    }
}
