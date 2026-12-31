/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import lombok.Generated;

public class GetAccountDetailRespDTO {
    private XianyuAccount account;

    @Generated
    public GetAccountDetailRespDTO() {
    }

    @Generated
    public XianyuAccount getAccount() {
        return this.account;
    }

    @Generated
    public void setAccount(XianyuAccount account) {
        this.account = account;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof GetAccountDetailRespDTO)) {
            return false;
        }
        GetAccountDetailRespDTO other = (GetAccountDetailRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        XianyuAccount this$account = this.getAccount();
        XianyuAccount other$account = other.getAccount();
        return !(this$account == null ? other$account != null : !((Object)this$account).equals(other$account));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof GetAccountDetailRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        XianyuAccount $account = this.getAccount();
        result = result * 59 + ($account == null ? 43 : ((Object)$account).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "GetAccountDetailRespDTO(account=" + String.valueOf(this.getAccount()) + ")";
    }
}

