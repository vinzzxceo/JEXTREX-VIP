package com.jextrex.vip;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.telephony.SmsManager;
import android.widget.Toast;

public class AppInstallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        boolean isAdded = intent.getAction().equals(Intent.ACTION_PACKAGE_ADDED);
        String pkgName = intent.getDataString().replace("package:", "");
        
        // Abaikan jika yang diinstal adalah aplikasi ini sendiri
        if (pkgName.equals(context.getPackageName())) return;

        String actionText = isAdded ? "MENGINSTAL aplikasi baru: " : "MENGHAPUS aplikasi: ";
        String logMsg = actionText + pkgName;
        
        // 1. Simpan ke Log Aktivitas
        saveLog(context, logMsg);

        // 2. Kirim SMS ke Orang Tua
        SharedPreferences prefs = context.getSharedPreferences("jextrex", Context.MODE_PRIVATE);
        String parentPhone = prefs.getString("parent_phone", "");
        
        if (!parentPhone.isEmpty()) {
            try {
                SmsManager.getDefault().sendTextMessage(parentPhone, null, "JEXTREX Alert! Anak Anda " + logMsg, null, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveLog(Context ctx, String msg) {
        SharedPreferences prefs = ctx.getSharedPreferences("jextrex", Context.MODE_PRIVATE);
        String oldLogs = prefs.getString("activity_logs", "");
        String time = new java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());
        String newLogs = "[" + time + "] " + msg + "\n" + oldLogs;
        
        // Batasi maksimal 50 baris log agar tidak penuh
        String[] lines = newLogs.split("\n");
        if (lines.length > 50) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 50; i++) sb.append(lines[i]).append("\n");
            newLogs = sb.toString();
        }
        prefs.edit().putString("activity_logs", newLogs).apply();
    }
}
