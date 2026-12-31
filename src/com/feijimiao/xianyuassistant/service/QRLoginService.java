/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.controller.dto.QRLoginResponse;
import com.feijimiao.xianyuassistant.controller.dto.QRStatusResponse;
import java.util.Map;

public interface QRLoginService {
    public QRLoginResponse generateQRCode();

    public QRLoginResponse generateQRCode(Long var1);

    public QRStatusResponse getSessionStatus(String var1);

    public Map<String, String> getSessionCookies(String var1);

    public void cleanupExpiredSessions();
}

