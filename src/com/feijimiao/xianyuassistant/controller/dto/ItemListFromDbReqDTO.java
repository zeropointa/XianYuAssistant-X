/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ItemListFromDbReqDTO {
    private Boolean onlyOnSale = true;
    private Long xianyuAccountId;
    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private String keyword;
    private String deliveryFilter;

    @Generated
    public ItemListFromDbReqDTO() {
    }

    public String getKeyword() {
        return this.keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getDeliveryFilter() {
        return this.deliveryFilter;
    }

    public void setDeliveryFilter(String deliveryFilter) {
        this.deliveryFilter = deliveryFilter;
    }

    @Generated
    public Boolean getOnlyOnSale() {
        return this.onlyOnSale;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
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
    public void setOnlyOnSale(Boolean onlyOnSale) {
        this.onlyOnSale = onlyOnSale;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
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
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemListFromDbReqDTO)) {
            return false;
        }
        ItemListFromDbReqDTO other = (ItemListFromDbReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$onlyOnSale = this.getOnlyOnSale();
        Boolean other$onlyOnSale = other.getOnlyOnSale();
        if (this$onlyOnSale == null ? other$onlyOnSale != null : !((Object)this$onlyOnSale).equals(other$onlyOnSale)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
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
        String this$keyword = this.getKeyword();
        String other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) {
            return false;
        }
        String this$deliveryFilter = this.getDeliveryFilter();
        String other$deliveryFilter = other.getDeliveryFilter();
        return !(this$deliveryFilter == null ? other$deliveryFilter != null : !this$deliveryFilter.equals(other$deliveryFilter));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemListFromDbReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $onlyOnSale = this.getOnlyOnSale();
        result = result * 59 + ($onlyOnSale == null ? 43 : ((Object)$onlyOnSale).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $pageNum = this.getPageNum();
        result = result * 59 + ($pageNum == null ? 43 : ((Object)$pageNum).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        String $keyword = this.getKeyword();
        result = result * 59 + ($keyword == null ? 43 : $keyword.hashCode());
        String $deliveryFilter = this.getDeliveryFilter();
        result = result * 59 + ($deliveryFilter == null ? 43 : $deliveryFilter.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemListFromDbReqDTO(onlyOnSale=" + this.getOnlyOnSale() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ", keyword=" + this.getKeyword() + ", deliveryFilter=" + this.getDeliveryFilter() + ")";
    }
}

