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

@TableName(value="xianyu_account")
public class XianyuAccount {
    @TableId(type=IdType.AUTO)
    private Long id;
    private String accountNote;
    private String unb;
    private String deviceId;
    private Integer status;
    private Integer autoConnect = 1;
    private String createdTime;
    private String updatedTime;

    @Generated
    public XianyuAccount() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getAccountNote() {
        return this.accountNote;
    }

    @Generated
    public String getUnb() {
        return this.unb;
    }

    @Generated
    public String getDeviceId() {
        return this.deviceId;
    }

    @Generated
    public Integer getStatus() {
        return this.status;
    }

    @Generated
    public Integer getAutoConnect() {
        return this.autoConnect;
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
    public void setAccountNote(String accountNote) {
        this.accountNote = accountNote;
    }

    @Generated
    public void setUnb(String unb) {
        this.unb = unb;
    }

    @Generated
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    @Generated
    public void setStatus(Integer status) {
        this.status = status;
    }

    @Generated
    public void setAutoConnect(Integer autoConnect) {
        this.autoConnect = autoConnect;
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
        if (!(o instanceof XianyuAccount)) {
            return false;
        }
        XianyuAccount other = (XianyuAccount)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Integer this$status = this.getStatus();
        Integer other$status = other.getStatus();
        if (this$status == null ? other$status != null : !((Object)this$status).equals(other$status)) {
            return false;
        }
        Integer this$autoConnect = this.getAutoConnect();
        Integer other$autoConnect = other.getAutoConnect();
        if (this$autoConnect == null ? other$autoConnect != null : !((Object)this$autoConnect).equals(other$autoConnect)) {
            return false;
        }
        String this$accountNote = this.getAccountNote();
        String other$accountNote = other.getAccountNote();
        if (this$accountNote == null ? other$accountNote != null : !this$accountNote.equals(other$accountNote)) {
            return false;
        }
        String this$unb = this.getUnb();
        String other$unb = other.getUnb();
        if (this$unb == null ? other$unb != null : !this$unb.equals(other$unb)) {
            return false;
        }
        String this$deviceId = this.getDeviceId();
        String other$deviceId = other.getDeviceId();
        if (this$deviceId == null ? other$deviceId != null : !this$deviceId.equals(other$deviceId)) {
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
        return other instanceof XianyuAccount;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Integer $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : ((Object)$status).hashCode());
        Integer $autoConnect = this.getAutoConnect();
        result = result * 59 + ($autoConnect == null ? 43 : ((Object)$autoConnect).hashCode());
        String $accountNote = this.getAccountNote();
        result = result * 59 + ($accountNote == null ? 43 : $accountNote.hashCode());
        String $unb = this.getUnb();
        result = result * 59 + ($unb == null ? 43 : $unb.hashCode());
        String $deviceId = this.getDeviceId();
        result = result * 59 + ($deviceId == null ? 43 : $deviceId.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuAccount(id=" + this.getId() + ", accountNote=" + this.getAccountNote() + ", unb=" + this.getUnb() + ", deviceId=" + this.getDeviceId() + ", status=" + this.getStatus() + ", autoConnect=" + this.getAutoConnect() + ", createdTime=" + this.getCreatedTime() + ", updatedTime=" + this.getUpdatedTime() + ")";
    }
}

