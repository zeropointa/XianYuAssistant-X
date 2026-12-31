/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class DeleteAccountReqDTO {
    private Long accountId;

    @Generated
    public DeleteAccountReqDTO() {
    }

    @Generated
    public Long getAccountId() {
        return this.accountId;
    }

    @Generated
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DeleteAccountReqDTO)) {
            return false;
        }
        DeleteAccountReqDTO other = (DeleteAccountReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        return !(this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof DeleteAccountReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "DeleteAccountReqDTO(accountId=" + this.getAccountId() + ")";
    }
}

