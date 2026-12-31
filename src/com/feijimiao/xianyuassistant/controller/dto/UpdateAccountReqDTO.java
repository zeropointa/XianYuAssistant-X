/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class UpdateAccountReqDTO {
    private Long accountId;
    private String accountNote;
    private Integer autoConnect;

    @Generated
    public UpdateAccountReqDTO() {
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
    public void setAutoConnect(Integer autoConnect) {
        this.autoConnect = autoConnect;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UpdateAccountReqDTO)) {
            return false;
        }
        UpdateAccountReqDTO other = (UpdateAccountReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
            return false;
        }
        Integer this$autoConnect = this.getAutoConnect();
        Integer other$autoConnect = other.getAutoConnect();
        if (this$autoConnect == null ? other$autoConnect != null : !((Object)this$autoConnect).equals(other$autoConnect)) {
            return false;
        }
        String this$accountNote = this.getAccountNote();
        String other$accountNote = other.getAccountNote();
        return !(this$accountNote == null ? other$accountNote != null : !this$accountNote.equals(other$accountNote));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof UpdateAccountReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        Integer $autoConnect = this.getAutoConnect();
        result = result * 59 + ($autoConnect == null ? 43 : ((Object)$autoConnect).hashCode());
        String $accountNote = this.getAccountNote();
        result = result * 59 + ($accountNote == null ? 43 : $accountNote.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "UpdateAccountReqDTO(accountId=" + this.getAccountId() + ", accountNote=" + this.getAccountNote() + ", autoConnect=" + this.getAutoConnect() + ")";
    }
}

