/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.annotation.JsonSerialize
 *  com.fasterxml.jackson.databind.ser.std.ToStringSerializer
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity.bo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.util.List;
import lombok.Generated;

public class KeywordReplyRuleBO {
    @JsonSerialize(using=ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using=ToStringSerializer.class)
    private Long xianyuAccountId;
    private String xyGoodsId;
    private String keyword;
    private Integer matchMode;
    private Integer isFallback;
    private List<KeywordReplyContentBO> contents;

    @Generated
    public KeywordReplyRuleBO() {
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
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getKeyword() {
        return this.keyword;
    }

    @Generated
    public Integer getMatchMode() {
        return this.matchMode;
    }

    @Generated
    public Integer getIsFallback() {
        return this.isFallback;
    }

    @Generated
    public List<KeywordReplyContentBO> getContents() {
        return this.contents;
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
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    @Generated
    public void setMatchMode(Integer matchMode) {
        this.matchMode = matchMode;
    }

    @Generated
    public void setIsFallback(Integer isFallback) {
        this.isFallback = isFallback;
    }

    @Generated
    public void setContents(List<KeywordReplyContentBO> contents) {
        this.contents = contents;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KeywordReplyRuleBO)) {
            return false;
        }
        KeywordReplyRuleBO other = (KeywordReplyRuleBO)o;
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
        Integer this$matchMode = this.getMatchMode();
        Integer other$matchMode = other.getMatchMode();
        if (this$matchMode == null ? other$matchMode != null : !((Object)this$matchMode).equals(other$matchMode)) {
            return false;
        }
        Integer this$isFallback = this.getIsFallback();
        Integer other$isFallback = other.getIsFallback();
        if (this$isFallback == null ? other$isFallback != null : !((Object)this$isFallback).equals(other$isFallback)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$keyword = this.getKeyword();
        String other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) {
            return false;
        }
        List<KeywordReplyContentBO> this$contents = this.getContents();
        List<KeywordReplyContentBO> other$contents = other.getContents();
        return !(this$contents == null ? other$contents != null : !((Object)this$contents).equals(other$contents));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KeywordReplyRuleBO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $matchMode = this.getMatchMode();
        result = result * 59 + ($matchMode == null ? 43 : ((Object)$matchMode).hashCode());
        Integer $isFallback = this.getIsFallback();
        result = result * 59 + ($isFallback == null ? 43 : ((Object)$isFallback).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $keyword = this.getKeyword();
        result = result * 59 + ($keyword == null ? 43 : $keyword.hashCode());
        List<KeywordReplyContentBO> $contents = this.getContents();
        result = result * 59 + ($contents == null ? 43 : ((Object)$contents).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KeywordReplyRuleBO(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", keyword=" + this.getKeyword() + ", matchMode=" + this.getMatchMode() + ", isFallback=" + this.getIsFallback() + ", contents=" + String.valueOf(this.getContents()) + ")";
    }

    public static class KeywordReplyContentBO {
        @JsonSerialize(using=ToStringSerializer.class)
        private Long id;
        @JsonSerialize(using=ToStringSerializer.class)
        private Long ruleId;
        private String replyText;
        private String replyImageUrl;

        @Generated
        public KeywordReplyContentBO() {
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
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof KeywordReplyContentBO)) {
                return false;
            }
            KeywordReplyContentBO other = (KeywordReplyContentBO)o;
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
            return !(this$replyImageUrl == null ? other$replyImageUrl != null : !this$replyImageUrl.equals(other$replyImageUrl));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof KeywordReplyContentBO;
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
            return result;
        }

        @Generated
        public String toString() {
            return "KeywordReplyRuleBO.KeywordReplyContentBO(id=" + this.getId() + ", ruleId=" + this.getRuleId() + ", replyText=" + this.getReplyText() + ", replyImageUrl=" + this.getReplyImageUrl() + ")";
        }
    }
}

