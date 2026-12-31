/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.bo;

import java.util.List;
import lombok.Generated;

public class BackupImportReqBO {
    private String jsonData;
    private List<String> modules;

    @Generated
    public BackupImportReqBO() {
    }

    @Generated
    public String getJsonData() {
        return this.jsonData;
    }

    @Generated
    public List<String> getModules() {
        return this.modules;
    }

    @Generated
    public void setJsonData(String jsonData) {
        this.jsonData = jsonData;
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
        if (!(o instanceof BackupImportReqBO)) {
            return false;
        }
        BackupImportReqBO other = (BackupImportReqBO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$jsonData = this.getJsonData();
        String other$jsonData = other.getJsonData();
        if (this$jsonData == null ? other$jsonData != null : !this$jsonData.equals(other$jsonData)) {
            return false;
        }
        List<String> this$modules = this.getModules();
        List<String> other$modules = other.getModules();
        return !(this$modules == null ? other$modules != null : !((Object)this$modules).equals(other$modules));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BackupImportReqBO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $jsonData = this.getJsonData();
        result = result * 59 + ($jsonData == null ? 43 : $jsonData.hashCode());
        List<String> $modules = this.getModules();
        result = result * 59 + ($modules == null ? 43 : ((Object)$modules).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BackupImportReqBO(jsonData=" + this.getJsonData() + ", modules=" + String.valueOf(this.getModules()) + ")";
    }
}

