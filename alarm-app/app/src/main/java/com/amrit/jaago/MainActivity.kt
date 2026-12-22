package com.amrit.jaago

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModel
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.App
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.SoundPreview
import com.amrit.jaago.ui.kit.Frame
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.rememberStill

class MainActivity : ComponentActivity() {

    /** Keeps the page and a half-made alarm when Android rebuilds the window. */
    class Keeper : ViewModel() {
        var app: AppState? = null
    }

    private val keeper: Keeper by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        AlarmStore.init(this)

        val app = keeper.app ?: AppState(Screen.HOME).also {
            keeper.app = it
            if (!AlarmStore.welcomed && !Perms.read(this).criticalOk) it.open(Screen.SETUP)
            follow(intent, it)
        }
        setContent {
            Frame {
                CompositionLocalProvider(LocalStill provides rememberStill()) { App(app) }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        keeper.app?.let { follow(intent, it) }
    }

    /** The night check opens its own page. */
    private fun follow(intent: Intent?, app: AppState) {
        if (intent?.getStringExtra(EXTRA_PAGE) != PAGE_READY) return
        intent.removeExtra(EXTRA_PAGE)
        if (app.screen != Screen.EDIT) app.open(Screen.READY)
    }

    override fun onStop() {
        super.onStop()
        SoundPreview.stop()
    }

    companion object {
        const val EXTRA_PAGE = "com.amrit.jaago.extra.PAGE"
        const val PAGE_READY = "ready"
    }
}
