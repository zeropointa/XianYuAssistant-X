/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface EmailNotifyService {
    public void sendWsDisconnectNotifyEmail(Long var1, String var2);

    public boolean isWsDisconnectNotifyEnabled();

    public void sendCookieExpireNotifyEmail(Long var1, String var2);

    public boolean isCookieExpireNotifyEnabled();

    public boolean isEmailConfigured();

    public String sendTestEmail();

    public void sendKamiAlertEmail(String var1, String var2, int var3, int var4);

    public void sendKamiStockOutEmail(String var1, String var2, String var3);

    public void sendAutoDeliveryFailEmail(String var1, String var2, String var3, String var4);

    public void sendCaptchaRequiredEmail(Long var1, String var2, String var3);
}

