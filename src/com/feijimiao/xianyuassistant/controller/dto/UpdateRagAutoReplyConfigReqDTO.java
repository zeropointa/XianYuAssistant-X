/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class UpdateRagAutoReplyConfigReqDTO {
    private Long xianyuAccountId;
    private String xyGoodsId;
    private Integer ragDelaySeconds;

    @Generated
    public UpdateRagAutoReplyConfigReqDTO() {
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
    public Integer getRagDelaySeconds() {
        return this.ragDelaySeconds;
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
    public void setRagDelaySeconds(Integer ragDelaySeconds) {
        this.ragDelaySeconds = ragDelaySeconds;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UpdateRagAutoReplyConfigReqDTO)) {
            return false;
        }
        UpdateRagAutoReplyConfigReqDTO other = (UpdateRagAutoReplyConfigReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$ragDelaySeconds = this.getRagDelaySeconds();
        Integer other$ragDelaySeconds = other.getRagDelaySeconds();
        if (this$ragDelaySeconds == null ? other$ragDelaySeconds != null : !((Object)this$ragDelaySeconds).equals(other$ragDelaySeconds)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        return !(this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof UpdateRagAutoReplyConfigReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $ragDelaySeconds = this.getRagDelaySeconds();
        result = result * 59 + ($ragDelaySeconds == null ? 43 : ((Object)$ragDelaySeconds).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "UpdateRagAutoReplyConfigReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", ragDelaySeconds=" + this.getRagDelaySeconds() + ")";
    }
}

