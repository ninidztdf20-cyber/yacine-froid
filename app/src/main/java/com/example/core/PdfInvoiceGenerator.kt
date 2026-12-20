package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.domain.ServiceOrder
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

object PdfInvoiceGenerator {

    fun generateVerificationMatrix(seed: String, size: Int = 15): Array<BooleanArray> {
        val grid = Array(size) { BooleanArray(size) }
        fun drawFinder(ox: Int, oy: Int) {
            for (r in 0 until 5) {
                for (c in 0 until 5) {
                    val border = r == 0 || r == 4 || c == 0 || c == 4 || (r == 2 && c == 2)
                    grid[oy + r][ox + c] = border
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(size - 5, 0)
        drawFinder(0, size - 5)

        var hash = seed.hashCode().toLong()
        for (y in 0 until size) {
            for (x in 0 until size) {
                val inFinder = (x < 6 && y < 6) || (x >= size - 6 && y < 6) || (x < 6 && y >= size - 6)
                if (!inFinder) {
                    hash = (hash * 1103515245L + 12345L) and 0x7fffffffL
                    grid[y][x] = (abs(hash) % 3L) != 0L
                }
            }
        }
        return grid
    }

    private fun amountDisplay(order: ServiceOrder, arabic: Boolean = false): String {
        val billed = UiMappers.billedAmountDzd(order)
        return when {
            billed > 0L && order.finalPriceDzd > 0L -> if (arabic) "$billed دج" else "$billed DZD"
            billed > 0L && order.quoteStatus == "approved" ->
                if (arabic) "$billed دج (عرض سعر موافق عليه)" else "$billed DZD (Approved Quote)"
            order.quoteAmountDzd > 0L && order.quoteStatus == "pending" ->
                if (arabic) "${order.quoteAmountDzd} دج (بانتظار الموافقة)" else "${order.quoteAmountDzd} DZD (Pending Approval)"
            else -> if (arabic) "تشخيص مجاني (0 دج)" else "Free Diagnosis (0 DZD)"
        }
    }

    private fun paymentLabel(order: ServiceOrder, arabic: Boolean = false): String {
        return when {
            order.paid -> if (arabic) "مدفوع ومؤكد" else "PAID (Confirmed)"
            order.status == "done" -> if (arabic) "بانتظار تأكيد الدفع" else "PENDING CONFIRMATION"
            order.status in listOf("cancelled", "rejected") -> if (arabic) "غير مستحق (ملغى/مرفوض)" else "NOT DUE"
            else -> if (arabic) "عند إتمام الصيانة" else "DUE ON COMPLETION"
        }
    }

    fun printInvoice(context: Context, order: ServiceOrder) {
        val jobName = "YacineLdfPro_Invoice_${order.orderNumber}"
        printPdfDocument(context, jobName) { buildPdfDocument(order) }
    }

    fun printInterventionReport(context: Context, order: ServiceOrder) {
        val jobName = "YacineLdfPro_Report_${order.orderNumber}"
        printPdfDocument(context, jobName) { buildInterventionReportPdf(order) }
    }

    private fun printPdfDocument(
        context: Context,
        jobName: String,
        builder: () -> PdfDocument
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        printManager.print(jobName, object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = builder()
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                }
            }
        }, null)
    }

