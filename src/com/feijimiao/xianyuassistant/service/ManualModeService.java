/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import java.util.Map;

public interface ManualModeService {
    public boolean isManualMode(String var1);

    public boolean isManualMode(Long var1, String var2);

    public String toggleManualMode(String var1);

    public String toggleManualMode(Long var1, String var2);

    public void enterManualMode(String var1);

    public void enterManualMode(Long var1, String var2);

    public void exitManualMode(String var1);

    public void exitManualMode(Long var1, String var2);

    public Map<String, Long> getAllManualModeConversations();

    public int cleanupExpiredManualModes();
}

