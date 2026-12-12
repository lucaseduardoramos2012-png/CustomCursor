package com.customcursor.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.customcursor.app.model.CursorConfig
import com.customcursor.app.model.CursorShape
import com.customcursor.app.service.CursorOverlayService
import kotlin.math.cos
import kotlin.math.sin

class CursorAccessibilityService : AccessibilityService() {

    private lateinit var wm: WindowManager
    private var overlay: CursorOverlayView? = null
    private var receiverRegistered = false
    private var cfg = CursorConfig()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != CursorOverlayService.ACTION_UPDATE_CONFIG) return

            cfg = cfg.copy(
                shape = CursorShape.entries.find {
                    it.name == intent.getStringExtra(
                        CursorOverlayService.EXTRA_CONFIG_SHAPE
                    )
                } ?: cfg.shape,
                sizeDp = intent.getFloatExtra(
                    CursorOverlayService.EXTRA_CONFIG_SIZE, cfg.sizeDp
                ),
                fillColorArgb = intent.getIntExtra(
                    CursorOverlayService.EXTRA_FILL_COLOR, cfg.fillColorArgb
                ),
                borderColorArgb = intent.getIntExtra(
                    CursorOverlayService.EXTRA_BORDER_COLOR, cfg.borderColorArgb
                ),
                borderThicknessDp = intent.getFloatExtra(
                    CursorOverlayService.EXTRA_BORDER_THICK, cfg.borderThicknessDp
                ),
                opacity = intent.getFloatExtra(
                    CursorOverlayService.EXTRA_OPACITY, cfg.opacity
                )
            )

            overlay?.updateConfig(cfg)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        if (Build.VERSION.SDK_INT >= 34) {
            val info = serviceInfo
            info.setMotionEventSources(InputDevice.SOURCE_MOUSE)
            setServiceInfo(info)
        }

        overlay?.let { oldView ->
            runCatching { wm.removeView(oldView) }
        }
        overlay = null

        val view = CursorOverlayView(this, cfg)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        try {
            wm.addView(view, params)
            overlay = view
        } catch (e: Exception) {
            overlay = null
        }

        if (!receiverRegistered) {
            val filter = IntentFilter(
                CursorOverlayService.ACTION_UPDATE_CONFIG
            )

            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                registerReceiver(receiver, filter)
            }

            receiverRegistered = true
        }
    }

    override fun onMotionEvent(event: MotionEvent) {
        if (
            Build.VERSION.SDK_INT >= 34 &&
            event.isFromSource(InputDevice.SOURCE_MOUSE)
        ) {
            val view = overlay ?: return

            val screenLocation = IntArray(2)
            view.getLocationOnScreen(screenLocation)

            val localX = event.rawX - screenLocation[0]
            val localY = event.rawY - screenLocation[1]

            view.updatePosition(localX, localY)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        removeOverlay()
    }

    private fun removeOverlay() {
        overlay?.let { view ->
            runCatching { wm.removeView(view) }
        }
        overlay = null
    }

    override fun onDestroy() {
        removeOverlay()

        if (receiverRegistered) {
            runCatching { unregisterReceiver(receiver) }
            receiverRegistered = false
        }

        super.onDestroy()
    }
}

