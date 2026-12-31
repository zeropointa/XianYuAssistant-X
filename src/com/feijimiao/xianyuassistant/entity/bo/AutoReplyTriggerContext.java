/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity.bo;

import java.util.List;
import lombok.Generated;

public class AutoReplyTriggerContext {
    private List<TriggerMessage> triggerMessages;
    private List<RAGHitDetail> ragHitDetails;
    private String contextMessages;
    private String fixedMaterial;
    private String goodsDetail;

    @Generated
    public AutoReplyTriggerContext() {
    }

    @Generated
    public List<TriggerMessage> getTriggerMessages() {
        return this.triggerMessages;
    }

    @Generated
    public List<RAGHitDetail> getRagHitDetails() {
        return this.ragHitDetails;
    }

    @Generated
    public String getContextMessages() {
        return this.contextMessages;
    }

    @Generated
    public String getFixedMaterial() {
        return this.fixedMaterial;
    }

    @Generated
    public String getGoodsDetail() {
        return this.goodsDetail;
    }

    @Generated
    public void setTriggerMessages(List<TriggerMessage> triggerMessages) {
        this.triggerMessages = triggerMessages;
    }

    @Generated
    public void setRagHitDetails(List<RAGHitDetail> ragHitDetails) {
        this.ragHitDetails = ragHitDetails;
    }

    @Generated
    public void setContextMessages(String contextMessages) {
        this.contextMessages = contextMessages;
    }

    @Generated
    public void setFixedMaterial(String fixedMaterial) {
        this.fixedMaterial = fixedMaterial;
    }

