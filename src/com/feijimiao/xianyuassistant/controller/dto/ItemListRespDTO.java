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

public class ItemListRespDTO {
    private Boolean success;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer currentCount;
    private Integer savedCount;
    private List<ItemDTO> items;

    @Generated
    public ItemListRespDTO() {
    }

    @Generated
    public Boolean getSuccess() {
        return this.success;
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
    public Integer getCurrentCount() {
        return this.currentCount;
    }

    @Generated
    public Integer getSavedCount() {
        return this.savedCount;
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
    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    @Generated
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Generated
    public void setCurrentCount(Integer currentCount) {
        this.currentCount = currentCount;
    }

    @Generated
    public void setSavedCount(Integer savedCount) {
        this.savedCount = savedCount;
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
        if (!(o instanceof ItemListRespDTO)) {
            return false;
        }
        ItemListRespDTO other = (ItemListRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$success = this.getSuccess();
        Boolean other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !((Object)this$success).equals(other$success)) {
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
        Integer this$currentCount = this.getCurrentCount();
        Integer other$currentCount = other.getCurrentCount();
        if (this$currentCount == null ? other$currentCount != null : !((Object)this$currentCount).equals(other$currentCount)) {
            return false;
        }
        Integer this$savedCount = this.getSavedCount();
        Integer other$savedCount = other.getSavedCount();
        if (this$savedCount == null ? other$savedCount != null : !((Object)this$savedCount).equals(other$savedCount)) {
            return false;
        }
        List<ItemDTO> this$items = this.getItems();
        List<ItemDTO> other$items = other.getItems();
        return !(this$items == null ? other$items != null : !((Object)this$items).equals(other$items));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemListRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $success = this.getSuccess();
        result = result * 59 + ($success == null ? 43 : ((Object)$success).hashCode());
        Integer $pageNumber = this.getPageNumber();
        result = result * 59 + ($pageNumber == null ? 43 : ((Object)$pageNumber).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        Integer $currentCount = this.getCurrentCount();
        result = result * 59 + ($currentCount == null ? 43 : ((Object)$currentCount).hashCode());
        Integer $savedCount = this.getSavedCount();
        result = result * 59 + ($savedCount == null ? 43 : ((Object)$savedCount).hashCode());
        List<ItemDTO> $items = this.getItems();
        result = result * 59 + ($items == null ? 43 : ((Object)$items).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemListRespDTO(success=" + this.getSuccess() + ", pageNumber=" + this.getPageNumber() + ", pageSize=" + this.getPageSize() + ", currentCount=" + this.getCurrentCount() + ", savedCount=" + this.getSavedCount() + ", items=" + String.valueOf(this.getItems()) + ")";
    }
}

