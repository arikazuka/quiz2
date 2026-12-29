package com.kalata.groceries.di

import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor

/** Logs requests and responses to Logcat; the release build has an empty counterpart. */
internal fun debugInterceptors(): List<Interceptor> =
    listOf(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
