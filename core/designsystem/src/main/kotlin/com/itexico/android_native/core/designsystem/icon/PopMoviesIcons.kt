package com.itexico.android_native.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.itexico.android_native.core.designsystem.R

/**
 * Material Symbols used across the app, stored as vector drawables. The `material-icons` Compose
 * libraries are no longer updated and the extended set adds thousands of unused icons, so only the
 * icons we need are bundled. Use them with `painterResource(PopMoviesIcons.X)`.
 */
object PopMoviesIcons {
    @DrawableRes val ArrowBack = R.drawable.ds_ic_arrow_back
    @DrawableRes val Calendar = R.drawable.ds_ic_calendar
    @DrawableRes val Check = R.drawable.ds_ic_check
    @DrawableRes val CloudOff = R.drawable.ds_ic_cloud_off
    @DrawableRes val Error = R.drawable.ds_ic_error
    @DrawableRes val Movie = R.drawable.ds_ic_movie
    @DrawableRes val Schedule = R.drawable.ds_ic_schedule
    @DrawableRes val Sort = R.drawable.ds_ic_sort
    @DrawableRes val Star = R.drawable.ds_ic_star
}
