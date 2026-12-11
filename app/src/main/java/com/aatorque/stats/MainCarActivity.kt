package com.aatorque.stats

import android.os.Bundle
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.apps.auto.sdk.CarActivity

class MainCarActivity : CarActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent { AndroidAutoDashboard() }
        })
        setIgnoreConfigChanges(0xFFFF)
    }

    companion object {
        const val MENU_DASHBOARD = "dashboard"
        const val MENU_CREDITS = "credits"
        const val MENU_STOPWATCH = "stopwatch"
    }
}

