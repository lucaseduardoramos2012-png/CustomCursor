package com.customcursor.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.Log
import android.view.View
import android.view.accessibility.AccessibilityEvent
import com.customcursor.app.model.CursorConfig
import com.customcursor.app.model.CursorShape
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class CursorAccessibilityService : AccessibilityService() {

    private companion object {
        const val TAG = "CursorAccessibilityService"
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.w(
            TAG,
            "System-wide custom cursor is unavailable without consuming mouse events; " +
                "no overlay window was added."
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
}

class CursorOverlayView(
    context: Context,
    private var cfg: CursorConfig
) : View(context) {

    private var cursorX = 0f
    private var cursorY = 0f
    private var hasCursorPosition = false

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val path = Path()

    init {
        applyConfig()
    }

    fun updateConfig(config: CursorConfig) {
        cfg = config
        applyConfig()
        postInvalidateOnAnimation()
    }

    fun moveCursorTo(x: Float, y: Float) {
        if (width <= 0 || height <= 0 || !x.isFinite() || !y.isFinite()) return

        cursorX = x.coerceIn(0f, width.toFloat())
        cursorY = y.coerceIn(0f, height.toFloat())
        hasCursorPosition = true
        postInvalidateOnAnimation()
    }

    fun moveCursorBy(dx: Float, dy: Float) {
        // Relative deltas have no global origin; wait for an absolute position first.
        if (!hasCursorPosition || width <= 0 || height <= 0 ||
            !dx.isFinite() || !dy.isFinite()
        ) return

        cursorX = (cursorX + dx).coerceIn(0f, width.toFloat())
        cursorY = (cursorY + dy).coerceIn(0f, height.toFloat())
        postInvalidateOnAnimation()
    }

    private fun applyConfig() {
        fillPaint.color = cfg.fillColorArgb
        fillPaint.alpha =
            (android.graphics.Color.alpha(cfg.fillColorArgb) * cfg.opacity.coerceIn(0f, 1f)).toInt()

        borderPaint.color = cfg.borderColorArgb
        borderPaint.alpha =
            (android.graphics.Color.alpha(cfg.borderColorArgb) * cfg.opacity.coerceIn(0f, 1f)).toInt()
        borderPaint.strokeWidth =
            cfg.borderThicknessDp * resources.displayMetrics.density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!cfg.isEnabled || !hasCursorPosition) return

        val d = resources.displayMetrics.density
        val s = cfg.sizeDp * d

        val (left, top) = when (cfg.shape) {
            CursorShape.ARROW -> cursorX to cursorY
            CursorShape.HAND -> cursorX - s * 0.47f to cursorY - s * 0.10f
            else -> cursorX - s / 2f to cursorY - s / 2f
        }
        val centerX = left + s / 2f
        val centerY = top + s / 2f

        when (cfg.shape) {
            CursorShape.ARROW -> {
                path.reset()
                path.moveTo(left, top)
                path.lineTo(left, top + s * 0.82f)
                path.lineTo(left + s * 0.22f, top + s * 0.61f)
                path.lineTo(left + s * 0.39f, top + s)
                path.lineTo(left + s * 0.53f, top + s * 0.94f)
                path.lineTo(left + s * 0.36f, top + s * 0.55f)
                path.lineTo(left + s * 0.67f, top + s * 0.55f)
                path.close()
                drawPath(canvas)
            }

            CursorShape.HAND -> {
                path.reset()
                path.moveTo(left + s * 0.30f, top + s * 0.40f)
                path.lineTo(left + s * 0.30f, top + s * 0.85f)
                path.lineTo(left + s * 0.70f, top + s * 0.85f)
                path.lineTo(left + s * 0.70f, top + s * 0.25f)
                path.lineTo(left + s * 0.62f, top + s * 0.25f)
                path.lineTo(left + s * 0.62f, top + s * 0.15f)
                path.lineTo(left + s * 0.52f, top + s * 0.15f)
                path.lineTo(left + s * 0.52f, top + s * 0.10f)
                path.lineTo(left + s * 0.42f, top + s * 0.10f)
                path.lineTo(left + s * 0.42f, top + s * 0.15f)
                path.lineTo(left + s * 0.38f, top + s * 0.15f)
                path.lineTo(left + s * 0.38f, top + s * 0.25f)
                path.lineTo(left + s * 0.30f, top + s * 0.25f)
                path.close()
                drawPath(canvas)
            }

            CursorShape.CIRCLE -> {
                canvas.drawCircle(centerX, centerY, s / 2f, fillPaint)
                drawBorderIfVisible {
                    canvas.drawCircle(centerX, centerY, s / 2f, borderPaint)
                }
            }

            CursorShape.CROSSHAIR -> {
                val gap = s * 0.15f
                val armWidth = max(cfg.borderThicknessDp * d, d)
                drawCrosshairArm(canvas, left, centerY, centerX - gap, centerY, armWidth)
                drawCrosshairArm(canvas, centerX + gap, centerY, left + s, centerY, armWidth)
                drawCrosshairArm(canvas, centerX, top, centerX, centerY - gap, armWidth)
                drawCrosshairArm(canvas, centerX, centerY + gap, centerX, top + s, armWidth)
                drawBorderIfVisible {
                    canvas.drawCircle(centerX, centerY, gap, borderPaint)
                }
            }

            CursorShape.DIAMOND -> {
                path.reset()
                path.moveTo(centerX, top)
                path.lineTo(left + s, centerY)
                path.lineTo(centerX, top + s)
                path.lineTo(left, centerY)
                path.close()
                drawPath(canvas)
            }

            CursorShape.STAR -> {
                path.reset()
                for (i in 0 until 10) {
                    val angle = Math.PI * i / 5 - Math.PI / 2
                    val radius = if (i % 2 == 0) s / 2f else s * 0.2f
                    val x = centerX + radius * cos(angle).toFloat()
                    val y = centerY + radius * sin(angle).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(canvas)
            }
        }
    }

    private fun drawPath(canvas: Canvas) {
        canvas.drawPath(path, fillPaint)
        drawBorderIfVisible { canvas.drawPath(path, borderPaint) }
    }

    private fun drawCrosshairArm(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        fillWidth: Float
    ) {
        if (cfg.borderThicknessDp > 0f) {
            borderPaint.strokeWidth =
                fillWidth + 2f * cfg.borderThicknessDp * resources.displayMetrics.density
            canvas.drawLine(startX, startY, endX, endY, borderPaint)
        }

        fillPaint.style = Paint.Style.STROKE
        fillPaint.strokeWidth = fillWidth
        canvas.drawLine(startX, startY, endX, endY, fillPaint)
        fillPaint.style = Paint.Style.FILL
    }

    private inline fun drawBorderIfVisible(draw: () -> Unit) {
        if (cfg.borderThicknessDp > 0f) draw()
    }
}
