package com.customcursor.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.customcursor.app.model.CursorConfig
import com.customcursor.app.model.CursorShape
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CursorPreviewCanvas(
    config: CursorConfig,
    modifier: Modifier = Modifier
) {
    val s by animateFloatAsState(
        targetValue = config.sizeDp,
        animationSpec = tween(250),
        label = "cursorSize"
    )

    Box(
        modifier = modifier
            .height(180.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline,
                RoundedCornerShape(24.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(s.dp)) {
            val fill = Color(config.fillColorArgb).copy(alpha = config.opacity)
            val border = Color(config.borderColorArgb)
            val stroke = Stroke(
                width = config.borderThicknessDp * density,
                cap = StrokeCap.ROUND,
                join = StrokeJoin.ROUND
            )

            val sz = size.width
            val cx = sz / 2f
            val cy = sz / 2f

            when (config.shape) {
                CursorShape.ARROW -> {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(0f, sz * 0.82f)
                        lineTo(sz * 0.22f, sz * 0.61f)
                        lineTo(sz * 0.39f, sz)
                        lineTo(sz * 0.53f, sz * 0.94f)
                        lineTo(sz * 0.36f, sz * 0.55f)
                        lineTo(sz * 0.67f, sz * 0.55f)
                        close()
                    }

                    drawPath(path, fill)
                    drawPath(path, border, style = stroke)
                }

                CursorShape.CIRCLE -> {
                    drawCircle(fill, sz / 2f, Offset(cx, cy))
                    drawCircle(border, sz / 2f, Offset(cx, cy), style = stroke)
                }

                CursorShape.CROSSHAIR -> {
                    val gap = sz * 0.15f

                    drawLine(fill, Offset(cx - sz / 2, cy), Offset(cx - gap, cy), stroke.width)
                    drawLine(fill, Offset(cx + gap, cy), Offset(cx + sz / 2, cy), stroke.width)
                    drawLine(fill, Offset(cx, cy - sz / 2), Offset(cx, cy - gap), stroke.width)
                    drawLine(fill, Offset(cx, cy + gap), Offset(cx, cy + sz / 2), stroke.width)
                    drawCircle(border, gap, Offset(cx, cy), style = stroke)
                }

                CursorShape.DIAMOND -> {
                    val path = Path().apply {
                        moveTo(cx, 0f)
                        lineTo(sz, cy)
                        lineTo(cx, sz)
                        lineTo(0f, cy)
                        close()
                    }

                    drawPath(path, fill)
                    drawPath(path, border, style = stroke)
                }

                CursorShape.STAR -> {
                    val path = Path()

                    for (i in 0 until 10) {
                        val angle = Math.PI / 5 * i - Math.PI / 2
                        val radius = if (i % 2 == 0) sz / 2 else sz * 0.2f

                        val x = cx + radius * cos(angle).toFloat()
                        val y = cy + radius * sin(angle).toFloat()

                        if (i == 0) path.moveTo(x, y)
                        else path.lineTo(x, y)
                    }

                    path.close()
                    drawPath(path, fill)
                    drawPath(path, border, style = stroke)
                }

                CursorShape.HAND -> {
                    val path = Path().apply {
                        moveTo(sz * 0.30f, sz * 0.40f)
                        lineTo(sz * 0.30f, sz * 0.85f)
                        lineTo(sz * 0.70f, sz * 0.85f)
                        lineTo(sz * 0.70f, sz * 0.25f)
                        lineTo(sz * 0.62f, sz * 0.25f)
                        lineTo(sz * 0.62f, sz * 0.15f)
                        lineTo(sz * 0.52f, sz * 0.15f)
                        lineTo(sz * 0.52f, sz * 0.10f)
                        lineTo(sz * 0.42f, sz * 0.10f)
                        lineTo(sz * 0.42f, sz * 0.15f)
                        lineTo(sz * 0.38f, sz * 0.15f)
                        lineTo(sz * 0.38f, sz * 0.25f)
                        lineTo(sz * 0.30f, sz * 0.25f)
                        close()
                    }

                    drawPath(path, fill)
                    drawPath(path, border, style = stroke)
                }
            }
        }
    }
}
