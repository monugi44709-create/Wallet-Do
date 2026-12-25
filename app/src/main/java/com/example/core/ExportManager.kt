package com.example.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

data class ExportRow(
    val date: String,
    val source: String,
    val views: Long,
    val reach: Long,
    val engagement: Long,
    val newFollowers: Long,
    val lostFollowers: Long,
    val earningsUsd: Double,
    val product: String
)

object ExportManager {

    private fun escapeCsvCell(value: String): String {
        val sanitized = if (value.isNotEmpty() && value[0] in listOf('=', '+', '-', '@', '\t', '\r')) {
            "'$value"
        } else {
            value
        }
        return if (sanitized.contains(',') || sanitized.contains('"') || sanitized.contains('\n')) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }

    fun buildCsv(
        pageName: String,
        currency: AppCurrency,
        isDemoMode: Boolean,
        rows: List<ExportRow>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("# FB Creator Analytics Pro Report")
        sb.appendLine("# Page: ${escapeCsvCell(pageName)}, Currency: ${currency.code}, Mode: ${if (isDemoMode) "DEMO_SAMPLE_DATA" else "LIVE_AND_MANUAL"}")
        sb.appendLine("Date,Source,Views,Reach,Engagement,New Followers,Lost Followers,Earnings (${currency.code}),RPM (${currency.code}),Product")
        rows.forEach { row ->
            val convertedEarnings = row.earningsUsd * currency.rateFromUsd
            val rpm = Formatters.calculateRpm(convertedEarnings, row.views)
            sb.appendLine(
                listOf(
                    escapeCsvCell(row.date),
                    escapeCsvCell(row.source),
                    row.views.toString(),
                    row.reach.toString(),
                    row.engagement.toString(),
                    row.newFollowers.toString(),
                    row.lostFollowers.toString(),
                    String.format(java.util.Locale.US, "%.2f", convertedEarnings),
                    String.format(java.util.Locale.US, "%.2f", rpm),
                    escapeCsvCell(row.product)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun shareCsvReport(
        context: Context,
        pageName: String,
        currency: AppCurrency,
        isDemoMode: Boolean,
        rows: List<ExportRow>
    ): Boolean {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = pageName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "page" }
            val file = File(exportDir, "fb_analytics_${safeName}_${System.currentTimeMillis()}.csv")
            file.writeText(buildCsv(pageName, currency, isDemoMode, rows))
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FB Creator Analytics Report - $pageName")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Export CSV Report"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareTextReport(context: Context, title: String, reportText: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Analytics Report"))
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
