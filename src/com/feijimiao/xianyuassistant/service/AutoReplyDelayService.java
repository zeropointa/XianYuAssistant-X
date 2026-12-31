/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;

public interface AutoReplyDelayService {
    public void submitDelayTask(ChatMessageData var1);

    public void cancelDelayTask(Long var1, String var2);

    public int getPendingTaskCount();

    public void recordSellerManualReply(Long var1, String var2, String var3);

    public void shutdown();
}

