package com.itexico.android_native.feature.movies.presentation.component

import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.presentation.labelRes

/**
 * Switches between the two classifications. A segmented button keeps both options visible and
 * one tap away, instead of hiding the setting in a menu. The row is announced as a group of
 * selectable options by screen readers.
 */
@Composable
internal fun SortOrderSelector(
    selected: SortOrder,
    onSortOrderSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = SortOrder.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        options.forEachIndexed { index, sortOrder ->
            SegmentedButton(
                selected = sortOrder == selected,
                onClick = { onSortOrderSelected(sortOrder) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                label = { Text(stringResource(sortOrder.labelRes)) },
            )
        }
    }
}

@Preview
@Composable
private fun SortOrderSelectorPreview() {
    PopMoviesTheme {
        SortOrderSelector(selected = SortOrder.POPULAR, onSortOrderSelected = {})
    }
}
