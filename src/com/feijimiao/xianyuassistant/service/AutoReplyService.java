/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import java.util.List;

public interface AutoReplyService {
    public void executeAutoReply(ChatMessageData var1);

    public void executeAutoReply(List<ChatMessageData> var1);

    public boolean isAutoReplyEnabled(Long var1, String var2);
}

