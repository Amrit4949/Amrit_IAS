package com.amrit.jaago.ui.ring

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.kit.Frame
import com.amrit.jaago.ui.scan.CameraLeave
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.rememberStill

/**
 * Shows over the lock screen without unlocking, turns the screen on, ignores the
 * back button and volume keys, and is pulled back to the front by the service if
 * you walk away from it.
 */
class RingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        AlarmStore.init(this)
        applyWindowFlags()
        setContent {
            Frame {
                CompositionLocalProvider(LocalStill provides rememberStill()) {
                    RingFlow(onFinished = { finish() })
                }
            }
        }
    }

    private fun applyWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
        )
        // Lift an insecure (swipe) keyguard out of the way so the challenge is
        // usable at once. A PIN or fingerprint lock stays in place: the alarm
        // simply shows on top of it.
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (!km.isKeyguardSecure) runCatching { km.requestDismissKeyguard(this, null) }
    }

    override fun onResume() {
        super.onResume()
        isShowing = true
        CameraLeave.asking = false
    }

    override fun onPause() {
        // With Android's question about the camera on top it is still there, behind it.
        isShowing = CameraLeave.asking
        super.onPause()
    }

    /** The volume keys and media keys must not become a cheap way out. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean =
        if (isSwallowed(keyCode)) true else super.onKeyDown(keyCode, event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean =
        if (isSwallowed(keyCode)) true else super.onKeyUp(keyCode, event)

    private fun isSwallowed(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_VOLUME_UP,
        KeyEvent.KEYCODE_VOLUME_DOWN,
        KeyEvent.KEYCODE_VOLUME_MUTE,
        KeyEvent.KEYCODE_MEDIA_STOP,
        KeyEvent.KEYCODE_MEDIA_PAUSE,
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        KeyEvent.KEYCODE_HEADSETHOOK,
        KeyEvent.KEYCODE_CAMERA -> true
        else -> false
    }

    override fun onStop() {
        super.onStop()
        isShowing = false
        CameraLeave.asking = false
        if (isFinishing || isChangingConfigurations) return
        val ringing = AlarmService.ringing.value
        if (ringing == null) {
            // The noise is over and the phone was put away on "Good morning". Nobody
            // wants to find that page on top of the lock screen an hour later.
            finish()
        } else if (AlarmService.canPopUp(this)) {
            // Pressed home while it is still ringing: come straight back. This works
            // when "Display over other apps" is granted; otherwise the service's own
            // retry loop and the notification take over within a few seconds.
            runCatching { startActivity(AlarmService.ringIntent(this, ringing.alarm.id)) }
        }
    }

    companion object {
        /** Read by the service to decide whether to keep re-raising the screen. */
        @Volatile
        var isShowing: Boolean = false
            private set
    }
}
