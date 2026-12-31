/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotNull
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Generated;

public class KamiConfigReqDTO {
    private Long id;
    @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a") Long xianyuAccountId;
    private String aliasName;
    private Integer alertEnabled;
    private Integer alertThresholdType;
    private Integer alertThresholdValue;
    private String alertEmail;

    @Generated
    public KamiConfigReqDTO() {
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
    public String getAliasName() {
        return this.aliasName;
    }

    @Generated
    public Integer getAlertEnabled() {
        return this.alertEnabled;
    }

    @Generated
    public Integer getAlertThresholdType() {
        return this.alertThresholdType;
    }

    @Generated
    public Integer getAlertThresholdValue() {
        return this.alertThresholdValue;
    }

    @Generated
    public String getAlertEmail() {
        return this.alertEmail;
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
    public void setAliasName(String aliasName) {
        this.aliasName = aliasName;
    }

    @Generated
    public void setAlertEnabled(Integer alertEnabled) {
        this.alertEnabled = alertEnabled;
    }

    @Generated
    public void setAlertThresholdType(Integer alertThresholdType) {
        this.alertThresholdType = alertThresholdType;
    }

    @Generated
    public void setAlertThresholdValue(Integer alertThresholdValue) {
        this.alertThresholdValue = alertThresholdValue;
    }

    @Generated
    public void setAlertEmail(String alertEmail) {
        this.alertEmail = alertEmail;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KamiConfigReqDTO)) {
            return false;
        }
        KamiConfigReqDTO other = (KamiConfigReqDTO)o;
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
        Integer this$alertEnabled = this.getAlertEnabled();
        Integer other$alertEnabled = other.getAlertEnabled();
        if (this$alertEnabled == null ? other$alertEnabled != null : !((Object)this$alertEnabled).equals(other$alertEnabled)) {
            return false;
        }
        Integer this$alertThresholdType = this.getAlertThresholdType();
        Integer other$alertThresholdType = other.getAlertThresholdType();
        if (this$alertThresholdType == null ? other$alertThresholdType != null : !((Object)this$alertThresholdType).equals(other$alertThresholdType)) {
            return false;
        }
        Integer this$alertThresholdValue = this.getAlertThresholdValue();
        Integer other$alertThresholdValue = other.getAlertThresholdValue();
        if (this$alertThresholdValue == null ? other$alertThresholdValue != null : !((Object)this$alertThresholdValue).equals(other$alertThresholdValue)) {
            return false;
        }
        String this$aliasName = this.getAliasName();
        String other$aliasName = other.getAliasName();
        if (this$aliasName == null ? other$aliasName != null : !this$aliasName.equals(other$aliasName)) {
            return false;
        }
        String this$alertEmail = this.getAlertEmail();
        String other$alertEmail = other.getAlertEmail();
        return !(this$alertEmail == null ? other$alertEmail != null : !this$alertEmail.equals(other$alertEmail));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KamiConfigReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $alertEnabled = this.getAlertEnabled();
        result = result * 59 + ($alertEnabled == null ? 43 : ((Object)$alertEnabled).hashCode());
        Integer $alertThresholdType = this.getAlertThresholdType();
        result = result * 59 + ($alertThresholdType == null ? 43 : ((Object)$alertThresholdType).hashCode());
        Integer $alertThresholdValue = this.getAlertThresholdValue();
        result = result * 59 + ($alertThresholdValue == null ? 43 : ((Object)$alertThresholdValue).hashCode());
        String $aliasName = this.getAliasName();
        result = result * 59 + ($aliasName == null ? 43 : $aliasName.hashCode());
        String $alertEmail = this.getAlertEmail();
        result = result * 59 + ($alertEmail == null ? 43 : $alertEmail.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KamiConfigReqDTO(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", aliasName=" + this.getAliasName() + ", alertEnabled=" + this.getAlertEnabled() + ", alertThresholdType=" + this.getAlertThresholdType() + ", alertThresholdValue=" + this.getAlertThresholdValue() + ", alertEmail=" + this.getAlertEmail() + ")";
    }
}

