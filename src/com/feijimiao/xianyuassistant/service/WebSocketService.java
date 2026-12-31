/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.enums.WsSendStatus;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.function.Consumer;

public interface WebSocketService {
    public WsSendStatus sendMessageAwaitAck(Long var1, String var2, String var3, String var4);

    public WsSendStatus sendImageMessageAwaitAck(Long var1, String var2, String var3, String var4, int var5, int var6);

    public void completePendingResponse(Long var1, String var2, int var3);

    public void forceStopForRiskControl(Long var1, String var2);

    public void startAccountsStaggeredAsync(List<Long> var1);

    public Future<?> startAccountsStaggeredAsync(List<Long> var1, Consumer<Long> var2, Runnable var3);

    public boolean startWebSocket(Long var1);

    public boolean startWebSocketWithToken(Long var1, String var2);

    public boolean stopWebSocket(Long var1);

    public boolean isConnected(Long var1);

    public void stopAllWebSockets();

    public Map<Long, Boolean> getAllConnectionStates();

    public boolean beginStopping(Long var1);

    public void endStopping(Long var1);

    public boolean sendMessage(Long var1, String var2, String var3, String var4);

    public boolean sendMessageWithResult(Long var1, String var2, String var3, String var4);

    public boolean sendImageMessage(Long var1, String var2, String var3, String var4, int var5, int var6);

    public boolean sendImageMessageWithResult(Long var1, String var2, String var3, String var4, int var5, int var6);
}

