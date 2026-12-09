package com.jextrex.vip;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class AppBlockerService extends AccessibilityService {

    private static final String[] BLOCKED = {
        "com.facebook.katana", "com.instagram.android",
        "com.zhiliaoapp.musically", "com.whatsapp",
        "com.twitter.android", "com.google.android.youtube"
    };

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence cs = event.getPackageName();
        if (cs == null) return;
        String pkg = cs.toString();
        if (pkg.equals(getPackageName())) return;

        boolean blocked = getSharedPreferences("jextrex", MODE_PRIVATE)
                .getBoolean("blocked", false);
        if (!blocked) return;

        for (String b : BLOCKED) {
            if (pkg.equals(b)) {
                Intent home = new Intent(Intent.ACTION_MAIN);
                home.addCategory(Intent.CATEGORY_HOME);
                home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(home);
                Toast.makeText(this,
                    "Aplikasi ini diblokir oleh JEXTREX-VIP",
                    Toast.LENGTH_SHORT).show();
                return;
            }
        }
    }

    @Override public void onInterrupt() {}
}
