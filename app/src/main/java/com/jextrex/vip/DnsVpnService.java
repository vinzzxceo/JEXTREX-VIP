package com.jextrex.vip;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

public class DnsVpnService extends VpnService {
    private ParcelFileDescriptor pfd;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Builder b = new Builder();
        b.setSession("JEXTREX DNS Filter");
        b.addAddress("10.111.222.1", 32);
        // Menggunakan DNS Cloudflare Family (Otomatis blokir konten dewasa & malware)
        b.addDnsServer("1.1.1.3");
        b.addDnsServer("1.0.0.3");
        // Rute hanya untuk DNS (mencegah internet mati total jika tidak pakai proxy)
        b.addRoute("10.111.222.0", 24); 
        b.setBlocking(true);
        
        try {
            pfd = b.establish();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (pfd != null) try { pfd.close(); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
