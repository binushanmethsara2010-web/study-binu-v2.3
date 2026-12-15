package com.binu.tracker;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
import java.util.HashSet;

public class BlockerService extends AccessibilityService {
    private long lastToast = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || e.getPackageName() == null) return;
        SharedPreferences p = getSharedPreferences("blk", 0);
        long now = System.currentTimeMillis();
        if (now >= p.getLong("until", 0)) return;
        if (!p.getStringSet("pk", new HashSet<String>()).contains(e.getPackageName().toString())) return;
        performGlobalAction(GLOBAL_ACTION_HOME);
        if (now - lastToast > 3000) {
            lastToast = now;
            Toast.makeText(this, "Stay focused - your study timer is running", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onInterrupt() { }
}