    @Generated
    public void setGoodsDetail(String goodsDetail) {
        this.goodsDetail = goodsDetail;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AutoReplyTriggerContext)) {
            return false;
        }
        AutoReplyTriggerContext other = (AutoReplyTriggerContext)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<TriggerMessage> this$triggerMessages = this.getTriggerMessages();
        List<TriggerMessage> other$triggerMessages = other.getTriggerMessages();
        if (this$triggerMessages == null ? other$triggerMessages != null : !((Object)this$triggerMessages).equals(other$triggerMessages)) {
            return false;
        }
        List<RAGHitDetail> this$ragHitDetails = this.getRagHitDetails();
        List<RAGHitDetail> other$ragHitDetails = other.getRagHitDetails();
        if (this$ragHitDetails == null ? other$ragHitDetails != null : !((Object)this$ragHitDetails).equals(other$ragHitDetails)) {
            return false;
        }
        String this$contextMessages = this.getContextMessages();
        String other$contextMessages = other.getContextMessages();
        if (this$contextMessages == null ? other$contextMessages != null : !this$contextMessages.equals(other$contextMessages)) {
            return false;
        }
        String this$fixedMaterial = this.getFixedMaterial();
        String other$fixedMaterial = other.getFixedMaterial();
        if (this$fixedMaterial == null ? other$fixedMaterial != null : !this$fixedMaterial.equals(other$fixedMaterial)) {
            return false;
        }
        String this$goodsDetail = this.getGoodsDetail();
        String other$goodsDetail = other.getGoodsDetail();
        return !(this$goodsDetail == null ? other$goodsDetail != null : !this$goodsDetail.equals(other$goodsDetail));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AutoReplyTriggerContext;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        List<TriggerMessage> $triggerMessages = this.getTriggerMessages();
        result = result * 59 + ($triggerMessages == null ? 43 : ((Object)$triggerMessages).hashCode());
        List<RAGHitDetail> $ragHitDetails = this.getRagHitDetails();
        result = result * 59 + ($ragHitDetails == null ? 43 : ((Object)$ragHitDetails).hashCode());
        String $contextMessages = this.getContextMessages();
        result = result * 59 + ($contextMessages == null ? 43 : $contextMessages.hashCode());
        String $fixedMaterial = this.getFixedMaterial();
        result = result * 59 + ($fixedMaterial == null ? 43 : $fixedMaterial.hashCode());
        String $goodsDetail = this.getGoodsDetail();
        result = result * 59 + ($goodsDetail == null ? 43 : $goodsDetail.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AutoReplyTriggerContext(triggerMessages=" + String.valueOf(this.getTriggerMessages()) + ", ragHitDetails=" + String.valueOf(this.getRagHitDetails()) + ", contextMessages=" + this.getContextMessages() + ", fixedMaterial=" + this.getFixedMaterial() + ", goodsDetail=" + this.getGoodsDetail() + ")";
    }

    public static class RAGHitDetail {
        private String documentId;
        private String content;
        private Double score;

        @Generated
        public RAGHitDetail() {
        }

        @Generated
        public String getDocumentId() {
            return this.documentId;
        }

        @Generated
        public String getContent() {
            return this.content;
        }

        @Generated
        public Double getScore() {
            return this.score;
        }

        @Generated
        public void setDocumentId(String documentId) {
            this.documentId = documentId;
        }

        @Generated
        public void setContent(String content) {
            this.content = content;
        }

        @Generated
        public void setScore(Double score) {
            this.score = score;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof RAGHitDetail)) {
                return false;
            }
            RAGHitDetail other = (RAGHitDetail)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Double this$score = this.getScore();
            Double other$score = other.getScore();
            if (this$score == null ? other$score != null : !((Object)this$score).equals(other$score)) {
                return false;
            }
            String this$documentId = this.getDocumentId();
            String other$documentId = other.getDocumentId();
            if (this$documentId == null ? other$documentId != null : !this$documentId.equals(other$documentId)) {
                return false;
            }
            String this$content = this.getContent();
            String other$content = other.getContent();
            return !(this$content == null ? other$content != null : !this$content.equals(other$content));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof RAGHitDetail;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Double $score = this.getScore();
            result = result * 59 + ($score == null ? 43 : ((Object)$score).hashCode());
            String $documentId = this.getDocumentId();
            result = result * 59 + ($documentId == null ? 43 : $documentId.hashCode());
            String $content = this.getContent();
            result = result * 59 + ($content == null ? 43 : $content.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "AutoReplyTriggerContext.RAGHitDetail(documentId=" + this.getDocumentId() + ", content=" + this.getContent() + ", score=" + this.getScore() + ")";
        }
    }

    public static class TriggerMessage {
        private String pnmId;
        private String senderUserId;
        private String senderUserName;
        private String msgContent;
        private Long messageTime;

        @Generated
        public TriggerMessage() {
        }

        @Generated
        public String getPnmId() {
            return this.pnmId;
        }

        @Generated
        public String getSenderUserId() {
            return this.senderUserId;
        }

        @Generated
        public String getSenderUserName() {
            return this.senderUserName;
        }

        @Generated
        public String getMsgContent() {
            return this.msgContent;
        }

        @Generated
        public Long getMessageTime() {
            return this.messageTime;
        }

        @Generated
        public void setPnmId(String pnmId) {
            this.pnmId = pnmId;
        }

        @Generated
        public void setSenderUserId(String senderUserId) {
            this.senderUserId = senderUserId;
        }

        @Generated
        public void setSenderUserName(String senderUserName) {
            this.senderUserName = senderUserName;
        }

        @Generated
        public void setMsgContent(String msgContent) {
            this.msgContent = msgContent;
        }

        @Generated
        public void setMessageTime(Long messageTime) {
            this.messageTime = messageTime;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TriggerMessage)) {
                return false;
            }
            TriggerMessage other = (TriggerMessage)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$messageTime = this.getMessageTime();
            Long other$messageTime = other.getMessageTime();
            if (this$messageTime == null ? other$messageTime != null : !((Object)this$messageTime).equals(other$messageTime)) {
                return false;
            }
            String this$pnmId = this.getPnmId();
            String other$pnmId = other.getPnmId();
            if (this$pnmId == null ? other$pnmId != null : !this$pnmId.equals(other$pnmId)) {
                return false;
            }
            String this$senderUserId = this.getSenderUserId();
            String other$senderUserId = other.getSenderUserId();
            if (this$senderUserId == null ? other$senderUserId != null : !this$senderUserId.equals(other$senderUserId)) {
                return false;
            }
            String this$senderUserName = this.getSenderUserName();
            String other$senderUserName = other.getSenderUserName();
            if (this$senderUserName == null ? other$senderUserName != null : !this$senderUserName.equals(other$senderUserName)) {
                return false;
            }
            String this$msgContent = this.getMsgContent();
            String other$msgContent = other.getMsgContent();
            return !(this$msgContent == null ? other$msgContent != null : !this$msgContent.equals(other$msgContent));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TriggerMessage;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $messageTime = this.getMessageTime();
            result = result * 59 + ($messageTime == null ? 43 : ((Object)$messageTime).hashCode());
            String $pnmId = this.getPnmId();
            result = result * 59 + ($pnmId == null ? 43 : $pnmId.hashCode());
            String $senderUserId = this.getSenderUserId();
            result = result * 59 + ($senderUserId == null ? 43 : $senderUserId.hashCode());
            String $senderUserName = this.getSenderUserName();
            result = result * 59 + ($senderUserName == null ? 43 : $senderUserName.hashCode());
            String $msgContent = this.getMsgContent();
            result = result * 59 + ($msgContent == null ? 43 : $msgContent.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "AutoReplyTriggerContext.TriggerMessage(pnmId=" + this.getPnmId() + ", senderUserId=" + this.getSenderUserId() + ", senderUserName=" + this.getSenderUserName() + ", msgContent=" + this.getMsgContent() + ", messageTime=" + this.getMessageTime() + ")";
        }
    }
}

