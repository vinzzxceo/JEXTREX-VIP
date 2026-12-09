package com.jextrex.vip;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class LogActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_log);

        TextView tvLogs = findViewById(R.id.tvLogs);
        Button btnClear = findViewById(R.id.btnClearLogs);
        SharedPreferences prefs = getSharedPreferences("jextrex", MODE_PRIVATE);

        String logs = prefs.getString("activity_logs", "Belum ada aktivitas tercatat.");
        tvLogs.setText(logs);

        btnClear.setOnClickListener(v -> {
            prefs.edit().remove("activity_logs").apply();
            tvLogs.setText("Belum ada aktivitas tercatat.");
            Toast.makeText(this, "Log dibersihkan", Toast.LENGTH_SHORT).show();
        });
    }
}
