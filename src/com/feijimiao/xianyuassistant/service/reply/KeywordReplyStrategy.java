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

import com.feijimiao.xianyuassistant.entity.bo.KeywordReplyRuleBO;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.service.KeywordReplyService;
import com.feijimiao.xianyuassistant.service.reply.ReplyStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KeywordReplyStrategy
implements ReplyStrategy {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KeywordReplyStrategy.class);
    private static final int REPLY_TYPE_KEYWORD = 1;
    @Autowired
    private KeywordReplyService keywordReplyService;

    @Override
    public ReplyStrategy.ReplyResult execute(List<ChatMessageData> messageList) {
        boolean hasImage;
        String buyerMessage;
        String xyGoodsId;
        ChatMessageData lastMessage = messageList.get(messageList.size() - 1);
        Long accountId = lastMessage.getXianyuAccountId();
        List<KeywordReplyRuleBO> matchedRules = this.keywordReplyService.matchKeyword(accountId, xyGoodsId = lastMessage.getXyGoodsId(), buyerMessage = messageList.stream().map(ChatMessageData::getMsgContent).reduce((a, b) -> a + "\n" + b).orElse(""));
        if (matchedRules == null || matchedRules.isEmpty()) {
            return ReplyStrategy.ReplyResult.fail();
        }
        List allContents = matchedRules.stream().filter(r -> r.getContents() != null).flatMap(r -> r.getContents().stream()).collect(Collectors.toList());
        if (allContents.isEmpty()) {
            return ReplyStrategy.ReplyResult.fail();
        }
        KeywordReplyRuleBO.KeywordReplyContentBO selected = (KeywordReplyRuleBO.KeywordReplyContentBO)allContents.get(new Random().nextInt(allContents.size()));
        ArrayList<ReplyStrategy.ReplyResult.ReplyItem> items = new ArrayList<ReplyStrategy.ReplyResult.ReplyItem>();
        String text = selected.getReplyText();
        String image = selected.getReplyImageUrl();
        boolean hasText = text != null && !text.trim().isEmpty();
        boolean bl = hasImage = image != null && !image.trim().isEmpty();
        if (hasText && hasImage) {
            items.add(ReplyStrategy.ReplyResult.ReplyItem.textAndImage(text, image, 1));
        } else if (hasText) {
            items.add(ReplyStrategy.ReplyResult.ReplyItem.text(text, 1));
        } else if (hasImage) {
            items.add(ReplyStrategy.ReplyResult.ReplyItem.image(image, 1));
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
}

