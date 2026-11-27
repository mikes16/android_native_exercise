package com.itexico.android_native.core.network.interceptor

import java.util.Locale
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Asks TMDB for titles and synopses in the language of the app, so a user running the app in
 * Spanish also gets Spanish content from the API (TMDB falls back to English when untranslated).
 *
 * The locale is read on every request, not once, because the user can change the app language
 * from system settings while the process is alive.
 */
internal class LanguageInterceptor(
    private val currentLocale: () -> Locale = Locale::getDefault,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder()
            .addQueryParameter("language", currentLocale().toTmdbLanguage())
            .build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}

/**
 * TMDB expects `language-COUNTRY` with a two letter country (`es-MX`). Numeric regions such as
 * `es-419` (Latin America) are not supported, so in that case only the language is sent.
 */
internal fun Locale.toTmdbLanguage(): String =
    if (country.length == 2) "$language-$country" else language
