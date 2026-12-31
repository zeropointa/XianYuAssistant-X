/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class UpdateAutoReplyReqDTO {
    private Long xianyuAccountId;
    private String xyGoodsId;
    private Integer xianyuAutoReplyOn;
    private Integer xianyuAutoReplyContextOn;
    private Integer xianyuKeywordReplyOn;
    private Integer humanInterventionOn;
    private Integer humanInterventionMinutes;

    @Generated
    public UpdateAutoReplyReqDTO() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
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
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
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
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UpdateAutoReplyReqDTO)) {
            return false;
        }
        UpdateAutoReplyReqDTO other = (UpdateAutoReplyReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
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
        return !(this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof UpdateAutoReplyReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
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
        return result;
    }

    @Generated
    public String toString() {
        return "UpdateAutoReplyReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", xianyuAutoReplyOn=" + this.getXianyuAutoReplyOn() + ", xianyuAutoReplyContextOn=" + this.getXianyuAutoReplyContextOn() + ", xianyuKeywordReplyOn=" + this.getXianyuKeywordReplyOn() + ", humanInterventionOn=" + this.getHumanInterventionOn() + ", humanInterventionMinutes=" + this.getHumanInterventionMinutes() + ")";
    }
}

