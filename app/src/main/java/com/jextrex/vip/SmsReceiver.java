package com.jextrex.vip;

import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;

public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("jextrex", Context.MODE_PRIVATE);
        String parentPhone = prefs.getString("parent_phone", "");

        if (parentPhone.isEmpty()) return;

        Object[] pdus = (Object[]) intent.getExtras().get("pdus");
        if (pdus == null) return;
        
        SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdus[0]);
        String sender = sms.getOriginatingAddress();
        String message = sms.getMessageBody().trim().toUpperCase();

        if (sender == null || !sender.contains(parentPhone)) return;

        SmsManager smsMgr = SmsManager.getDefault();

        if (message.equals("JEXTREX LOCK")) {
            DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName admin = new ComponentName(context, JextrexDeviceAdminReceiver.class);
            if (dpm.isAdminActive(admin)) dpm.lockNow();
            saveLog(context, "Dikunci via SMS dari Orang Tua");
        } 
        else if (message.equals("JEXTREX LOC")) {
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            try {
                Location loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (loc == null) loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (loc != null) {
                    String mapUrl = "https://maps.google.com/?q=" + loc.getLatitude() + "," + loc.getLongitude();
                    smsMgr.sendTextMessage(sender, null, "Lokasi Anak: " + mapUrl, null, null);
                } else {
                    smsMgr.sendTextMessage(sender, null, "Lokasi tidak ditemukan.", null, null);
                }
            } catch (SecurityException e) {}
        }
        else if (message.equals("JEXTREX BLOCK")) {
            prefs.edit().putBoolean("blocked", true).apply();
            smsMgr.sendTextMessage(sender, null, "JEXTREX: Mode BLOKIR Aktif.", null, null);
        }
        else if (message.equals("JEXTREX UNBLOCK")) {
            prefs.edit().putBoolean("blocked", false).apply();
            smsMgr.sendTextMessage(sender, null, "JEXTREX: Mode BLOKIR Mati.", null, null);
        }
        else if (message.equals("JEXTREX STATUS")) {
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            int battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            boolean isBlocked = prefs.getBoolean("blocked", false);
            smsMgr.sendTextMessage(sender, null, "Baterai: " + battery + "%\nBlokir: " + (isBlocked ? "AKTIF" : "MATI"), null, null);
        }
        else if (message.equals("JEXTREX SCREEN")) {
            // Perintah Remote Screenshot
            smsMgr.sendTextMessage(sender, null, "Memproses screenshot HP anak, mohon tunggu...", null, null);
            if (AppBlockerService.getInstance() != null) {
                AppBlockerService.getInstance().takeRemoteScreenshot(sender);
            } else {
                smsMgr.sendTextMessage(sender, null, "Gagal: Izin Aksesibilitas JEXTREX belum aktif.", null, null);
            }
        }
        else if (message.startsWith("JEXTREX OPEN ")) {
            // Perintah Remote Buka APK
            String pkg = message.replace("JEXTREX OPEN ", "").trim().toLowerCase();
            if (AppBlockerService.getInstance() != null) {
                AppBlockerService.getInstance().openAppRemotely(pkg);
                smsMgr.sendTextMessage(sender, null, "Perintah membuka aplikasi " + pkg + " telah dikirim.", null, null);
            } else {
                smsMgr.sendTextMessage(sender, null, "Gagal: Izin Aksesibilitas belum aktif.", null, null);
            }
        }
    }

    private void saveLog(Context ctx, String msg) {
        SharedPreferences prefs = ctx.getSharedPreferences("jextrex", Context.MODE_PRIVATE);
        String oldLogs = prefs.getString("activity_logs", "");
        String time = new java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());
        prefs.edit().putString("activity_logs", "[" + time + "] " + msg + "\n" + oldLogs).apply();
    }
}