class CursorOverlayView(
    context: Context,
    private var cfg: CursorConfig
) : View(context) {

    private var cursorX = -1f
    private var cursorY = -1f

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    init {
        applyConfig()
    }

    fun updateConfig(config: CursorConfig) {
        cfg = config
        applyConfig()
        invalidate()
    }

    fun updatePosition(x: Float, y: Float) {
        cursorX = x
        cursorY = y
        invalidate()
    }

    private fun applyConfig() {
        fillPaint.color = cfg.fillColorArgb
        fillPaint.alpha = (cfg.opacity.coerceIn(0f, 1f) * 255).toInt()

        borderPaint.color = cfg.borderColorArgb
        borderPaint.strokeWidth =
            cfg.borderThicknessDp * resources.displayMetrics.density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (cursorX < 0f || cursorY < 0f) return

        val size = cfg.sizeDp * resources.displayMetrics.density

        when (cfg.shape) {
            CursorShape.ARROW -> {
                val path = Path().apply {
                    moveTo(cursorX, cursorY)
                    lineTo(cursorX, cursorY + size * 0.82f)
                    lineTo(cursorX + size * 0.22f, cursorY + size * 0.61f)
                    lineTo(cursorX + size * 0.39f, cursorY + size)
                    lineTo(cursorX + size * 0.53f, cursorY + size * 0.94f)
                    lineTo(cursorX + size * 0.36f, cursorY + size * 0.55f)
                    lineTo(cursorX + size * 0.67f, cursorY + size * 0.55f)
                    close()
                }

                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, borderPaint)
            }

            CursorShape.CIRCLE -> {
                canvas.drawCircle(
                    cursorX + size / 2,
                    cursorY + size / 2,
                    size / 2,
                    fillPaint
                )
                canvas.drawCircle(
                    cursorX + size / 2,
                    cursorY + size / 2,
                    size / 2,
                    borderPaint
                )
            }

            CursorShape.CROSSHAIR -> {
                val gap = size * 0.15f

                canvas.drawLine(
                    cursorX - size / 2, cursorY,
                    cursorX - gap, cursorY, fillPaint
                )
                canvas.drawLine(
                    cursorX + gap, cursorY,
                    cursorX + size / 2, cursorY, fillPaint
                )
                canvas.drawLine(
                    cursorX, cursorY - size / 2,
                    cursorX, cursorY - gap, fillPaint
                )
                canvas.drawLine(
                    cursorX, cursorY + gap,
                    cursorX, cursorY + size / 2, fillPaint
                )
                canvas.drawCircle(cursorX, cursorY, gap, borderPaint)
            }

            CursorShape.DIAMOND -> {
                val path = Path().apply {
                    moveTo(cursorX + size / 2, cursorY)
                    lineTo(cursorX + size, cursorY + size / 2)
                    lineTo(cursorX + size / 2, cursorY + size)
                    lineTo(cursorX, cursorY + size / 2)
                    close()
                }

                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, borderPaint)
            }

            CursorShape.STAR -> {
                val path = Path()
                val centerX = cursorX + size / 2
                val centerY = cursorY + size / 2

                for (i in 0 until 10) {
                    val angle = Math.PI / 5 * i - Math.PI / 2
                    val radius = if (i % 2 == 0) size / 2 else size * 0.2f

                    val x = centerX + radius * cos(angle).toFloat()
                    val y = centerY + radius * sin(angle).toFloat()

                    if (i == 0) path.moveTo(x, y)
                    else path.lineTo(x, y)
                }

                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, borderPaint)
            }

            CursorShape.HAND -> {
                val path = Path().apply {
                    moveTo(cursorX + size * 0.30f, cursorY + size * 0.40f)
                    lineTo(cursorX + size * 0.30f, cursorY + size * 0.85f)
                    lineTo(cursorX + size * 0.70f, cursorY + size * 0.85f)
                    lineTo(cursorX + size * 0.70f, cursorY + size * 0.25f)
                    lineTo(cursorX + size * 0.62f, cursorY + size * 0.25f)
                    lineTo(cursorX + size * 0.62f, cursorY + size * 0.15f)
                    lineTo(cursorX + size * 0.52f, cursorY + size * 0.15f)
                    lineTo(cursorX + size * 0.52f, cursorY + size * 0.10f)
                    lineTo(cursorX + size * 0.42f, cursorY + size * 0.10f)
                    lineTo(cursorX + size * 0.42f, cursorY + size * 0.15f)
                    lineTo(cursorX + size * 0.38f, cursorY + size * 0.15f)
                    lineTo(cursorX + size * 0.38f, cursorY + size * 0.25f)
                    lineTo(cursorX + size * 0.30f, cursorY + size * 0.25f)
                    close()
                }

                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, borderPaint)
            }
        }
    }
}
