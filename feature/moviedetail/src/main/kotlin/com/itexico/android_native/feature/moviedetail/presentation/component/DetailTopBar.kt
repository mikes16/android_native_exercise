package com.itexico.android_native.feature.moviedetail.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons
import com.itexico.android_native.feature.moviedetail.R

/**
 * Top bar drawn over the artwork. While the hero is visible it is transparent and the back button
 * sits on a translucent circle; once the user scrolls past the hero ([isCollapsed]) it turns solid
 * and shows the title, so the user still knows which movie they are reading about.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailTopBar(
    title: String?,
    isCollapsed: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (isCollapsed) colors.surfaceContainer else Color.Transparent,
        label = "top bar container",
    )
    val buttonColor by animateColorAsState(
        targetValue = if (isCollapsed) Color.Transparent else colors.surface.copy(alpha = 0.7f),
        label = "back button container",
    )
    TopAppBar(
        modifier = modifier,
        title = {
            AnimatedVisibility(visible = isCollapsed && title != null, enter = fadeIn(), exit = fadeOut()) {
                Text(text = title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        navigationIcon = {
            FilledIconButton(
                onClick = onBack,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = buttonColor,
                    contentColor = colors.onSurface,
                ),
            ) {
                Icon(
                    painter = painterResource(PopMoviesIcons.ArrowBack),
                    contentDescription = stringResource(R.string.moviedetail_back),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = containerColor),
    )
}
