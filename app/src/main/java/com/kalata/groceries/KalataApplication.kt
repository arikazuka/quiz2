package com.kalata.groceries

import android.app.Application
import com.kalata.groceries.di.AppContainer

class KalataApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
