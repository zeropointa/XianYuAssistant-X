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

@TableName(value="xianyu_sys_setting")
public class XianyuSysSetting {
    @TableId(type=IdType.AUTO)
    private Long id;
    private String settingKey;
    private String settingValue;
    private String settingDesc;
    private String createdTime;
    private String updatedTime;

    @Generated
    public XianyuSysSetting() {
    }

    @Generated
    public Long getId() {
        return this.id;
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
    public String getCreatedTime() {
        return this.createdTime;
    }

    @Generated
    public String getUpdatedTime() {
        return this.updatedTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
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
        if (!(o instanceof XianyuSysSetting)) {
            return false;
        }
        XianyuSysSetting other = (XianyuSysSetting)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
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
        if (this$settingDesc == null ? other$settingDesc != null : !this$settingDesc.equals(other$settingDesc)) {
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
        return other instanceof XianyuSysSetting;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        String $settingKey = this.getSettingKey();
        result = result * 59 + ($settingKey == null ? 43 : $settingKey.hashCode());
        String $settingValue = this.getSettingValue();
        result = result * 59 + ($settingValue == null ? 43 : $settingValue.hashCode());
        String $settingDesc = this.getSettingDesc();
        result = result * 59 + ($settingDesc == null ? 43 : $settingDesc.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuSysSetting(id=" + this.getId() + ", settingKey=" + this.getSettingKey() + ", settingValue=" + this.getSettingValue() + ", settingDesc=" + this.getSettingDesc() + ", createdTime=" + this.getCreatedTime() + ", updatedTime=" + this.getUpdatedTime() + ")";
    }
}

