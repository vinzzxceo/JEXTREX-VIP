package com.jextrex.vip;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

public class ConsentActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences p = getSharedPreferences("jextrex", MODE_PRIVATE);
        if (p.getBoolean("consent", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish(); return;
        }
        setContentView(R.layout.activity_consent);
        Button agree = findViewById(R.id.btn_agree);
        Button decline = findViewById(R.id.btn_decline);
        agree.setOnClickListener(v -> {
            p.edit().putBoolean("consent", true).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        decline.setOnClickListener(v -> finishAffinity());
    }
}
