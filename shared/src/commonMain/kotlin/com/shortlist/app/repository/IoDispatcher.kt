package com.shortlist.app.repository

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Dispatcher the repositories run database work on — `Dispatchers.IO` on both
 * platforms. It must be an `expect` because `Dispatchers.IO` is not visible
 * from common code (on native it only exists as an extension property).
 * Public because it is the default value of public repository constructors.
 */
expect val ioDispatcher: CoroutineDispatcher
