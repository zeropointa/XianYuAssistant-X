/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.List;
import lombok.Generated;

public class BackupImportRespDTO {
    private int totalCount;
    private int successCount;
    private List<String> failedModules;

    @Generated
    public BackupImportRespDTO() {
    }

    @Generated
    public int getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public int getSuccessCount() {
        return this.successCount;
    }

    @Generated
    public List<String> getFailedModules() {
        return this.failedModules;
    }

    @Generated
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    @Generated
    public void setFailedModules(List<String> failedModules) {
        this.failedModules = failedModules;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BackupImportRespDTO)) {
            return false;
        }
        BackupImportRespDTO other = (BackupImportRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getTotalCount() != other.getTotalCount()) {
            return false;
        }
        if (this.getSuccessCount() != other.getSuccessCount()) {
            return false;
        }
        List<String> this$failedModules = this.getFailedModules();
        List<String> other$failedModules = other.getFailedModules();
        return !(this$failedModules == null ? other$failedModules != null : !((Object)this$failedModules).equals(other$failedModules));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BackupImportRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getTotalCount();
        result = result * 59 + this.getSuccessCount();
        List<String> $failedModules = this.getFailedModules();
        result = result * 59 + ($failedModules == null ? 43 : ((Object)$failedModules).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BackupImportRespDTO(totalCount=" + this.getTotalCount() + ", successCount=" + this.getSuccessCount() + ", failedModules=" + String.valueOf(this.getFailedModules()) + ")";
    }
}

