package com.plh.englishspeakingpractice.data.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.plh.englishspeakingpractice.data.model.PracticeSession
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PracticeHistoryPdfExporter {
    fun export(context: Context, sessions: List<PracticeSession>): Result<String> = runCatching {
        require(sessions.isNotEmpty()) { "There is no history to export yet." }

        val document = PdfDocument()
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 11f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
        }
        val dividerPaint = Paint().apply {
            strokeWidth = 1f
        }

        val pageWidth = 595
        val pageHeight = 842
        val margin = 40
        val contentWidth = pageWidth - (margin * 2)
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = margin.toFloat()

        fun newPage() {
            document.finishPage(page)
            pageNumber += 1
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = document.startPage(pageInfo)
            canvas = page.canvas
            y = margin.toFloat()
        }

        fun ensureSpace(height: Float) {
            if (y + height > pageHeight - margin) {
                newPage()
            }
        }

        fun drawWrapped(text: String, paint: Paint, extraSpacing: Float = 6f) {
            val lineHeight = paint.textSize + extraSpacing
            val paragraphs = text.split("\n")

            paragraphs.forEach { paragraph ->
                val words = paragraph.split(Regex("\\s+")).filter { it.isNotBlank() }
                val lineBuilder = StringBuilder()

                if (words.isEmpty()) {
                    ensureSpace(lineHeight)
                    y += lineHeight
                } else {
                    for (word in words) {
                        val candidate = if (lineBuilder.isEmpty()) word else "${lineBuilder} $word"
                        if (paint.measureText(candidate) > contentWidth && lineBuilder.isNotEmpty()) {
                            ensureSpace(lineHeight)
                            canvas.drawText(lineBuilder.toString(), margin.toFloat(), y, paint)
                            y += lineHeight
                            lineBuilder.clear()
                            lineBuilder.append(word)
                        } else {
                            if (lineBuilder.isNotEmpty()) lineBuilder.append(' ')
                            lineBuilder.append(word)
                        }
                    }

                    if (lineBuilder.isNotEmpty()) {
                        ensureSpace(lineHeight)
                        canvas.drawText(lineBuilder.toString(), margin.toFloat(), y, paint)
                        y += lineHeight
                    }
                }
            }
        }

        canvas.drawText("English Speaking Practice History", margin.toFloat(), y, titlePaint)
        y += 28f
        drawWrapped("Exported on ${formatter.format(Date())}", mutedPaint)
        y += 6f

        sessions.forEachIndexed { index, session ->
            ensureSpace(120f)
            if (index > 0) {
                canvas.drawLine(margin.toFloat(), y, (pageWidth - margin).toFloat(), y, dividerPaint)
                y += 16f
            }

            canvas.drawText(session.topic, margin.toFloat(), y, headingPaint)
            y += 20f
            drawWrapped(
                "Level: ${session.level.name} | Format: ${session.format.name} | Mode: ${session.mode.name} | Participants: ${session.participantCount}",
                mutedPaint
            )
            drawWrapped("Saved: ${formatter.format(Date(session.createdAt))}", mutedPaint)
            y += 4f
            drawWrapped(session.promptText, bodyPaint)
            y += 8f
        }

        document.finishPage(page)

        val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val fileName = "english-speaking-history-$timestamp.pdf"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Unable to create the PDF file.")
            resolver.openOutputStream(uri)?.use { output ->
                document.writeTo(output)
            } ?: error("Unable to write the PDF file.")
            document.close()
            "Saved to Downloads/$fileName"
        } else {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: context.filesDir
            val file = File(directory, fileName)
            FileOutputStream(file).use { output ->
                document.writeTo(output)
            }
            document.close()
            "Saved to ${file.absolutePath}"
        }
    }
}
