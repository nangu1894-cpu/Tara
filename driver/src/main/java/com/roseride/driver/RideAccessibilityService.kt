package com.roseride.driver

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class RideAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(
        event: AccessibilityEvent?
    ) {
        // Ride monitoring is not enabled yet.
        // Third-party app integration requires
        // appropriate authorization and testing.
    }

    override fun onInterrupt() {
        // Accessibility service interrupted.
    }
}
