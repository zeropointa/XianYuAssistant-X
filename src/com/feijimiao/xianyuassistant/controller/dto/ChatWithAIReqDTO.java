/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ChatWithAIReqDTO {
    private String msg;
    private String goodsId;

    @Generated
    public ChatWithAIReqDTO() {
    }

    @Generated
    public String getMsg() {
        return this.msg;
    }

    @Generated
    public String getGoodsId() {
        return this.goodsId;
    }

    @Generated
    public void setMsg(String msg) {
        this.msg = msg;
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
        if (!(o instanceof ChatWithAIReqDTO)) {
            return false;
        }
        ChatWithAIReqDTO other = (ChatWithAIReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$msg = this.getMsg();
        String other$msg = other.getMsg();
        if (this$msg == null ? other$msg != null : !this$msg.equals(other$msg)) {
            return false;
        }
        String this$goodsId = this.getGoodsId();
        String other$goodsId = other.getGoodsId();
        return !(this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ChatWithAIReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $msg = this.getMsg();
        result = result * 59 + ($msg == null ? 43 : $msg.hashCode());
        String $goodsId = this.getGoodsId();
        result = result * 59 + ($goodsId == null ? 43 : $goodsId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ChatWithAIReqDTO(msg=" + this.getMsg() + ", goodsId=" + this.getGoodsId() + ")";
    }
}

