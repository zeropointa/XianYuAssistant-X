/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import lombok.Generated;

public class XianyuGoodsConfig {
    private Long id;
    private Long xianyuAccountId;
    private Long xianyuGoodsId;
    private String xyGoodsId;
    private Integer xianyuAutoDeliveryOn;
    private Integer xianyuAutoReplyOn;
    private Integer xianyuAutoReplyContextOn;
    private Integer xianyuKeywordReplyOn;
    private Integer humanInterventionOn;
    private Integer humanInterventionMinutes;
    private String fixedMaterial;
    private String createTime;
    private String updateTime;

    @Generated
    public XianyuGoodsConfig() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public Long getXianyuGoodsId() {
        return this.xianyuGoodsId;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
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
    public String getFixedMaterial() {
        return this.fixedMaterial;
    }

    @Generated
    public String getCreateTime() {
        return this.createTime;
    }

    @Generated
    public String getUpdateTime() {
        return this.updateTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setXianyuGoodsId(Long xianyuGoodsId) {
        this.xianyuGoodsId = xianyuGoodsId;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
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
    public void setFixedMaterial(String fixedMaterial) {
        this.fixedMaterial = fixedMaterial;
    }

    @Generated
    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Generated
    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuGoodsConfig)) {
            return false;
        }
        XianyuGoodsConfig other = (XianyuGoodsConfig)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Long this$xianyuGoodsId = this.getXianyuGoodsId();
        Long other$xianyuGoodsId = other.getXianyuGoodsId();
        if (this$xianyuGoodsId == null ? other$xianyuGoodsId != null : !((Object)this$xianyuGoodsId).equals(other$xianyuGoodsId)) {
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
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$fixedMaterial = this.getFixedMaterial();
        String other$fixedMaterial = other.getFixedMaterial();
        if (this$fixedMaterial == null ? other$fixedMaterial != null : !this$fixedMaterial.equals(other$fixedMaterial)) {
            return false;
        }
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) {
            return false;
        }
        String this$updateTime = this.getUpdateTime();
        String other$updateTime = other.getUpdateTime();
        return !(this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuGoodsConfig;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Long $xianyuGoodsId = this.getXianyuGoodsId();
        result = result * 59 + ($xianyuGoodsId == null ? 43 : ((Object)$xianyuGoodsId).hashCode());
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
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $fixedMaterial = this.getFixedMaterial();
        result = result * 59 + ($fixedMaterial == null ? 43 : $fixedMaterial.hashCode());
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
        String $updateTime = this.getUpdateTime();
        result = result * 59 + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuGoodsConfig(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", xianyuGoodsId=" + this.getXianyuGoodsId() + ", xyGoodsId=" + this.getXyGoodsId() + ", xianyuAutoDeliveryOn=" + this.getXianyuAutoDeliveryOn() + ", xianyuAutoReplyOn=" + this.getXianyuAutoReplyOn() + ", xianyuAutoReplyContextOn=" + this.getXianyuAutoReplyContextOn() + ", xianyuKeywordReplyOn=" + this.getXianyuKeywordReplyOn() + ", humanInterventionOn=" + this.getHumanInterventionOn() + ", humanInterventionMinutes=" + this.getHumanInterventionMinutes() + ", fixedMaterial=" + this.getFixedMaterial() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}

