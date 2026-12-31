/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class CurrentUserRespDTO {
    private String username;
    private String lastLoginTime;

    @Generated
    public CurrentUserRespDTO() {
    }

    @Generated
    public String getUsername() {
        return this.username;
    }

    @Generated
    public String getLastLoginTime() {
        return this.lastLoginTime;
    }

    @Generated
    public void setUsername(String username) {
        this.username = username;
    }

    @Generated
    public void setLastLoginTime(String lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CurrentUserRespDTO)) {
            return false;
        }
        CurrentUserRespDTO other = (CurrentUserRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$username = this.getUsername();
        String other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) {
            return false;
        }
        String this$lastLoginTime = this.getLastLoginTime();
        String other$lastLoginTime = other.getLastLoginTime();
        return !(this$lastLoginTime == null ? other$lastLoginTime != null : !this$lastLoginTime.equals(other$lastLoginTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof CurrentUserRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $username = this.getUsername();
        result = result * 59 + ($username == null ? 43 : $username.hashCode());
        String $lastLoginTime = this.getLastLoginTime();
        result = result * 59 + ($lastLoginTime == null ? 43 : $lastLoginTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "CurrentUserRespDTO(username=" + this.getUsername() + ", lastLoginTime=" + this.getLastLoginTime() + ")";
    }
}

