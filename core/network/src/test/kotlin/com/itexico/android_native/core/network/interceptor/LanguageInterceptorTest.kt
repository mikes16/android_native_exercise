package com.itexico.android_native.core.network.interceptor

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class LanguageInterceptorTest {

    @Test
    fun `sends the current app locale`() {
        val request = interceptedRequest(
            interceptor = LanguageInterceptor(currentLocale = { Locale.forLanguageTag("es-MX") }),
            url = "https://api.themoviedb.org/3/movie/550",
        )

        assertEquals("es-MX", request.url.queryParameter("language"))
    }

    @Test
    fun `uses language and two letter country`() {
        assertEquals("en-US", Locale.forLanguageTag("en-US").toTmdbLanguage())
    }

    @Test
    fun `drops numeric regions that TMDB does not support`() {
        assertEquals("es", Locale.forLanguageTag("es-419").toTmdbLanguage())
    }

    @Test
    fun `sends only the language when there is no country`() {
        assertEquals("es", Locale.forLanguageTag("es").toTmdbLanguage())
    }
}
