package com.example.bugtobiz

import android.app.Application
import com.example.bugtobiz.di.AppContainer

class BugToBizApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
