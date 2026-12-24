package com.amrit.jaago.ui.mornings

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Dawn
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.activeDawn
import kotlin.math.roundToInt

@Composable
fun DawnsPage(app: AppState, scene: SceneState, active: Boolean) {
    val page = LocalPage.current
    val scroll = rememberScrollState()
    val current by AlarmStore.dawn.collectAsState()
    val history by AlarmStore.history.collectAsState()
    val streak = remember(history, System.currentTimeMillis()) {
        WakeStats.streak(history, System.currentTimeMillis())
    }

    scene.Show(
        Stage(0f, "", Look.Ready),
        active, scroll
    )

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(page.top + 16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
                Text(
                    "  Dawns of India",
                    style = Type.of(22.0, 660, 1.2, -.03), color = Hue.Snow
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Every seven mornings a new place opens.",
                style = Type.Note, color = Hue.Snow70
            )
            Spacer(Modifier.height(16.dp))

            Dawn.entries.forEach { dawn ->
                val unlocked = streak >= dawn.morningsNeeded
                val selected = current == dawn
                DawnCard(dawn, unlocked, selected, streak) {
                    if (unlocked) {
                        AlarmStore.setDawn(dawn)
                        activeDawn = dawn
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            Spacer(Modifier.height(80.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll)
        BottomFade({ scene.ground })
    }
}

@Composable
private fun DawnCard(dawn: Dawn, unlocked: Boolean, selected: Boolean, streak: Int, onTap: () -> Unit) {
    val context = LocalContext.current
    val skyRes = dawn.phases[4].sky
    val sky = remember(skyRes) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        BitmapFactory.decodeResource(context.resources, skyRes, opts)?.asImageBitmap()
    }
    val borderColor = if (selected) Hue.Sun else Color.Transparent
    val alpha = if (unlocked) 1f else .45f

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Hue.Sheet)
            .then(if (unlocked) Modifier.tap { onTap() } else Modifier)
    ) {
        Box(
            Modifier.fillMaxWidth().height(120.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            if (sky != null) {
                Canvas(Modifier.fillMaxSize()) {
                    drawImage(
                        sky, IntOffset.Zero, IntSize(sky.width, sky.height),
                        IntOffset(0, 0), IntSize(size.width.roundToInt(), size.height.roundToInt()),
                        alpha = alpha, filterQuality = FilterQuality.Low
                    )
                }
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Hue.Sheet),
                        startY = 60f, endY = 300f
                    )
                )
            )
        }

        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    dawn.title,
                    style = Type.of(18.0, 640, 1.2, -.02),
                    color = if (unlocked) Hue.Snow else Hue.Snow50
                )
                if (selected) {
                    Box(
                        Modifier.size(28.dp)
                            .background(Hue.Sun, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("\u2713", style = Type.of(16.0, 700, 1.0), color = Hue.OnSun)
                    }
                } else if (!unlocked) {
                    val left = dawn.morningsNeeded - streak
                    Text(
                        "$left more ${if (left == 1) "morning" else "mornings"}",
                        style = Type.Note, color = Hue.Snow30
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                dawn.subtitle,
                style = Type.Note,
                color = if (unlocked) Hue.Snow70 else Hue.Snow30
            )
        }
    }
}
