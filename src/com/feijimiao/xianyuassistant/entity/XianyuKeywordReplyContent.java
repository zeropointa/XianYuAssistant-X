/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.annotation.JsonSerialize
 *  com.fasterxml.jackson.databind.ser.std.ToStringSerializer
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Generated;

public class XianyuKeywordReplyContent {
    @JsonSerialize(using=ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using=ToStringSerializer.class)
    private Long ruleId;
    private String replyText;
    private String replyImageUrl;
    private String createTime;

    @Generated
    public XianyuKeywordReplyContent() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getRuleId() {
        return this.ruleId;
    }

    @Generated
    public String getReplyText() {
        return this.replyText;
    }

    @Generated
    public String getReplyImageUrl() {
        return this.replyImageUrl;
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
    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    @Generated
    public void setReplyText(String replyText) {
        this.replyText = replyText;
    }

    @Generated
    public void setReplyImageUrl(String replyImageUrl) {
        this.replyImageUrl = replyImageUrl;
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
        if (!(o instanceof XianyuKeywordReplyContent)) {
            return false;
        }
        XianyuKeywordReplyContent other = (XianyuKeywordReplyContent)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$ruleId = this.getRuleId();
        Long other$ruleId = other.getRuleId();
        if (this$ruleId == null ? other$ruleId != null : !((Object)this$ruleId).equals(other$ruleId)) {
            return false;
        }
        String this$replyText = this.getReplyText();
        String other$replyText = other.getReplyText();
        if (this$replyText == null ? other$replyText != null : !this$replyText.equals(other$replyText)) {
            return false;
        }
        String this$replyImageUrl = this.getReplyImageUrl();
        String other$replyImageUrl = other.getReplyImageUrl();
        if (this$replyImageUrl == null ? other$replyImageUrl != null : !this$replyImageUrl.equals(other$replyImageUrl)) {
            return false;
        }
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuKeywordReplyContent;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $ruleId = this.getRuleId();
        result = result * 59 + ($ruleId == null ? 43 : ((Object)$ruleId).hashCode());
        String $replyText = this.getReplyText();
        result = result * 59 + ($replyText == null ? 43 : $replyText.hashCode());
        String $replyImageUrl = this.getReplyImageUrl();
        result = result * 59 + ($replyImageUrl == null ? 43 : $replyImageUrl.hashCode());
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuKeywordReplyContent(id=" + this.getId() + ", ruleId=" + this.getRuleId() + ", replyText=" + this.getReplyText() + ", replyImageUrl=" + this.getReplyImageUrl() + ", createTime=" + this.getCreateTime() + ")";
    }
}

