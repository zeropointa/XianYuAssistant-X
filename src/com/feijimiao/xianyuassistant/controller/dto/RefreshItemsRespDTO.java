/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.List;
import lombok.Generated;

public class RefreshItemsRespDTO {
    private Boolean success;
    private Integer totalCount;
    private Integer successCount;
    private List<String> updatedItemIds;
    private String message;
    private String syncId;

    @Generated
    public RefreshItemsRespDTO() {
    }

    @Generated
    public Boolean getSuccess() {
        return this.success;
    }

    @Generated
    public Integer getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public Integer getSuccessCount() {
        return this.successCount;
    }

    @Generated
    public List<String> getUpdatedItemIds() {
        return this.updatedItemIds;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public String getSyncId() {
        return this.syncId;
    }

    @Generated
    public void setSuccess(Boolean success) {
        this.success = success;
    }

    @Generated
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    @Generated
    public void setUpdatedItemIds(List<String> updatedItemIds) {
        this.updatedItemIds = updatedItemIds;
    }

    @Generated
    public void setMessage(String message) {
        this.message = message;
    }

    @Generated
    public void setSyncId(String syncId) {
        this.syncId = syncId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RefreshItemsRespDTO)) {
            return false;
        }
        RefreshItemsRespDTO other = (RefreshItemsRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$success = this.getSuccess();
        Boolean other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !((Object)this$success).equals(other$success)) {
            return false;
        }
        Integer this$totalCount = this.getTotalCount();
        Integer other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !((Object)this$totalCount).equals(other$totalCount)) {
            return false;
        }
        Integer this$successCount = this.getSuccessCount();
        Integer other$successCount = other.getSuccessCount();
        if (this$successCount == null ? other$successCount != null : !((Object)this$successCount).equals(other$successCount)) {
            return false;
        }
        List<String> this$updatedItemIds = this.getUpdatedItemIds();
        List<String> other$updatedItemIds = other.getUpdatedItemIds();
        if (this$updatedItemIds == null ? other$updatedItemIds != null : !((Object)this$updatedItemIds).equals(other$updatedItemIds)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) {
            return false;
        }
        String this$syncId = this.getSyncId();
        String other$syncId = other.getSyncId();
        return !(this$syncId == null ? other$syncId != null : !this$syncId.equals(other$syncId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RefreshItemsRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $success = this.getSuccess();
        result = result * 59 + ($success == null ? 43 : ((Object)$success).hashCode());
        Integer $totalCount = this.getTotalCount();
        result = result * 59 + ($totalCount == null ? 43 : ((Object)$totalCount).hashCode());
        Integer $successCount = this.getSuccessCount();
        result = result * 59 + ($successCount == null ? 43 : ((Object)$successCount).hashCode());
        List<String> $updatedItemIds = this.getUpdatedItemIds();
        result = result * 59 + ($updatedItemIds == null ? 43 : ((Object)$updatedItemIds).hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        String $syncId = this.getSyncId();
        result = result * 59 + ($syncId == null ? 43 : $syncId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RefreshItemsRespDTO(success=" + this.getSuccess() + ", totalCount=" + this.getTotalCount() + ", successCount=" + this.getSuccessCount() + ", updatedItemIds=" + String.valueOf(this.getUpdatedItemIds()) + ", message=" + this.getMessage() + ", syncId=" + this.getSyncId() + ")";
    }
}

