/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XianyuSignUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(XianyuSignUtils.class);
    private static final String APP_KEY = "34839810";

    public static Map<String, String> parseCookies(String cookiesStr) {
        String[] cookieArray;
        HashMap<String, String> cookies = new HashMap<String, String>();
        if (cookiesStr == null || cookiesStr.isEmpty()) {
            return cookies;
        }
        for (String cookie : cookieArray = cookiesStr.split("; ")) {
            if (!cookie.contains("=")) continue;
            String[] parts = cookie.split("=", 2);
            cookies.put(parts[0].trim(), parts[1].trim());
        }
        return cookies;
    }

    public static String generateSign(String timestamp, String token, String data) {
        try {
            String msg = token + "&" + timestamp + "&34839810&" + data;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(msg.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xFF & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        }
        catch (Exception e) {
            log.error("\u751f\u6210\u7b7e\u540d\u5931\u8d25", (Throwable)e);
            return "";
        }
    }

    public static String extractToken(Map<String, String> cookies) {
        String mH5Tk = cookies.get("_m_h5_tk");
        if (mH5Tk != null && mH5Tk.contains("_")) {
            return mH5Tk.split("_")[0];
        }
        return "";
    }

    public static String formatCookies(Map<String, String> cookies) {
        if (cookies == null || cookies.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : cookies.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }
}

