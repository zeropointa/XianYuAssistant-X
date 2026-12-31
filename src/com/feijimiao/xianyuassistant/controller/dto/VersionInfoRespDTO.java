/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class VersionInfoRespDTO {
    private String currentVersion;
    private String latestVersion;
    private Boolean hasUpdate;
    private String updateContent;
    private String publishedAt;
    private String downloadUrl;

    @Generated
    public VersionInfoRespDTO() {
    }

    @Generated
    public String getCurrentVersion() {
        return this.currentVersion;
    }

    @Generated
    public String getLatestVersion() {
        return this.latestVersion;
    }

    @Generated
    public Boolean getHasUpdate() {
        return this.hasUpdate;
    }

    @Generated
    public String getUpdateContent() {
        return this.updateContent;
    }

    @Generated
    public String getPublishedAt() {
        return this.publishedAt;
    }

    @Generated
    public String getDownloadUrl() {
        return this.downloadUrl;
    }

    @Generated
    public void setCurrentVersion(String currentVersion) {
        this.currentVersion = currentVersion;
    }

    @Generated
    public void setLatestVersion(String latestVersion) {
        this.latestVersion = latestVersion;
    }

    @Generated
    public void setHasUpdate(Boolean hasUpdate) {
        this.hasUpdate = hasUpdate;
    }

    @Generated
    public void setUpdateContent(String updateContent) {
        this.updateContent = updateContent;
    }

    @Generated
    public void setPublishedAt(String publishedAt) {
        this.publishedAt = publishedAt;
    }

    @Generated
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof VersionInfoRespDTO)) {
            return false;
        }
        VersionInfoRespDTO other = (VersionInfoRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$hasUpdate = this.getHasUpdate();
        Boolean other$hasUpdate = other.getHasUpdate();
        if (this$hasUpdate == null ? other$hasUpdate != null : !((Object)this$hasUpdate).equals(other$hasUpdate)) {
            return false;
        }
        String this$currentVersion = this.getCurrentVersion();
        String other$currentVersion = other.getCurrentVersion();
        if (this$currentVersion == null ? other$currentVersion != null : !this$currentVersion.equals(other$currentVersion)) {
            return false;
        }
        String this$latestVersion = this.getLatestVersion();
        String other$latestVersion = other.getLatestVersion();
        if (this$latestVersion == null ? other$latestVersion != null : !this$latestVersion.equals(other$latestVersion)) {
            return false;
        }
        String this$updateContent = this.getUpdateContent();
        String other$updateContent = other.getUpdateContent();
        if (this$updateContent == null ? other$updateContent != null : !this$updateContent.equals(other$updateContent)) {
            return false;
        }
        String this$publishedAt = this.getPublishedAt();
        String other$publishedAt = other.getPublishedAt();
        if (this$publishedAt == null ? other$publishedAt != null : !this$publishedAt.equals(other$publishedAt)) {
            return false;
        }
        String this$downloadUrl = this.getDownloadUrl();
        String other$downloadUrl = other.getDownloadUrl();
        return !(this$downloadUrl == null ? other$downloadUrl != null : !this$downloadUrl.equals(other$downloadUrl));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof VersionInfoRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $hasUpdate = this.getHasUpdate();
        result = result * 59 + ($hasUpdate == null ? 43 : ((Object)$hasUpdate).hashCode());
        String $currentVersion = this.getCurrentVersion();
        result = result * 59 + ($currentVersion == null ? 43 : $currentVersion.hashCode());
        String $latestVersion = this.getLatestVersion();
        result = result * 59 + ($latestVersion == null ? 43 : $latestVersion.hashCode());
        String $updateContent = this.getUpdateContent();
        result = result * 59 + ($updateContent == null ? 43 : $updateContent.hashCode());
        String $publishedAt = this.getPublishedAt();
        result = result * 59 + ($publishedAt == null ? 43 : $publishedAt.hashCode());
        String $downloadUrl = this.getDownloadUrl();
        result = result * 59 + ($downloadUrl == null ? 43 : $downloadUrl.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "VersionInfoRespDTO(currentVersion=" + this.getCurrentVersion() + ", latestVersion=" + this.getLatestVersion() + ", hasUpdate=" + this.getHasUpdate() + ", updateContent=" + this.getUpdateContent() + ", publishedAt=" + this.getPublishedAt() + ", downloadUrl=" + this.getDownloadUrl() + ")";
    }
}

