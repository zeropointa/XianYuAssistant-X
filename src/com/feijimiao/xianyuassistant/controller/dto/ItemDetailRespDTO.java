/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.controller.dto.ItemWithConfigDTO;
import lombok.Generated;

public class ItemDetailRespDTO {
    private ItemWithConfigDTO itemWithConfig;

    @Generated
    public ItemDetailRespDTO() {
    }

    @Generated
    public ItemWithConfigDTO getItemWithConfig() {
        return this.itemWithConfig;
    }

    @Generated
    public void setItemWithConfig(ItemWithConfigDTO itemWithConfig) {
        this.itemWithConfig = itemWithConfig;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemDetailRespDTO)) {
            return false;
        }
        ItemDetailRespDTO other = (ItemDetailRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        ItemWithConfigDTO this$itemWithConfig = this.getItemWithConfig();
        ItemWithConfigDTO other$itemWithConfig = other.getItemWithConfig();
        return !(this$itemWithConfig == null ? other$itemWithConfig != null : !((Object)this$itemWithConfig).equals(other$itemWithConfig));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemDetailRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        ItemWithConfigDTO $itemWithConfig = this.getItemWithConfig();
        result = result * 59 + ($itemWithConfig == null ? 43 : ((Object)$itemWithConfig).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemDetailRespDTO(itemWithConfig=" + String.valueOf(this.getItemWithConfig()) + ")";
    }
}

