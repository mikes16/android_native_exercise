package com.itexico.android_native.core.common.dispatcher

import javax.inject.Qualifier

/**
 * Qualifier for the dispatcher used for blocking I/O (disk, assets). Injecting it instead of
 * hard-coding `Dispatchers.IO` lets tests replace it with a test dispatcher.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
