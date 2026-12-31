/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class GetSettingRespDTO {
    private String settingKey;
    private String settingValue;
    private String settingDesc;

    @Generated
    public GetSettingRespDTO() {
    }

    @Generated
    public String getSettingKey() {
        return this.settingKey;
    }

    @Generated
    public String getSettingValue() {
        return this.settingValue;
    }

    @Generated
    public String getSettingDesc() {
        return this.settingDesc;
    }

    @Generated
    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    @Generated
    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    @Generated
    public void setSettingDesc(String settingDesc) {
        this.settingDesc = settingDesc;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof GetSettingRespDTO)) {
            return false;
        }
        GetSettingRespDTO other = (GetSettingRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$settingKey = this.getSettingKey();
        String other$settingKey = other.getSettingKey();
        if (this$settingKey == null ? other$settingKey != null : !this$settingKey.equals(other$settingKey)) {
            return false;
        }
        String this$settingValue = this.getSettingValue();
        String other$settingValue = other.getSettingValue();
        if (this$settingValue == null ? other$settingValue != null : !this$settingValue.equals(other$settingValue)) {
            return false;
        }
        String this$settingDesc = this.getSettingDesc();
        String other$settingDesc = other.getSettingDesc();
        return !(this$settingDesc == null ? other$settingDesc != null : !this$settingDesc.equals(other$settingDesc));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof GetSettingRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $settingKey = this.getSettingKey();
        result = result * 59 + ($settingKey == null ? 43 : $settingKey.hashCode());
        String $settingValue = this.getSettingValue();
        result = result * 59 + ($settingValue == null ? 43 : $settingValue.hashCode());
        String $settingDesc = this.getSettingDesc();
        result = result * 59 + ($settingDesc == null ? 43 : $settingDesc.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "GetSettingRespDTO(settingKey=" + this.getSettingKey() + ", settingValue=" + this.getSettingValue() + ", settingDesc=" + this.getSettingDesc() + ")";
    }
}

