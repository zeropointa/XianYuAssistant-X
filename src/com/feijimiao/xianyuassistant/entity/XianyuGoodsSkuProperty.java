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

@TableName(value="xianyu_goods_sku_property")
public class XianyuGoodsSkuProperty {
    @TableId(type=IdType.ASSIGN_ID)
    private String id;
    private String xyGoodsId;
    private Integer propertyId;
    private String propertyText;
    private Integer propertySortOrder;
    private Integer valueId;
    private String valueText;
    private Integer valueSortOrder;
    private Long xianyuAccountId;
    private String createdTime;
    private String updatedTime;

    @Generated
    public XianyuGoodsSkuProperty() {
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
    public Integer getPropertyId() {
        return this.propertyId;
    }

    @Generated
    public String getPropertyText() {
        return this.propertyText;
    }

    @Generated
    public Integer getPropertySortOrder() {
        return this.propertySortOrder;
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
    public Integer getValueSortOrder() {
        return this.valueSortOrder;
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
    public void setPropertyId(Integer propertyId) {
        this.propertyId = propertyId;
    }

    @Generated
    public void setPropertyText(String propertyText) {
        this.propertyText = propertyText;
    }

    @Generated
    public void setPropertySortOrder(Integer propertySortOrder) {
        this.propertySortOrder = propertySortOrder;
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
    public void setValueSortOrder(Integer valueSortOrder) {
        this.valueSortOrder = valueSortOrder;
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
        if (!(o instanceof XianyuGoodsSkuProperty)) {
            return false;
        }
        XianyuGoodsSkuProperty other = (XianyuGoodsSkuProperty)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$propertyId = this.getPropertyId();
        Integer other$propertyId = other.getPropertyId();
        if (this$propertyId == null ? other$propertyId != null : !((Object)this$propertyId).equals(other$propertyId)) {
            return false;
        }
        Integer this$propertySortOrder = this.getPropertySortOrder();
        Integer other$propertySortOrder = other.getPropertySortOrder();
        if (this$propertySortOrder == null ? other$propertySortOrder != null : !((Object)this$propertySortOrder).equals(other$propertySortOrder)) {
            return false;
        }
        Integer this$valueId = this.getValueId();
        Integer other$valueId = other.getValueId();
        if (this$valueId == null ? other$valueId != null : !((Object)this$valueId).equals(other$valueId)) {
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
        return other instanceof XianyuGoodsSkuProperty;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $propertyId = this.getPropertyId();
        result = result * 59 + ($propertyId == null ? 43 : ((Object)$propertyId).hashCode());
        Integer $propertySortOrder = this.getPropertySortOrder();
        result = result * 59 + ($propertySortOrder == null ? 43 : ((Object)$propertySortOrder).hashCode());
        Integer $valueId = this.getValueId();
        result = result * 59 + ($valueId == null ? 43 : ((Object)$valueId).hashCode());
        Integer $valueSortOrder = this.getValueSortOrder();
        result = result * 59 + ($valueSortOrder == null ? 43 : ((Object)$valueSortOrder).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $propertyText = this.getPropertyText();
        result = result * 59 + ($propertyText == null ? 43 : $propertyText.hashCode());
        String $valueText = this.getValueText();
        result = result * 59 + ($valueText == null ? 43 : $valueText.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuGoodsSkuProperty(id=" + this.getId() + ", xyGoodsId=" + this.getXyGoodsId() + ", propertyId=" + this.getPropertyId() + ", propertyText=" + this.getPropertyText() + ", propertySortOrder=" + this.getPropertySortOrder() + ", valueId=" + this.getValueId() + ", valueText=" + this.getValueText() + ", valueSortOrder=" + this.getValueSortOrder() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", createdTime=" + this.getCreatedTime() + ", updatedTime=" + this.getUpdatedTime() + ")";
    }
}

