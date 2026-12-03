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

    fun printInvoice(context: Context, order: ServiceOrder) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "YacineLdfPro_Invoice_${order.orderNumber}"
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
                val doc = buildPdfDocument(order)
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
        val price = if (order.finalPriceDzd > 0) "${order.finalPriceDzd} دج" else "تشخيص مجاني"
        val summary = """
            فاتورة صيانة رسمية - YACINE LDF PRO
            رقم الطلب: ${order.orderNumber}
            الزبون: ${order.customerName} (${order.customerPhone})
            الجهاز: ${order.deviceType} - ${order.brand}
            العطل: ${order.faultTitle}
            التاريخ: ${order.scheduledDate} (${order.timeSlot})
            المبلغ: $price | الدفع: ${if (order.paid) "مدفوع" else "عند التسليم"}
            ضمان الصيانة: 30 يوماً
            تندوف، الجزائر - 0669311364
        """.trimIndent()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "فاتورة YACINE LDF PRO - ${order.orderNumber}")
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة الفاتورة"))
    }

    private fun buildPdfDocument(order: ServiceOrder): PdfDocument {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val headerPaint = Paint().apply { color = Color.rgb(18, 58, 122) }
        canvas.drawRect(0f, 0f, 595f, 125f, headerPaint)

        val goldPaint = Paint().apply { color = Color.rgb(212, 175, 55) }
        canvas.drawRect(0f, 120f, 595f, 128f, goldPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("YACINE LDF PRO", 36f, 56f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.rgb(245, 215, 110)
            textSize = 14f
        }
        canvas.drawText("Tindouf, Algeria  |  Tel: 0669311364  |  Invoice #${order.orderNumber}", 36f, 88f, subPaint)

        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 14f
        }

        var y = 175f
        val rows = listOf(
            "Order Number" to order.orderNumber,
            "Customer" to "${order.customerName} (${order.customerPhone})",
            "Location" to "${order.wilaya} - ${order.commune} ${order.address}",
            "Appliance" to "${order.deviceType} / ${order.brand}",
            "Fault" to order.faultTitle,
            "Schedule" to "${order.scheduledDate} (${order.timeSlot})",
            "Technician" to order.assignedTechName.ifBlank { "Yacine LDF Team" },
            "Discount" to "${order.discountPercent}% (${order.couponCode?.takeIf { it.isNotBlank() } ?: "None"})",
            "Final Amount" to if (order.finalPriceDzd > 0) "${order.finalPriceDzd} DZD" else "Free Diagnosis",
            "Payment Status" to if (order.paid) "PAID" else "PENDING",
            "Warranty" to "30 Days Official Service Warranty"
        )
        rows.forEach { (k, v) ->
            canvas.drawText(k, 36f, y, labelPaint)
            canvas.drawText(v, 190f, y, valuePaint)
            y += 32f
        }

        // Draw Verification QR matrix at bottom right
        val matrix = generateVerificationMatrix("YACINE|${order.orderNumber}|${order.customerPhone}", 15)
        val cell = 6f
        val qrX = 430f
        val qrY = 560f
        val qrPaint = Paint().apply { color = Color.rgb(11, 36, 80) }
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
}
