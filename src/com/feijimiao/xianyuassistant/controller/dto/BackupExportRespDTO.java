/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class BackupExportRespDTO {
    private String jsonData;

    @Generated
    public BackupExportRespDTO() {
    }

    @Generated
    public String getJsonData() {
        return this.jsonData;
    }

    @Generated
    public void setJsonData(String jsonData) {
        this.jsonData = jsonData;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BackupExportRespDTO)) {
            return false;
        }
        BackupExportRespDTO other = (BackupExportRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$jsonData = this.getJsonData();
        String other$jsonData = other.getJsonData();
        return !(this$jsonData == null ? other$jsonData != null : !this$jsonData.equals(other$jsonData));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BackupExportRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $jsonData = this.getJsonData();
        result = result * 59 + ($jsonData == null ? 43 : $jsonData.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BackupExportRespDTO(jsonData=" + this.getJsonData() + ")";
    }
}

