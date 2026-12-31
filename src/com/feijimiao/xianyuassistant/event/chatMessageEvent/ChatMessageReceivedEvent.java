/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.springframework.context.ApplicationEvent
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import lombok.Generated;
import org.springframework.context.ApplicationEvent;

public class ChatMessageReceivedEvent
extends ApplicationEvent {
    private final ChatMessageData messageData;

    public ChatMessageReceivedEvent(Object source, ChatMessageData messageData) {
        super(source);
        this.messageData = messageData;
    }

    @Generated
    public ChatMessageData getMessageData() {
        return this.messageData;
    }
}

