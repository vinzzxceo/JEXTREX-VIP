package com.jextrex.vip;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        EditText etPin = findViewById(R.id.etPin);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgot = findViewById(R.id.tvForgot);
        SharedPreferences p = getSharedPreferences("jextrex", MODE_PRIVATE);

        String savedPin = p.getString("pin", "");
        if (savedPin.isEmpty()) {
            btnLogin.setText("DAFTARKAN PIN BARU");
        }

        btnLogin.setOnClickListener(v -> {
            String input = etPin.getText().toString();
            if (input.length() < 4) {
                Toast.makeText(this, "PIN minimal 4 digit!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (savedPin.isEmpty()) {
                p.edit().putString("pin", input).apply();
                Toast.makeText(this, "PIN berhasil didaftarkan!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                if (input.equals(savedPin)) {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "PIN Salah!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvForgot.setOnClickListener(v -> {
            p.edit().clear().apply();
            Toast.makeText(this, "Data direset. Silakan daftar ulang.", Toast.LENGTH_SHORT).show();
            recreate();
        });
    }
}
