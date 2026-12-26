package com.aglamove.desk.util

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.aglamove.desk.data.InstituteState
import com.aglamove.desk.data.Student
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    private fun getExportsDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun exportStudentsCsv(context: Context, students: List<Student>) {
        try {
            val file = File(getExportsDir(context), "AglaMove_Students.csv")
            val sb = StringBuilder()
            sb.append("Student ID,Name,Phone,Shift,Seat No,Status,Fee Paid (INR),Due Date,Notes\n")
            students.forEach { s ->
                val safeNotes = s.notes.replace(",", " ")
                sb.append("${s.id},${s.name},${s.phone},${s.shift},${s.seatNumber ?: ""},${s.status},${s.feePaid},${s.dueDate},$safeNotes\n")
            }
            file.writeText(sb.toString())
            shareFile(context, file, "text/csv", "Export Students (Excel / CSV)")
        } catch (e: Exception) {
            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportStudentsPdf(context: Context, institute: InstituteState, students: List<Student>) {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#0E3B2E")
                textSize = 20f
                typeface = Typeface.DEFAULT_BOLD
            }
            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 11f
            }
            val headerPaint = Paint().apply {
                color = Color.WHITE
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
            }
            val bgPaint = Paint().apply { color = Color.parseColor("#0E3B2E") }

            canvas.drawText(institute.name, 40f, 50f, titlePaint)
            canvas.drawText("Student Directory & Seat Report • ${todayStr()}", 40f, 70f, bodyPaint)

            var y = 100f
            canvas.drawRect(35f, y - 16f, 560f, y + 10f, bgPaint)
            canvas.drawText("ID", 42f, y, headerPaint)
            canvas.drawText("Name", 110f, y, headerPaint)
            canvas.drawText("Shift", 240f, y, headerPaint)
            canvas.drawText("Seat", 340f, y, headerPaint)
            canvas.drawText("Status", 390f, y, headerPaint)
            canvas.drawText("Fee", 465f, y, headerPaint)
            canvas.drawText("Due", 510f, y, headerPaint)
            y += 28f

            students.take(28).forEach { s ->
                canvas.drawText(s.id, 42f, y, bodyPaint)
                canvas.drawText(s.name.take(18), 110f, y, bodyPaint)
                canvas.drawText(s.shift.take(14), 240f, y, bodyPaint)
                canvas.drawText(s.seatNumber?.toString() ?: "-", 340f, y, bodyPaint)
                canvas.drawText(s.status.uppercase(), 390f, y, bodyPaint)
                canvas.drawText("₹${s.feePaid}", 465f, y, bodyPaint)
                canvas.drawText(s.dueDate.take(10), 510f, y, bodyPaint)
                y += 22f
            }

            doc.finishPage(page)
            val file = File(getExportsDir(context), "AglaMove_Students_Report.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            shareFile(context, file, "application/pdf", "Share Student PDF Report")
        } catch (e: Exception) {
            Toast.makeText(context, "PDF failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun generateFeeInvoicePdf(context: Context, institute: InstituteState, student: Student) {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val greenPaint = Paint().apply { color = Color.parseColor("#0E3B2E") }
            val limePaint = Paint().apply { color = Color.parseColor("#C8E695") }
            val borderPaint = Paint().apply {
                color = Color.parseColor("#CBD5D0")
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            val h1 = Paint().apply {
                color = Color.WHITE
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
            }
            val label = Paint().apply { color = Color.GRAY; textSize = 11f }
            val bold = Paint().apply {
                color = Color.parseColor("#08271E")
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
            }
            val sigPaint = Paint().apply {
                color = Color.parseColor("#0E3B2E")
                textSize = 18f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }

            // Header bar
            canvas.drawRect(0f, 0f, 595f, 110f, greenPaint)
            canvas.drawText(institute.name, 40f, 50f, h1)
            canvas.drawText("${institute.type} • ${institute.address}", 40f, 74f, Paint().apply { color = Color.parseColor("#E6F2EC"); textSize = 12f })
            canvas.drawText("FEE RECEIPT / INVOICE", 390f, 50f, Paint().apply { color = Color.parseColor("#C8E695"); textSize = 14f; typeface = Typeface.DEFAULT_BOLD })
            canvas.drawText("Date: ${todayStr()}", 390f, 74f, Paint().apply { color = Color.WHITE; textSize = 11f })

            // Invoice Box
            val box = RectF(40f, 140f, 555f, 340f)
            canvas.drawRoundRect(box, 12f, 12f, borderPaint)

            canvas.drawText("Invoice No: INV-${student.id}-${SimpleDateFormat("MMdd", Locale.getDefault()).format(Date())}", 60f, 175f, bold)
            canvas.drawText("Student ID: ${student.id}", 360f, 175f, bold)

            canvas.drawText("Student Name", 60f, 215f, label)
            canvas.drawText(student.name, 60f, 234f, bold)

            canvas.drawText("Phone", 260f, 215f, label)
            canvas.drawText(student.phone, 260f, 234f, bold)

            canvas.drawText("Seat Number", 430f, 215f, label)
            canvas.drawText(student.seatNumber?.let { "#$it" } ?: "Unassigned", 430f, 234f, bold)

            canvas.drawText("Shift / Plan", 60f, 280f, label)
            canvas.drawText(student.shift, 60f, 299f, bold)

            canvas.drawText("Next Due Date", 260f, 280f, label)
            canvas.drawText(student.dueDate, 260f, 299f, bold)

            canvas.drawText("Amount Paid", 430f, 280f, label)
            canvas.drawText("₹${student.feePaid}", 430f, 301f, Paint().apply { color = Color.parseColor("#0E3B2E"); textSize = 18f; typeface = Typeface.DEFAULT_BOLD })

            // Footer Digital Signature
            canvas.drawLine(360f, 470f, 540f, 470f, borderPaint)
            var drewImg = false
            institute.signatureUri?.let { uriStr ->
                try {
                    context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                        val bmp = BitmapFactory.decodeStream(stream)
                        if (bmp != null) {
                            canvas.drawBitmap(bmp, null, RectF(375f, 415f, 525f, 465f), null)
                            drewImg = true
                        }
                    }
                } catch (_: Exception) { }
            }
            if (!drewImg) {
                canvas.drawText(institute.signatoryName, 365f, 455f, sigPaint)
            }
            canvas.drawText("Authorized Signature (${institute.name})", 360f, 488f, label)

            // Powered by AglaMove
            canvas.drawRect(40f, 520f, 555f, 524f, limePaint)
            canvas.drawText("Generated electronically via AglaMove Desk • ${institute.supportEmail}", 40f, 545f, label)

            doc.finishPage(page)
            val file = File(getExportsDir(context), "Invoice_${student.id}.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            shareFile(context, file, "application/pdf", "Share Fee Invoice PDF")
        } catch (e: Exception) {
            Toast.makeText(context, "Invoice failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun todayStr(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}
