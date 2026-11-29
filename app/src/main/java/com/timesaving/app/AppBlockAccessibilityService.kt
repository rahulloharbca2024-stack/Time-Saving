package com.timesaving.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AppBlockAccessibilityService : AccessibilityService() {
    private var lastBlockedPackage: String? = null
    private var lastLaunchAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName) return
        if (!TimeLimits.isLimited(this, packageName)) return

        val limit = TimeLimits.getLimit(this, packageName)
        val used = UsageReader.minutesToday(this, packageName)
        if (used < limit) {
            lastBlockedPackage = null
            return
        }

        val now = System.currentTimeMillis()
        if (lastBlockedPackage == packageName && now - lastLaunchAt < 2500) return
        lastBlockedPackage = packageName
        lastLaunchAt = now

        startActivity(Intent(this, BlockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("package_name", packageName)
            putExtra("strict", TimeLimits.isStrict(this@AppBlockAccessibilityService))
        })
    }

    override fun onInterrupt() {}
}
