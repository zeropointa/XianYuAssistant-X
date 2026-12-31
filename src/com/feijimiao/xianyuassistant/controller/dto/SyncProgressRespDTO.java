/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class SyncProgressRespDTO {
    private String syncId;
    private Long accountId;
    private Integer totalCount;
    private Integer completedCount;
    private Integer successCount;
    private Integer failedCount;
    private Boolean isCompleted;
    private Boolean isRunning;
    private String currentItemId;
    private String message;
    private Long startTime;
    private Long estimatedRemainingTime;

    @Generated
    public SyncProgressRespDTO() {
    }

    @Generated
    public String getSyncId() {
        return this.syncId;
    }

    @Generated
    public Long getAccountId() {
        return this.accountId;
    }

    @Generated
    public Integer getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public Integer getCompletedCount() {
        return this.completedCount;
    }

    @Generated
    public Integer getSuccessCount() {
        return this.successCount;
    }

    @Generated
    public Integer getFailedCount() {
        return this.failedCount;
    }

    @Generated
    public Boolean getIsCompleted() {
        return this.isCompleted;
    }

    @Generated
    public Boolean getIsRunning() {
        return this.isRunning;
    }

    @Generated
    public String getCurrentItemId() {
        return this.currentItemId;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public Long getStartTime() {
        return this.startTime;
    }

    @Generated
    public Long getEstimatedRemainingTime() {
        return this.estimatedRemainingTime;
    }

    @Generated
    public void setSyncId(String syncId) {
        this.syncId = syncId;
    }

    @Generated
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    @Generated
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setCompletedCount(Integer completedCount) {
        this.completedCount = completedCount;
    }

    @Generated
    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    @Generated
    public void setFailedCount(Integer failedCount) {
        this.failedCount = failedCount;
    }

    @Generated
    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    @Generated
    public void setIsRunning(Boolean isRunning) {
        this.isRunning = isRunning;
    }

    @Generated
    public void setCurrentItemId(String currentItemId) {
        this.currentItemId = currentItemId;
    }

    @Generated
    public void setMessage(String message) {
        this.message = message;
    }

    @Generated
    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    @Generated
    public void setEstimatedRemainingTime(Long estimatedRemainingTime) {
        this.estimatedRemainingTime = estimatedRemainingTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SyncProgressRespDTO)) {
            return false;
        }
        SyncProgressRespDTO other = (SyncProgressRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
            return false;
        }
        Integer this$totalCount = this.getTotalCount();
        Integer other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !((Object)this$totalCount).equals(other$totalCount)) {
            return false;
        }
        Integer this$completedCount = this.getCompletedCount();
        Integer other$completedCount = other.getCompletedCount();
        if (this$completedCount == null ? other$completedCount != null : !((Object)this$completedCount).equals(other$completedCount)) {
            return false;
        }
        Integer this$successCount = this.getSuccessCount();
        Integer other$successCount = other.getSuccessCount();
        if (this$successCount == null ? other$successCount != null : !((Object)this$successCount).equals(other$successCount)) {
            return false;
        }
        Integer this$failedCount = this.getFailedCount();
        Integer other$failedCount = other.getFailedCount();
        if (this$failedCount == null ? other$failedCount != null : !((Object)this$failedCount).equals(other$failedCount)) {
            return false;
        }
        Boolean this$isCompleted = this.getIsCompleted();
        Boolean other$isCompleted = other.getIsCompleted();
        if (this$isCompleted == null ? other$isCompleted != null : !((Object)this$isCompleted).equals(other$isCompleted)) {
            return false;
        }
        Boolean this$isRunning = this.getIsRunning();
        Boolean other$isRunning = other.getIsRunning();
        if (this$isRunning == null ? other$isRunning != null : !((Object)this$isRunning).equals(other$isRunning)) {
            return false;
        }
        Long this$startTime = this.getStartTime();
        Long other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !((Object)this$startTime).equals(other$startTime)) {
            return false;
        }
        Long this$estimatedRemainingTime = this.getEstimatedRemainingTime();
        Long other$estimatedRemainingTime = other.getEstimatedRemainingTime();
        if (this$estimatedRemainingTime == null ? other$estimatedRemainingTime != null : !((Object)this$estimatedRemainingTime).equals(other$estimatedRemainingTime)) {
            return false;
        }
        String this$syncId = this.getSyncId();
        String other$syncId = other.getSyncId();
        if (this$syncId == null ? other$syncId != null : !this$syncId.equals(other$syncId)) {
            return false;
        }
        String this$currentItemId = this.getCurrentItemId();
        String other$currentItemId = other.getCurrentItemId();
        if (this$currentItemId == null ? other$currentItemId != null : !this$currentItemId.equals(other$currentItemId)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        return !(this$message == null ? other$message != null : !this$message.equals(other$message));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof SyncProgressRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        Integer $totalCount = this.getTotalCount();
        result = result * 59 + ($totalCount == null ? 43 : ((Object)$totalCount).hashCode());
        Integer $completedCount = this.getCompletedCount();
        result = result * 59 + ($completedCount == null ? 43 : ((Object)$completedCount).hashCode());
        Integer $successCount = this.getSuccessCount();
        result = result * 59 + ($successCount == null ? 43 : ((Object)$successCount).hashCode());
        Integer $failedCount = this.getFailedCount();
        result = result * 59 + ($failedCount == null ? 43 : ((Object)$failedCount).hashCode());
        Boolean $isCompleted = this.getIsCompleted();
        result = result * 59 + ($isCompleted == null ? 43 : ((Object)$isCompleted).hashCode());
        Boolean $isRunning = this.getIsRunning();
        result = result * 59 + ($isRunning == null ? 43 : ((Object)$isRunning).hashCode());
        Long $startTime = this.getStartTime();
        result = result * 59 + ($startTime == null ? 43 : ((Object)$startTime).hashCode());
        Long $estimatedRemainingTime = this.getEstimatedRemainingTime();
        result = result * 59 + ($estimatedRemainingTime == null ? 43 : ((Object)$estimatedRemainingTime).hashCode());
        String $syncId = this.getSyncId();
        result = result * 59 + ($syncId == null ? 43 : $syncId.hashCode());
        String $currentItemId = this.getCurrentItemId();
        result = result * 59 + ($currentItemId == null ? 43 : $currentItemId.hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "SyncProgressRespDTO(syncId=" + this.getSyncId() + ", accountId=" + this.getAccountId() + ", totalCount=" + this.getTotalCount() + ", completedCount=" + this.getCompletedCount() + ", successCount=" + this.getSuccessCount() + ", failedCount=" + this.getFailedCount() + ", isCompleted=" + this.getIsCompleted() + ", isRunning=" + this.getIsRunning() + ", currentItemId=" + this.getCurrentItemId() + ", message=" + this.getMessage() + ", startTime=" + this.getStartTime() + ", estimatedRemainingTime=" + this.getEstimatedRemainingTime() + ")";
    }
}

