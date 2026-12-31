/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.service.reply;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.service.KeywordReplyService;
import com.feijimiao.xianyuassistant.service.reply.AIReplyStrategy;
import com.feijimiao.xianyuassistant.service.reply.KeywordReplyStrategy;
import com.feijimiao.xianyuassistant.service.reply.KeywordWithAIPolishStrategy;
import com.feijimiao.xianyuassistant.service.reply.ReplyStrategy;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReplyStrategyResolver {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ReplyStrategyResolver.class);
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private KeywordReplyService keywordReplyService;
    @Autowired
    private KeywordReplyStrategy keywordReplyStrategy;
    @Autowired
    private KeywordWithAIPolishStrategy keywordWithAIPolishStrategy;
    @Autowired
    private AIReplyStrategy aiReplyStrategy;

    public ReplyStrategy resolve(List<ChatMessageData> messageList) {
        boolean aiReplyOn;
        String xyGoodsId;
        ChatMessageData lastMessage = messageList.get(messageList.size() - 1);
        Long accountId = lastMessage.getXianyuAccountId();
        XianyuGoodsConfig config = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId = lastMessage.getXyGoodsId());
        boolean keywordReplyOn = config != null && config.getXianyuKeywordReplyOn() != null && config.getXianyuKeywordReplyOn() == 1;
        boolean bl = aiReplyOn = config != null && config.getXianyuAutoReplyOn() != null && config.getXianyuAutoReplyOn() == 1;
        if (keywordReplyOn && aiReplyOn) {
            return this.keywordWithAIPolishStrategy;
        }
        if (keywordReplyOn) {
            return this.keywordReplyStrategy;
        }
        if (aiReplyOn) {
            return this.aiReplyStrategy;
        }
        return null;
    }
}

