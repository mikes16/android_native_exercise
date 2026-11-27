package com.itexico.android_native.feature.moviedetail.presentation

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Locale aware formatting for the detail screen. Kept as plain functions (no Compose, no Android)
 * so they can be unit tested; e.g. 8.4 is shown as "8.4" in English and "8,4" in Spanish.
 */
internal object MovieDetailFormatter {

    fun releaseDate(date: LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))

    fun rating(voteAverage: Double, locale: Locale): String =
        NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
        }.format(voteAverage)

    fun voteCount(voteCount: Int, locale: Locale): String =
        NumberFormat.getIntegerInstance(locale).format(voteCount)
}
