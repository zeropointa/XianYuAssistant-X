/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class DashboardStatsRespDTO {
    private Integer accountCount;
    private Integer itemCount;
    private Integer sellingItemCount;
    private Integer offShelfItemCount;
    private Integer soldItemCount;

    @Generated
    public DashboardStatsRespDTO() {
    }

    @Generated
    public Integer getAccountCount() {
        return this.accountCount;
    }

    @Generated
    public Integer getItemCount() {
        return this.itemCount;
    }

    @Generated
    public Integer getSellingItemCount() {
        return this.sellingItemCount;
    }

    @Generated
    public Integer getOffShelfItemCount() {
        return this.offShelfItemCount;
    }

    @Generated
    public Integer getSoldItemCount() {
        return this.soldItemCount;
    }

    @Generated
    public void setAccountCount(Integer accountCount) {
        this.accountCount = accountCount;
    }

    @Generated
    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }

    @Generated
    public void setSellingItemCount(Integer sellingItemCount) {
        this.sellingItemCount = sellingItemCount;
    }

    @Generated
    public void setOffShelfItemCount(Integer offShelfItemCount) {
        this.offShelfItemCount = offShelfItemCount;
    }

    @Generated
    public void setSoldItemCount(Integer soldItemCount) {
        this.soldItemCount = soldItemCount;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DashboardStatsRespDTO)) {
            return false;
        }
        DashboardStatsRespDTO other = (DashboardStatsRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$accountCount = this.getAccountCount();
        Integer other$accountCount = other.getAccountCount();
        if (this$accountCount == null ? other$accountCount != null : !((Object)this$accountCount).equals(other$accountCount)) {
            return false;
        }
        Integer this$itemCount = this.getItemCount();
        Integer other$itemCount = other.getItemCount();
        if (this$itemCount == null ? other$itemCount != null : !((Object)this$itemCount).equals(other$itemCount)) {
            return false;
        }
        Integer this$sellingItemCount = this.getSellingItemCount();
        Integer other$sellingItemCount = other.getSellingItemCount();
        if (this$sellingItemCount == null ? other$sellingItemCount != null : !((Object)this$sellingItemCount).equals(other$sellingItemCount)) {
            return false;
        }
        Integer this$offShelfItemCount = this.getOffShelfItemCount();
        Integer other$offShelfItemCount = other.getOffShelfItemCount();
        if (this$offShelfItemCount == null ? other$offShelfItemCount != null : !((Object)this$offShelfItemCount).equals(other$offShelfItemCount)) {
            return false;
        }
        Integer this$soldItemCount = this.getSoldItemCount();
        Integer other$soldItemCount = other.getSoldItemCount();
        return !(this$soldItemCount == null ? other$soldItemCount != null : !((Object)this$soldItemCount).equals(other$soldItemCount));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof DashboardStatsRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $accountCount = this.getAccountCount();
        result = result * 59 + ($accountCount == null ? 43 : ((Object)$accountCount).hashCode());
        Integer $itemCount = this.getItemCount();
        result = result * 59 + ($itemCount == null ? 43 : ((Object)$itemCount).hashCode());
        Integer $sellingItemCount = this.getSellingItemCount();
        result = result * 59 + ($sellingItemCount == null ? 43 : ((Object)$sellingItemCount).hashCode());
        Integer $offShelfItemCount = this.getOffShelfItemCount();
        result = result * 59 + ($offShelfItemCount == null ? 43 : ((Object)$offShelfItemCount).hashCode());
        Integer $soldItemCount = this.getSoldItemCount();
        result = result * 59 + ($soldItemCount == null ? 43 : ((Object)$soldItemCount).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "DashboardStatsRespDTO(accountCount=" + this.getAccountCount() + ", itemCount=" + this.getItemCount() + ", sellingItemCount=" + this.getSellingItemCount() + ", offShelfItemCount=" + this.getOffShelfItemCount() + ", soldItemCount=" + this.getSoldItemCount() + ")";
    }
}

