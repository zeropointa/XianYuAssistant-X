/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.service.reply;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.service.AIService;
import com.feijimiao.xianyuassistant.service.bo.RAGReplyResult;
import com.feijimiao.xianyuassistant.service.reply.ReplyStrategy;
import java.util.Collections;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AIReplyStrategy
implements ReplyStrategy {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AIReplyStrategy.class);
    private static final int REPLY_TYPE_AI = 2;
    @Autowired
    private AIService aiService;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;

    @Override
    public ReplyStrategy.ReplyResult execute(List<ChatMessageData> messageList) {
        ChatMessageData lastMessage = messageList.get(messageList.size() - 1);
        Long accountId = lastMessage.getXianyuAccountId();
        String xyGoodsId = lastMessage.getXyGoodsId();
        String buyerMessage = messageList.stream().map(ChatMessageData::getMsgContent).reduce((a, b) -> a + "\n" + b).orElse("");
        try {
            XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            String fixedMaterial = goodsConfig != null ? goodsConfig.getFixedMaterial() : null;
            XianyuGoodsInfo goodsInfo = (XianyuGoodsInfo)this.goodsInfoMapper.selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodsId));
            String goodsDetail = goodsInfo != null ? goodsInfo.getDetailInfo() : null;
            RAGReplyResult result = this.aiService.chatByRAGWithFixedMaterial(buyerMessage, xyGoodsId, fixedMaterial, goodsDetail);
            if (result != null && result.getReplyContent() != null && !result.getReplyContent().trim().isEmpty()) {
                return ReplyStrategy.ReplyResult.of(Collections.singletonList(ReplyStrategy.ReplyResult.ReplyItem.text(result.getReplyContent(), 2)));
            }
            return ReplyStrategy.ReplyResult.fail();
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011AI\u56de\u590d\u7b56\u7565\u6267\u884c\u5931\u8d25: xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return ReplyStrategy.ReplyResult.fail();
        }
    }
}

