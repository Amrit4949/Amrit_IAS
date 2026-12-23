package com.amrit.jaago.ui.edit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.ring.MissionStep
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.ui.ring.Tested
import com.amrit.jaago.ui.ring.WatchLight
import com.amrit.jaago.ui.ring.missionStage
import com.amrit.jaago.ui.ring.testedStage
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show

/** One mission exactly as it will be in the morning, but without any noise. */
@Composable
fun TryPage(app: AppState, scene: SceneState, active: Boolean) {
    val spec = app.trial ?: return
    val alarm = app.draft ?: return
    val context = LocalContext.current
    val page = LocalPage.current
    val view = LocalView.current
    val still = LocalStill.current
    val focus = LocalFocusManager.current
    val senses = rememberSenses()
    val is24 = rememberIs24()
    val now by rememberNow()
    val clock = Say.clock(now, is24)
    val s = remember { RingSession.rehearse(context, alarm, spec, senses) }
    var top by remember { mutableFloatStateOf(362f) }
    val over = s.phase != Phase.MISSIONS

    scene.Show(if (over) testedStage(s, page, clock) else missionStage(s, page, clock, top), active)
    WatchLight(s, senses)
    // Nobody touches the screen while doing squats.
    DisposableEffect(view) { view.keepScreenOn = true; onDispose { view.keepScreenOn = false } }

    AnimatedContent(
        if (over) null else s.mission, Modifier.fillMaxSize(),
        transitionSpec = {
            if (still) EnterTransition.None togetherWith ExitTransition.None else fadeIn(tween(320, 120)) togetherWith fadeOut(tween(170))
        },
        label = "try"
    ) { mission ->
        Box(Modifier.fillMaxSize()) {
            if (mission != null) MissionStep(mission, s, loud = false, real = false, onTouch = {}, onTop = { top = it }) {
                if (s.next()) { focus.clearFocus(); s.phase = Phase.TESTED }
            } else Tested(scene, page, "In the morning it goes quiet now.") { app.back() }
        }
    }
    if (!over) Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 45.dp + page.top)) {
        IconButton(R.drawable.ic_close, "Stop trying", Hue.Snow) { app.back() }
        Box(
            Modifier.align(Alignment.Center).height(34.dp).background(Hue.Ground.copy(alpha = .55f), RoundedCornerShape(17.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) { Text("Just trying, no noise", style = Type.of(14.5, 600, 1.2), color = Hue.Snow) }
    }
}
