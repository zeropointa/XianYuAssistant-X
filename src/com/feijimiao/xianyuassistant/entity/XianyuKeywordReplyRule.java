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

public class XianyuKeywordReplyRule {
    @JsonSerialize(using=ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using=ToStringSerializer.class)
    private Long xianyuAccountId;
    private String xyGoodsId;
    private String keyword;
    private Integer matchMode;
    private Integer isFallback;
    private String createTime;

    @Generated
    public XianyuKeywordReplyRule() {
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
    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuKeywordReplyRule)) {
            return false;
        }
        XianyuKeywordReplyRule other = (XianyuKeywordReplyRule)o;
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
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuKeywordReplyRule;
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
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuKeywordReplyRule(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", keyword=" + this.getKeyword() + ", matchMode=" + this.getMatchMode() + ", isFallback=" + this.getIsFallback() + ", createTime=" + this.getCreateTime() + ")";
    }
}

