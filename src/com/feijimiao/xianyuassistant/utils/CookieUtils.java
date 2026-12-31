/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CookieUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(CookieUtils.class);

    public static Map<String, String> parseCookies(String cookieStr) {
        String[] pairs;
        HashMap<String, String> cookies = new HashMap<String, String>();
        if (cookieStr == null || cookieStr.isEmpty()) {
            return cookies;
        }
        for (String pair : pairs = cookieStr.split("; ")) {
            if (!pair.contains("=")) continue;
            String[] parts = pair.split("=", 2);
            cookies.put(parts[0].trim(), parts[1].trim());
        }
        return cookies;
    }

    public static String formatCookies(Map<String, String> cookies) {
        if (cookies == null || cookies.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        cookies.forEach((key, value) -> {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append((String)key).append("=").append((String)value);
        });
        return sb.toString();
    }

    public static String extractToken(String cookieStr) {
        Map<String, String> cookies = CookieUtils.parseCookies(cookieStr);
        String mh5tk = cookies.get("_m_h5_tk");
        if (mh5tk != null && mh5tk.contains("_")) {
            return mh5tk.split("_")[0];
        }
        return "";
    }

    public static String generateSign(String timestamp, String token, String data) {
        String appKey = "34839810";
        String msg = token + "&" + timestamp + "&" + appKey + "&" + data;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(msg.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xFF & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        }
        catch (NoSuchAlgorithmException e) {
            log.error("\u751f\u6210\u7b7e\u540d\u5931\u8d25", (Throwable)e);
            return "";
        }
    }
}

