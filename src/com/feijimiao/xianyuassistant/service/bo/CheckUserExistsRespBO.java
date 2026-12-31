/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.bo;

import lombok.Generated;

public class CheckUserExistsRespBO {
    private Boolean exists;

    @Generated
    public CheckUserExistsRespBO() {
    }

    @Generated
    public Boolean getExists() {
        return this.exists;
    }

    @Generated
    public void setExists(Boolean exists) {
        this.exists = exists;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CheckUserExistsRespBO)) {
            return false;
        }
        CheckUserExistsRespBO other = (CheckUserExistsRespBO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$exists = this.getExists();
        Boolean other$exists = other.getExists();
        return !(this$exists == null ? other$exists != null : !((Object)this$exists).equals(other$exists));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof CheckUserExistsRespBO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $exists = this.getExists();
        result = result * 59 + ($exists == null ? 43 : ((Object)$exists).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "CheckUserExistsRespBO(exists=" + this.getExists() + ")";
    }
}

