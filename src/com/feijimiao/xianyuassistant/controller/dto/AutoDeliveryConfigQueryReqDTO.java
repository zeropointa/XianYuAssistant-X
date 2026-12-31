/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotNull
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Generated;

public class AutoDeliveryConfigQueryReqDTO {
    @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a") Long xianyuAccountId;
    private String xyGoodsId;
    private String skuId;

    @Generated
    public AutoDeliveryConfigQueryReqDTO() {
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
    public String getSkuId() {
        return this.skuId;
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
    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AutoDeliveryConfigQueryReqDTO)) {
            return false;
        }
        AutoDeliveryConfigQueryReqDTO other = (AutoDeliveryConfigQueryReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$skuId = this.getSkuId();
        String other$skuId = other.getSkuId();
        return !(this$skuId == null ? other$skuId != null : !this$skuId.equals(other$skuId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AutoDeliveryConfigQueryReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $skuId = this.getSkuId();
        result = result * 59 + ($skuId == null ? 43 : $skuId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AutoDeliveryConfigQueryReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", skuId=" + this.getSkuId() + ")";
    }
}

