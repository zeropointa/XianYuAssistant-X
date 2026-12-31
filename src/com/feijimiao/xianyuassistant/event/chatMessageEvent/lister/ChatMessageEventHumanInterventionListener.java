/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.event.EventListener
 *  org.springframework.core.annotation.Order
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent.lister;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.AutoReplyDelayService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageEventHumanInterventionListener {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ChatMessageEventHumanInterventionListener.class);
    @Autowired
    private AutoReplyDelayService autoReplyDelayService;
    @Autowired
    private AccountService accountService;

    @Order(value=1)
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        ChatMessageData message = event.getMessageData();
        try {
            if (message.getContentType() == null || message.getContentType() != 1) {
                return;
            }
            String senderUserId = message.getSenderUserId();
            String ownUserId = this.accountService.getXianyuUserId(message.getXianyuAccountId());
            if (senderUserId == null || ownUserId == null || !senderUserId.equals(ownUserId)) {
                if (senderUserId != null && ownUserId != null) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011senderUserId\u4e0eownUserId\u4e0d\u5339\u914d\uff0c\u5356\u5bb6\u56de\u590d\u53ef\u80fd\u672a\u88ab\u8bc6\u522b: senderUserId={}, ownUserId={}, sId={}", new Object[]{message.getXianyuAccountId(), senderUserId, ownUserId, message.getSId()});
                }
                return;
            }
            if (message.getXyGoodsId() == null || message.getSId() == null) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u5356\u5bb6\u624b\u52a8\u56de\u590d\u7f3a\u5c11\u5546\u54c1ID\u6216\u4f1a\u8bddID\uff0c\u8df3\u8fc7\u4eba\u5de5\u63a5\u7ba1: pnmId={}", (Object)message.getXianyuAccountId(), (Object)message.getPnmId());
                return;
            }
            log.info("\u3010\u8d26\u53f7{}\u3011[HumanInterventionListener]\u68c0\u6d4b\u5230\u5356\u5bb6\u624b\u52a8\u56de\u590d\uff0c\u89e6\u53d1\u4eba\u5de5\u63a5\u7ba1: xyGoodsId={}, sId={}, content={}", new Object[]{message.getXianyuAccountId(), message.getXyGoodsId(), message.getSId(), message.getMsgContent()});
            this.autoReplyDelayService.recordSellerManualReply(message.getXianyuAccountId(), message.getXyGoodsId(), message.getSId());
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u4eba\u5de5\u5e72\u9884\u4e8b\u4ef6\u5f02\u5e38: pnmId={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), e});
        }
    }
}

