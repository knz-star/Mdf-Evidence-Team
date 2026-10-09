package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import com.example.data.entity.Link
import com.example.data.entity.Task
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // Standard A4 width in points
    private const val PAGE_HEIGHT = 842 // Standard A4 height in points
    private const val MARGIN_X = 40f
    private const val MARGIN_TOP = 40f
    private const val MARGIN_BOTTOM = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)

    data class ReportMetadata(
        val userName: String = "Operator / Analyst",
        val userId: String = "USR-01",
        val platform: String = "All Platforms",
        val batchName: String,
        val batchId: Long,
        val exportTimestamp: Long = System.currentTimeMillis()
    )

    fun generatePdfReport(
        context: Context,
        task: Task,
        links: List<Link>,
        outputFile: File,
        customUserName: String? = null
    ): Boolean {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateOnlyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val exportDateStr = dateFormat.format(Date())

        val workingCount = links.count { it.status == "WORKING" }
        val failedCount = links.count { it.status == "NOT_WORKING" }
        val pendingCount = links.count { it.status == "PENDING" || it.status == "OPENED" }
        val totalCount = links.size
        val completedCount = workingCount + failedCount
        val workingPercent = if (totalCount > 0) (workingCount * 100) / totalCount else 0
        val failedPercent = if (totalCount > 0) (failedCount * 100) / totalCount else 0

        // Extract distinct platforms or fallback
        val platforms = links.map { it.platform }.distinct().filter { it.isNotBlank() }
        val platformStr = if (platforms.isEmpty()) "Multi-Platform" else platforms.joinToString(", ")

        val prefs = context.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE)
        val savedUserName = prefs.getString("operator_name", null)
        val userName = customUserName ?: savedUserName ?: "Analyst 01"

        val metadata = ReportMetadata(
            userName = userName,
            userId = "ANL-${String.format("%04d", task.id)}",
            platform = platformStr,
            batchName = task.taskName,
            batchId = task.id,
            exportTimestamp = System.currentTimeMillis()
        )

        val pdfDocument = PdfDocument()

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 24, 30)
            textSize = 10f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.5f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = Color.rgb(226, 232, 240)
        }

        var currentPageNumber = 1
        var currentPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
        var currentPage = pdfDocument.startPage(currentPageInfo)
        var canvas = currentPage.canvas

        var cursorY = MARGIN_TOP

        // Helper to draw Header & User info on Page 1
        fun drawHeaderAndSummary() {
            // Top Accent Bar
            fillPaint.color = Color.rgb(15, 23, 42) // Dark Navy
            canvas.drawRect(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 44f, fillPaint)

            // Header Title
            boldPaint.color = Color.WHITE
            boldPaint.textSize = 14f
            canvas.drawText("Al Mudafioon — Evidence Panel", MARGIN_X + 14f, cursorY + 22f, boldPaint)

            subPaint.color = Color.rgb(203, 213, 225)
            subPaint.textSize = 8.5f
            canvas.drawText("Export / Processing Report", MARGIN_X + 14f, cursorY + 35f, subPaint)

            // Right-aligned Date
            val dateLabel = "Date: $exportDateStr"
            val dateWidth = boldPaint.measureText(dateLabel)
            boldPaint.textSize = 9f
            canvas.drawText(dateLabel, MARGIN_X + CONTENT_WIDTH - dateWidth - 14f, cursorY + 26f, boldPaint)

            cursorY += 54f

            // User & Batch Information Card
            fillPaint.color = Color.rgb(248, 250, 252)
            val infoCardRect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 68f)
            canvas.drawRoundRect(infoCardRect, 6f, 6f, fillPaint)
            strokePaint.color = Color.rgb(226, 232, 240)
            canvas.drawRoundRect(infoCardRect, 6f, 6f, strokePaint)

            val col1X = MARGIN_X + 14f
            val col2X = MARGIN_X + 190f
            val col3X = MARGIN_X + 360f

            // Row 1
            drawLabelValue(canvas, "User Name:", metadata.userName, col1X, cursorY + 18f, boldPaint, textPaint)
            drawLabelValue(canvas, "User ID / Ref:", metadata.userId, col2X, cursorY + 18f, boldPaint, textPaint)
            drawLabelValue(canvas, "Export Date:", dateOnlyFormat.format(Date(metadata.exportTimestamp)), col3X, cursorY + 18f, boldPaint, textPaint)

            // Row 2
            drawLabelValue(canvas, "Batch / Package:", metadata.batchName, col1X, cursorY + 42f, boldPaint, textPaint)
            drawLabelValue(canvas, "Batch ID:", "#${metadata.batchId}", col2X, cursorY + 42f, boldPaint, textPaint)
            drawLabelValue(canvas, "Platform(s):", metadata.platform, col3X, cursorY + 42f, boldPaint, textPaint)

            cursorY += 78f

            // Summary Statistics Box
            fillPaint.color = Color.rgb(241, 245, 249)
            val summaryCardRect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 62f)
            canvas.drawRoundRect(summaryCardRect, 6f, 6f, fillPaint)
            canvas.drawRoundRect(summaryCardRect, 6f, 6f, strokePaint)

            boldPaint.color = Color.rgb(30, 41, 59)
            boldPaint.textSize = 10f
            canvas.drawText("EXECUTIVE SUMMARY", MARGIN_X + 14f, cursorY + 18f, boldPaint)

            // Stats columns
            val statWidth = CONTENT_WIDTH / 5f
            drawStatBlock(canvas, "Total Links", "$totalCount", MARGIN_X + 14f, cursorY + 32f, Color.rgb(15, 23, 42))
            drawStatBlock(canvas, "Working", "$workingCount ($workingPercent%)", MARGIN_X + statWidth + 8f, cursorY + 32f, Color.rgb(22, 101, 52))
            drawStatBlock(canvas, "Failed", "$failedCount ($failedPercent%)", MARGIN_X + (statWidth * 2) + 8f, cursorY + 32f, Color.rgb(185, 28, 28))
            drawStatBlock(canvas, "Completed", "$completedCount", MARGIN_X + (statWidth * 3) + 8f, cursorY + 32f, Color.rgb(3, 105, 161))
            drawStatBlock(canvas, "Remaining", "$pendingCount", MARGIN_X + (statWidth * 4) + 8f, cursorY + 32f, Color.rgb(100, 116, 139))

            cursorY += 74f

            // Section Header: Detailed Results
            boldPaint.color = Color.rgb(15, 23, 42)
            boldPaint.textSize = 11f
            canvas.drawText("DETAILED RESULTS & VERIFICATION LOG", MARGIN_X, cursorY + 12f, boldPaint)

            subPaint.color = Color.rgb(100, 116, 139)
            subPaint.textSize = 8.5f
            canvas.drawText("Showing all items processed with status, reasons, and timestamps", MARGIN_X, cursorY + 24f, subPaint)

            cursorY += 32f

            // Table Header Bar
            fillPaint.color = Color.rgb(226, 232, 240)
            canvas.drawRect(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 20f, fillPaint)

            boldPaint.color = Color.rgb(51, 65, 85)
            boldPaint.textSize = 8f
            canvas.drawText("#", MARGIN_X + 6f, cursorY + 13f, boldPaint)
            canvas.drawText("ID / PLATFORM", MARGIN_X + 24f, cursorY + 13f, boldPaint)
            canvas.drawText("LINK URL", MARGIN_X + 110f, cursorY + 13f, boldPaint)
            canvas.drawText("STATUS", MARGIN_X + 310f, cursorY + 13f, boldPaint)
            canvas.drawText("REASON / EXPLANATION", MARGIN_X + 380f, cursorY + 13f, boldPaint)

            cursorY += 22f
        }

        fun drawPageFooter(pageNum: Int) {
            val footerY = PAGE_HEIGHT - 22f
            strokePaint.color = Color.rgb(226, 232, 240)
            canvas.drawLine(MARGIN_X, footerY - 8f, MARGIN_X + CONTENT_WIDTH, footerY - 8f, strokePaint)

            subPaint.color = Color.rgb(148, 163, 184)
            subPaint.textSize = 7.5f
            canvas.drawText("Al Mudafioon — Evidence & Verification Report | Confidential", MARGIN_X, footerY, subPaint)

            val pageLabel = "Page $pageNum"
            val pageLabelWidth = subPaint.measureText(pageLabel)
            canvas.drawText(pageLabel, MARGIN_X + CONTENT_WIDTH - pageLabelWidth, footerY, subPaint)
        }

        // Draw initial page header
        drawHeaderAndSummary()

        // Iterate through links and draw rows
        val rowHeight = 36f

        links.forEachIndexed { index, link ->
            // Check page overflow
            if (cursorY + rowHeight > PAGE_HEIGHT - MARGIN_BOTTOM - 20f) {
                drawPageFooter(currentPageNumber)
                pdfDocument.finishPage(currentPage)

                currentPageNumber++
                currentPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
                currentPage = pdfDocument.startPage(currentPageInfo)
                canvas = currentPage.canvas
                cursorY = MARGIN_TOP

                // Continued Page Mini Header
                fillPaint.color = Color.rgb(15, 23, 42)
                canvas.drawRect(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 24f, fillPaint)

                boldPaint.color = Color.WHITE
                boldPaint.textSize = 9.5f
                canvas.drawText("Al Mudafioon — Report (Continued)", MARGIN_X + 10f, cursorY + 16f, boldPaint)

                val contDate = "Batch: ${task.taskName}"
                val contDateWidth = boldPaint.measureText(contDate)
                canvas.drawText(contDate, MARGIN_X + CONTENT_WIDTH - contDateWidth - 10f, cursorY + 16f, boldPaint)

                cursorY += 32f

                // Table Header Bar on new page
                fillPaint.color = Color.rgb(226, 232, 240)
                canvas.drawRect(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 18f, fillPaint)

                boldPaint.color = Color.rgb(51, 65, 85)
                boldPaint.textSize = 8f
                canvas.drawText("#", MARGIN_X + 6f, cursorY + 12f, boldPaint)
                canvas.drawText("ID / PLATFORM", MARGIN_X + 24f, cursorY + 12f, boldPaint)
                canvas.drawText("LINK URL", MARGIN_X + 110f, cursorY + 12f, boldPaint)
                canvas.drawText("STATUS", MARGIN_X + 310f, cursorY + 12f, boldPaint)
                canvas.drawText("REASON / EXPLANATION", MARGIN_X + 380f, cursorY + 12f, boldPaint)

                cursorY += 20f
            }

            // Alternating Row Background
            if (index % 2 == 1) {
                fillPaint.color = Color.rgb(248, 250, 252)
                canvas.drawRect(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + rowHeight, fillPaint)
            }

            // Bottom border
            strokePaint.color = Color.rgb(241, 245, 249)
            canvas.drawLine(MARGIN_X, cursorY + rowHeight, MARGIN_X + CONTENT_WIDTH, cursorY + rowHeight, strokePaint)

            // Index
            subPaint.color = Color.rgb(100, 116, 139)
            subPaint.textSize = 8f
            canvas.drawText("${index + 1}", MARGIN_X + 6f, cursorY + 16f, subPaint)

            // ID & Platform
            boldPaint.color = Color.rgb(30, 41, 59)
            boldPaint.textSize = 8f
            canvas.drawText(link.mdfId, MARGIN_X + 24f, cursorY + 14f, boldPaint)

            subPaint.textSize = 7f
            canvas.drawText(link.platform.take(12), MARGIN_X + 24f, cursorY + 25f, subPaint)

            // Link URL (truncated safely if too long)
            val displayUrl = if (link.url.length > 46) link.url.take(43) + "..." else link.url
            textPaint.color = Color.rgb(30, 41, 59)
            textPaint.textSize = 7.5f
            canvas.drawText(displayUrl, MARGIN_X + 110f, cursorY + 14f, textPaint)

            val timeStr = link.completionDate?.let { dateFormat.format(Date(it)) } ?: "Pending"
            subPaint.textSize = 6.8f
            canvas.drawText("Logged: $timeStr", MARGIN_X + 110f, cursorY + 25f, subPaint)

            // Status Badge
            val status = link.status
            val isWorking = status == "WORKING"
            val isFailed = status == "NOT_WORKING"

            val badgeColor = when {
                isWorking -> Color.rgb(220, 252, 231) // light green
                isFailed -> Color.rgb(254, 226, 226) // light red
                else -> Color.rgb(241, 245, 249) // grey
            }
            val badgeTextColor = when {
                isWorking -> Color.rgb(22, 101, 52)
                isFailed -> Color.rgb(185, 28, 28)
                else -> Color.rgb(71, 85, 105)
            }
            val statusLabel = when {
                isWorking -> "WORKING"
                isFailed -> "FAILED"
                else -> "PENDING"
            }

            fillPaint.color = badgeColor
            val badgeRect = RectF(MARGIN_X + 308f, cursorY + 6f, MARGIN_X + 368f, cursorY + 22f)
            canvas.drawRoundRect(badgeRect, 4f, 4f, fillPaint)

            boldPaint.color = badgeTextColor
            boldPaint.textSize = 7.5f
            canvas.drawText(statusLabel, MARGIN_X + 314f, cursorY + 17f, boldPaint)

            // Reason / Explanation
            val rawReason = link.displayReason ?: if (isWorking) "Link verified working" else if (isFailed) "Failed" else "Unverified"
            val displayReason = if (rawReason.length > 34) rawReason.take(32) + "..." else rawReason

            boldPaint.color = if (isFailed) Color.rgb(185, 28, 28) else Color.rgb(30, 41, 59)
            boldPaint.textSize = 7.5f
            canvas.drawText(displayReason, MARGIN_X + 380f, cursorY + 14f, boldPaint)

            // Screenshots count if any
            if (link.screenshotCount > 0) {
                subPaint.color = Color.rgb(100, 116, 139)
                subPaint.textSize = 6.8f
                canvas.drawText("Screenshots: ${link.screenshotCount}", MARGIN_X + 380f, cursorY + 25f, subPaint)
            } else if (!link.postUrl.isNullOrBlank()) {
                subPaint.color = Color.rgb(100, 116, 139)
                subPaint.textSize = 6.8f
                val count = link.postUrl.split("\n").filter { it.isNotBlank() }.size
                canvas.drawText("Evidence links: $count", MARGIN_X + 380f, cursorY + 25f, subPaint)
            }

            cursorY += rowHeight
        }

        // Draw footer on last page
        drawPageFooter(currentPageNumber)
        pdfDocument.finishPage(currentPage)

        // Write to file
        return try {
            if (outputFile.exists()) outputFile.delete()
            outputFile.parentFile?.mkdirs()
            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            pdfDocument.close()
        }
    }

    private fun drawLabelValue(
        canvas: Canvas,
        label: String,
        value: String,
        x: Float,
        y: Float,
        boldPaint: Paint,
        textPaint: Paint
    ) {
        boldPaint.color = Color.rgb(71, 85, 105)
        boldPaint.textSize = 7.5f
        canvas.drawText(label, x, y, boldPaint)

        val labelWidth = boldPaint.measureText(label)
        textPaint.color = Color.rgb(15, 23, 42)
        textPaint.textSize = 8.5f
        canvas.drawText(value, x + labelWidth + 4f, y, textPaint)
    }

    private fun drawStatBlock(
        canvas: Canvas,
        title: String,
        value: String,
        x: Float,
        y: Float,
        valueColor: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 7.5f
            color = Color.rgb(100, 116, 139)
        }
        canvas.drawText(title, x, y, paint)

        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
            isFakeBoldText = true
            color = valueColor
        }
        canvas.drawText(value, x, y + 14f, bold)
    }
}
