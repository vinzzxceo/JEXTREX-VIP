package com.jextrex.vip;

import android.accessibilityservice.AccessibilityService;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppBlockerService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence cs = event.getPackageName();
        if (cs == null) return;
        String pkg = cs.toString();
        if (pkg.equals(getPackageName())) return;

        SharedPreferences prefs = getSharedPreferences("jextrex", MODE_PRIVATE);
        boolean manuallyBlocked = prefs.getBoolean("blocked", false);
        int dailyLimitMins = prefs.getInt("daily_limit", 0); // 0 = tidak ada batas

        // 1. Cek Jam Tidur (22:00 - 06:00)
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        boolean isBedtime = (hour >= 22 || hour < 6);

        // 2. Cek Batas Waktu Harian (Daily Limit)
        boolean isLimitReached = false;
        if (dailyLimitMins > 0) {
            long todayUsage = getTodayUsage(this);
            isLimitReached = todayUsage >= (dailyLimitMins * 60 * 1000L);
        }

        // Jika Mode Blokir dimatikan, dan bukan jam tidur, dan limit belum tercapai -> Bebas
        if (!manuallyBlocked && !isBedtime && !isLimitReached) return;

        // 3. Ambil daftar aplikasi yang dicentang oleh orang tua
        Set<String> blockedApps = prefs.getStringSet("blocked_apps", new HashSet<>());
        
        // Jika limit tercapai atau jam tidur, blokir SEMUA aplikasi (kecuali sistem dasar)
        // Jika hanya mode blokir, blokir yang ada di list saja
        boolean shouldBlock = false;
        
        if (isLimitReached || isBedtime) {
            // Jangan blokir aplikasi sistem (launcher, dialer, dll)
            if (!isSystemApp(pkg)) shouldBlock = true;
        } else if (manuallyBlocked && blockedApps.contains(pkg)) {
            shouldBlock = true;
        }

        if (shouldBlock) {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(home);
            
            String pesan = "Aplikasi diblokir oleh JEXTREX.";
            if (isLimitReached) pesan = "Waktu main HP hari ini sudah habis!";
            else if (isBedtime) pesan = "Sudah jam tidur, HP dikunci!";
            
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
        }
    }

    // Fungsi hitung screen time hari ini
    private long getTodayUsage(Context ctx) {
        UsageStatsManager usm = (UsageStatsManager) ctx.getSystemService(Context.USAGE_STATS_SERVICE);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0);
        long startTime = cal.getTimeInMillis();
        long endTime = System.currentTimeMillis();
        List<UsageStats> stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime);
        long totalTime = 0;
        if (stats != null) {
            for (UsageStats s : stats) totalTime += s.getTotalTimeInForeground();
        }
        return totalTime;
    }

    // Cek apakah ini aplikasi sistem (biar Launcher/Telepon tidak ikut terblokir)
    private boolean isSystemApp(String pkg) {
        return pkg.startsWith("com.android.") || pkg.startsWith("com.google.android.") 
            || pkg.equals("com.whatsapp") == false && pkg.contains("launcher");
    }

    @Override public void onInterrupt() {}
}
