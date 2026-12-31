/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.controller.dto.ItemWithConfigDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import java.util.List;
import lombok.Generated;

public class ItemListFromDbRespDTO {
    private List<XianyuGoodsInfo> items;
    private List<ItemWithConfigDTO> itemsWithConfig;
    private Integer totalCount;
    private Integer pageNum;
    private Integer pageSize;
    private Integer totalPage;

    @Generated
    public ItemListFromDbRespDTO() {
    }

    @Generated
    public List<XianyuGoodsInfo> getItems() {
        return this.items;
    }

    @Generated
    public List<ItemWithConfigDTO> getItemsWithConfig() {
        return this.itemsWithConfig;
    }

    @Generated
    public Integer getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public Integer getPageNum() {
        return this.pageNum;
    }

    @Generated
    public Integer getPageSize() {
        return this.pageSize;
    }

    @Generated
    public Integer getTotalPage() {
        return this.totalPage;
    }

    @Generated
    public void setItems(List<XianyuGoodsInfo> items) {
        this.items = items;
    }

    @Generated
    public void setItemsWithConfig(List<ItemWithConfigDTO> itemsWithConfig) {
        this.itemsWithConfig = itemsWithConfig;
    }

    @Generated
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    @Generated
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Generated
    public void setTotalPage(Integer totalPage) {
        this.totalPage = totalPage;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemListFromDbRespDTO)) {
            return false;
        }
        ItemListFromDbRespDTO other = (ItemListFromDbRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$totalCount = this.getTotalCount();
        Integer other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !((Object)this$totalCount).equals(other$totalCount)) {
            return false;
        }
        Integer this$pageNum = this.getPageNum();
        Integer other$pageNum = other.getPageNum();
        if (this$pageNum == null ? other$pageNum != null : !((Object)this$pageNum).equals(other$pageNum)) {
            return false;
        }
        Integer this$pageSize = this.getPageSize();
        Integer other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !((Object)this$pageSize).equals(other$pageSize)) {
            return false;
        }
        Integer this$totalPage = this.getTotalPage();
        Integer other$totalPage = other.getTotalPage();
        if (this$totalPage == null ? other$totalPage != null : !((Object)this$totalPage).equals(other$totalPage)) {
            return false;
        }
        List<XianyuGoodsInfo> this$items = this.getItems();
        List<XianyuGoodsInfo> other$items = other.getItems();
        if (this$items == null ? other$items != null : !((Object)this$items).equals(other$items)) {
            return false;
        }
        List<ItemWithConfigDTO> this$itemsWithConfig = this.getItemsWithConfig();
        List<ItemWithConfigDTO> other$itemsWithConfig = other.getItemsWithConfig();
        return !(this$itemsWithConfig == null ? other$itemsWithConfig != null : !((Object)this$itemsWithConfig).equals(other$itemsWithConfig));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemListFromDbRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $totalCount = this.getTotalCount();
        result = result * 59 + ($totalCount == null ? 43 : ((Object)$totalCount).hashCode());
        Integer $pageNum = this.getPageNum();
        result = result * 59 + ($pageNum == null ? 43 : ((Object)$pageNum).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        Integer $totalPage = this.getTotalPage();
        result = result * 59 + ($totalPage == null ? 43 : ((Object)$totalPage).hashCode());
        List<XianyuGoodsInfo> $items = this.getItems();
        result = result * 59 + ($items == null ? 43 : ((Object)$items).hashCode());
        List<ItemWithConfigDTO> $itemsWithConfig = this.getItemsWithConfig();
        result = result * 59 + ($itemsWithConfig == null ? 43 : ((Object)$itemsWithConfig).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemListFromDbRespDTO(items=" + String.valueOf(this.getItems()) + ", itemsWithConfig=" + String.valueOf(this.getItemsWithConfig()) + ", totalCount=" + this.getTotalCount() + ", pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ", totalPage=" + this.getTotalPage() + ")";
    }
}

