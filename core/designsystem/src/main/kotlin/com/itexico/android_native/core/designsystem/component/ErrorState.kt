package com.itexico.android_native.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.designsystem.R
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme

/**
 * Full screen error with an explanation and a retry button. Lives in the design system so every
 * feature explains the same [AppError] with the same words and visuals.
 */
@Composable
fun ErrorState(
    error: AppError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(error.iconRes()),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp),
        )
        Text(
            text = stringResource(error.titleRes()),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(error.messageRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.ds_retry))
        }
    }
}

/** Short, user facing description of the error, also used for snackbars. */
@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.NoConnection -> R.string.ds_error_no_connection_message
    AppError.Unauthorized -> R.string.ds_error_unauthorized_message
    AppError.NotFound -> R.string.ds_error_not_found_message
    is AppError.Server -> R.string.ds_error_server_message
    is AppError.Unknown -> R.string.ds_error_unknown_message
}

@StringRes
private fun AppError.titleRes(): Int = when (this) {
    AppError.NoConnection -> R.string.ds_error_no_connection_title
    AppError.Unauthorized -> R.string.ds_error_unauthorized_title
    AppError.NotFound -> R.string.ds_error_not_found_title
    is AppError.Server -> R.string.ds_error_server_title
    is AppError.Unknown -> R.string.ds_error_unknown_title
}

@DrawableRes
private fun AppError.iconRes(): Int =
    if (this == AppError.NoConnection) PopMoviesIcons.CloudOff else PopMoviesIcons.Error

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    PopMoviesTheme {
        ErrorState(error = AppError.NoConnection, onRetry = {})
    }
}
