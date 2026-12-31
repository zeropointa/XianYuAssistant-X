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
import com.feijimiao.xianyuassistant.config.rag.DynamicAIChatClientManager;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.bo.KeywordReplyRuleBO;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.service.AIService;
import com.feijimiao.xianyuassistant.service.KeywordReplyService;
import com.feijimiao.xianyuassistant.service.bo.RAGReplyResult;
import com.feijimiao.xianyuassistant.service.reply.ReplyStrategy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KeywordWithAIPolishStrategy
implements ReplyStrategy {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KeywordWithAIPolishStrategy.class);
    private static final int REPLY_TYPE_KEYWORD_AI = 3;
    private static final int REPLY_TYPE_AI = 2;
    @Autowired
    private KeywordReplyService keywordReplyService;
    @Autowired
    private AIService aiService;
    @Autowired
    private DynamicAIChatClientManager dynamicAIChatClientManager;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;

    @Override
    public ReplyStrategy.ReplyResult execute(List<ChatMessageData> messageList) {
        String buyerMessage;
        String xyGoodsId;
        ChatMessageData lastMessage = messageList.get(messageList.size() - 1);
        Long accountId = lastMessage.getXianyuAccountId();
        List<KeywordReplyRuleBO> matchedRules = this.keywordReplyService.matchKeyword(accountId, xyGoodsId = lastMessage.getXyGoodsId(), buyerMessage = messageList.stream().map(ChatMessageData::getMsgContent).reduce((a, b) -> a + "\n" + b).orElse(""));
        if (matchedRules != null && !matchedRules.isEmpty()) {
            return this.executeKeywordWithPolish(accountId, matchedRules);
        }
        return this.executeAIReply(accountId, xyGoodsId, buyerMessage);
    }

    private ReplyStrategy.ReplyResult executeKeywordWithPolish(Long accountId, List<KeywordReplyRuleBO> matchedRules) {
        boolean finalHasText;
        List allContents = matchedRules.stream().filter(r -> r.getContents() != null).flatMap(r -> r.getContents().stream()).collect(Collectors.toList());
        if (allContents.isEmpty()) {
            return ReplyStrategy.ReplyResult.fail();
        }
        KeywordReplyRuleBO.KeywordReplyContentBO selected = (KeywordReplyRuleBO.KeywordReplyContentBO)allContents.get(new Random().nextInt(allContents.size()));
        ArrayList<ReplyStrategy.ReplyResult.ReplyItem> items = new ArrayList<ReplyStrategy.ReplyResult.ReplyItem>();
        String originalText = selected.getReplyText();
        String image = selected.getReplyImageUrl();
        boolean hasText = originalText != null && !originalText.trim().isEmpty();
        boolean hasImage = image != null && !image.trim().isEmpty();
        String finalText = originalText;
        if (hasText && this.dynamicAIChatClientManager.isAvailable() && this.aiService != null) {
            try {
                String polishPrompt = String.format("\u4f60\u662f\u4e00\u4e2a\u95f2\u9c7c\u5356\u5bb6\uff0c\u8bf7\u7528\u81ea\u7136\u4eb2\u5207\u7684\u8bed\u6c14\u7b80\u5355\u6da6\u8272\u4ee5\u4e0b\u56de\u590d\u5185\u5bb9\uff0c\u4fdd\u6301\u539f\u610f\u4e0d\u53d8\uff0c\u4e0d\u8981\u6dfb\u52a0\u989d\u5916\u4fe1\u606f\uff0c\u76f4\u63a5\u8f93\u51fa\u6da6\u8272\u540e\u7684\u5185\u5bb9\uff1a\n\n%s", originalText);
                String polishedText = this.aiService.simpleChat(polishPrompt);
                if (polishedText != null && !polishedText.trim().isEmpty()) {
                    finalText = polishedText;
                }
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011AI\u6da6\u5316\u5931\u8d25\uff0c\u4f7f\u7528\u539f\u6587\u56de\u590d: {}", (Object)accountId, (Object)e.getMessage());
            }
        }
        boolean bl = finalHasText = finalText != null && !finalText.trim().isEmpty();
        if (finalHasText && hasImage) {
            items.add(ReplyStrategy.ReplyResult.ReplyItem.textAndImage(finalText, image, 3));
        } else if (finalHasText) {
            items.add(ReplyStrategy.ReplyResult.ReplyItem.text(finalText, 3));
        } else if (hasImage) {
            items.add(ReplyStrategy.ReplyResult.ReplyItem.image(image, 3));
        }
        if (items.isEmpty()) {
            return ReplyStrategy.ReplyResult.fail();
        }
        ReplyStrategy.ReplyResult result = ReplyStrategy.ReplyResult.of(items);
        String keywords = matchedRules.stream().filter(r -> r.getIsFallback() == null || r.getIsFallback() == 0).map(KeywordReplyRuleBO::getKeyword).collect(Collectors.joining(", "));
        result.setMatchedKeyword(keywords);
        result.setMatchedRules(matchedRules);
        if (!matchedRules.isEmpty()) {
            result.setMatchedRule(matchedRules.get(0));
        }
        return result;
    }

    private ReplyStrategy.ReplyResult executeAIReply(Long accountId, String xyGoodsId, String buyerMessage) {
        try {
            XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            String fixedMaterial = goodsConfig != null ? goodsConfig.getFixedMaterial() : null;
            XianyuGoodsInfo goodsInfo = (XianyuGoodsInfo)this.goodsInfoMapper.selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodsId));
            String goodsDetail = goodsInfo != null ? goodsInfo.getDetailInfo() : null;
            RAGReplyResult ragResult = this.aiService.chatByRAGWithFixedMaterial(buyerMessage, xyGoodsId, fixedMaterial, goodsDetail);
            if (ragResult != null && ragResult.getReplyContent() != null && !ragResult.getReplyContent().trim().isEmpty()) {
                return ReplyStrategy.ReplyResult.of(Collections.singletonList(ReplyStrategy.ReplyResult.ReplyItem.text(ragResult.getReplyContent(), 2)));
            }
            return ReplyStrategy.ReplyResult.fail();
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011AI\u56de\u590d\u5931\u8d25: xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return ReplyStrategy.ReplyResult.fail();
        }
    }
}

