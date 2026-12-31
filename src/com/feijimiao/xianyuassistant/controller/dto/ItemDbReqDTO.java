/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ItemDbReqDTO {
    private String cookieId;

    @Generated
    public ItemDbReqDTO() {
    }

    @Generated
    public String getCookieId() {
        return this.cookieId;
    }

    @Generated
    public void setCookieId(String cookieId) {
        this.cookieId = cookieId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemDbReqDTO)) {
            return false;
        }
        ItemDbReqDTO other = (ItemDbReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$cookieId = this.getCookieId();
        String other$cookieId = other.getCookieId();
        return !(this$cookieId == null ? other$cookieId != null : !this$cookieId.equals(other$cookieId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemDbReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $cookieId = this.getCookieId();
        result = result * 59 + ($cookieId == null ? 43 : $cookieId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemDbReqDTO(cookieId=" + this.getCookieId() + ")";
    }
}

