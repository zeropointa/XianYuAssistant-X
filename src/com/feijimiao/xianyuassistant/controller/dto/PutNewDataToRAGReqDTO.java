/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class PutNewDataToRAGReqDTO {
    String content;
    String goodsId;

    @Generated
    public PutNewDataToRAGReqDTO() {
    }

    @Generated
    public String getContent() {
        return this.content;
    }

    @Generated
    public String getGoodsId() {
        return this.goodsId;
    }

    @Generated
    public void setContent(String content) {
        this.content = content;
    }

    @Generated
    public void setGoodsId(String goodsId) {
        this.goodsId = goodsId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof PutNewDataToRAGReqDTO)) {
            return false;
        }
        PutNewDataToRAGReqDTO other = (PutNewDataToRAGReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$content = this.getContent();
        String other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) {
            return false;
        }
        String this$goodsId = this.getGoodsId();
        String other$goodsId = other.getGoodsId();
        return !(this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof PutNewDataToRAGReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $content = this.getContent();
        result = result * 59 + ($content == null ? 43 : $content.hashCode());
        String $goodsId = this.getGoodsId();
        result = result * 59 + ($goodsId == null ? 43 : $goodsId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "PutNewDataToRAGReqDTO(content=" + this.getContent() + ", goodsId=" + this.getGoodsId() + ")";
    }
}

