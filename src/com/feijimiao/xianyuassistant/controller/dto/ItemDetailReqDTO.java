/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ItemDetailReqDTO {
    private String xyGoodId;
    private String cookieId;
    private Long xianyuAccountId;

    @Generated
    public ItemDetailReqDTO() {
    }

    @Generated
    public String getXyGoodId() {
        return this.xyGoodId;
    }

    @Generated
    public String getCookieId() {
        return this.cookieId;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public void setXyGoodId(String xyGoodId) {
        this.xyGoodId = xyGoodId;
    }

    @Generated
    public void setCookieId(String cookieId) {
        this.cookieId = cookieId;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemDetailReqDTO)) {
            return false;
        }
        ItemDetailReqDTO other = (ItemDetailReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        String this$xyGoodId = this.getXyGoodId();
        String other$xyGoodId = other.getXyGoodId();
        if (this$xyGoodId == null ? other$xyGoodId != null : !this$xyGoodId.equals(other$xyGoodId)) {
            return false;
        }
        String this$cookieId = this.getCookieId();
        String other$cookieId = other.getCookieId();
        return !(this$cookieId == null ? other$cookieId != null : !this$cookieId.equals(other$cookieId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemDetailReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $xyGoodId = this.getXyGoodId();
        result = result * 59 + ($xyGoodId == null ? 43 : $xyGoodId.hashCode());
        String $cookieId = this.getCookieId();
        result = result * 59 + ($cookieId == null ? 43 : $cookieId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemDetailReqDTO(xyGoodId=" + this.getXyGoodId() + ", cookieId=" + this.getCookieId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ")";
    }
}

