package com.itexico.android_native.feature.movies.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons
import com.itexico.android_native.feature.movies.R
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.presentation.labelRes

/** Top bar action that lets the user switch between the two classifications. */
@Composable
internal fun SortOrderMenu(
    selected: SortOrder,
    onSortOrderSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(PopMoviesIcons.Sort),
                contentDescription = stringResource(R.string.movies_sort_by),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            SortOrder.entries.forEach { sortOrder ->
                val isSelected = sortOrder == selected
                DropdownMenuItem(
                    text = { Text(stringResource(sortOrder.labelRes)) },
                    onClick = {
                        expanded = false
                        onSortOrderSelected(sortOrder)
                    },
                    leadingIcon = {
                        if (isSelected) {
                            Icon(painterResource(PopMoviesIcons.Check), contentDescription = null)
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                    },
                    // Announced by TalkBack as a radio option, like a settings choice.
                    modifier = Modifier.semantics {
                        role = Role.RadioButton
                        this.selected = isSelected
                    },
                )
            }
        }
    }
}
