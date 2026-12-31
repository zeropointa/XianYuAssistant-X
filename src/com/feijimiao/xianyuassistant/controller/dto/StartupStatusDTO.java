/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class StartupStatusDTO {
    private String status;
    private Integer total;
    private Integer processed;
    private Integer connectedCount;
    private String message;

    @Generated
    public StartupStatusDTO() {
    }

    @Generated
    public String getStatus() {
        return this.status;
    }

    @Generated
    public Integer getTotal() {
        return this.total;
    }

    @Generated
    public Integer getProcessed() {
        return this.processed;
    }

    @Generated
    public Integer getConnectedCount() {
        return this.connectedCount;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public void setStatus(String status) {
        this.status = status;
    }

    @Generated
    public void setTotal(Integer total) {
        this.total = total;
    }

    @Generated
    public void setProcessed(Integer processed) {
        this.processed = processed;
    }

    @Generated
    public void setConnectedCount(Integer connectedCount) {
        this.connectedCount = connectedCount;
    }

    @Generated
    public void setMessage(String message) {
        this.message = message;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof StartupStatusDTO)) {
            return false;
        }
        StartupStatusDTO other = (StartupStatusDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$total = this.getTotal();
        Integer other$total = other.getTotal();
        if (this$total == null ? other$total != null : !((Object)this$total).equals(other$total)) {
            return false;
        }
        Integer this$processed = this.getProcessed();
        Integer other$processed = other.getProcessed();
        if (this$processed == null ? other$processed != null : !((Object)this$processed).equals(other$processed)) {
            return false;
        }
        Integer this$connectedCount = this.getConnectedCount();
        Integer other$connectedCount = other.getConnectedCount();
        if (this$connectedCount == null ? other$connectedCount != null : !((Object)this$connectedCount).equals(other$connectedCount)) {
            return false;
        }
        String this$status = this.getStatus();
        String other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        return !(this$message == null ? other$message != null : !this$message.equals(other$message));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof StartupStatusDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $total = this.getTotal();
        result = result * 59 + ($total == null ? 43 : ((Object)$total).hashCode());
        Integer $processed = this.getProcessed();
        result = result * 59 + ($processed == null ? 43 : ((Object)$processed).hashCode());
        Integer $connectedCount = this.getConnectedCount();
        result = result * 59 + ($connectedCount == null ? 43 : ((Object)$connectedCount).hashCode());
        String $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : $status.hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "StartupStatusDTO(status=" + this.getStatus() + ", total=" + this.getTotal() + ", processed=" + this.getProcessed() + ", connectedCount=" + this.getConnectedCount() + ", message=" + this.getMessage() + ")";
    }
}

