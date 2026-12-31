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
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent.lister;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.AutoReplyDelayService;
import com.feijimiao.xianyuassistant.service.AutoReplyService;
import com.feijimiao.xianyuassistant.service.reply.HumanTakeoverManager;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageEventAutoReplyListener {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ChatMessageEventAutoReplyListener.class);
    @Autowired
    private AutoReplyDelayService autoReplyDelayService;
    @Autowired
    private AccountService accountService;
    @Autowired
    private AutoReplyService autoReplyService;
    @Autowired
    private HumanTakeoverManager takeoverManager;

    @Order(value=10)
    @Async
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        ChatMessageData message = event.getMessageData();
        log.info("\u3010\u8d26\u53f7{}\u3011[AutoReplyListener]\u6536\u5230ChatMessageReceivedEvent\u4e8b\u4ef6: pnmId={}, contentType={}, senderUserId={}, msgContent={}, xyGoodsId={}, sId={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), message.getContentType(), message.getSenderUserId(), message.getMsgContent(), message.getXyGoodsId(), message.getSId()});
        try {
            if (message.getContentType() == null || message.getContentType() != 1) {
                log.debug("\u3010\u8d26\u53f7{}\u3011[AutoReplyListener]\u975e\u7528\u6237\u6d88\u606f\uff0c\u8df3\u8fc7: contentType={}", (Object)message.getXianyuAccountId(), (Object)message.getContentType());
                return;
            }
            String senderUserId = message.getSenderUserId();
            String ownUserId = this.accountService.getXianyuUserId(message.getXianyuAccountId());
            log.info("\u3010\u8d26\u53f7{}\u3011[AutoReplyListener]\u6d88\u606f\u53d1\u9001\u8005\u5224\u65ad: senderUserId={}, ownUserId={}, equals={}", new Object[]{message.getXianyuAccountId(), senderUserId, ownUserId, senderUserId != null && ownUserId != null && senderUserId.equals(ownUserId)});
            if (senderUserId != null && ownUserId != null && senderUserId.equals(ownUserId)) {
                log.info("\u3010\u8d26\u53f7{}\u3011[AutoReplyListener]\u81ea\u5df1\u53d1\u9001\u7684\u6d88\u606f\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d: senderUserId={}, ownUserId={}", new Object[]{message.getXianyuAccountId(), senderUserId, ownUserId});
                return;
            }
            if (message.getXyGoodsId() == null || message.getSId() == null) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u7f3a\u5c11\u5546\u54c1ID\u6216\u4f1a\u8bddID\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d: pnmId={}", (Object)message.getXianyuAccountId(), (Object)message.getPnmId());
                return;
            }
            if (message.getMsgContent() == null || message.getMsgContent().trim().isEmpty()) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5185\u5bb9\u4e3a\u7a7a\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d: pnmId={}", (Object)message.getXianyuAccountId(), (Object)message.getPnmId());
                return;
            }
            if (message.getSId() != null && this.takeoverManager.isTakenOver(message.getXianyuAccountId(), message.getSId())) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u4f1a\u8bdd\u5df2\u88ab\u4eba\u5de5\u63a5\u7ba1\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d: sId={}", (Object)message.getXianyuAccountId(), (Object)message.getSId());
                return;
            }
            if (!this.autoReplyService.isAutoReplyEnabled(message.getXianyuAccountId(), message.getXyGoodsId())) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u56de\u590d\u5f00\u5173\uff0c\u8df3\u8fc7: xyGoodsId={}", (Object)message.getXianyuAccountId(), (Object)message.getXyGoodsId());
                return;
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u7528\u6237\u6d88\u606f\uff08\u975e\u81ea\u5df1\u53d1\u9001\uff09\uff0c\u63d0\u4ea4\u5ef6\u65f6\u56de\u590d\u4efb\u52a1: xyGoodsId={}, sId={}, content={}", new Object[]{message.getXianyuAccountId(), message.getXyGoodsId(), message.getSId(), message.getMsgContent()});
            this.autoReplyDelayService.submitDelayTask(message);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u81ea\u52a8\u56de\u590d\u4e8b\u4ef6\u5f02\u5e38: pnmId={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), e});
        }
    }
}

