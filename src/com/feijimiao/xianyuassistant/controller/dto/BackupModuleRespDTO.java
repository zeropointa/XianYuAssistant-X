/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class BackupModuleRespDTO {
    private String moduleKey;
    private String moduleName;

    @Generated
    public BackupModuleRespDTO() {
    }

    @Generated
    public String getModuleKey() {
        return this.moduleKey;
    }

    @Generated
    public String getModuleName() {
        return this.moduleName;
    }

    @Generated
    public void setModuleKey(String moduleKey) {
        this.moduleKey = moduleKey;
    }

    @Generated
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BackupModuleRespDTO)) {
            return false;
        }
        BackupModuleRespDTO other = (BackupModuleRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$moduleKey = this.getModuleKey();
        String other$moduleKey = other.getModuleKey();
        if (this$moduleKey == null ? other$moduleKey != null : !this$moduleKey.equals(other$moduleKey)) {
            return false;
        }
        String this$moduleName = this.getModuleName();
        String other$moduleName = other.getModuleName();
        return !(this$moduleName == null ? other$moduleName != null : !this$moduleName.equals(other$moduleName));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BackupModuleRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $moduleKey = this.getModuleKey();
        result = result * 59 + ($moduleKey == null ? 43 : $moduleKey.hashCode());
        String $moduleName = this.getModuleName();
        result = result * 59 + ($moduleName == null ? 43 : $moduleName.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BackupModuleRespDTO(moduleKey=" + this.getModuleKey() + ", moduleName=" + this.getModuleName() + ")";
    }
}

