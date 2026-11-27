package com.itexico.android_native.feature.moviedetail.presentation

import java.time.LocalDate
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MovieDetailFormatterTest {

    private val english = Locale.US
    private val spanish = Locale.forLanguageTag("es-ES")

    @Test
    fun `rating always shows one decimal with the locale separator`() {
        assertEquals("8.0", MovieDetailFormatter.rating(8.0, english))
        assertEquals("8,4", MovieDetailFormatter.rating(8.43, spanish))
    }

    @Test
    fun `vote count uses the locale grouping`() {
        assertEquals("36,000", MovieDetailFormatter.voteCount(36_000, english))
    }

    @Test
    fun `release date is written in the user's language`() {
        val date = LocalDate.of(2014, 11, 5)

        assertEquals("Nov 5, 2014", MovieDetailFormatter.releaseDate(date, english))
        assertTrue(MovieDetailFormatter.releaseDate(date, spanish).contains("nov"))
    }
}
