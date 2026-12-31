/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.bo;

import lombok.Generated;

public class RAGDataRespBO {
    private String documentId;
    private String goodsID;
    private String content;
    private String createTime;

    @Generated
    public RAGDataRespBO() {
    }

    @Generated
    public String getDocumentId() {
        return this.documentId;
    }

    @Generated
    public String getGoodsID() {
        return this.goodsID;
    }

    @Generated
    public String getContent() {
        return this.content;
    }

    @Generated
    public String getCreateTime() {
        return this.createTime;
    }

    @Generated
    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    @Generated
    public void setGoodsID(String goodsID) {
        this.goodsID = goodsID;
    }

    @Generated
    public void setContent(String content) {
        this.content = content;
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
        if (!(o instanceof RAGDataRespBO)) {
            return false;
        }
        RAGDataRespBO other = (RAGDataRespBO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$documentId = this.getDocumentId();
        String other$documentId = other.getDocumentId();
        if (this$documentId == null ? other$documentId != null : !this$documentId.equals(other$documentId)) {
            return false;
        }
        String this$goodsID = this.getGoodsID();
        String other$goodsID = other.getGoodsID();
        if (this$goodsID == null ? other$goodsID != null : !this$goodsID.equals(other$goodsID)) {
            return false;
        }
        String this$content = this.getContent();
        String other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) {
            return false;
        }
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RAGDataRespBO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $documentId = this.getDocumentId();
        result = result * 59 + ($documentId == null ? 43 : $documentId.hashCode());
        String $goodsID = this.getGoodsID();
        result = result * 59 + ($goodsID == null ? 43 : $goodsID.hashCode());
        String $content = this.getContent();
        result = result * 59 + ($content == null ? 43 : $content.hashCode());
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RAGDataRespBO(documentId=" + this.getDocumentId() + ", goodsID=" + this.getGoodsID() + ", content=" + this.getContent() + ", createTime=" + this.getCreateTime() + ")";
    }
}

