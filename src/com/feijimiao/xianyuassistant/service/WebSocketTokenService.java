/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface WebSocketTokenService {
    public String getAccessToken(Long var1);

    public void saveToken(Long var1, String var2);

    public void clearToken(Long var1);

    public void clearCaptchaWait(Long var1);

    public String refreshToken(Long var1);
}

