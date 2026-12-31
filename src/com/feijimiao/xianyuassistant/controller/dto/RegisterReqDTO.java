/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class RegisterReqDTO {
    private String username;
    private String password;
    private String confirmPassword;

    @Generated
    public RegisterReqDTO() {
    }

    @Generated
    public String getUsername() {
        return this.username;
    }

    @Generated
    public String getPassword() {
        return this.password;
    }

    @Generated
    public String getConfirmPassword() {
        return this.confirmPassword;
    }

    @Generated
    public void setUsername(String username) {
        this.username = username;
    }

    @Generated
    public void setPassword(String password) {
        this.password = password;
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
        if (!(o instanceof RegisterReqDTO)) {
            return false;
        }
        RegisterReqDTO other = (RegisterReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$username = this.getUsername();
        String other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) {
            return false;
        }
        String this$password = this.getPassword();
        String other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) {
            return false;
        }
        String this$confirmPassword = this.getConfirmPassword();
        String other$confirmPassword = other.getConfirmPassword();
        return !(this$confirmPassword == null ? other$confirmPassword != null : !this$confirmPassword.equals(other$confirmPassword));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RegisterReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $username = this.getUsername();
        result = result * 59 + ($username == null ? 43 : $username.hashCode());
        String $password = this.getPassword();
        result = result * 59 + ($password == null ? 43 : $password.hashCode());
        String $confirmPassword = this.getConfirmPassword();
        result = result * 59 + ($confirmPassword == null ? 43 : $confirmPassword.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RegisterReqDTO(username=" + this.getUsername() + ", password=" + this.getPassword() + ", confirmPassword=" + this.getConfirmPassword() + ")";
    }
}

