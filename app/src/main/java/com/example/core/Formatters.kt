package com.example.core

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class AppCurrency(
    val code: String,
    val symbol: String,
    val label: String,
    val rateFromUsd: Double
) {
    USD("USD", "$", "US Dollar ($)", 1.0),
    INR("INR", "₹", "Indian Rupee (₹)", 84.5),
    EUR("EUR", "€", "Euro (€)", 0.92),
    GBP("GBP", "£", "British Pound (£)", 0.79);

    companion object {
        fun fromCode(code: String?): AppCurrency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
    }
}

enum class DateFilter(val label: String, val shortLabel: String, val days: Int) {
    TODAY("Today", "Today", 1),
    YESTERDAY("Yesterday", "Yest.", 1),
    LAST_7_DAYS("Last 7 Days", "7D", 7),
    LAST_28_DAYS("Last 28 Days", "28D", 28),
    LAST_90_DAYS("Last 90 Days", "90D", 90),
    THIS_MONTH("This Month", "Month", 30),
    CUSTOM("Custom Range", "Custom", 14);

    companion object {
        fun fromName(name: String?): DateFilter =
            entries.firstOrNull { it.name == name } ?: LAST_28_DAYS
    }
}

object Formatters {
    private val oneDec = DecimalFormat("#,##0.0")
    private val twoDec = DecimalFormat("#,##0.00")
    private val integerFmt = DecimalFormat("#,##0")
    private val dateStorageFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dateShortFmt = SimpleDateFormat("MMM d", Locale.US)
    private val dateDisplayFmt = SimpleDateFormat("MMM d, yyyy", Locale.US)

    fun compactNumber(value: Long): String {
        val absVal = abs(value)
        val sign = if (value < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000L -> "${sign}${oneDec.format(absVal / 1_000_000_000.0)}B"
            absVal >= 1_000_000L -> "${sign}${oneDec.format(absVal / 1_000_000.0)}M"
            absVal >= 10_000L -> "${sign}${oneDec.format(absVal / 1_000.0)}K"
            absVal >= 1_000L -> "${sign}${integerFmt.format(absVal)}"
            else -> value.toString()
        }
    }

    fun exactNumber(value: Long): String = integerFmt.format(value)

    fun formatCurrency(usdAmount: Double, currency: AppCurrency, compact: Boolean = false): String {
        val converted = usdAmount * currency.rateFromUsd
        val sign = if (converted < 0) "-" else ""
        val absAmt = abs(converted)
        val body = when {
            compact && absAmt >= 1_000_000 -> "${oneDec.format(absAmt / 1_000_000.0)}M"
            compact && absAmt >= 10_000 -> "${oneDec.format(absAmt / 1_000.0)}K"
            absAmt >= 1_000 -> integerFmt.format(absAmt)
            else -> twoDec.format(absAmt)
        }
        return "$sign${currency.symbol}$body"
    }

    fun formatRawCurrency(amount: Double, currency: AppCurrency): String {
        val sign = if (amount < 0) "-" else ""
        return "$sign${currency.symbol}${twoDec.format(abs(amount))}"
    }

    fun formatPercent(value: Double, includeSign: Boolean = true): String {
        val sign = when {
            !includeSign -> ""
            value > 0 -> "+"
            else -> ""
        }
        return "$sign${oneDec.format(value)}%"
    }

    fun calculateRpm(estimatedEarnings: Double, views: Long): Double {
        if (views <= 0L) return 0.0
        return (estimatedEarnings / views.toDouble()) * 1000.0
    }

    fun calculateEngagementRate(likes: Long, comments: Long, shares: Long, reach: Long): Double {
        if (reach <= 0L) return 0.0
        return ((likes + comments + shares).toDouble() / reach.toDouble()) * 100.0
    }

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return dateStorageFmt.format(cal.time)
    }

    fun dateKeyFromMillis(millis: Long): String = dateStorageFmt.format(Date(millis))

    fun shortDateLabel(dateKey: String): String {
        return try {
            val d = dateStorageFmt.parse(dateKey) ?: return dateKey
            dateShortFmt.format(d)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun displayDateRange(filter: DateFilter, customStart: String?, customEnd: String?): String {
        val cal = Calendar.getInstance()
        val endStr = dateShortFmt.format(cal.time)
        return when (filter) {
            DateFilter.TODAY -> "Today • $endStr"
            DateFilter.YESTERDAY -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                "Yesterday • ${dateShortFmt.format(cal.time)}"
            }
            DateFilter.LAST_7_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -6)
                "${dateShortFmt.format(cal.time)} – $endStr"
            }
            DateFilter.LAST_28_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -27)
                "${dateShortFmt.format(cal.time)} – $endStr"
            }
            DateFilter.LAST_90_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -89)
                "${dateShortFmt.format(cal.time)} – $endStr"
            }
            DateFilter.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                "${dateShortFmt.format(cal.time)} – $endStr"
            }
            DateFilter.CUSTOM -> {
                if (!customStart.isNullOrBlank() && !customEnd.isNullOrBlank()) {
                    "${shortDateLabel(customStart)} – ${shortDateLabel(customEnd)}"
                } else {
                    "Select dates"
                }
            }
        }
    }

    fun fullDate(millis: Long): String = dateDisplayFmt.format(Date(millis))

    fun countryFlag(code: String): String = when (code.uppercase(Locale.US)) {
        "US", "USA" -> "🇺🇸"
        "IN", "IND" -> "🇮🇳"
        "GB", "UK" -> "🇬🇧"
        "CA", "CAN" -> "🇨🇦"
        "AU", "AUS" -> "🇦🇺"
        "DE", "DEU" -> "🇩🇪"
        "PK", "PAK" -> "🇵🇰"
        "PH", "PHL" -> "🇵🇭"
        else -> "🌍"
    }
}
