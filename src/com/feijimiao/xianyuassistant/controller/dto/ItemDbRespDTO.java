/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.List;
import java.util.Map;
import lombok.Generated;

public class ItemDbRespDTO {
    private Boolean success;
    private Integer count;
    private List<Map<String, Object>> items;

    @Generated
    public ItemDbRespDTO() {
    }

    @Generated
    public Boolean getSuccess() {
        return this.success;
    }

    @Generated
    public Integer getCount() {
        return this.count;
    }

    @Generated
    public List<Map<String, Object>> getItems() {
        return this.items;
    }

    @Generated
    public void setSuccess(Boolean success) {
        this.success = success;
    }

    @Generated
    public void setCount(Integer count) {
        this.count = count;
    }

    @Generated
    public void setItems(List<Map<String, Object>> items) {
        this.items = items;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemDbRespDTO)) {
            return false;
        }
        ItemDbRespDTO other = (ItemDbRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$success = this.getSuccess();
        Boolean other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !((Object)this$success).equals(other$success)) {
            return false;
        }
        Integer this$count = this.getCount();
        Integer other$count = other.getCount();
        if (this$count == null ? other$count != null : !((Object)this$count).equals(other$count)) {
            return false;
        }
        List<Map<String, Object>> this$items = this.getItems();
        List<Map<String, Object>> other$items = other.getItems();
        return !(this$items == null ? other$items != null : !((Object)this$items).equals(other$items));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemDbRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $success = this.getSuccess();
        result = result * 59 + ($success == null ? 43 : ((Object)$success).hashCode());
        Integer $count = this.getCount();
        result = result * 59 + ($count == null ? 43 : ((Object)$count).hashCode());
        List<Map<String, Object>> $items = this.getItems();
        result = result * 59 + ($items == null ? 43 : ((Object)$items).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemDbRespDTO(success=" + this.getSuccess() + ", count=" + this.getCount() + ", items=" + String.valueOf(this.getItems()) + ")";
    }
}

