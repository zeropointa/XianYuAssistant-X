/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class AccountReqDTO {
    private Long accountId;
    private String accountNote;
    private String unb;
    private Integer status;
    private String cookie;
    private Integer autoConnect;

    @Generated
    public AccountReqDTO() {
    }

    @Generated
    public Long getAccountId() {
        return this.accountId;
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
    public Integer getStatus() {
        return this.status;
    }

    @Generated
    public String getCookie() {
        return this.cookie;
    }

    @Generated
    public Integer getAutoConnect() {
        return this.autoConnect;
    }

    @Generated
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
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
    public void setStatus(Integer status) {
        this.status = status;
    }

    @Generated
    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    @Generated
    public void setAutoConnect(Integer autoConnect) {
        this.autoConnect = autoConnect;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AccountReqDTO)) {
            return false;
        }
        AccountReqDTO other = (AccountReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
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
        String this$cookie = this.getCookie();
        String other$cookie = other.getCookie();
        return !(this$cookie == null ? other$cookie != null : !this$cookie.equals(other$cookie));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AccountReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        Integer $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : ((Object)$status).hashCode());
        Integer $autoConnect = this.getAutoConnect();
        result = result * 59 + ($autoConnect == null ? 43 : ((Object)$autoConnect).hashCode());
        String $accountNote = this.getAccountNote();
        result = result * 59 + ($accountNote == null ? 43 : $accountNote.hashCode());
        String $unb = this.getUnb();
        result = result * 59 + ($unb == null ? 43 : $unb.hashCode());
        String $cookie = this.getCookie();
        result = result * 59 + ($cookie == null ? 43 : $cookie.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AccountReqDTO(accountId=" + this.getAccountId() + ", accountNote=" + this.getAccountNote() + ", unb=" + this.getUnb() + ", status=" + this.getStatus() + ", cookie=" + this.getCookie() + ", autoConnect=" + this.getAutoConnect() + ")";
    }
}

