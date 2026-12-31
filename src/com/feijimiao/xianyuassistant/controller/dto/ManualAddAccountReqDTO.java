/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class ManualAddAccountReqDTO {
    private String accountNote;
    private String cookie;

    @Generated
    public ManualAddAccountReqDTO() {
    }

    @Generated
    public String getAccountNote() {
        return this.accountNote;
    }

    @Generated
    public String getCookie() {
        return this.cookie;
    }

    @Generated
    public void setAccountNote(String accountNote) {
        this.accountNote = accountNote;
    }

    @Generated
    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ManualAddAccountReqDTO)) {
            return false;
        }
        ManualAddAccountReqDTO other = (ManualAddAccountReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$accountNote = this.getAccountNote();
        String other$accountNote = other.getAccountNote();
        if (this$accountNote == null ? other$accountNote != null : !this$accountNote.equals(other$accountNote)) {
            return false;
        }
        String this$cookie = this.getCookie();
        String other$cookie = other.getCookie();
        return !(this$cookie == null ? other$cookie != null : !this$cookie.equals(other$cookie));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ManualAddAccountReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $accountNote = this.getAccountNote();
        result = result * 59 + ($accountNote == null ? 43 : $accountNote.hashCode());
        String $cookie = this.getCookie();
        result = result * 59 + ($cookie == null ? 43 : $cookie.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ManualAddAccountReqDTO(accountNote=" + this.getAccountNote() + ", cookie=" + this.getCookie() + ")";
    }
}

