package com.jextrex.vip;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

/**
 * Catatan: Service ini membuat tunnel VPN dan mengarahkan DNS ke
 * Cloudflare Family DNS (1.1.1.3) yang otomatis memblokir domain
 * dewasa/malware. Untuk filter DNS custom lanjutan perlu packet
 * forwarding (tun2socks), di luar scope MVP.
 */
public class DnsVpnService extends VpnService {
    private ParcelFileDescriptor pfd;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Builder b = new Builder();
        b.setSession("JEXTREX-VIP DNS Filter");
        b.addAddress("10.111.222.1", 24);
        b.addDnsServer("1.1.1.3");
        b.addDnsServer("1.0.0.3");
        b.addRoute("10.111.222.0", 24);
        b.setBlocking(true);
        pfd = b.establish();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (pfd != null) try { pfd.close(); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
