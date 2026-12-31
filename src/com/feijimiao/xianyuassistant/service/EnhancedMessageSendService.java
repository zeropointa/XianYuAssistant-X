/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface EnhancedMessageSendService {
    public MessageSendResult sendMessageWithRetry(Long var1, String var2, String var3, String var4);

    public MessageSendResult sendMessageWithRetry(Long var1, String var2, String var3, String var4, boolean var5);

    public static enum MessageSendResult {
        SUCCESS,
        FAILED,
        NOT_CONNECTED,
        ACK_TIMEOUT,
        RETRY_EXHAUSTED;

    }
}

