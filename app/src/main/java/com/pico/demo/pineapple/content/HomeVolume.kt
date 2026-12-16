package com.pico.demo.pineapple.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.ViewCoordinateSpace
import com.pico.spatial.core.math.Vector3
import com.pico.demo.pineapple.R
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import kotlin.math.abs
import kotlin.math.min

@Composable
fun HomeVolume() {
    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    val holder = remember { SceneHolder() }
    DisposableEffect(holder) {
        onDispose { holder.scene?.close(); holder.scene = null }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFFFFF6D7))
                .padding(horizontal = 38.dp, vertical = 14.dp),
        ) {
            Text(
                text = stringResource(R.string.pineapple_label),
                color = Color(0xFF244A2D),
                fontSize = 42.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        SpatialView(
            modifier = Modifier.fillMaxWidth().weight(1f).onSizeChanged { viewSize = it },
            initial = { content, _ ->
                val scene = PineappleScene()
                holder.scene = scene
                content.addEntity(scene.root)
            },
            update = update@{ content, _ ->
                val scene = holder.scene ?: return@update
                if (viewSize == IntSize.Zero || holder.fittedSize == viewSize) return@update
                val corner = content.convertPosition(
                    Vector3.ZERO,
                    ViewCoordinateSpace.Local,
                    content.localSpatialCoordinateSpace,
                )
                val halfWidth = abs(corner.x)
                val halfHeight = abs(corner.y)
                val halfDepth = abs(corner.z)
                if (min(halfWidth, min(halfHeight, halfDepth)) <= 0f) return@update
                // Fit the complete fruit to the measured view, including the leaf tips.
                val scale = min(
                    halfWidth * 0.82f / 0.23f,
                    min(halfHeight * 0.88f / 0.43f, halfDepth * 0.82f / 0.23f),
                )
                val transform = scene.root.components[TransformComponent::class.java]
                    ?: TransformComponent().also { scene.root.components.set(it) }
                transform.setScaleVector(Vector3(scale))
                transform.setPosition(Vector3(0f, -0.055f * scale, 0f))
                holder.fittedSize = viewSize
            },
        )
    }
}

private class SceneHolder {
    var scene: PineappleScene? = null
    var fittedSize: IntSize? = null
}
