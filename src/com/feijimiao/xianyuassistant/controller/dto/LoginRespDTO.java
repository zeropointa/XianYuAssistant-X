/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class LoginRespDTO {
    private String token;
    private String username;

    @Generated
    public LoginRespDTO() {
    }

    @Generated
    public String getToken() {
        return this.token;
    }

    @Generated
    public String getUsername() {
        return this.username;
    }

    @Generated
    public void setToken(String token) {
        this.token = token;
    }

    @Generated
    public void setUsername(String username) {
        this.username = username;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof LoginRespDTO)) {
            return false;
        }
        LoginRespDTO other = (LoginRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$token = this.getToken();
        String other$token = other.getToken();
        if (this$token == null ? other$token != null : !this$token.equals(other$token)) {
            return false;
        }
        String this$username = this.getUsername();
        String other$username = other.getUsername();
        return !(this$username == null ? other$username != null : !this$username.equals(other$username));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof LoginRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $token = this.getToken();
        result = result * 59 + ($token == null ? 43 : $token.hashCode());
        String $username = this.getUsername();
        result = result * 59 + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "LoginRespDTO(token=" + this.getToken() + ", username=" + this.getUsername() + ")";
    }
}

