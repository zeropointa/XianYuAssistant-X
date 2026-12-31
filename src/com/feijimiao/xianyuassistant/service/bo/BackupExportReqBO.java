/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.bo;

import java.util.List;
import lombok.Generated;

public class BackupExportReqBO {
    private List<String> modules;

    @Generated
    public BackupExportReqBO() {
    }

    @Generated
    public List<String> getModules() {
        return this.modules;
    }

    @Generated
    public void setModules(List<String> modules) {
        this.modules = modules;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BackupExportReqBO)) {
            return false;
        }
        BackupExportReqBO other = (BackupExportReqBO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<String> this$modules = this.getModules();
        List<String> other$modules = other.getModules();
        return !(this$modules == null ? other$modules != null : !((Object)this$modules).equals(other$modules));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BackupExportReqBO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        List<String> $modules = this.getModules();
        result = result * 59 + ($modules == null ? 43 : ((Object)$modules).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BackupExportReqBO(modules=" + String.valueOf(this.getModules()) + ")";
    }
}