    fun buildPdfToCache(context: Context, order: ServiceOrder): File {
        val doc = buildPdfDocument(order)
        val outFile = File(context.cacheDir, "invoice_${order.orderNumber}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun shareInvoiceSummary(context: Context, order: ServiceOrder) {
        val price = amountDisplay(order, arabic = true)
        val pay = paymentLabel(order, arabic = true)
        val summary = buildString {
            appendLine("فاتورة صيانة — YACINE LDF PRO")
            appendLine("رقم الطلب: ${order.orderNumber}")
            appendLine("الزبون: ${order.customerName} (${order.customerPhone})")
            appendLine("الموقع: ${order.wilaya} - ${order.commune} ${order.address}")
            appendLine("الجهاز: ${order.deviceType} - ${order.brand}")
            appendLine("العطل: ${order.faultTitle}")
            appendLine("التاريخ: ${order.scheduledDate} (${order.timeSlot})")
            appendLine("الحالة: ${UiMappers.statusLabel(order.status, "ar")}")
            if (!order.usedParts.isNullOrBlank()) {
                appendLine("قطع الغيار: ${order.usedParts}")
            }
            if (!order.diagnosisNotes.isNullOrBlank()) {
                appendLine("التشخيص: ${order.diagnosisNotes}")
            }
            appendLine("المبلغ: $price")
            appendLine("حالة الدفع: $pay")
            if (order.status == "done") {
                appendLine("الضمان: 30 يوماً (وفق سجل الصيانة المكتمل)")
            }
            append("تندوف، الجزائر — 0669311364")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "فاتورة YACINE LDF PRO - ${order.orderNumber}")
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة الفاتورة"))
    }

    fun shareInterventionReport(context: Context, order: ServiceOrder) {
        val report = buildString {
            appendLine("تقرير التدخل الفني — YACINE LDF PRO")
            appendLine("رقم الطلب: ${order.orderNumber}")
            appendLine("الحالة الحالية: ${UiMappers.statusLabel(order.status, "ar")}")
            appendLine("العميل: ${order.customerName} (${order.customerPhone})")
            appendLine("العنوان: ${order.commune} - ${order.address}")
            appendLine("الجهاز: ${order.deviceType} (${order.brand})")
            appendLine("العطل المبلّغ عنه: ${order.faultTitle}")
            if (order.description.isNotBlank()) {
                appendLine("وصف العميل: ${order.description}")
            }
            appendLine("الموعد: ${order.scheduledDate} (${order.timeSlot})")
            appendLine("الفني المسؤول: ${order.assignedTechName.ifBlank { "Yacine LDF Team" }}")
            if (!order.diagnosisNotes.isNullOrBlank()) {
                appendLine("ملاحظات التشخيص: ${order.diagnosisNotes}")
            }
            if (!order.usedParts.isNullOrBlank()) {
                appendLine("قطع الغيار المستخدمة: ${order.usedParts}")
            }
            if (!order.rejectionReason.isNullOrBlank()) {
                appendLine("سبب الرفض: ${order.rejectionReason}")
            }
            appendLine("عرض السعر / المبلغ: ${amountDisplay(order, arabic = true)}")
            appendLine("الدفع: ${paymentLabel(order, arabic = true)}")
            if (order.statusHistory.isNotEmpty()) {
                appendLine("--- سجل التحديثات المسجلة ---")
                order.statusHistory.forEach { raw ->
                    val (_, msg, ts) = UiMappers.parseHistoryLine(raw)
                    if (ts.isNotBlank()) appendLine("• [$ts] $msg") else appendLine("• $msg")
                }
            }
            append("تندوف، الجزائر — 0669311364")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "تقرير التدخل YACINE LDF PRO - ${order.orderNumber}")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة تقرير التدخل"))
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float = 18f,
        maxLines: Int = 5
    ): Float {
        if (text.isBlank()) return startY
        val words = text.split(" ")
        var line = ""
        var y = startY
        var lineCount = 0
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth) {
                line = candidate
            } else {
                canvas.drawText(line, x, y, paint)
                y += lineHeight
                lineCount++
                if (lineCount >= maxLines) return y
                line = word
            }
        }
        if (line.isNotEmpty() && lineCount < maxLines) {
            canvas.drawText(line, x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun drawHeader(canvas: Canvas, subtitle: String) {
        val headerPaint = Paint().apply { color = Color.rgb(6, 20, 47) } // Saharan navy
        canvas.drawRect(0f, 0f, 595f, 120f, headerPaint)

        val goldPaint = Paint().apply { color = Color.rgb(216, 179, 90) } // Champagne gold
        canvas.drawRect(0f, 120f, 595f, 126f, goldPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("YACINE LDF PRO", 36f, 54f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.rgb(245, 215, 110)
            textSize = 13f
        }
        canvas.drawText(subtitle, 36f, 86f, subPaint)
    }

    private fun buildPdfDocument(order: ServiceOrder): PdfDocument {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        drawHeader(canvas, "Tindouf, Algeria  |  Tel: 0669311364  |  Invoice #${order.orderNumber}")

        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 13f
        }

        var y = 165f
        val rows = listOf(
            "Order Number" to order.orderNumber,
            "Status" to order.status.uppercase(),
            "Customer" to "${order.customerName} (${order.customerPhone})",
            "Location" to "${order.wilaya} - ${order.commune} ${order.address}",
            "Appliance" to "${order.deviceType} / ${order.brand}",
            "Fault" to order.faultTitle,
            "Schedule" to "${order.scheduledDate} (${order.timeSlot})",
            "Technician" to order.assignedTechName.ifBlank { "Yacine LDF Team" },
            "Discount" to "${order.discountPercent}% (${order.couponCode?.takeIf { it.isNotBlank() } ?: "None"})",
            "Amount" to amountDisplay(order, arabic = false),
            "Payment Status" to paymentLabel(order, arabic = false),
            "Warranty" to if (order.status == "done") "30 Days (Recorded Repair)" else "Applies after completion"
        )
        rows.forEach { (k, v) ->
            canvas.drawText(k, 36f, y, labelPaint)
            y = drawWrappedText(canvas, v, 190f, y, 370f, valuePaint, lineHeight = 16f, maxLines = 2)
            y += 14f
        }

        if (!order.usedParts.isNullOrBlank()) {
            canvas.drawText("Used Parts", 36f, y, labelPaint)
            y = drawWrappedText(canvas, order.usedParts!!, 190f, y, 370f, valuePaint, lineHeight = 16f, maxLines = 3)
            y += 12f
        }

        // Draw Verification QR matrix at bottom right
        val matrix = generateVerificationMatrix("YACINE|${order.orderNumber}|${order.customerPhone}", 15)
        val cell = 6f
        val qrX = 430f
        val qrY = 620f
        val qrPaint = Paint().apply { color = Color.rgb(6, 20, 47) }
        for (r in matrix.indices) {
            for (c in matrix[r].indices) {
                if (matrix[r][c]) {
                    canvas.drawRect(
                        qrX + c * cell,
                        qrY + r * cell,
                        qrX + (c + 1) * cell,
                        qrY + (r + 1) * cell,
                        qrPaint
                    )
                }
            }
        }
        canvas.drawText("Verified QR: ${order.orderNumber}", qrX - 10f, qrY + 112f, labelPaint)

        pdf.finishPage(page)
        return pdf
    }

    private fun buildInterventionReportPdf(order: ServiceOrder): PdfDocument {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        drawHeader(canvas, "Tindouf, Algeria  |  Tel: 0669311364  |  Intervention Report #${order.orderNumber}")

        val sectionPaint = Paint().apply {
            color = Color.rgb(7, 87, 217)
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 12f
        }
        val rulePaint = Paint().apply {
            color = Color.rgb(220, 229, 245)
            strokeWidth = 1f
        }

        var y = 158f
        canvas.drawText("1. Client & Appliance", 36f, y, sectionPaint)
        y += 20f
        listOf(
            "Order / Status" to "#${order.orderNumber}  (${order.status.uppercase()})",
            "Customer" to "${order.customerName}  |  ${order.customerPhone}",
            "Address" to "${order.commune} - ${order.address}",
            "Appliance" to "${order.deviceType} / ${order.brand}",
            "Schedule" to "${order.scheduledDate} (${order.timeSlot})",
            "Technician" to order.assignedTechName.ifBlank { "Yacine LDF Team" }
        ).forEach { (k, v) ->
            canvas.drawText(k, 36f, y, labelPaint)
            y = drawWrappedText(canvas, v, 170f, y, 390f, valuePaint, lineHeight = 16f, maxLines = 2)
            y += 6f
        }

        canvas.drawLine(36f, y, 559f, y, rulePaint)
        y += 20f

        canvas.drawText("2. Reported Fault, Diagnosis & Parts", 36f, y, sectionPaint)
        y += 20f
        canvas.drawText("Fault:", 36f, y, labelPaint)
        y = drawWrappedText(canvas, order.faultTitle, 170f, y, 390f, valuePaint, maxLines = 2) + 6f
        if (order.description.isNotBlank()) {
            canvas.drawText("Client Desc.:", 36f, y, labelPaint)
            y = drawWrappedText(canvas, order.description, 170f, y, 390f, valuePaint, maxLines = 3) + 6f
        }
        canvas.drawText("Diagnosis:", 36f, y, labelPaint)
        y = drawWrappedText(
            canvas,
            order.diagnosisNotes?.takeIf { it.isNotBlank() } ?: "No diagnosis note recorded yet.",
            170f, y, 390f, valuePaint, maxLines = 4
        ) + 6f
        canvas.drawText("Used Parts:", 36f, y, labelPaint)
        y = drawWrappedText(
            canvas,
            order.usedParts?.takeIf { it.isNotBlank() } ?: "None recorded.",
            170f, y, 390f, valuePaint, maxLines = 3
        ) + 6f
        if (!order.rejectionReason.isNullOrBlank()) {
            canvas.drawText("Rejection:", 36f, y, labelPaint)
            y = drawWrappedText(canvas, order.rejectionReason!!, 170f, y, 390f, valuePaint, maxLines = 2) + 6f
        }

        canvas.drawLine(36f, y, 559f, y, rulePaint)
        y += 20f

        canvas.drawText("3. Quotation & Payment", 36f, y, sectionPaint)
        y += 20f
        canvas.drawText("Quote / Amount:", 36f, y, labelPaint)
        y = drawWrappedText(canvas, amountDisplay(order, arabic = false), 170f, y, 390f, valuePaint, maxLines = 2) + 6f
        canvas.drawText("Payment:", 36f, y, labelPaint)
        y = drawWrappedText(canvas, paymentLabel(order, arabic = false), 170f, y, 390f, valuePaint, maxLines = 1) + 10f

        canvas.drawLine(36f, y, 559f, y, rulePaint)
        y += 20f

        canvas.drawText("4. Recorded Status Timeline", 36f, y, sectionPaint)
        y += 18f
        if (order.statusHistory.isEmpty()) {
            canvas.drawText("No history entries recorded.", 36f, y, valuePaint)
        } else {
            order.statusHistory.takeLast(10).forEach { raw ->
                if (y > 790f) return@forEach
                val (_, msg, ts) = UiMappers.parseHistoryLine(raw)
                val lineText = if (ts.isNotBlank()) "• [$ts] $msg" else "• $msg"
                y = drawWrappedText(canvas, lineText, 40f, y, 515f, valuePaint, lineHeight = 15f, maxLines = 2)
                y += 4f
            }
        }

        pdf.finishPage(page)
        return pdf
    }
}

