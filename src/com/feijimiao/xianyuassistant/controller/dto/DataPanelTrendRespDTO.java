/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.List;
import lombok.Generated;

public class DataPanelTrendRespDTO {
    private List<String> dates;
    private List<Integer> deliverySuccess;
    private List<Integer> deliveryFail;
    private List<Integer> aiReplies;

    @Generated
    public DataPanelTrendRespDTO() {
    }

    @Generated
    public List<String> getDates() {
        return this.dates;
    }

    @Generated
    public List<Integer> getDeliverySuccess() {
        return this.deliverySuccess;
    }

    @Generated
    public List<Integer> getDeliveryFail() {
        return this.deliveryFail;
    }

    @Generated
    public List<Integer> getAiReplies() {
        return this.aiReplies;
    }

    @Generated
    public void setDates(List<String> dates) {
        this.dates = dates;
    }

    @Generated
    public void setDeliverySuccess(List<Integer> deliverySuccess) {
        this.deliverySuccess = deliverySuccess;
    }

    @Generated
    public void setDeliveryFail(List<Integer> deliveryFail) {
        this.deliveryFail = deliveryFail;
    }

    @Generated
    public void setAiReplies(List<Integer> aiReplies) {
        this.aiReplies = aiReplies;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DataPanelTrendRespDTO)) {
            return false;
        }
        DataPanelTrendRespDTO other = (DataPanelTrendRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<String> this$dates = this.getDates();
        List<String> other$dates = other.getDates();
        if (this$dates == null ? other$dates != null : !((Object)this$dates).equals(other$dates)) {
            return false;
        }
        List<Integer> this$deliverySuccess = this.getDeliverySuccess();
        List<Integer> other$deliverySuccess = other.getDeliverySuccess();
        if (this$deliverySuccess == null ? other$deliverySuccess != null : !((Object)this$deliverySuccess).equals(other$deliverySuccess)) {
            return false;
        }
        List<Integer> this$deliveryFail = this.getDeliveryFail();
        List<Integer> other$deliveryFail = other.getDeliveryFail();
        if (this$deliveryFail == null ? other$deliveryFail != null : !((Object)this$deliveryFail).equals(other$deliveryFail)) {
            return false;
        }
        List<Integer> this$aiReplies = this.getAiReplies();
        List<Integer> other$aiReplies = other.getAiReplies();
        return !(this$aiReplies == null ? other$aiReplies != null : !((Object)this$aiReplies).equals(other$aiReplies));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof DataPanelTrendRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        List<String> $dates = this.getDates();
        result = result * 59 + ($dates == null ? 43 : ((Object)$dates).hashCode());
        List<Integer> $deliverySuccess = this.getDeliverySuccess();
        result = result * 59 + ($deliverySuccess == null ? 43 : ((Object)$deliverySuccess).hashCode());
        List<Integer> $deliveryFail = this.getDeliveryFail();
        result = result * 59 + ($deliveryFail == null ? 43 : ((Object)$deliveryFail).hashCode());
        List<Integer> $aiReplies = this.getAiReplies();
        result = result * 59 + ($aiReplies == null ? 43 : ((Object)$aiReplies).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "DataPanelTrendRespDTO(dates=" + String.valueOf(this.getDates()) + ", deliverySuccess=" + String.valueOf(this.getDeliverySuccess()) + ", deliveryFail=" + String.valueOf(this.getDeliveryFail()) + ", aiReplies=" + String.valueOf(this.getAiReplies()) + ")";
    }
}

