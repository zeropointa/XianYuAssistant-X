/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.bo;

import lombok.Generated;

public class GetSettingReqBO {
    private String settingKey;

    @Generated
    public GetSettingReqBO() {
    }

    @Generated
    public String getSettingKey() {
        return this.settingKey;
    }

    @Generated
    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof GetSettingReqBO)) {
            return false;
        }
        GetSettingReqBO other = (GetSettingReqBO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$settingKey = this.getSettingKey();
        String other$settingKey = other.getSettingKey();
        return !(this$settingKey == null ? other$settingKey != null : !this$settingKey.equals(other$settingKey));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof GetSettingReqBO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $settingKey = this.getSettingKey();
        result = result * 59 + ($settingKey == null ? 43 : $settingKey.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "GetSettingReqBO(settingKey=" + this.getSettingKey() + ")";
    }
}

