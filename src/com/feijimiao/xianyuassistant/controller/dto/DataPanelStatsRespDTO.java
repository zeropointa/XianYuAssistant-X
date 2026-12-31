/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class DataPanelStatsRespDTO {
    private int orderCount;
    private int deliverySuccessCount;
    private int deliveryFailCount;
    private int aiReplyCount;
    private boolean hasData;

    @Generated
    public DataPanelStatsRespDTO() {
    }

    @Generated
    public int getOrderCount() {
        return this.orderCount;
    }

    @Generated
    public int getDeliverySuccessCount() {
        return this.deliverySuccessCount;
    }

    @Generated
    public int getDeliveryFailCount() {
        return this.deliveryFailCount;
    }

    @Generated
    public int getAiReplyCount() {
        return this.aiReplyCount;
    }

    @Generated
    public boolean isHasData() {
        return this.hasData;
    }

    @Generated
    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    @Generated
    public void setDeliverySuccessCount(int deliverySuccessCount) {
        this.deliverySuccessCount = deliverySuccessCount;
    }

    @Generated
    public void setDeliveryFailCount(int deliveryFailCount) {
        this.deliveryFailCount = deliveryFailCount;
    }

    @Generated
    public void setAiReplyCount(int aiReplyCount) {
        this.aiReplyCount = aiReplyCount;
    }

    @Generated
    public void setHasData(boolean hasData) {
        this.hasData = hasData;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DataPanelStatsRespDTO)) {
            return false;
        }
        DataPanelStatsRespDTO other = (DataPanelStatsRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getOrderCount() != other.getOrderCount()) {
            return false;
        }
        if (this.getDeliverySuccessCount() != other.getDeliverySuccessCount()) {
            return false;
        }
        if (this.getDeliveryFailCount() != other.getDeliveryFailCount()) {
            return false;
        }
        if (this.getAiReplyCount() != other.getAiReplyCount()) {
            return false;
        }
        return this.isHasData() == other.isHasData();
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof DataPanelStatsRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getOrderCount();
        result = result * 59 + this.getDeliverySuccessCount();
        result = result * 59 + this.getDeliveryFailCount();
        result = result * 59 + this.getAiReplyCount();
        result = result * 59 + (this.isHasData() ? 79 : 97);
        return result;
    }

    @Generated
    public String toString() {
        return "DataPanelStatsRespDTO(orderCount=" + this.getOrderCount() + ", deliverySuccessCount=" + this.getDeliverySuccessCount() + ", deliveryFailCount=" + this.getDeliveryFailCount() + ", aiReplyCount=" + this.getAiReplyCount() + ", hasData=" + this.isHasData() + ")";
    }
}

