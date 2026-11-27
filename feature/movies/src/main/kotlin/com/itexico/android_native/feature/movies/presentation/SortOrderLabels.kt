package com.itexico.android_native.feature.movies.presentation

import androidx.annotation.StringRes
import com.itexico.android_native.feature.movies.R
import com.itexico.android_native.feature.movies.domain.model.SortOrder

/** Presentation concern kept out of the domain enum, which must not know about Android resources. */
@get:StringRes
internal val SortOrder.labelRes: Int
    get() = when (this) {
        SortOrder.POPULAR -> R.string.movies_sort_popular
        SortOrder.TOP_RATED -> R.string.movies_sort_top_rated
    }
