package com.example.ternakku.core.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val rupiahFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
    maximumFractionDigits = 0
}

private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val readableFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

/** 18500000 -> "Rp18.500.000" */
fun Int.toRupiah(): String = rupiahFormat.format(this.toLong())

/** 18500000 -> "18,5 jt" untuk kartu ringkas */
fun Int.toCompactRupiah(): String = when {
    this >= 1_000_000_000 -> String.format(Locale.US, "%.1f M", this / 1_000_000_000.0)
    this >= 1_000_000 -> String.format(Locale.US, "%.1f jt", this / 1_000_000.0)
    this >= 1_000 -> String.format(Locale.US, "%.0f rb", this / 1_000.0)
    else -> toString()
}

/** "2023-11-05" -> "05 Nov 2023" */
fun String?.toReadableDate(): String {
    if (this.isNullOrBlank()) return "-"
    return try {
        val parsed: Date? = isoFormat.parse(this)
        if (parsed == null) this else readableFormat.format(parsed)
    } catch (e: Exception) {
        this
    }
}

/** Umur hewan dalam bulan, dihitung dari tanggal lahir. */
fun String?.toAgeInMonths(): Int? {
    if (this.isNullOrBlank()) return null
    return try {
        val birth = isoFormat.parse(this) ?: return null
        val diff = System.currentTimeMillis() - birth.time
        (diff / (1000L * 60 * 60 * 24 * 30)).toInt().coerceAtLeast(0)
    } catch (e: Exception) {
        null
    }
}
