package com.jextrex.vip;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

import fi.iki.elonen.NanoHTTPD;

public class ScreenStreamService extends Service {
    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private MjpegServer server;
    private static final int PORT = 8080;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForegroundServiceNotification();

        int resultCode = intent.getIntExtra("resultCode", 0);
        Intent data = intent.getParcelableExtra("data");

        MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        mediaProjection = mpm.getMediaProjection(resultCode, data);

        WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics metrics = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(metrics);
        int width = metrics.widthPixels;
        int height = metrics.heightPixels;
        int density = metrics.densityDpi;

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
        virtualDisplay = mediaProjection.createVirtualDisplay("JextrexScreen",
                width, height, density, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.getSurface(), null, null);

        server = new MjpegServer();
        try {
            server.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return START_STICKY;
    }

    private void startForegroundServiceNotification() {
        String channelId = "jextrex_stream";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Screen Streaming", NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
        Notification notification = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ?
                new Notification.Builder(this, channelId).setContentTitle("JEXTREX Live Stream").setContentText("Orang tua sedang menonton layar...").setSmallIcon(android.R.drawable.ic_menu_camera).build() :
                new Notification.Builder(this).setContentTitle("JEXTREX Live Stream").build();
        startForeground(1, notification);
    }

    // Class Server MJPEG
    private class MjpegServer extends NanoHTTPD {
        public MjpegServer() {
            super(PORT);
        }

        @Override
        public Response serve(IHTTPSession session) {
            if (session.getUri().equals("/")) {
                return newChunkedResponse(Response.Status.OK, "text/html", generateHtml());
            } else if (session.getUri().equals("/stream")) {
                return newChunkedResponse(Response.Status.OK, "multipart/x-mixed-replace; boundary=frame", generateStream());
            }
            return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "404 Not Found");
        }

        private InputStream generateHtml() {
            String html = "<html><body style='background:black;text-align:center;color:white;'>" +
                    "<h2>JEXTREX LIVE SCREEN</h2>" +
                    "<img src='/stream' style='width:90%;border:2px solid cyan;' />" +
                    "</body></html>";
            return new java.io.ByteArrayInputStream(html.getBytes());
        }

        private InputStream generateStream() {
            return new InputStream() {
                @Override
                public int read() throws IOException {
                    Image image = imageReader.acquireLatestImage();
                    if (image != null) {
                        ByteBuffer buffer = image.getPlanes()[0].getBuffer();
                        byte[] bytes = new byte[buffer.remaining()];
                        buffer.get(bytes);
                        image.close();
                        
                        // Format JPEG boundary
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        String header = "--frame\r\nContent-Type: image/jpeg\r\n\r\n";
                        out.write(header.getBytes());
                        out.write(bytes);
                        out.write("\r\n".getBytes());
                        return out.toByteArray()[0]; // Sederhana untuk demo
                    }
                    return -1;
                }
            };
        }
    }

    @Override
    public void onDestroy() {
        if (virtualDisplay != null) virtualDisplay.release();
        if (imageReader != null) imageReader.close();
        if (mediaProjection != null) mediaProjection.stop();
        if (server != null) server.stop();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }
}
