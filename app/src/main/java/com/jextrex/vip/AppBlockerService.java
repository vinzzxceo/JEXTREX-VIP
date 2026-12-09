package com.jextrex.vip;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
import java.util.Calendar;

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

        boolean manuallyBlocked = getSharedPreferences("jextrex", MODE_PRIVATE).getBoolean("blocked", false);
        
        // Logika Jam Tidur (Jam 22:00 - 06:00 Pagi)
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        boolean isBedtime = (hour >= 22 || hour < 6);

        if (!manuallyBlocked && !isBedtime) return;

        for (String b : BLOCKED) {
            if (pkg.equals(b)) {
                Intent home = new Intent(Intent.ACTION_MAIN);
                home.addCategory(Intent.CATEGORY_HOME);
                home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(home);
                
                String pesan = isBedtime ? "Waktunya tidur! HP dikunci oleh JEXTREX." : "Aplikasi ini diblokir oleh JEXTREX-VIP";
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
                return;
            }
        }
    }
    @Override public void onInterrupt() {}
}
