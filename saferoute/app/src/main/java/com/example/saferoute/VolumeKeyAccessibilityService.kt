package com.example.saferoute

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class VolumeKeyAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isVolumeDownPressed = false

    private val longPressRunnable = Runnable {
        // Long press detected, trigger the siren
        startService(Intent(this, SirenService::class.java))
        Toast.makeText(this, "Siren Activated by long-press", Toast.LENGTH_SHORT).show()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (!isVolumeDownPressed) {
                    isVolumeDownPressed = true
                    handler.postDelayed(longPressRunnable, 5000) // 5 seconds
                }
            } else if (event.action == KeyEvent.ACTION_UP) {
                isVolumeDownPressed = false
                handler.removeCallbacks(longPressRunnable)
            }
        }
        return super.onKeyEvent(event)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Not needed for this implementation
    }

    override fun onInterrupt() {
        // Not needed for this implementation
    }
}
