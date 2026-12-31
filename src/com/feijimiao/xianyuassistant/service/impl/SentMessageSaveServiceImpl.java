/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.context.UserContext;
import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import com.feijimiao.xianyuassistant.mapper.XianyuChatMessageMapper;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.SentMessageSaveService;
import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SentMessageSaveServiceImpl
implements SentMessageSaveService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SentMessageSaveServiceImpl.class);
    @Autowired
    private XianyuChatMessageMapper chatMessageMapper;
    @Autowired
    private AccountService accountService;
    private static final int CONTENT_TYPE_MANUAL_REPLY = 999;
    private static final int CONTENT_TYPE_AI_ASSISTANT_REPLY = 888;
    private static final int CONTENT_TYPE_IMAGE_REPLY = 997;
    private static final int CONTENT_TYPE_AI_IMAGE_REPLY = 887;

    @Override
    @Async
    public void saveManualReply(Long accountId, String cid, String toId, String text, String xyGoodsId) {
        String username = UserContext.getUsername();
        this.saveSentMessage(accountId, cid, toId, text, 999, username != null ? username : "\u624b\u52a8\u56de\u590d", xyGoodsId);
    }

    @Override
    @Async
    public void saveAiAssistantReply(Long accountId, String cid, String toId, String text, String xyGoodsId) {
        this.saveSentMessage(accountId, cid, toId, text, 888, "AI\u52a9\u624b", xyGoodsId);
    }

    @Override
    @Async
    public void saveManualImageReply(Long accountId, String cid, String toId, String imageUrl, String xyGoodsId) {
        this.saveSentMessage(accountId, cid, toId, "[\u56fe\u7247]" + imageUrl, 997, "\u56fe\u7247\u56de\u590d", xyGoodsId);
    }

    @Override
    @Async
    public void saveAiImageReply(Long accountId, String cid, String toId, String imageUrl, String xyGoodsId) {
        this.saveSentMessage(accountId, cid, toId, "[\u56fe\u7247]" + imageUrl, 887, "\u81ea\u52a8\u56de\u590d", xyGoodsId);
    }

    private void saveSentMessage(Long accountId, String cid, String toId, String text, int contentType, String senderUserName, String xyGoodsId) {
        try {
            String ownUserId = this.accountService.getXianyuUserId(accountId);
            XianyuChatMessage message = new XianyuChatMessage();
            message.setXianyuAccountId(accountId);
            message.setLwp("/r/MessageSend/sendByReceiverScope");
            String pnmId = this.generatePnmId();
            message.setPnmId(pnmId);
            String cleanCid = cid.replace("@goofish", "");
            String sId = cleanCid + "@goofish";
            message.setSId(sId);
            message.setContentType(contentType);
            message.setMsgContent(text);
            message.setSenderUserId(ownUserId);
            message.setSenderUserName(senderUserName);
            message.setXyGoodsId(xyGoodsId);
            message.setMessageTime(System.currentTimeMillis());
            String completeMsg = String.format("{\"source\":\"%s\",\"contentType\":%d,\"cid\":\"%s\",\"toId\":\"%s\",\"xyGoodsId\":\"%s\",\"text\":\"%s\"}", senderUserName, contentType, cleanCid, toId, xyGoodsId != null ? xyGoodsId : "", text != null ? text.replace("\\", "\\\\").replace("\"", "\\\"") : "");
            message.setCompleteMsg(completeMsg);
            int result = this.chatMessageMapper.insert(message);
            if (result > 0) {
                log.info("\u3010\u8d26\u53f7{}\u3011[{}]\u6d88\u606f\u5165\u5e93\u6210\u529f: pnmId={}, cid={}, toId={}, xyGoodsId={}, text={}", new Object[]{accountId, senderUserName, pnmId, cid, toId, xyGoodsId, text.length() > 50 ? text.substring(0, 50) + "..." : text});
            } else {
                log.error("\u3010\u8d26\u53f7{}\u3011[{}]\u6d88\u606f\u5165\u5e93\u5931\u8d25: pnmId={}", new Object[]{accountId, senderUserName, pnmId});
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011[{}]\u6d88\u606f\u5165\u5e93\u5f02\u5e38: cid={}, toId={}", new Object[]{accountId, senderUserName, cid, toId, e});
        }
    }

    private String generatePnmId() {
        return System.currentTimeMillis() + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8) + ".PNM";
    }
}

