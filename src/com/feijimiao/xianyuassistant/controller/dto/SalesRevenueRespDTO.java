/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.List;
import lombok.Generated;

public class SalesRevenueRespDTO {
    private List<String> labels;
    private List<Double> values;

    @Generated
    public SalesRevenueRespDTO() {
    }

    @Generated
    public List<String> getLabels() {
        return this.labels;
    }

    @Generated
    public List<Double> getValues() {
        return this.values;
    }

    @Generated
    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    @Generated
    public void setValues(List<Double> values) {
        this.values = values;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SalesRevenueRespDTO)) {
            return false;
        }
        SalesRevenueRespDTO other = (SalesRevenueRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<String> this$labels = this.getLabels();
        List<String> other$labels = other.getLabels();
        if (this$labels == null ? other$labels != null : !((Object)this$labels).equals(other$labels)) {
            return false;
        }
        List<Double> this$values = this.getValues();
        List<Double> other$values = other.getValues();
        return !(this$values == null ? other$values != null : !((Object)this$values).equals(other$values));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof SalesRevenueRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        List<String> $labels = this.getLabels();
        result = result * 59 + ($labels == null ? 43 : ((Object)$labels).hashCode());
        List<Double> $values = this.getValues();
        result = result * 59 + ($values == null ? 43 : ((Object)$values).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "SalesRevenueRespDTO(labels=" + String.valueOf(this.getLabels()) + ", values=" + String.valueOf(this.getValues()) + ")";
    }
}

