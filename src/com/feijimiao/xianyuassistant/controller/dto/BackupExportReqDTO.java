/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.List;
import lombok.Generated;

public class BackupExportReqDTO {
    private List<String> modules;

    @Generated
    public BackupExportReqDTO() {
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
        if (!(o instanceof BackupExportReqDTO)) {
            return false;
        }
        BackupExportReqDTO other = (BackupExportReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<String> this$modules = this.getModules();
        List<String> other$modules = other.getModules();
        return !(this$modules == null ? other$modules != null : !((Object)this$modules).equals(other$modules));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BackupExportReqDTO;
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
        return "BackupExportReqDTO(modules=" + String.valueOf(this.getModules()) + ")";
    }
}

