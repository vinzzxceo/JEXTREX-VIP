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
        EditText etLimit = findViewById(R.id.et_limit);
        TextView status = findViewById(R.id.tv_status);

        int currentLimit = getSharedPreferences("jextrex", MODE_PRIVATE).getInt("daily_limit", 0);
        if (currentLimit > 0) etLimit.setText(String.valueOf(currentLimit));

        updateStatus(status);

        block.setOnClickListener(v -> {
            boolean cur = getSharedPreferences("jextrex", MODE_PRIVATE).getBoolean("blocked", false);
            getSharedPreferences("jextrex", MODE_PRIVATE).edit().putBoolean("blocked", !cur).apply();
            updateStatus(status);
        });

        // Buka halaman pilih aplikasi
        pilihApp.setOnClickListener(v -> startActivity(new Intent(this, AppListActivity.class)));

        // Simpan batas waktu harian
        saveLimit.setOnClickListener(v -> {
            String limitStr = etLimit.getText().toString();
            if (!limitStr.isEmpty()) {
                int limit = Integer.parseInt(limitStr);
                getSharedPreferences("jextrex", MODE_PRIVATE).edit().putInt("daily_limit", limit).apply();
                Toast.makeText(this, "Batas waktu diset: " + limit + " menit/hari", Toast.LENGTH_SHORT).show();
            } else {
                getSharedPreferences("jextrex", MODE_PRIVATE).edit().putInt("daily_limit", 0).apply();
                Toast.makeText(this, "Batas waktu dihapus", Toast.LENGTH_SHORT).show();
            }
        });

        access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        usage.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));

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
            for (UsageStats usageStats : stats) {
                totalTimeInMs += usageStats.getTotalTimeInForeground();
            }
        }
        long minutes = (totalTimeInMs / 1000) / 60;
        tv.setText("Status Blokir: " + (blocked ? "AKTIF ✅" : "NONAKTIF ⛔")
                + "\n\nScreen Time Hari Ini: " + minutes + " Menit");
    }
}
