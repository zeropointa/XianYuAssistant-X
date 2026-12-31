/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import java.util.Map;

public interface RiskControlService {
    public boolean detectRiskControl(Map<String, Object> var1);

    public RiskControlResult handleRiskControl(Long var1, Map<String, Object> var2);

    public boolean isTokenExpired(Map<String, Object> var1);

    public static enum RiskControlResult {
        NORMAL,
        RISK_CONTROL_DETECTED,
        TOKEN_EXPIRED,
        RATE_LIMITED;

    }
}

