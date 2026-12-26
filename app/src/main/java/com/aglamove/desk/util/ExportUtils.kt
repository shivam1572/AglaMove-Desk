package com.aglamove.desk.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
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
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.aglamove.desk.data.FeeReceipt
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

    private fun savePdfToDownloads(context: Context, fileName: String, doc: PdfDocument): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AglaMoveDesk")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        doc.writeTo(out)
                    }
                    true
                } else false
            } else {
                val dir = File(getExportsDir(context), "receipts")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { doc.writeTo(it) }
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun sendLocalNoticeNotification(context: Context, title: String, message: String) {
        try {
            val channelId = "aglamove_notices"
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ch = NotificationChannel(
                    channelId,
                    "Notices & Announcements",
                    NotificationManager.IMPORTANCE_HIGH
                )
                mgr.createNotificationChannel(ch)
            }
            val notif = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            mgr.notify(System.currentTimeMillis().toInt(), notif)
        } catch (_: Exception) { }
    }

    fun exportStudentsCsv(context: Context, students: List<Student>) {
        try {
            val file = File(getExportsDir(context), "AglaMove_Students.csv")
            val sb = StringBuilder()
            sb.append("Student ID,Name,Phone,Email,Shift,Seat No,Status,Monthly Fee,Fee Paid (INR),Joined Date,Due Date,Notes\n")
            students.forEach { s ->
                val safeNotes = s.notes.replace(",", " ")
                sb.append("${s.id},${s.name},${s.phone},${s.email},${s.shift},${s.seatNumber ?: ""},${s.status},${s.monthlyFee},${s.feePaid},${s.joinedDate},${s.dueDate},$safeNotes\n")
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
            val bodyPaint = Paint().apply { color = Color.DKGRAY; textSize = 11f }
            val headerPaint = Paint().apply { color = Color.WHITE; textSize = 11f; typeface = Typeface.DEFAULT_BOLD }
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
            canvas.drawText("Paid", 465f, y, headerPaint)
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
            val saved = savePdfToDownloads(context, "AglaMove_Students_Report_${todayStr()}.pdf", doc)
            val cacheFile = File(getExportsDir(context), "AglaMove_Students_Report.pdf")
            FileOutputStream(cacheFile).use { doc.writeTo(it) }
            doc.close()
            Toast.makeText(
                context,
                if (saved) "Saved to Downloads/AglaMoveDesk" else "Exported PDF",
                Toast.LENGTH_LONG
            ).show()
            shareFile(context, cacheFile, "application/pdf", "Share Student PDF Report")
        } catch (e: Exception) {
            Toast.makeText(context, "PDF failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun downloadReceiptPdf(
        context: Context,
        institute: InstituteState,
        receipt: FeeReceipt,
        shareAfter: Boolean = false
    ) {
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
            val h1 = Paint().apply { color = Color.WHITE; textSize = 22f; typeface = Typeface.DEFAULT_BOLD }
            val label = Paint().apply { color = Color.GRAY; textSize = 11f }
            val bold = Paint().apply { color = Color.parseColor("#08271E"); textSize = 13f; typeface = Typeface.DEFAULT_BOLD }
            val sigPaint = Paint().apply {
                color = Color.parseColor("#0E3B2E")
                textSize = 18f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }

            canvas.drawRect(0f, 0f, 595f, 110f, greenPaint)
            canvas.drawText(institute.name, 40f, 50f, h1)
            canvas.drawText("${institute.type} • ${institute.address}", 40f, 74f, Paint().apply { color = Color.parseColor("#E6F2EC"); textSize = 12f })
            canvas.drawText("FEE RECEIPT", 400f, 50f, Paint().apply { color = Color.parseColor("#C8E695"); textSize = 16f; typeface = Typeface.DEFAULT_BOLD })
            canvas.drawText("Paid: ${receipt.paidDate}", 400f, 74f, Paint().apply { color = Color.WHITE; textSize = 11f })

            val box = RectF(40f, 140f, 555f, 360f)
            canvas.drawRoundRect(box, 12f, 12f, borderPaint)

            canvas.drawText("Receipt No: ${receipt.receiptId}", 60f, 175f, bold)
            canvas.drawText("Student ID: ${receipt.studentId}", 360f, 175f, bold)

            canvas.drawText("Student Name", 60f, 215f, label)
            canvas.drawText(receipt.studentName, 60f, 234f, bold)

            canvas.drawText("Fee Month (Advance)", 260f, 215f, label)
            canvas.drawText(receipt.feeMonth, 260f, 234f, bold)

            canvas.drawText("Seat Number", 430f, 215f, label)
            canvas.drawText(receipt.seatNumber?.let { "#$it" } ?: "Unassigned", 430f, 234f, bold)

            canvas.drawText("Shift / Plan", 60f, 280f, label)
            canvas.drawText(receipt.shift, 60f, 299f, bold)

            canvas.drawText("Valid Till", 260f, 280f, label)
            canvas.drawText(receipt.validTill, 260f, 299f, bold)

            canvas.drawText("Amount Paid", 430f, 280f, label)
            canvas.drawText("₹${receipt.amountPaid}", 430f, 301f, Paint().apply { color = Color.parseColor("#0E3B2E"); textSize = 18f; typeface = Typeface.DEFAULT_BOLD })

            canvas.drawText("Payment Mode: ${receipt.paymentMode}", 60f, 338f, label)

            // Digital Signature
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

            canvas.drawRect(40f, 520f, 555f, 524f, limePaint)
            canvas.drawText("Generated electronically via AglaMove Desk • ${institute.supportEmail}", 40f, 545f, label)

            doc.finishPage(page)
            val fileName = "${receipt.receiptId}_${receipt.studentId}.pdf"
            val saved = savePdfToDownloads(context, fileName, doc)
            val cacheFile = File(getExportsDir(context), fileName)
            FileOutputStream(cacheFile).use { doc.writeTo(it) }
            doc.close()

            Toast.makeText(
                context,
                if (saved) "Receipt downloaded to Downloads/AglaMoveDesk/$fileName" else "Receipt saved!",
                Toast.LENGTH_LONG
            ).show()
            if (shareAfter) {
                shareFile(context, cacheFile, "application/pdf", "Share Fee Receipt PDF")
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Receipt failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun generateFeeInvoicePdf(context: Context, institute: InstituteState, student: Student) {
        val receipt = FeeReceipt(
            receiptId = "REC-${student.id}-${SimpleDateFormat("MMdd", Locale.getDefault()).format(Date())}",
            studentId = student.id,
            studentName = student.name,
            feeMonth = student.feeMonth,
            amountPaid = student.feePaid,
            paidDate = todayStr(),
            validTill = student.dueDate,
            shift = student.shift,
            seatNumber = student.seatNumber
        )
        downloadReceiptPdf(context, institute, receipt, shareAfter = false)
    }

    fun todayStr(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}
