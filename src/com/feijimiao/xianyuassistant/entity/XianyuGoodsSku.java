/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.annotation.IdType
 *  com.baomidou.mybatisplus.annotation.TableId
 *  com.baomidou.mybatisplus.annotation.TableName
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Generated;

@TableName(value="xianyu_goods_sku")
public class XianyuGoodsSku {
    @TableId(type=IdType.ASSIGN_ID)
    private String id;
    private String xyGoodsId;
    private String skuId;
    private Integer price;
    private Integer quantity;
    private String propertyText;
    private Integer propertyId;
    private Integer valueId;
    private String valueText;
    private Integer propertySortOrder;
    private Integer valueSortOrder;
    private String features;
    private Long xianyuAccountId;
    private String createdTime;
    private String updatedTime;

    @Generated
    public XianyuGoodsSku() {
    }

    @Generated
    public String getId() {
        return this.id;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getSkuId() {
        return this.skuId;
    }

    @Generated
    public Integer getPrice() {
        return this.price;
    }

    @Generated
    public Integer getQuantity() {
        return this.quantity;
    }

    @Generated
    public String getPropertyText() {
        return this.propertyText;
    }

    @Generated
    public Integer getPropertyId() {
        return this.propertyId;
    }

    @Generated
    public Integer getValueId() {
        return this.valueId;
    }

    @Generated
    public String getValueText() {
        return this.valueText;
    }

    @Generated
    public Integer getPropertySortOrder() {
        return this.propertySortOrder;
    }

    @Generated
    public Integer getValueSortOrder() {
        return this.valueSortOrder;
    }

    @Generated
    public String getFeatures() {
        return this.features;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getCreatedTime() {
        return this.createdTime;
    }

    @Generated
    public String getUpdatedTime() {
        return this.updatedTime;
    }

    @Generated
    public void setId(String id) {
        this.id = id;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    @Generated
    public void setPrice(Integer price) {
        this.price = price;
    }

    @Generated
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Generated
    public void setPropertyText(String propertyText) {
        this.propertyText = propertyText;
    }

    @Generated
    public void setPropertyId(Integer propertyId) {
        this.propertyId = propertyId;
    }

    @Generated
    public void setValueId(Integer valueId) {
        this.valueId = valueId;
    }

    @Generated
    public void setValueText(String valueText) {
        this.valueText = valueText;
    }

    @Generated
    public void setPropertySortOrder(Integer propertySortOrder) {
        this.propertySortOrder = propertySortOrder;
    }

    @Generated
    public void setValueSortOrder(Integer valueSortOrder) {
        this.valueSortOrder = valueSortOrder;
    }

    @Generated
    public void setFeatures(String features) {
        this.features = features;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
    }

    @Generated
    public void setUpdatedTime(String updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuGoodsSku)) {
            return false;
        }
        XianyuGoodsSku other = (XianyuGoodsSku)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$price = this.getPrice();
        Integer other$price = other.getPrice();
        if (this$price == null ? other$price != null : !((Object)this$price).equals(other$price)) {
            return false;
        }
        Integer this$quantity = this.getQuantity();
        Integer other$quantity = other.getQuantity();
        if (this$quantity == null ? other$quantity != null : !((Object)this$quantity).equals(other$quantity)) {
            return false;
        }
        Integer this$propertyId = this.getPropertyId();
        Integer other$propertyId = other.getPropertyId();
        if (this$propertyId == null ? other$propertyId != null : !((Object)this$propertyId).equals(other$propertyId)) {
            return false;
        }
        Integer this$valueId = this.getValueId();
        Integer other$valueId = other.getValueId();
        if (this$valueId == null ? other$valueId != null : !((Object)this$valueId).equals(other$valueId)) {
            return false;
        }
        Integer this$propertySortOrder = this.getPropertySortOrder();
        Integer other$propertySortOrder = other.getPropertySortOrder();
        if (this$propertySortOrder == null ? other$propertySortOrder != null : !((Object)this$propertySortOrder).equals(other$propertySortOrder)) {
            return false;
        }
        Integer this$valueSortOrder = this.getValueSortOrder();
        Integer other$valueSortOrder = other.getValueSortOrder();
        if (this$valueSortOrder == null ? other$valueSortOrder != null : !((Object)this$valueSortOrder).equals(other$valueSortOrder)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        String this$id = this.getId();
        String other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$skuId = this.getSkuId();
        String other$skuId = other.getSkuId();
        if (this$skuId == null ? other$skuId != null : !this$skuId.equals(other$skuId)) {
            return false;
        }
        String this$propertyText = this.getPropertyText();
        String other$propertyText = other.getPropertyText();
        if (this$propertyText == null ? other$propertyText != null : !this$propertyText.equals(other$propertyText)) {
            return false;
        }
        String this$valueText = this.getValueText();
        String other$valueText = other.getValueText();
        if (this$valueText == null ? other$valueText != null : !this$valueText.equals(other$valueText)) {
            return false;
        }
        String this$features = this.getFeatures();
        String other$features = other.getFeatures();
        if (this$features == null ? other$features != null : !this$features.equals(other$features)) {
            return false;
        }
        String this$createdTime = this.getCreatedTime();
        String other$createdTime = other.getCreatedTime();
        if (this$createdTime == null ? other$createdTime != null : !this$createdTime.equals(other$createdTime)) {
            return false;
        }
        String this$updatedTime = this.getUpdatedTime();
        String other$updatedTime = other.getUpdatedTime();
        return !(this$updatedTime == null ? other$updatedTime != null : !this$updatedTime.equals(other$updatedTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuGoodsSku;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $price = this.getPrice();
        result = result * 59 + ($price == null ? 43 : ((Object)$price).hashCode());
        Integer $quantity = this.getQuantity();
        result = result * 59 + ($quantity == null ? 43 : ((Object)$quantity).hashCode());
        Integer $propertyId = this.getPropertyId();
        result = result * 59 + ($propertyId == null ? 43 : ((Object)$propertyId).hashCode());
        Integer $valueId = this.getValueId();
        result = result * 59 + ($valueId == null ? 43 : ((Object)$valueId).hashCode());
        Integer $propertySortOrder = this.getPropertySortOrder();
        result = result * 59 + ($propertySortOrder == null ? 43 : ((Object)$propertySortOrder).hashCode());
        Integer $valueSortOrder = this.getValueSortOrder();
        result = result * 59 + ($valueSortOrder == null ? 43 : ((Object)$valueSortOrder).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $skuId = this.getSkuId();
        result = result * 59 + ($skuId == null ? 43 : $skuId.hashCode());
        String $propertyText = this.getPropertyText();
        result = result * 59 + ($propertyText == null ? 43 : $propertyText.hashCode());
        String $valueText = this.getValueText();
        result = result * 59 + ($valueText == null ? 43 : $valueText.hashCode());
        String $features = this.getFeatures();
        result = result * 59 + ($features == null ? 43 : $features.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuGoodsSku(id=" + this.getId() + ", xyGoodsId=" + this.getXyGoodsId() + ", skuId=" + this.getSkuId() + ", price=" + this.getPrice() + ", quantity=" + this.getQuantity() + ", propertyText=" + this.getPropertyText() + ", propertyId=" + this.getPropertyId() + ", valueId=" + this.getValueId() + ", valueText=" + this.getValueText() + ", propertySortOrder=" + this.getPropertySortOrder() + ", valueSortOrder=" + this.getValueSortOrder() + ", features=" + this.getFeatures() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", createdTime=" + this.getCreatedTime() + ", updatedTime=" + this.getUpdatedTime() + ")";
    }
}

