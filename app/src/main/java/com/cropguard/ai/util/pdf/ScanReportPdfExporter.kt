package com.cropguard.ai.util.pdf

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import com.cropguard.ai.domain.model.ScanResult
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Exports a scan result as a branded PDF report for sharing.
 * Saves to app-specific storage and returns a content URI.
 */
class ScanReportPdfExporter(
    private val context: Context
) {

    /**
     * Generates a PDF report for the given [scan] and returns a content [Uri] for sharing.
     * The file is saved in the app's files directory.
     */
    fun exportToUri(scan: ScanResult): Uri {
        val fileName = "scan_report_${scan.id}_${System.currentTimeMillis()}.pdf"
        val file = File(context.filesDir, fileName)
        exportToFile(scan, file)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun exportMonthlyReport(detections: List<com.cropguard.ai.domain.model.DetectionResult>): Uri {
        val fileName = "monthly_report_${System.currentTimeMillis()}.pdf"
        val file = File(context.filesDir, fileName)
        
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = android.graphics.Paint().apply { isAntiAlias = true; textSize = 12f }
        val titlePaint = android.graphics.Paint().apply { isAntiAlias = true; textSize = 18f; isFakeBoldText = true }
        
        var y = 72f
        canvas.drawText("CropGuard AI - Monthly Scan Summary", 72f, y, titlePaint)
        y += 40f
        
        canvas.drawText("Total Scans: ${detections.size}", 72f, y, paint)
        y += 20f
        val healthy = detections.count { it.isHealthy }
        canvas.drawText("Healthy Scans: $healthy", 72f, y, paint)
        y += 20f
        canvas.drawText("Diseased Scans: ${detections.size - healthy}", 72f, y, paint)
        y += 40f
        
        canvas.drawText("Breakdown by Crop:", 72f, y, titlePaint.apply { textSize = 14f })
        y += 24f
        detections.groupBy { it.cropType }.forEach { (crop, list) ->
            canvas.drawText("$crop: ${list.size} scans", 72f, y, paint)
            y += 18f
        }
        y += 22f
        
        canvas.drawText("Most Frequent Diseases:", 72f, y, titlePaint)
        y += 24f
        detections.filter { !it.isHealthy }
            .groupBy { it.displayName }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .take(5)
            .forEach { (disease, count) ->
                canvas.drawText("$disease: $count occurrences", 72f, y, paint)
                y += 18f
            }

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun exportToFile(scan: com.cropguard.ai.domain.model.ScanResult, file: File) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 12f
        }
        val titlePaint = android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 18f
        }
        var y = 72f
        canvas.drawText("CropGuard AI - Scan Report", 72f, y, titlePaint)
        y += 24f
        canvas.drawText("Disease: ${scan.diseaseName}", 72f, y, paint)
        y += 18f
        canvas.drawText("Crop: ${scan.cropType}", 72f, y, paint)
        y += 18f
        canvas.drawText("Severity: ${scan.severity}", 72f, y, paint)
        y += 18f
        canvas.drawText("Confidence: ${(scan.confidence * 100).toInt()}%", 72f, y, paint)
        y += 18f
        canvas.drawText("Model version: ${scan.modelVersion}", 72f, y, paint)
        y += 18f
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        canvas.drawText("Date: ${dateFormat.format(Date(scan.timestampMillis))}", 72f, y, paint)
        y += 36f
        canvas.drawText("Treatment: Apply recommended measures for ${scan.diseaseName}.", 72f, y, paint)
        y += 18f
        canvas.drawText("Prevention: Monitor crop health and maintain field hygiene.", 72f, y, paint)
        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
    }
}
