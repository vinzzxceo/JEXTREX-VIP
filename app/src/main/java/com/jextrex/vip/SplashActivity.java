package com.jextrex.vip;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

public class SplashActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.imgLogo);
        logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.zoom_in));
        logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        new Handler().postDelayed(() -> {
            SharedPreferences p = getSharedPreferences("jextrex", MODE_PRIVATE);
            if (p.getBoolean("consent", false)) {
                // Jika sudah setuju, cek apakah sudah login/daftar PIN
                if (p.getString("pin", "").isEmpty()) {
                    startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                } else {
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                }
            } else {
                startActivity(new Intent(SplashActivity.this, ConsentActivity.class));
            }
            finish();
        }, 2500); // 2.5 detik loading
    }
}
