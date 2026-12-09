package com.jextrex.vip;

import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;
import android.widget.Toast;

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
        String message = sms.getMessageBody().trim();

        // Pastikan hanya menerima perintah dari nomor orang tua
        if (sender == null || !sender.contains(parentPhone)) return;

        if (message.equalsIgnoreCase("JEXTREX LOCK")) {
            // Perintah Kunci Layar HP
            DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName admin = new ComponentName(context, JextrexDeviceAdminReceiver.class);
            if (dpm.isAdminActive(admin)) {
                dpm.lockNow();
                Toast.makeText(context, "HP Dikunci oleh Orang Tua via SMS", Toast.LENGTH_LONG).show();
            }
        } 
        else if (message.equalsIgnoreCase("JEXTREX LOC")) {
            // Perintah Lacak Lokasi
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            try {
                Location loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (loc == null) loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);

                if (loc != null) {
                    String mapUrl = "https://maps.google.com/?q=" + loc.getLatitude() + "," + loc.getLongitude();
                    SmsManager.getDefault().sendTextMessage(sender, null, "Lokasi Anak: " + mapUrl, null, null);
                } else {
                    SmsManager.getDefault().sendTextMessage(sender, null, "Lokasi tidak ditemukan (GPS mati).", null, null);
                }
            } catch (SecurityException e) {
                SmsManager.getDefault().sendTextMessage(sender, null, "Izin lokasi ditolak.", null, null);
            }
        }
    }
}
