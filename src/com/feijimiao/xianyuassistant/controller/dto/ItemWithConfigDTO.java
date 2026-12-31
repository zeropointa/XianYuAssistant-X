/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import lombok.Generated;

public class ItemWithConfigDTO {
    private XianyuGoodsInfo item;
    private Integer xianyuAutoDeliveryOn;
    private Integer xianyuAutoReplyOn;
    private Integer xianyuAutoReplyContextOn;
    private Integer xianyuKeywordReplyOn;
    private Integer humanInterventionOn;
    private Integer humanInterventionMinutes;
    private Integer autoDeliveryType;
    private String autoDeliveryContent;

    @Generated
    public ItemWithConfigDTO() {
    }

    @Generated
    public XianyuGoodsInfo getItem() {
        return this.item;
    }

    @Generated
    public Integer getXianyuAutoDeliveryOn() {
        return this.xianyuAutoDeliveryOn;
    }

    @Generated
    public Integer getXianyuAutoReplyOn() {
        return this.xianyuAutoReplyOn;
    }

    @Generated
    public Integer getXianyuAutoReplyContextOn() {
        return this.xianyuAutoReplyContextOn;
    }

    @Generated
    public Integer getXianyuKeywordReplyOn() {
        return this.xianyuKeywordReplyOn;
    }

    @Generated
    public Integer getHumanInterventionOn() {
        return this.humanInterventionOn;
    }

    @Generated
    public Integer getHumanInterventionMinutes() {
        return this.humanInterventionMinutes;
    }

    @Generated
    public Integer getAutoDeliveryType() {
        return this.autoDeliveryType;
    }

    @Generated
    public String getAutoDeliveryContent() {
        return this.autoDeliveryContent;
    }

    @Generated
    public void setItem(XianyuGoodsInfo item) {
        this.item = item;
    }

    @Generated
    public void setXianyuAutoDeliveryOn(Integer xianyuAutoDeliveryOn) {
        this.xianyuAutoDeliveryOn = xianyuAutoDeliveryOn;
    }

    @Generated
    public void setXianyuAutoReplyOn(Integer xianyuAutoReplyOn) {
        this.xianyuAutoReplyOn = xianyuAutoReplyOn;
    }

    @Generated
    public void setXianyuAutoReplyContextOn(Integer xianyuAutoReplyContextOn) {
        this.xianyuAutoReplyContextOn = xianyuAutoReplyContextOn;
    }

    @Generated
    public void setXianyuKeywordReplyOn(Integer xianyuKeywordReplyOn) {
        this.xianyuKeywordReplyOn = xianyuKeywordReplyOn;
    }

    @Generated
    public void setHumanInterventionOn(Integer humanInterventionOn) {
        this.humanInterventionOn = humanInterventionOn;
    }

    @Generated
    public void setHumanInterventionMinutes(Integer humanInterventionMinutes) {
        this.humanInterventionMinutes = humanInterventionMinutes;
    }

    @Generated
    public void setAutoDeliveryType(Integer autoDeliveryType) {
        this.autoDeliveryType = autoDeliveryType;
    }

