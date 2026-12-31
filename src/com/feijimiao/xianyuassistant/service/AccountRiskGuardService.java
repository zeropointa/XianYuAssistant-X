/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import java.util.Map;

public interface AccountRiskGuardService {
    public boolean isOperationAllowed(Long var1, String var2);

    public boolean isSessionRenewalCooled(Long var1);

    public void recordSuccess(Long var1, String var2);

    public void recordFailure(Long var1, String var2, String var3, String var4, String var5);

    public void recordSessionExpired(Long var1, String var2, String var3);

    public Map<String, Object> getRiskStatus(Long var1);

    public Map<String, Object> getRiskLogs(Long var1, int var2);

    public boolean clearRiskStateManually(Long var1, String var2);

    public void evictAccountCache(Long var1);
}

