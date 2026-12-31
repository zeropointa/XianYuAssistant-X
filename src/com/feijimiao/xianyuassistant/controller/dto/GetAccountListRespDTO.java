/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import java.util.List;
import lombok.Generated;

public class GetAccountListRespDTO {
    private List<XianyuAccount> accounts;

    @Generated
    public GetAccountListRespDTO() {
    }

    @Generated
    public List<XianyuAccount> getAccounts() {
        return this.accounts;
    }

    @Generated
    public void setAccounts(List<XianyuAccount> accounts) {
        this.accounts = accounts;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof GetAccountListRespDTO)) {
            return false;
        }
        GetAccountListRespDTO other = (GetAccountListRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<XianyuAccount> this$accounts = this.getAccounts();
        List<XianyuAccount> other$accounts = other.getAccounts();
        return !(this$accounts == null ? other$accounts != null : !((Object)this$accounts).equals(other$accounts));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof GetAccountListRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        List<XianyuAccount> $accounts = this.getAccounts();
        result = result * 59 + ($accounts == null ? 43 : ((Object)$accounts).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "GetAccountListRespDTO(accounts=" + String.valueOf(this.getAccounts()) + ")";
    }
}

