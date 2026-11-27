package com.itexico.android_native.core.network.image

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TmdbImageUrlTest {

    @Test
    fun `combines base url, size and relative path`() {
        val url = TmdbImageUrl.build("/nBNZadXqJSdt05SHLqgT0HuC5Gm.jpg", TmdbImageSize.W185)

        assertEquals("https://image.tmdb.org/t/p/w185/nBNZadXqJSdt05SHLqgT0HuC5Gm.jpg", url)
    }

    @Test
    fun `accepts paths without a leading slash`() {
        val url = TmdbImageUrl.build("poster.jpg", TmdbImageSize.ORIGINAL)

        assertEquals("https://image.tmdb.org/t/p/original/poster.jpg", url)
    }

    @Test
    fun `returns null when the movie has no image`() {
        assertNull(TmdbImageUrl.build(null, TmdbImageSize.W342))
        assertNull(TmdbImageUrl.build("  ", TmdbImageSize.W342))
    }
}
