/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface TokenRefreshService {
    public boolean refreshMh5tkToken(Long var1);

    public boolean refreshWebSocketToken(Long var1);

    public void refreshAllAccountsTokens();

    public boolean needsRefresh(Long var1);
}

