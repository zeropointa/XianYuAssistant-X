/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface AccountService {
    public Long saveAccountAndCookie(String var1, String var2, String var3);

    public Long saveAccountAndCookie(String var1, String var2, String var3, String var4);

    public String getCookieByAccountId(Long var1);

    public String getCookieByUnb(String var1);

    public String getCookieByAccountNote(String var1);

    public boolean updateCookie(Long var1, String var2);

    public String getMh5tkByAccountId(Long var1);

    public Long getAccountIdByAccountNote(String var1);

    public Long getAccountIdByUnb(String var1);

    public boolean deleteAccountAndRelatedData(Long var1);

    public boolean updateCookieStatus(Long var1, Integer var2);

    public boolean updateCookieStatus(Long var1, Integer var2, boolean var3);

    public boolean updateAccountCookie(Long var1, String var2, String var3);

    public boolean updateAccountAutoConnect(Long var1, Integer var2);

    public String getOrGenerateDeviceId(Long var1, String var2);

    public boolean updateDeviceId(Long var1, String var2);

    public String getXianyuUserId(Long var1);
}

