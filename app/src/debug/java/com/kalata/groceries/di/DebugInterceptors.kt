package com.kalata.groceries.di

import android.content.Context
import com.kalata.groceries.BuildConfig
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor

/** Logs traffic, and answers from the bundled JSON while no Beeceptor endpoint is configured. */
internal fun debugInterceptors(context: Context): List<Interceptor> = buildList {
    add(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
    if (BuildConfig.BASE_URL.isEmpty()) add(LocalMockInterceptor(context.assets))
}
