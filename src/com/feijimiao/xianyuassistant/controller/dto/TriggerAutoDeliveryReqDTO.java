/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class TriggerAutoDeliveryReqDTO {
    private Long xianyuAccountId;
    private String xyGoodsId;
    private String orderId;
    private Boolean needHumanLikeDelay = false;

    @Generated
    public TriggerAutoDeliveryReqDTO() {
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
    public String getOrderId() {
        return this.orderId;
    }

    @Generated
    public Boolean getNeedHumanLikeDelay() {
        return this.needHumanLikeDelay;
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
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Generated
    public void setNeedHumanLikeDelay(Boolean needHumanLikeDelay) {
        this.needHumanLikeDelay = needHumanLikeDelay;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof TriggerAutoDeliveryReqDTO)) {
            return false;
        }
        TriggerAutoDeliveryReqDTO other = (TriggerAutoDeliveryReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Boolean this$needHumanLikeDelay = this.getNeedHumanLikeDelay();
        Boolean other$needHumanLikeDelay = other.getNeedHumanLikeDelay();
        if (this$needHumanLikeDelay == null ? other$needHumanLikeDelay != null : !((Object)this$needHumanLikeDelay).equals(other$needHumanLikeDelay)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        return !(this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof TriggerAutoDeliveryReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Boolean $needHumanLikeDelay = this.getNeedHumanLikeDelay();
        result = result * 59 + ($needHumanLikeDelay == null ? 43 : ((Object)$needHumanLikeDelay).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "TriggerAutoDeliveryReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", orderId=" + this.getOrderId() + ", needHumanLikeDelay=" + this.getNeedHumanLikeDelay() + ")";
    }
}