    @Generated
    public void setAutoDeliveryContent(String autoDeliveryContent) {
        this.autoDeliveryContent = autoDeliveryContent;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemWithConfigDTO)) {
            return false;
        }
        ItemWithConfigDTO other = (ItemWithConfigDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$xianyuAutoDeliveryOn = this.getXianyuAutoDeliveryOn();
        Integer other$xianyuAutoDeliveryOn = other.getXianyuAutoDeliveryOn();
        if (this$xianyuAutoDeliveryOn == null ? other$xianyuAutoDeliveryOn != null : !((Object)this$xianyuAutoDeliveryOn).equals(other$xianyuAutoDeliveryOn)) {
            return false;
        }
        Integer this$xianyuAutoReplyOn = this.getXianyuAutoReplyOn();
        Integer other$xianyuAutoReplyOn = other.getXianyuAutoReplyOn();
        if (this$xianyuAutoReplyOn == null ? other$xianyuAutoReplyOn != null : !((Object)this$xianyuAutoReplyOn).equals(other$xianyuAutoReplyOn)) {
            return false;
        }
        Integer this$xianyuAutoReplyContextOn = this.getXianyuAutoReplyContextOn();
        Integer other$xianyuAutoReplyContextOn = other.getXianyuAutoReplyContextOn();
        if (this$xianyuAutoReplyContextOn == null ? other$xianyuAutoReplyContextOn != null : !((Object)this$xianyuAutoReplyContextOn).equals(other$xianyuAutoReplyContextOn)) {
            return false;
        }
        Integer this$xianyuKeywordReplyOn = this.getXianyuKeywordReplyOn();
        Integer other$xianyuKeywordReplyOn = other.getXianyuKeywordReplyOn();
        if (this$xianyuKeywordReplyOn == null ? other$xianyuKeywordReplyOn != null : !((Object)this$xianyuKeywordReplyOn).equals(other$xianyuKeywordReplyOn)) {
            return false;
        }
        Integer this$humanInterventionOn = this.getHumanInterventionOn();
        Integer other$humanInterventionOn = other.getHumanInterventionOn();
        if (this$humanInterventionOn == null ? other$humanInterventionOn != null : !((Object)this$humanInterventionOn).equals(other$humanInterventionOn)) {
            return false;
        }
        Integer this$humanInterventionMinutes = this.getHumanInterventionMinutes();
        Integer other$humanInterventionMinutes = other.getHumanInterventionMinutes();
        if (this$humanInterventionMinutes == null ? other$humanInterventionMinutes != null : !((Object)this$humanInterventionMinutes).equals(other$humanInterventionMinutes)) {
            return false;
        }
        Integer this$autoDeliveryType = this.getAutoDeliveryType();
        Integer other$autoDeliveryType = other.getAutoDeliveryType();
        if (this$autoDeliveryType == null ? other$autoDeliveryType != null : !((Object)this$autoDeliveryType).equals(other$autoDeliveryType)) {
            return false;
        }
        XianyuGoodsInfo this$item = this.getItem();
        XianyuGoodsInfo other$item = other.getItem();
        if (this$item == null ? other$item != null : !((Object)this$item).equals(other$item)) {
            return false;
        }
        String this$autoDeliveryContent = this.getAutoDeliveryContent();
        String other$autoDeliveryContent = other.getAutoDeliveryContent();
        return !(this$autoDeliveryContent == null ? other$autoDeliveryContent != null : !this$autoDeliveryContent.equals(other$autoDeliveryContent));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemWithConfigDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $xianyuAutoDeliveryOn = this.getXianyuAutoDeliveryOn();
        result = result * 59 + ($xianyuAutoDeliveryOn == null ? 43 : ((Object)$xianyuAutoDeliveryOn).hashCode());
        Integer $xianyuAutoReplyOn = this.getXianyuAutoReplyOn();
        result = result * 59 + ($xianyuAutoReplyOn == null ? 43 : ((Object)$xianyuAutoReplyOn).hashCode());
        Integer $xianyuAutoReplyContextOn = this.getXianyuAutoReplyContextOn();
        result = result * 59 + ($xianyuAutoReplyContextOn == null ? 43 : ((Object)$xianyuAutoReplyContextOn).hashCode());
        Integer $xianyuKeywordReplyOn = this.getXianyuKeywordReplyOn();
        result = result * 59 + ($xianyuKeywordReplyOn == null ? 43 : ((Object)$xianyuKeywordReplyOn).hashCode());
        Integer $humanInterventionOn = this.getHumanInterventionOn();
        result = result * 59 + ($humanInterventionOn == null ? 43 : ((Object)$humanInterventionOn).hashCode());
        Integer $humanInterventionMinutes = this.getHumanInterventionMinutes();
        result = result * 59 + ($humanInterventionMinutes == null ? 43 : ((Object)$humanInterventionMinutes).hashCode());
        Integer $autoDeliveryType = this.getAutoDeliveryType();
        result = result * 59 + ($autoDeliveryType == null ? 43 : ((Object)$autoDeliveryType).hashCode());
        XianyuGoodsInfo $item = this.getItem();
        result = result * 59 + ($item == null ? 43 : ((Object)$item).hashCode());
        String $autoDeliveryContent = this.getAutoDeliveryContent();
        result = result * 59 + ($autoDeliveryContent == null ? 43 : $autoDeliveryContent.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemWithConfigDTO(item=" + String.valueOf(this.getItem()) + ", xianyuAutoDeliveryOn=" + this.getXianyuAutoDeliveryOn() + ", xianyuAutoReplyOn=" + this.getXianyuAutoReplyOn() + ", xianyuAutoReplyContextOn=" + this.getXianyuAutoReplyContextOn() + ", xianyuKeywordReplyOn=" + this.getXianyuKeywordReplyOn() + ", humanInterventionOn=" + this.getHumanInterventionOn() + ", humanInterventionMinutes=" + this.getHumanInterventionMinutes() + ", autoDeliveryType=" + this.getAutoDeliveryType() + ", autoDeliveryContent=" + this.getAutoDeliveryContent() + ")";
    }
}

