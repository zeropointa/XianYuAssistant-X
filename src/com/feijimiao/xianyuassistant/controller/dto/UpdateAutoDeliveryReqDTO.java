/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class UpdateAutoDeliveryReqDTO {
    private Long xianyuAccountId;
    private String xyGoodsId;
    private Integer xianyuAutoDeliveryOn;

    @Generated
    public UpdateAutoDeliveryReqDTO() {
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
    public Integer getXianyuAutoDeliveryOn() {
        return this.xianyuAutoDeliveryOn;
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
    public void setXianyuAutoDeliveryOn(Integer xianyuAutoDeliveryOn) {
        this.xianyuAutoDeliveryOn = xianyuAutoDeliveryOn;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UpdateAutoDeliveryReqDTO)) {
            return false;
        }
        UpdateAutoDeliveryReqDTO other = (UpdateAutoDeliveryReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$xianyuAutoDeliveryOn = this.getXianyuAutoDeliveryOn();
        Integer other$xianyuAutoDeliveryOn = other.getXianyuAutoDeliveryOn();
        if (this$xianyuAutoDeliveryOn == null ? other$xianyuAutoDeliveryOn != null : !((Object)this$xianyuAutoDeliveryOn).equals(other$xianyuAutoDeliveryOn)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        return !(this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof UpdateAutoDeliveryReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $xianyuAutoDeliveryOn = this.getXianyuAutoDeliveryOn();
        result = result * 59 + ($xianyuAutoDeliveryOn == null ? 43 : ((Object)$xianyuAutoDeliveryOn).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "UpdateAutoDeliveryReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", xianyuAutoDeliveryOn=" + this.getXianyuAutoDeliveryOn() + ")";
    }
}

