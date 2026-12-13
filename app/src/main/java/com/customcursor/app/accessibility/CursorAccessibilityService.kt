package com.customcursor.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.customcursor.app.model.CursorConfig
import com.customcursor.app.model.CursorShape
import com.customcursor.app.service.CursorOverlayService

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
