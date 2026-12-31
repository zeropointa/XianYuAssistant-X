/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.websocket;

import java.util.Map;

public interface WebSocketMessageHandler {
    public void handleMessage(String var1, Map<String, Object> var2);

    public void handleHeartbeat(String var1);

    public void handleError(String var1, Exception var2);
}

