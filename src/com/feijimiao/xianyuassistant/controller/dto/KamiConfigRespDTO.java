/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.time.LocalDateTime;
import lombok.Generated;

public class KamiConfigRespDTO {
    private Long id;
    private Long xianyuAccountId;
    private String aliasName;
    private Integer alertEnabled;
    private Integer alertThresholdType;
    private Integer alertThresholdValue;
    private String alertEmail;
    private Integer totalCount;
    private Integer usedCount;
    private Integer availableCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @Generated
    public KamiConfigRespDTO() {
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
    public Integer getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public Integer getUsedCount() {
        return this.usedCount;
    }

    @Generated
    public Integer getAvailableCount() {
        return this.availableCount;
    }

    @Generated
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    @Generated
    public LocalDateTime getUpdateTime() {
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
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setUsedCount(Integer usedCount) {
        this.usedCount = usedCount;
    }

    @Generated
    public void setAvailableCount(Integer availableCount) {
        this.availableCount = availableCount;
    }

    @Generated
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Generated
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KamiConfigRespDTO)) {
            return false;
        }
        KamiConfigRespDTO other = (KamiConfigRespDTO)o;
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
        Integer this$totalCount = this.getTotalCount();
        Integer other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !((Object)this$totalCount).equals(other$totalCount)) {
            return false;
        }
        Integer this$usedCount = this.getUsedCount();
        Integer other$usedCount = other.getUsedCount();
        if (this$usedCount == null ? other$usedCount != null : !((Object)this$usedCount).equals(other$usedCount)) {
            return false;
        }
        Integer this$availableCount = this.getAvailableCount();
        Integer other$availableCount = other.getAvailableCount();
        if (this$availableCount == null ? other$availableCount != null : !((Object)this$availableCount).equals(other$availableCount)) {
            return false;
        }
        String this$aliasName = this.getAliasName();
        String other$aliasName = other.getAliasName();
        if (this$aliasName == null ? other$aliasName != null : !this$aliasName.equals(other$aliasName)) {
            return false;
        }
        String this$alertEmail = this.getAlertEmail();
        String other$alertEmail = other.getAlertEmail();
        if (this$alertEmail == null ? other$alertEmail != null : !this$alertEmail.equals(other$alertEmail)) {
            return false;
        }
        LocalDateTime this$createTime = this.getCreateTime();
        LocalDateTime other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !((Object)this$createTime).equals(other$createTime)) {
            return false;
        }
        LocalDateTime this$updateTime = this.getUpdateTime();
        LocalDateTime other$updateTime = other.getUpdateTime();
        return !(this$updateTime == null ? other$updateTime != null : !((Object)this$updateTime).equals(other$updateTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KamiConfigRespDTO;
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
        Integer $totalCount = this.getTotalCount();
        result = result * 59 + ($totalCount == null ? 43 : ((Object)$totalCount).hashCode());
        Integer $usedCount = this.getUsedCount();
        result = result * 59 + ($usedCount == null ? 43 : ((Object)$usedCount).hashCode());
        Integer $availableCount = this.getAvailableCount();
        result = result * 59 + ($availableCount == null ? 43 : ((Object)$availableCount).hashCode());
        String $aliasName = this.getAliasName();
        result = result * 59 + ($aliasName == null ? 43 : $aliasName.hashCode());
        String $alertEmail = this.getAlertEmail();
        result = result * 59 + ($alertEmail == null ? 43 : $alertEmail.hashCode());
        LocalDateTime $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : ((Object)$createTime).hashCode());
        LocalDateTime $updateTime = this.getUpdateTime();
        result = result * 59 + ($updateTime == null ? 43 : ((Object)$updateTime).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KamiConfigRespDTO(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", aliasName=" + this.getAliasName() + ", alertEnabled=" + this.getAlertEnabled() + ", alertThresholdType=" + this.getAlertThresholdType() + ", alertThresholdValue=" + this.getAlertThresholdValue() + ", alertEmail=" + this.getAlertEmail() + ", totalCount=" + this.getTotalCount() + ", usedCount=" + this.getUsedCount() + ", availableCount=" + this.getAvailableCount() + ", createTime=" + String.valueOf(this.getCreateTime()) + ", updateTime=" + String.valueOf(this.getUpdateTime()) + ")";
    }
}

