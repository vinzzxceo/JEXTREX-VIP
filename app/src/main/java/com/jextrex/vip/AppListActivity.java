package com.jextrex.vip;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppListActivity extends Activity {

    private List<String> appNames = new ArrayList<>();
    private List<String> appPackages = new ArrayList<>();
    private Set<String> blockedApps = new HashSet<>();
    private AppAdapter adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_app_list);

        SharedPreferences prefs = getSharedPreferences("jextrex", MODE_PRIVATE);
        blockedApps = new HashSet<>(prefs.getStringSet("blocked_apps", new HashSet<>()));

        // Ambil semua aplikasi yang terinstal
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> packages = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo pkg : packages) {
            String pkgName = pkg.activityInfo.packageName;
            String appName = pkg.loadLabel(pm).toString();
            // Jangan tampilkan aplikasi kita sendiri
            if (!pkgName.equals(getPackageName())) {
                appPackages.add(pkgName);
                appNames.add(appName);
            }
        }

        ListView listView = findViewById(R.id.listApps);
        adapter = new AppAdapter();
        listView.setAdapter(adapter);

        Button btnSave = findViewById(R.id.btnSaveApps);
        btnSave.setOnClickListener(v -> {
            prefs.edit().putStringSet("blocked_apps", blockedApps).apply();
            Toast.makeText(this, "Daftar blokir berhasil disimpan!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private class AppAdapter extends ArrayAdapter<String> {
        AppAdapter() { super(AppListActivity.this, android.R.layout.simple_list_item_1, appNames); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(android.R.layout.simple_list_item_multiple_choice, parent, false);
            }
            TextView text = convertView.findViewById(android.R.id.text1);
            text.setTextColor(getResources().getColor(R.color.white));
            text.setText(appNames.get(position));

            CheckBox cb = (CheckBox) convertView;
            String pkg = appPackages.get(position);
            cb.setChecked(blockedApps.contains(pkg));

            cb.setOnClickListener(v -> {
                if (cb.isChecked()) blockedApps.add(pkg);
                else blockedApps.remove(pkg);
            });
            return convertView;
        }
    }
}
