package com.jextrex.vip;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ImageUploader {
    public static String upload(File file) {
        try {
            String boundary = "*****";
            String crlf = "\r\n";
            HttpURLConnection conn = (HttpURLConnection) new URL("https://0x0.st").openConnection();
            conn.setDoOutput(true);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

            DataOutputStream request = new DataOutputStream(conn.getOutputStream());
            request.writeBytes("--" + boundary + crlf);
            request.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getName() + "\"" + crlf);
            request.writeBytes("Content-Type: image/png" + crlf + crlf);

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                request.write(buffer, 0, bytesRead);
            }
            fis.close();
            request.writeBytes(crlf + "--" + boundary + "--" + crlf);
            request.flush();
            request.close();

            if (conn.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String url = reader.readLine();
                reader.close();
                return url;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
