/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface OrderReconciliationService {
    public void recordPendingReconciliation(Long var1, String var2, String var3, String var4);

    public void recordUncertainWsSend(Long var1, String var2, String var3);

    public boolean hasUncertainWsSend(Long var1, String var2);

    public void runReconciliationScan();
}

