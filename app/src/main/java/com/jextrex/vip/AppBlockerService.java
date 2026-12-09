package com.jextrex.vip;

import android.accessibilityservice.AccessibilityService;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppBlockerService extends AccessibilityService {
    
    private static AppBlockerService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    public static AppBlockerService getInstance() {
        return instance;
    }

    // Fungsi untuk mengambil Screenshot via Remote
    public void takeRemoteScreenshot(String parentPhone) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            takeScreenshot(android.view.Display.DEFAULT_DISPLAY, getMainExecutor(), new TakeScreenshotCallback() {
                @Override
                public void onSuccess(ScreenshotResult screenshotResult) {
                    Bitmap bitmap = Bitmap.wrapHardwareBuffer(screenshotResult.getHardwareBuffer(), screenshotResult.getColorSpace()).copy(Bitmap.Config.ARGB_8888, false);
                    try {
                        File file = new File(getExternalFilesDir(null), "remote_screen.png");
                        FileOutputStream out = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                        out.close();

                        new Thread(() -> {
                            String url = ImageUploader.upload(file);
                            String reply = url != null ? "Screenshot HP Anak: " + url : "Gagal upload screenshot.";
                            android.telephony.SmsManager.getDefault().sendTextMessage(parentPhone, null, reply, null, null);
                        }).start();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(int errorCode) {
                    android.telephony.SmsManager.getDefault().sendTextMessage(parentPhone, null, "Gagal ambil screenshot. Error: " + errorCode, null, null);
                }
            });
        }
    }

    // Fungsi untuk membuka aplikasi dari jarak jauh
    public void openAppRemotely(String packageName) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence cs = event.getPackageName();
        if (cs == null) return;
        String pkg = cs.toString();
        if (pkg.equals(getPackageName())) return;

        SharedPreferences prefs = getSharedPreferences("jextrex", MODE_PRIVATE);
        boolean manuallyBlocked = prefs.getBoolean("blocked", false);
        int dailyLimitMins = prefs.getInt("daily_limit", 0);

        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        boolean isBedtime = (hour >= 22 || hour < 6);
        boolean isLimitReached = false;
        
        if (dailyLimitMins > 0) {
            long todayUsage = getTodayUsage(this);
            isLimitReached = todayUsage >= (dailyLimitMins * 60 * 1000L);
        }

        if (!manuallyBlocked && !isBedtime && !isLimitReached) return;

        Set<String> blockedApps = prefs.getStringSet("blocked_apps", new HashSet<>());
        boolean shouldBlock = false;

        if (isLimitReached || isBedtime) {
            if (!pkg.startsWith("com.android.") && !pkg.contains("launcher")) shouldBlock = true;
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
    @Override public void onInterrupt() {}
}
