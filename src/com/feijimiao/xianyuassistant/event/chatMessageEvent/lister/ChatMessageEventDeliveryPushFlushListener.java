/*
 * 补发监听：买家发来任意消息时，把之前因 WebSocket 未就绪/未定位会话而暂存的发货内容补发到聊天框。
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent.lister;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.service.DeliveryChatPusher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageEventDeliveryPushFlushListener {
    private static final Logger log = LoggerFactory.getLogger(ChatMessageEventDeliveryPushFlushListener.class);

    @Autowired
    private DeliveryChatPusher deliveryChatPusher;

    @Async
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        try {
            ChatMessageData message = event.getMessageData();
            if (message == null) {
                return;
            }
            this.deliveryChatPusher.flushPending(message.getXianyuAccountId(), message.getOrderId(),
                    message.getSenderUserId(), message.getSId());
        } catch (Throwable t) {
            log.warn("补发暂存发货信息失败: {}", t.getMessage());
        }
    }
}
