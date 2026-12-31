/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.rag.DynamicAIChatClientManager;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoReplyRecord;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.bo.AutoReplyTriggerContext;
import com.feijimiao.xianyuassistant.enums.WsSendStatus;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.mapper.XianyuChatMessageMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoReplyRecordMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.service.AIService;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.AutoReplyService;
import com.feijimiao.xianyuassistant.service.SentMessageSaveService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.service.reply.ReplyStrategy;
import com.feijimiao.xianyuassistant.service.reply.ReplyStrategyResolver;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AutoReplyServiceImpl
implements AutoReplyService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoReplyServiceImpl.class);
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsAutoReplyRecordMapper autoReplyRecordMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;
    @Autowired
    private XianyuChatMessageMapper chatMessageMapper;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private AccountRiskGuardService accountRiskGuardService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    @Autowired(required=false)
    private AIService aiService;
    @Autowired
    private DynamicAIChatClientManager dynamicAIChatClientManager;
    @Autowired
    private SentMessageSaveService sentMessageSaveService;
    @Autowired
    private AccountService accountService;
    @Autowired
    private ReplyStrategyResolver replyStrategyResolver;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void executeAutoReply(ChatMessageData messageData) {
        if (messageData == null) {
            log.warn("\u6d88\u606f\u6570\u636e\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u6267\u884c\u81ea\u52a8\u56de\u590d");
            return;
        }
        this.executeAutoReply(Collections.singletonList(messageData));
    }

    @Override
    public void executeAutoReply(List<ChatMessageData> messageList) {
        block28: {
            if (messageList == null || messageList.isEmpty()) {
                log.warn("\u6d88\u606f\u5217\u8868\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u6267\u884c\u81ea\u52a8\u56de\u590d");
                return;
            }
            ChatMessageData lastMessage = messageList.get(messageList.size() - 1);
            Long accountId = lastMessage.getXianyuAccountId();
            String xyGoodsId = lastMessage.getXyGoodsId();
            String sId = lastMessage.getSId();
            String pnmId = lastMessage.getPnmId();
            String buyerMessage = messageList.stream().map(ChatMessageData::getMsgContent).reduce((a, b) -> a + "\n" + b).orElse("");
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u6267\u884c\u81ea\u52a8\u56de\u590d: xyGoodsId={}, sId={}, \u89e6\u53d1\u6d88\u606f\u6570={}, buyerMessage={}", new Object[]{accountId, xyGoodsId, sId, messageList.size(), buyerMessage});
            if (!this.accountRiskGuardService.isOperationAllowed(accountId, "WS_SEND")) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u8d26\u53f7\u98ce\u63a7\u72b6\u6001\u7981\u6b62\u81ea\u52a8\u56de\u590d\uff0c\u8df3\u8fc7\u7b56\u7565\u8c03\u7528: sId={}", (Object)accountId, (Object)sId);
                return;
            }
            if (!this.webSocketService.isConnected(accountId)) {
                log.info("\u3010\u8d26\u53f7{}\u3011WebSocket \u672a\u8fde\u63a5\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d\u7b56\u7565\u8c03\u7528: sId={}", (Object)accountId, (Object)sId);
                return;
            }
            Long recordIdForFailure = null;
            try {
                String cid;
                int insertResult;
                if (!this.isAnyReplyEnabled(accountId, xyGoodsId)) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u4efb\u4f55\u56de\u590d\u5f00\u5173: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                    return;
                }
                XianyuGoodsInfo goodsInfo = (XianyuGoodsInfo)this.goodsInfoMapper.selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodsId)).eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId));
                if (goodsInfo == null) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230\u5546\u54c1\u4fe1\u606f: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                    return;
                }
                ReplyStrategy strategy = this.replyStrategyResolver.resolve(messageList);
                if (strategy == null) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u65e0\u53ef\u7528\u56de\u590d\u7b56\u7565: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                    return;
                }
                AutoReplyTriggerContext triggerContext = new AutoReplyTriggerContext();
                ArrayList<AutoReplyTriggerContext.TriggerMessage> triggerMessages = new ArrayList<AutoReplyTriggerContext.TriggerMessage>();
                for (ChatMessageData msg : messageList) {
                    AutoReplyTriggerContext.TriggerMessage tm = new AutoReplyTriggerContext.TriggerMessage();
                    tm.setPnmId(msg.getPnmId());
                    tm.setSenderUserId(msg.getSenderUserId());
                    tm.setSenderUserName(msg.getSenderUserName());
                    tm.setMsgContent(msg.getMsgContent());
                    tm.setMessageTime(msg.getMessageTime());
                    triggerMessages.add(tm);
                }
                triggerContext.setTriggerMessages(triggerMessages);
                XianyuGoodsAutoReplyRecord record = new XianyuGoodsAutoReplyRecord();
                record.setXianyuAccountId(accountId);
                record.setXianyuGoodsId(goodsInfo.getId());
                record.setXyGoodsId(xyGoodsId);
                record.setSId(sId);
                record.setPnmId(pnmId);
                record.setBuyerUserId(lastMessage.getSenderUserId());
                record.setBuyerUserName(lastMessage.getSenderUserName());
                record.setBuyerMessage(buyerMessage);
                record.setState(0);
                try {
                    insertResult = this.autoReplyRecordMapper.insert(record);
                }
                catch (Exception e) {
                    if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u8be5\u6d88\u606f\u5df2\u5904\u7406\u8fc7\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d: sId={}, pnmId={}", new Object[]{accountId, sId, pnmId});
                        return;
                    }
                    throw e;
                }
                if (insertResult <= 0) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u521b\u5efa\u56de\u590d\u8bb0\u5f55\u5931\u8d25", (Object)accountId);
                    return;
                }
                recordIdForFailure = record.getId();
                ReplyStrategy.ReplyResult replyResult = strategy.execute(messageList);
                if (!replyResult.isSuccess() || replyResult.getItems() == null || replyResult.getItems().isEmpty()) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u56de\u590d\u7b56\u7565\u672a\u751f\u6210\u6709\u6548\u5185\u5bb9", (Object)accountId);
                    this.updateRecordState(record.getId(), -1, null);
                    return;
                }
                if (replyResult.getMatchedKeyword() != null) {
                    record.setMatchedKeyword(replyResult.getMatchedKeyword());
                }
                String allReplyText = replyResult.getItems().stream().map(ReplyStrategy.ReplyResult.ReplyItem::getTextContent).filter(t -> t != null && !t.trim().isEmpty()).collect(Collectors.joining("\n"));
                record.setReplyType(replyResult.getItems().get(0).getReplyType());
                log.info("\u3010\u8d26\u53f7{}\u3011\u56de\u590d\u7b56\u7565\u751f\u6210\u5185\u5bb9: type={}, keyword={}, itemCount={}", new Object[]{accountId, replyResult.getItems().get(0).getReplyType(), replyResult.getMatchedKeyword(), replyResult.getItems().size()});
                try {
                    XianyuGoodsInfo goodsInfoForContext;
                    XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
                    if (goodsConfig != null && goodsConfig.getFixedMaterial() != null && !goodsConfig.getFixedMaterial().isEmpty()) {
                        triggerContext.setFixedMaterial(goodsConfig.getFixedMaterial());
                    }
                    if ((goodsInfoForContext = (XianyuGoodsInfo)this.goodsInfoMapper.selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodsId))) != null && goodsInfoForContext.getDetailInfo() != null && !goodsInfoForContext.getDetailInfo().isEmpty()) {
                        triggerContext.setGoodsDetail(goodsInfoForContext.getDetailInfo());
                    }
                }
                catch (Exception e) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u56fa\u5b9a\u8d44\u6599\u548c\u5546\u54c1\u8be6\u60c5\u5931\u8d25: {}", (Object)accountId, (Object)e.getMessage());
                }
                try {
                    String triggerContextJson = this.objectMapper.writeValueAsString((Object)triggerContext);
                    record.setTriggerContext(triggerContextJson);
                    this.autoReplyRecordMapper.updateTriggerContext(record.getId(), triggerContextJson);
                }
                catch (Exception e) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u5e8f\u5217\u5316\u89e6\u53d1\u4e0a\u4e0b\u6587\u5931\u8d25\uff0c\u8df3\u8fc7\u4fdd\u5b58: {}", (Object)accountId, (Object)e.getMessage());
                }
                boolean sendSuccess = false;
                boolean allSegmentsSent = true;
                String toId = cid = sId.replace("@goofish", "");
                for (ReplyStrategy.ReplyResult.ReplyItem item : replyResult.getItems()) {
                    if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                        this.delayBetweenReplySegments(sendSuccess);
                        this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.WS_SEND);
                        WsSendStatus imageStatus = this.webSocketService.sendImageMessageAwaitAck(accountId, cid, toId, item.getImageUrl(), 0, 0);
                        if (imageStatus != WsSendStatus.ACK_OK) {
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001\u56de\u590d\u56fe\u7247\u672a\u83b7\u5f97\u6210\u529f ACK\uff0c\u72b6\u6001={}", (Object)accountId, (Object)imageStatus);
                            allSegmentsSent = false;
                            break;
                        }
                        sendSuccess = true;
                        this.sentMessageSaveService.saveAiImageReply(accountId, cid, toId, item.getImageUrl(), xyGoodsId);
                    }
                    if (item.getTextContent() == null || item.getTextContent().trim().isEmpty()) continue;
                    this.delayBetweenReplySegments(sendSuccess);
                    this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.WS_SEND);
                    WsSendStatus textStatus = this.webSocketService.sendMessageAwaitAck(accountId, cid, toId, item.getTextContent());
                    if (textStatus != WsSendStatus.ACK_OK) {
                        log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001\u56de\u590d\u6587\u672c\u672a\u83b7\u5f97\u6210\u529f ACK\uff0c\u72b6\u6001={}", (Object)accountId, (Object)textStatus);
                        allSegmentsSent = false;
                        break;
                    }
                    sendSuccess = true;
                }
                if (sendSuccess && allSegmentsSent) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u56de\u590d\u6210\u529f: xyGoodsId={}, sId={}", new Object[]{accountId, xyGoodsId, sId});
                    this.updateRecordState(record.getId(), 1, allReplyText);
                    if (allReplyText != null && !allReplyText.trim().isEmpty()) {
                        this.sentMessageSaveService.saveAiAssistantReply(accountId, cid, toId, allReplyText, xyGoodsId);
                    }
                } else {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u56de\u590d\u53d1\u9001\u5931\u8d25: xyGoodsId={}, sId={}", new Object[]{accountId, xyGoodsId, sId});
                    this.updateRecordState(record.getId(), -1, allReplyText);
                }
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u6267\u884c\u81ea\u52a8\u56de\u590d\u5f02\u5e38: xyGoodsId={}, sId={}", new Object[]{accountId, xyGoodsId, sId, e});
                if (recordIdForFailure == null) break block28;
                this.updateRecordState(recordIdForFailure, -1, null);
            }
        }
    }

    private void delayBetweenReplySegments(boolean alreadySent) {
        if (!alreadySent) {
            return;
        }
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(400L, 901L));
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("\u81ea\u52a8\u56de\u590d\u5206\u6bb5\u7b49\u5f85\u88ab\u4e2d\u65ad", e);
        }
    }

    @Override
    public boolean isAutoReplyEnabled(Long accountId, String xyGoodsId) {
        return this.isAnyReplyEnabled(accountId, xyGoodsId);
    }

    private boolean isAnyReplyEnabled(Long accountId, String xyGoodsId) {
        if (accountId == null || xyGoodsId == null) {
            return false;
        }
        try {
            XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            if (goodsConfig == null) {
                return false;
            }
            boolean aiOn = goodsConfig.getXianyuAutoReplyOn() != null && goodsConfig.getXianyuAutoReplyOn() == 1;
            boolean keywordOn = goodsConfig.getXianyuKeywordReplyOn() != null && goodsConfig.getXianyuKeywordReplyOn() == 1;
            return aiOn || keywordOn;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u68c0\u67e5\u56de\u590d\u5f00\u5173\u5f02\u5e38: xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return false;
        }
    }

    private void updateRecordState(Long recordId, Integer state, String replyContent) {
        try {
            this.autoReplyRecordMapper.updateStateAndContent(recordId, state, replyContent);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u56de\u590d\u8bb0\u5f55\u72b6\u6001\u5931\u8d25: recordId={}, state={}", new Object[]{recordId, state, e});
        }
    }
}

