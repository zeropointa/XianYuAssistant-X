/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ChangePasswordReqDTO {
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;

    @Generated
    public ChangePasswordReqDTO() {
    }

    @Generated
    public String getOldPassword() {
        return this.oldPassword;
    }

    @Generated
    public String getNewPassword() {
        return this.newPassword;
    }

    @Generated
    public String getConfirmPassword() {
        return this.confirmPassword;
    }

    @Generated
    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    @Generated
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    @Generated
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ChangePasswordReqDTO)) {
            return false;
        }
        ChangePasswordReqDTO other = (ChangePasswordReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$oldPassword = this.getOldPassword();
        String other$oldPassword = other.getOldPassword();
        if (this$oldPassword == null ? other$oldPassword != null : !this$oldPassword.equals(other$oldPassword)) {
            return false;
        }
        String this$newPassword = this.getNewPassword();
        String other$newPassword = other.getNewPassword();
        if (this$newPassword == null ? other$newPassword != null : !this$newPassword.equals(other$newPassword)) {
            return false;
        }
        String this$confirmPassword = this.getConfirmPassword();
        String other$confirmPassword = other.getConfirmPassword();
        return !(this$confirmPassword == null ? other$confirmPassword != null : !this$confirmPassword.equals(other$confirmPassword));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ChangePasswordReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $oldPassword = this.getOldPassword();
        result = result * 59 + ($oldPassword == null ? 43 : $oldPassword.hashCode());
        String $newPassword = this.getNewPassword();
        result = result * 59 + ($newPassword == null ? 43 : $newPassword.hashCode());
        String $confirmPassword = this.getConfirmPassword();
        result = result * 59 + ($confirmPassword == null ? 43 : $confirmPassword.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ChangePasswordReqDTO(oldPassword=" + this.getOldPassword() + ", newPassword=" + this.getNewPassword() + ", confirmPassword=" + this.getConfirmPassword() + ")";
    }
}

