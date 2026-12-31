/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import lombok.Generated;

public class XianyuGoodsAutoReplyRecord {
    private Long id;
    private Long xianyuAccountId;
    private Long xianyuGoodsId;
    private String xyGoodsId;
    private String sId;
    private String pnmId;
    private String buyerUserId;
    private String buyerUserName;
    private String buyerMessage;
    private String replyContent;
    private Integer replyType;
    private String matchedKeyword;
    private String triggerContext;
    private Integer state;
    private String createTime;

    @Generated
    public XianyuGoodsAutoReplyRecord() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public Long getXianyuGoodsId() {
        return this.xianyuGoodsId;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getSId() {
        return this.sId;
    }

    @Generated
    public String getPnmId() {
        return this.pnmId;
    }

    @Generated
    public String getBuyerUserId() {
        return this.buyerUserId;
    }

    @Generated
    public String getBuyerUserName() {
        return this.buyerUserName;
    }

    @Generated
    public String getBuyerMessage() {
        return this.buyerMessage;
    }

    @Generated
    public String getReplyContent() {
        return this.replyContent;
    }

    @Generated
    public Integer getReplyType() {
        return this.replyType;
    }

    @Generated
    public String getMatchedKeyword() {
        return this.matchedKeyword;
    }

    @Generated
    public String getTriggerContext() {
        return this.triggerContext;
    }

    @Generated
    public Integer getState() {
        return this.state;
    }

    @Generated
    public String getCreateTime() {
        return this.createTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setXianyuGoodsId(Long xianyuGoodsId) {
        this.xianyuGoodsId = xianyuGoodsId;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setSId(String sId) {
        this.sId = sId;
    }

    @Generated
    public void setPnmId(String pnmId) {
        this.pnmId = pnmId;
    }

    @Generated
    public void setBuyerUserId(String buyerUserId) {
        this.buyerUserId = buyerUserId;
    }

    @Generated
    public void setBuyerUserName(String buyerUserName) {
        this.buyerUserName = buyerUserName;
    }

    @Generated
    public void setBuyerMessage(String buyerMessage) {
        this.buyerMessage = buyerMessage;
    }

    @Generated
    public void setReplyContent(String replyContent) {
        this.replyContent = replyContent;
    }

    @Generated
    public void setReplyType(Integer replyType) {
        this.replyType = replyType;
    }

    @Generated
    public void setMatchedKeyword(String matchedKeyword) {
        this.matchedKeyword = matchedKeyword;
    }

    @Generated
    public void setTriggerContext(String triggerContext) {
        this.triggerContext = triggerContext;
    }

    @Generated
    public void setState(Integer state) {
        this.state = state;
    }

    @Generated
    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuGoodsAutoReplyRecord)) {
            return false;
        }
        XianyuGoodsAutoReplyRecord other = (XianyuGoodsAutoReplyRecord)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Long this$xianyuGoodsId = this.getXianyuGoodsId();
        Long other$xianyuGoodsId = other.getXianyuGoodsId();
        if (this$xianyuGoodsId == null ? other$xianyuGoodsId != null : !((Object)this$xianyuGoodsId).equals(other$xianyuGoodsId)) {
            return false;
        }
        Integer this$replyType = this.getReplyType();
        Integer other$replyType = other.getReplyType();
        if (this$replyType == null ? other$replyType != null : !((Object)this$replyType).equals(other$replyType)) {
            return false;
        }
        Integer this$state = this.getState();
        Integer other$state = other.getState();
        if (this$state == null ? other$state != null : !((Object)this$state).equals(other$state)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$sId = this.getSId();
        String other$sId = other.getSId();
        if (this$sId == null ? other$sId != null : !this$sId.equals(other$sId)) {
            return false;
        }
        String this$pnmId = this.getPnmId();
        String other$pnmId = other.getPnmId();
        if (this$pnmId == null ? other$pnmId != null : !this$pnmId.equals(other$pnmId)) {
            return false;
        }
        String this$buyerUserId = this.getBuyerUserId();
        String other$buyerUserId = other.getBuyerUserId();
        if (this$buyerUserId == null ? other$buyerUserId != null : !this$buyerUserId.equals(other$buyerUserId)) {
            return false;
        }
        String this$buyerUserName = this.getBuyerUserName();
        String other$buyerUserName = other.getBuyerUserName();
        if (this$buyerUserName == null ? other$buyerUserName != null : !this$buyerUserName.equals(other$buyerUserName)) {
            return false;
        }
        String this$buyerMessage = this.getBuyerMessage();
        String other$buyerMessage = other.getBuyerMessage();
        if (this$buyerMessage == null ? other$buyerMessage != null : !this$buyerMessage.equals(other$buyerMessage)) {
            return false;
        }
        String this$replyContent = this.getReplyContent();
        String other$replyContent = other.getReplyContent();
        if (this$replyContent == null ? other$replyContent != null : !this$replyContent.equals(other$replyContent)) {
            return false;
        }
        String this$matchedKeyword = this.getMatchedKeyword();
        String other$matchedKeyword = other.getMatchedKeyword();
        if (this$matchedKeyword == null ? other$matchedKeyword != null : !this$matchedKeyword.equals(other$matchedKeyword)) {
            return false;
        }
        String this$triggerContext = this.getTriggerContext();
        String other$triggerContext = other.getTriggerContext();
        if (this$triggerContext == null ? other$triggerContext != null : !this$triggerContext.equals(other$triggerContext)) {
            return false;
        }
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuGoodsAutoReplyRecord;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Long $xianyuGoodsId = this.getXianyuGoodsId();
        result = result * 59 + ($xianyuGoodsId == null ? 43 : ((Object)$xianyuGoodsId).hashCode());
        Integer $replyType = this.getReplyType();
        result = result * 59 + ($replyType == null ? 43 : ((Object)$replyType).hashCode());
        Integer $state = this.getState();
        result = result * 59 + ($state == null ? 43 : ((Object)$state).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $sId = this.getSId();
        result = result * 59 + ($sId == null ? 43 : $sId.hashCode());
        String $pnmId = this.getPnmId();
        result = result * 59 + ($pnmId == null ? 43 : $pnmId.hashCode());
        String $buyerUserId = this.getBuyerUserId();
        result = result * 59 + ($buyerUserId == null ? 43 : $buyerUserId.hashCode());
        String $buyerUserName = this.getBuyerUserName();
        result = result * 59 + ($buyerUserName == null ? 43 : $buyerUserName.hashCode());
        String $buyerMessage = this.getBuyerMessage();
        result = result * 59 + ($buyerMessage == null ? 43 : $buyerMessage.hashCode());
        String $replyContent = this.getReplyContent();
        result = result * 59 + ($replyContent == null ? 43 : $replyContent.hashCode());
        String $matchedKeyword = this.getMatchedKeyword();
        result = result * 59 + ($matchedKeyword == null ? 43 : $matchedKeyword.hashCode());
        String $triggerContext = this.getTriggerContext();
        result = result * 59 + ($triggerContext == null ? 43 : $triggerContext.hashCode());
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuGoodsAutoReplyRecord(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", xianyuGoodsId=" + this.getXianyuGoodsId() + ", xyGoodsId=" + this.getXyGoodsId() + ", sId=" + this.getSId() + ", pnmId=" + this.getPnmId() + ", buyerUserId=" + this.getBuyerUserId() + ", buyerUserName=" + this.getBuyerUserName() + ", buyerMessage=" + this.getBuyerMessage() + ", replyContent=" + this.getReplyContent() + ", replyType=" + this.getReplyType() + ", matchedKeyword=" + this.getMatchedKeyword() + ", triggerContext=" + this.getTriggerContext() + ", state=" + this.getState() + ", createTime=" + this.getCreateTime() + ")";
    }
}

