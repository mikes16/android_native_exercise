package com.itexico.android_native.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.itexico.android_native.R
import com.itexico.android_native.core.designsystem.component.EmptyState

/** Fills the detail pane of two-pane layouts until the user picks a movie. */
@Composable
internal fun MovieDetailPlaceholder(modifier: Modifier = Modifier) {
    EmptyState(
        message = stringResource(R.string.detail_placeholder),
        modifier = modifier,
    )
}
