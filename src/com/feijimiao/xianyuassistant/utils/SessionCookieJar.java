/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  okhttp3.Cookie
 *  okhttp3.Cookie$Builder
 *  okhttp3.CookieJar
 *  okhttp3.HttpUrl
 *  okhttp3.OkHttpClient
 *  okhttp3.OkHttpClient$Builder
 */
package com.feijimiao.xianyuassistant.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;

public class SessionCookieJar
implements CookieJar {
    private static final String GOOFISH_DOMAIN = ".goofish.com";
    private final LinkedHashMap<String, String> cookieMap = new LinkedHashMap();

    public SessionCookieJar() {
    }

    public SessionCookieJar(String cookieStr) {
        this.initFromCookieString(cookieStr);
    }

    public SessionCookieJar(Map<String, String> cookies) {
        if (cookies != null) {
            this.cookieMap.putAll(cookies);
        }
    }

    public synchronized void initFromCookieString(String cookieStr) {
        this.cookieMap.clear();
        if (cookieStr != null && !cookieStr.isEmpty()) {
            String[] parts;
            for (String part : parts = cookieStr.split(";\\s*")) {
                int idx = part.indexOf(61);
                if (idx <= 0) continue;
                this.cookieMap.put(part.substring(0, idx), part.substring(idx + 1));
            }
        }
    }

    public synchronized String getCookieString() {
        if (this.cookieMap.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : this.cookieMap.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }

    public synchronized String getCookie(String name) {
        return this.cookieMap.get(name);
    }

    public synchronized Map<String, String> getCookieMap() {
        return new LinkedHashMap<String, String>(this.cookieMap);
    }

    public synchronized String getMh5tkToken() {
        String mh5tk = this.cookieMap.get("_m_h5_tk");
        if (mh5tk != null && mh5tk.contains("_")) {
            return mh5tk.split("_")[0];
        }
        return "";
    }

    public synchronized void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
        for (Cookie cookie : cookies) {
            if (cookie.name() == null || cookie.name().isEmpty()) continue;
            this.cookieMap.put(cookie.name(), cookie.value());
        }
    }

    public synchronized List<Cookie> loadForRequest(HttpUrl url) {
        String host;
        ArrayList<Cookie> result = new ArrayList<Cookie>();
        String cookieDomain = host = url.host();
        for (Map.Entry<String, String> entry : this.cookieMap.entrySet()) {
            try {
                result.add(new Cookie.Builder().name(entry.getKey()).value(entry.getValue()).domain(cookieDomain).path("/").build());
            }
            catch (IllegalArgumentException e) {
                try {
                    String topDomain = this.extractTopDomain(host);
                    result.add(new Cookie.Builder().name(entry.getKey()).value(entry.getValue()).domain(topDomain).path("/").build());
                }
                catch (Exception exception) {}
            }
        }
        return result;
    }

    private String extractTopDomain(String host) {
        if (host == null || host.isEmpty()) {
            return host;
        }
        String[] parts = host.split("\\.");
        if (parts.length >= 2) {
            return parts[parts.length - 2] + "." + parts[parts.length - 1];
        }
        return host;
    }

    public OkHttpClient createHttpClient() {
        return new OkHttpClient.Builder().cookieJar((CookieJar)this).connectTimeout(30L, TimeUnit.SECONDS).readTimeout(60L, TimeUnit.SECONDS).writeTimeout(30L, TimeUnit.SECONDS).followRedirects(true).build();
    }
}

