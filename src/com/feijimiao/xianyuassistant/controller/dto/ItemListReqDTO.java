/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ItemListReqDTO {
    private String cookieId;
    private Integer pageNumber = 1;
    private Integer pageSize = 20;

    @Generated
    public ItemListReqDTO() {
    }

    @Generated
    public String getCookieId() {
        return this.cookieId;
    }

    @Generated
    public Integer getPageNumber() {
        return this.pageNumber;
    }

    @Generated
    public Integer getPageSize() {
        return this.pageSize;
    }

    @Generated
    public void setCookieId(String cookieId) {
        this.cookieId = cookieId;
    }

    @Generated
    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    @Generated
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemListReqDTO)) {
            return false;
        }
        ItemListReqDTO other = (ItemListReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$pageNumber = this.getPageNumber();
        Integer other$pageNumber = other.getPageNumber();
        if (this$pageNumber == null ? other$pageNumber != null : !((Object)this$pageNumber).equals(other$pageNumber)) {
            return false;
        }
        Integer this$pageSize = this.getPageSize();
        Integer other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !((Object)this$pageSize).equals(other$pageSize)) {
            return false;
        }
        String this$cookieId = this.getCookieId();
        String other$cookieId = other.getCookieId();
        return !(this$cookieId == null ? other$cookieId != null : !this$cookieId.equals(other$cookieId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemListReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $pageNumber = this.getPageNumber();
        result = result * 59 + ($pageNumber == null ? 43 : ((Object)$pageNumber).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        String $cookieId = this.getCookieId();
        result = result * 59 + ($cookieId == null ? 43 : $cookieId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemListReqDTO(cookieId=" + this.getCookieId() + ", pageNumber=" + this.getPageNumber() + ", pageSize=" + this.getPageSize() + ")";
    }
}

