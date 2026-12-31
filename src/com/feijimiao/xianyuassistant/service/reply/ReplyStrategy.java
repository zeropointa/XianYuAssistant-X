/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.reply;

import com.feijimiao.xianyuassistant.entity.bo.KeywordReplyRuleBO;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

public interface ReplyStrategy {
    public ReplyResult execute(List<ChatMessageData> var1);

    public static class ReplyResult {
        private boolean success;
        private List<ReplyItem> items = new ArrayList<ReplyItem>();
        private String matchedKeyword;
        private KeywordReplyRuleBO matchedRule;
        private List<KeywordReplyRuleBO> matchedRules = new ArrayList<KeywordReplyRuleBO>();

        public static ReplyResult of(List<ReplyItem> items) {
            ReplyResult r = new ReplyResult();
            r.setSuccess(true);
            r.setItems(items);
            return r;
        }

        public static ReplyResult fail() {
            ReplyResult r = new ReplyResult();
            r.setSuccess(false);
            return r;
        }

        @Generated
        public ReplyResult() {
        }

        @Generated
        public boolean isSuccess() {
            return this.success;
        }

        @Generated
        public List<ReplyItem> getItems() {
            return this.items;
        }

        @Generated
        public String getMatchedKeyword() {
            return this.matchedKeyword;
        }

        @Generated
        public KeywordReplyRuleBO getMatchedRule() {
            return this.matchedRule;
        }

        @Generated
        public List<KeywordReplyRuleBO> getMatchedRules() {
            return this.matchedRules;
        }

        @Generated
        public void setSuccess(boolean success) {
            this.success = success;
        }

        @Generated
        public void setItems(List<ReplyItem> items) {
            this.items = items;
        }

        @Generated
        public void setMatchedKeyword(String matchedKeyword) {
            this.matchedKeyword = matchedKeyword;
        }

        @Generated
        public void setMatchedRule(KeywordReplyRuleBO matchedRule) {
            this.matchedRule = matchedRule;
        }

        @Generated
        public void setMatchedRules(List<KeywordReplyRuleBO> matchedRules) {
            this.matchedRules = matchedRules;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof ReplyResult)) {
                return false;
            }
            ReplyResult other = (ReplyResult)o;
            if (!other.canEqual(this)) {
                return false;
            }
            if (this.isSuccess() != other.isSuccess()) {
                return false;
            }
            List<ReplyItem> this$items = this.getItems();
            List<ReplyItem> other$items = other.getItems();
            if (this$items == null ? other$items != null : !((Object)this$items).equals(other$items)) {
                return false;
            }
            String this$matchedKeyword = this.getMatchedKeyword();
            String other$matchedKeyword = other.getMatchedKeyword();
            if (this$matchedKeyword == null ? other$matchedKeyword != null : !this$matchedKeyword.equals(other$matchedKeyword)) {
                return false;
            }
            KeywordReplyRuleBO this$matchedRule = this.getMatchedRule();
            KeywordReplyRuleBO other$matchedRule = other.getMatchedRule();
            if (this$matchedRule == null ? other$matchedRule != null : !((Object)this$matchedRule).equals(other$matchedRule)) {
                return false;
            }
            List<KeywordReplyRuleBO> this$matchedRules = this.getMatchedRules();
            List<KeywordReplyRuleBO> other$matchedRules = other.getMatchedRules();
            return !(this$matchedRules == null ? other$matchedRules != null : !((Object)this$matchedRules).equals(other$matchedRules));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof ReplyResult;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            result = result * 59 + (this.isSuccess() ? 79 : 97);
            List<ReplyItem> $items = this.getItems();
            result = result * 59 + ($items == null ? 43 : ((Object)$items).hashCode());
            String $matchedKeyword = this.getMatchedKeyword();
            result = result * 59 + ($matchedKeyword == null ? 43 : $matchedKeyword.hashCode());
            KeywordReplyRuleBO $matchedRule = this.getMatchedRule();
            result = result * 59 + ($matchedRule == null ? 43 : ((Object)$matchedRule).hashCode());
            List<KeywordReplyRuleBO> $matchedRules = this.getMatchedRules();
            result = result * 59 + ($matchedRules == null ? 43 : ((Object)$matchedRules).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ReplyStrategy.ReplyResult(success=" + this.isSuccess() + ", items=" + String.valueOf(this.getItems()) + ", matchedKeyword=" + this.getMatchedKeyword() + ", matchedRule=" + String.valueOf(this.getMatchedRule()) + ", matchedRules=" + String.valueOf(this.getMatchedRules()) + ")";
        }

        public static class ReplyItem {
            private String textContent;
            private String imageUrl;
            private int replyType;

            public static ReplyItem text(String text, int replyType) {
                ReplyItem item = new ReplyItem();
                item.setTextContent(text);
                item.setReplyType(replyType);
                return item;
            }

            public static ReplyItem image(String imageUrl, int replyType) {
                ReplyItem item = new ReplyItem();
                item.setImageUrl(imageUrl);
                item.setReplyType(replyType);
                return item;
            }

            public static ReplyItem textAndImage(String text, String imageUrl, int replyType) {
                ReplyItem item = new ReplyItem();
                item.setTextContent(text);
                item.setImageUrl(imageUrl);
                item.setReplyType(replyType);
                return item;
            }

            @Generated
            public ReplyItem() {
            }

            @Generated
            public String getTextContent() {
                return this.textContent;
            }

            @Generated
            public String getImageUrl() {
                return this.imageUrl;
            }

            @Generated
            public int getReplyType() {
                return this.replyType;
            }

            @Generated
            public void setTextContent(String textContent) {
                this.textContent = textContent;
            }

            @Generated
            public void setImageUrl(String imageUrl) {
                this.imageUrl = imageUrl;
            }

            @Generated
            public void setReplyType(int replyType) {
                this.replyType = replyType;
            }

            @Generated
            public boolean equals(Object o) {
                if (o == this) {
                    return true;
                }
                if (!(o instanceof ReplyItem)) {
                    return false;
                }
                ReplyItem other = (ReplyItem)o;
                if (!other.canEqual(this)) {
                    return false;
                }
                if (this.getReplyType() != other.getReplyType()) {
                    return false;
                }
                String this$textContent = this.getTextContent();
                String other$textContent = other.getTextContent();
                if (this$textContent == null ? other$textContent != null : !this$textContent.equals(other$textContent)) {
                    return false;
                }
                String this$imageUrl = this.getImageUrl();
                String other$imageUrl = other.getImageUrl();
                return !(this$imageUrl == null ? other$imageUrl != null : !this$imageUrl.equals(other$imageUrl));
            }

            @Generated
            protected boolean canEqual(Object other) {
                return other instanceof ReplyItem;
            }

            @Generated
            public int hashCode() {
                int PRIME = 59;
                int result = 1;
                result = result * 59 + this.getReplyType();
                String $textContent = this.getTextContent();
                result = result * 59 + ($textContent == null ? 43 : $textContent.hashCode());
                String $imageUrl = this.getImageUrl();
                result = result * 59 + ($imageUrl == null ? 43 : $imageUrl.hashCode());
                return result;
            }

            @Generated
            public String toString() {
                return "ReplyStrategy.ReplyResult.ReplyItem(textContent=" + this.getTextContent() + ", imageUrl=" + this.getImageUrl() + ", replyType=" + this.getReplyType() + ")";
            }
        }
    }
}

