/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.controller.dto.ItemDTO;
import java.util.List;
import lombok.Generated;

public class AllItemsRespDTO {
    private Boolean success;
    private Integer totalPages;
    private Integer totalCount;
    private Integer totalSaved;
    private List<ItemDTO> items;

    @Generated
    public AllItemsRespDTO() {
    }

    @Generated
    public Boolean getSuccess() {
        return this.success;
    }

    @Generated
    public Integer getTotalPages() {
        return this.totalPages;
    }

    @Generated
    public Integer getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public Integer getTotalSaved() {
        return this.totalSaved;
    }

    @Generated
    public List<ItemDTO> getItems() {
        return this.items;
    }

    @Generated
    public void setSuccess(Boolean success) {
        this.success = success;
    }

    @Generated
    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    @Generated
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setTotalSaved(Integer totalSaved) {
        this.totalSaved = totalSaved;
    }

    @Generated
    public void setItems(List<ItemDTO> items) {
        this.items = items;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AllItemsRespDTO)) {
            return false;
        }
        AllItemsRespDTO other = (AllItemsRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$success = this.getSuccess();
        Boolean other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !((Object)this$success).equals(other$success)) {
            return false;
        }
        Integer this$totalPages = this.getTotalPages();
        Integer other$totalPages = other.getTotalPages();
        if (this$totalPages == null ? other$totalPages != null : !((Object)this$totalPages).equals(other$totalPages)) {
            return false;
        }
        Integer this$totalCount = this.getTotalCount();
        Integer other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !((Object)this$totalCount).equals(other$totalCount)) {
            return false;
        }
        Integer this$totalSaved = this.getTotalSaved();
        Integer other$totalSaved = other.getTotalSaved();
        if (this$totalSaved == null ? other$totalSaved != null : !((Object)this$totalSaved).equals(other$totalSaved)) {
            return false;
        }
        List<ItemDTO> this$items = this.getItems();
        List<ItemDTO> other$items = other.getItems();
        return !(this$items == null ? other$items != null : !((Object)this$items).equals(other$items));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AllItemsRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $success = this.getSuccess();
        result = result * 59 + ($success == null ? 43 : ((Object)$success).hashCode());
        Integer $totalPages = this.getTotalPages();
        result = result * 59 + ($totalPages == null ? 43 : ((Object)$totalPages).hashCode());
        Integer $totalCount = this.getTotalCount();
        result = result * 59 + ($totalCount == null ? 43 : ((Object)$totalCount).hashCode());
        Integer $totalSaved = this.getTotalSaved();
        result = result * 59 + ($totalSaved == null ? 43 : ((Object)$totalSaved).hashCode());
        List<ItemDTO> $items = this.getItems();
        result = result * 59 + ($items == null ? 43 : ((Object)$items).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AllItemsRespDTO(success=" + this.getSuccess() + ", totalPages=" + this.getTotalPages() + ", totalCount=" + this.getTotalCount() + ", totalSaved=" + this.getTotalSaved() + ", items=" + String.valueOf(this.getItems()) + ")";
    }
}

