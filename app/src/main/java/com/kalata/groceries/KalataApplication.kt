package com.kalata.groceries

import android.app.Application
import com.kalata.groceries.di.AppContainer

open class KalataApplication : Application() {
    open val container: AppContainer by lazy { AppContainer(this, BuildConfig.BASE_URL) }
}
