package com.itexico.android_native

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Entry point of the Hilt dependency graph, which aggregates the modules of every feature. */
@HiltAndroidApp
class PopMoviesApplication : Application()
