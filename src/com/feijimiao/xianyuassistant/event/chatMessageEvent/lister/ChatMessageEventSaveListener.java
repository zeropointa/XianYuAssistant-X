/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.BeanUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.event.EventListener
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent.lister;

import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.mapper.XianyuChatMessageMapper;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageEventSaveListener {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ChatMessageEventSaveListener.class);
    @Autowired
    private XianyuChatMessageMapper chatMessageMapper;

    @Async
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        ChatMessageData messageData = event.getMessageData();
        XianyuChatMessage message = new XianyuChatMessage();
        BeanUtils.copyProperties((Object)messageData, (Object)message);
        log.info("\u3010\u8d26\u53f7{}\u3011[SaveListener]\u6536\u5230ChatMessageReceivedEvent\u4e8b\u4ef6: pnmId={}, contentType={}, msgContent={}, orderId={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), message.getContentType(), message.getMsgContent(), messageData.getOrderId()});
        try {
            XianyuChatMessage existing = this.chatMessageMapper.findByPnmId(message.getXianyuAccountId(), message.getPnmId());
            if (existing != null) {
                log.info("\u3010\u8d26\u53f7{}\u3011[SaveListener]\u6d88\u606f\u5df2\u5b58\u5728\uff0c\u8df3\u8fc7\u4fdd\u5b58: pnmId={}", (Object)message.getXianyuAccountId(), (Object)message.getPnmId());
                return;
            }
            int result = this.chatMessageMapper.insert(message);
            if (result > 0) {
                log.info("\u3010\u8d26\u53f7{}\u3011[SaveListener]\u6d88\u606f\u4fdd\u5b58\u6210\u529f: pnmId={}, id={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), message.getId()});
            } else {
                log.error("\u3010\u8d26\u53f7{}\u3011[SaveListener]\u4fdd\u5b58\u6d88\u606f\u5931\u8d25: pnmId={}", (Object)message.getXianyuAccountId(), (Object)message.getPnmId());
            }
        }
        catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                log.info("\u3010\u8d26\u53f7{}\u3011[SaveListener]\u6d88\u606fID\u51b2\u7a81\uff0c\u8df3\u8fc7\u4fdd\u5b58: pnmId={}", (Object)message.getXianyuAccountId(), (Object)message.getPnmId());
            }
            log.error("\u3010\u8d26\u53f7{}\u3011[SaveListener]\u5f02\u6b65\u4fdd\u5b58\u6d88\u606f\u5f02\u5e38: pnmId={}, error={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), e.getMessage(), e});
        }
    }
}

