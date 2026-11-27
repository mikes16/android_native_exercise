package com.itexico.android_native.core.network.image

import kotlin.test.Test
import kotlin.test.assertEquals

class TmdbImageUrlsTest {

    @Test
    fun `picks the smallest poster width that covers the screen density`() {
        // Posters are drawn about 185dp wide, so the target is 185 * density pixels.
        assertEquals(TmdbImageSize.W185, TmdbImageUrls(screenDensity = 1f).posterSize)
        assertEquals(TmdbImageSize.W342, TmdbImageUrls(screenDensity = 1.5f).posterSize)
        assertEquals(TmdbImageSize.W500, TmdbImageUrls(screenDensity = 2.625f).posterSize)
        assertEquals(TmdbImageSize.W780, TmdbImageUrls(screenDensity = 3.5f).posterSize)
    }

    @Test
    fun `falls back to the original image when no width is big enough`() {
        assertEquals(TmdbImageSize.ORIGINAL, TmdbImageSize.covering(targetWidthPx = 2_000f))
    }

    @Test
    fun `builds poster and backdrop urls with their sizes`() {
        val imageUrls = TmdbImageUrls(screenDensity = 2.625f)

        assertEquals("https://image.tmdb.org/t/p/w500/poster.jpg", imageUrls.poster("/poster.jpg"))
        assertEquals("https://image.tmdb.org/t/p/w780/backdrop.jpg", imageUrls.backdrop("/backdrop.jpg"))
    }
}
