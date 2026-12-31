/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface CookieRefreshService {
    public boolean checkLoginStatus(Long var1);

    public boolean checkLoginStatusQuietly(Long var1);

    public boolean refreshCookie(Long var1);

    public String clearDuplicateCookies(String var1);
}

