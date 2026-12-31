/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class AllItemsReqDTO {
    private Long xianyuAccountId;
    private Integer pageSize = 20;
    private Integer maxPages;

    @Generated
    public AllItemsReqDTO() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public Integer getPageSize() {
        return this.pageSize;
    }

    @Generated
    public Integer getMaxPages() {
        return this.maxPages;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Generated
    public void setMaxPages(Integer maxPages) {
        this.maxPages = maxPages;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AllItemsReqDTO)) {
            return false;
        }
        AllItemsReqDTO other = (AllItemsReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$pageSize = this.getPageSize();
        Integer other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !((Object)this$pageSize).equals(other$pageSize)) {
            return false;
        }
        Integer this$maxPages = this.getMaxPages();
        Integer other$maxPages = other.getMaxPages();
        return !(this$maxPages == null ? other$maxPages != null : !((Object)this$maxPages).equals(other$maxPages));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AllItemsReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        Integer $maxPages = this.getMaxPages();
        result = result * 59 + ($maxPages == null ? 43 : ((Object)$maxPages).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AllItemsReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", pageSize=" + this.getPageSize() + ", maxPages=" + this.getMaxPages() + ")";
    }
}

