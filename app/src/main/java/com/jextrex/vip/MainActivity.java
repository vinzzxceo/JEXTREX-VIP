package com.jextrex.vip;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        Button block = findViewById(R.id.btn_block);
        Button access = findViewById(R.id.btn_accessibility);
        Button usage = findViewById(R.id.btn_usage);
        Button vpn = findViewById(R.id.btn_vpn);
        Button admin = findViewById(R.id.btn_admin);
        Button logout = findViewById(R.id.btn_logout);
        Button pilihApp = findViewById(R.id.btn_pilih_app);
        Button saveLimit = findViewById(R.id.btn_save_limit);
        Button savePhone = findViewById(R.id.btn_save_phone);
        Button btnSmsPerm = findViewById(R.id.btn_permissions_sms);
        Button btnViewLogs = findViewById(R.id.btn_view_logs);
        Button btnLiveScreen = findViewById(R.id.btn_live_screen);
        
        EditText etLimit = findViewById(R.id.et_limit);
        EditText etPhone = findViewById(R.id.et_parent_phone);
        TextView status = findViewById(R.id.tv_status);

        int currentLimit = getSharedPreferences("jextrex", MODE_PRIVATE).getInt("daily_limit", 0);
        if (currentLimit > 0) etLimit.setText(String.valueOf(currentLimit));

        String parentPhone = getSharedPreferences("jextrex", MODE_PRIVATE).getString("parent_phone", "");
        if (!parentPhone.isEmpty()) etPhone.setText(parentPhone);

        updateStatus(status);

        block.setOnClickListener(v -> {
            boolean cur = getSharedPreferences("jextrex", MODE_PRIVATE).getBoolean("blocked", false);
            getSharedPreferences("jextrex", MODE_PRIVATE).edit().putBoolean("blocked", !cur).apply();
            updateStatus(status);
        });

        pilihApp.setOnClickListener(v -> startActivity(new Intent(this, AppListActivity.class)));
        btnViewLogs.setOnClickListener(v -> startActivity(new Intent(this, LogActivity.class)));
        btnLiveScreen.setOnClickListener(v -> {
            android.media.projection.MediaProjectionManager mpm = (android.media.projection.MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            startActivityForResult(mpm.createScreenCaptureIntent(), 100);
        });

        saveLimit.setOnClickListener(v -> {
            String limitStr = etLimit.getText().toString();
            int limit = limitStr.isEmpty() ? 0 : Integer.parseInt(limitStr);
            getSharedPreferences("jextrex", MODE_PRIVATE).edit().putInt("daily_limit", limit).apply();
            Toast.makeText(this, limit > 0 ? "Batas diset: " + limit + " menit" : "Batas dihapus", Toast.LENGTH_SHORT).show();
        });

        savePhone.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            getSharedPreferences("jextrex", MODE_PRIVATE).edit().putString("parent_phone", phone).apply();
            Toast.makeText(this, "Nomor orang tua disimpan: " + phone, Toast.LENGTH_SHORT).show();
        });

        access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        usage.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        
        btnSmsPerm.setOnClickListener(v -> {
            // Buka pengaturan izin aplikasi
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(android.net.Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            Toast.makeText(this, "Aktifkan izin SMS & Lokasi di menu Izin", Toast.LENGTH_LONG).show();
        });

        admin.setOnClickListener(v -> {
            ComponentName adminComponent = new ComponentName(this, JextrexDeviceAdminReceiver.class);
            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
            startActivity(intent);
        });

        vpn.setOnClickListener(v -> {
            Intent i = VpnService.prepare(this);
            if (i != null) startActivity(i);
            else startService(new Intent(this, DnsVpnService.class));
        });

        logout.setOnClickListener(v -> {
            getSharedPreferences("jextrex", MODE_PRIVATE).edit().remove("pin").apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void updateStatus(TextView tv) {
        boolean blocked = getSharedPreferences("jextrex", MODE_PRIVATE).getBoolean("blocked", false);
        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0);
        long startTime = cal.getTimeInMillis();
        long endTime = System.currentTimeMillis();
        
        List<UsageStats> stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime);
        long totalTimeInMs = 0;
        
        if (stats != null) {
            // Urutkan aplikasi dari yang paling lama dipakai
            Collections.sort(stats, (o1, o2) -> Long.compare(o2.getTotalTimeInForeground(), o1.getTotalTimeInForeground()));
            
            StringBuilder topApps = new StringBuilder("\n\nTop 3 Aplikasi:\n");
            int count = 0;
            for (UsageStats s : stats) {
                long mins = (s.getTotalTimeInForeground() / 1000) / 60;
                if (mins > 0 && count < 3) {
                    // Ambil nama package (bisa disederhanakan)
                    String pkgName = s.getPackageName();
                    String appName = pkgName.substring(pkgName.lastIndexOf(".") + 1);
                    topApps.append("- ").append(appName).append(": ").append(mins).append(" mnt\n");
                    count++;
                }
                totalTimeInMs += s.getTotalTimeInForeground();
            }
            long totalMinutes = (totalTimeInMs / 1000) / 60;
            
            tv.setText("Status Blokir: " + (blocked ? "AKTIF ✅" : "NONAKTIF ⛔")
                    + "\nTotal Screen Time: " + totalMinutes + " Menit" + topApps.toString());
        } else {
            tv.setText("Status Blokir: " + (blocked ? "AKTIF ✅" : "NONAKTIF ⛔") + "\n\n(Butuh Izin Usage Stats)");
        }
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            Intent serviceIntent = new Intent(this, ScreenStreamService.class);
            serviceIntent.putExtra("resultCode", resultCode);
            serviceIntent.putExtra("data", data);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }
            Toast.makeText(this, "LIVE STREAM AKTIF! Buka browser di HP lain: http://IP_HP_ANAK:8080", Toast.LENGTH_LONG).show();
        }
    }
}
