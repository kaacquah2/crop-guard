package com.cropguard.ai.domain.usecase.scan

import android.net.Uri
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.util.pdf.ScanReportPdfExporter
import javax.inject.Inject

class ExportMonthlyReportPdfUseCase @Inject constructor(
    private val pdfExporter: ScanReportPdfExporter
) {
    operator fun invoke(detections: List<DetectionResult>): Uri {
        return pdfExporter.exportMonthlyReport(detections)
    }
}
