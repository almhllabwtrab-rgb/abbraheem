package com.lawfirm.manager.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.lawfirm.manager.data.entity.CourtSession
import com.lawfirm.manager.data.entity.FeePayment
import com.lawfirm.manager.data.entity.LegalCase
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    fun generateAndShareCaseReport(
        context: Context,
        officeName: String,
        currency: String,
        legalCase: LegalCase,
        sessions: List<CourtSession>,
        payments: List<FeePayment>
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.parseColor("#1A237E")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, 595f, 95f, headerPaint)

        val titlePaint = Paint().apply {
            color = Color.parseColor("#C5A059")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val subtitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 13f
            textAlign = Paint.Align.RIGHT
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#1A237E")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            textAlign = Paint.Align.RIGHT
        }

        val rightMargin = 560f
        canvas.drawText(officeName, rightMargin, 42f, titlePaint)
        canvas.drawText("تقرير ملف قضية شامل - صادر إلكترونياً", rightMargin, 70f, subtitlePaint)

        var y = 135f
        canvas.drawText("أولاً: بيانات القضية الأساسية", rightMargin, y, sectionPaint)
        y += 25f
        canvas.drawText("رقم القضية: ${legalCase.caseNumber}  |  النوع: ${legalCase.caseType}", rightMargin, y, bodyPaint)
        y += 22f
        canvas.drawText("المحكمة: ${legalCase.courtName}  |  الدائرة: ${legalCase.circuit}", rightMargin, y, bodyPaint)
        y += 22f
        canvas.drawText("الموكل: ${legalCase.clientName} (${legalCase.clientRole})", rightMargin, y, bodyPaint)
        y += 22f
        canvas.drawText("الخصم: ${legalCase.opponentName}  |  الحالة: ${legalCase.status}", rightMargin, y, bodyPaint)

        y += 38f
        val paid = payments.sumOf { it.amount }
        val remaining = (legalCase.totalFees - paid).coerceAtLeast(0.0)
        canvas.drawText("ثانياً: الموقف المالي والأتعاب", rightMargin, y, sectionPaint)
        y += 25f
        canvas.drawText(
            "إجمالي الأتعاب: ${legalCase.totalFees} $currency  |  المدفوع: $paid $currency  |  المتبقي: $remaining $currency",
            rightMargin,
            y,
            bodyPaint
        )

        y += 38f
        canvas.drawText("ثالثاً: سجل الجلسات القضائية (${sessions.size} جلسات)", rightMargin, y, sectionPaint)
        y += 25f

        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale("ar"))
        for (session in sessions.take(10)) {
            if (y > 780f) break
            val dateStr = sdf.format(Date(session.sessionDateMillis))
            canvas.drawText("• تاريخ الجلسة: $dateStr", rightMargin, y, bodyPaint)
            y += 18f
            canvas.drawText("  ما تم في الجلسة: ${session.whatHappened.take(65)}", rightMargin, y, bodyPaint)
            y += 18f
            canvas.drawText("  المطلوب للقادمة: ${session.requiredForNext.take(65)}", rightMargin, y, bodyPaint)
            y += 26f
        }

        pdfDocument.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "Case_${legalCase.caseNumber.replace("/", "_")}.pdf")
        FileOutputStream(outFile).use { pdfDocument.writeTo(it) }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة أو طباعة تقرير القضية"))
    }
}
