package com.jextrex.vip;

import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        Button block = findViewById(R.id.btn_block);
        Button access = findViewById(R.id.btn_accessibility);
        Button usage = findViewById(R.id.btn_usage);
        Button vpn = findViewById(R.id.btn_vpn);
        TextView status = findViewById(R.id.tv_status);

        update(status);

        block.setOnClickListener(v -> {
            boolean cur = getSharedPreferences("jextrex", MODE_PRIVATE)
                    .getBoolean("blocked", false);
            getSharedPreferences("jextrex", MODE_PRIVATE)
                    .edit().putBoolean("blocked", !cur).apply();
            update(status);
        });

        access.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        usage.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));

        vpn.setOnClickListener(v -> {
            Intent i = VpnService.prepare(this);
            if (i != null) startActivity(i);
            else startService(new Intent(this, DnsVpnService.class));
        });
    }

    private void update(TextView tv) {
        boolean blocked = getSharedPreferences("jextrex", MODE_PRIVATE)
                .getBoolean("blocked", false);
        tv.setText("Status Blokir: " + (blocked ? "AKTIF ✅" : "NONAKTIF ⛔")
                + "\nGunakan tombol di bawah untuk konfigurasi izin.");
    }
}
