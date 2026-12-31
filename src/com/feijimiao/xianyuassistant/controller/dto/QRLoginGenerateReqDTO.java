/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class QRLoginGenerateReqDTO {
    private Long targetAccountId;

    @Generated
    public QRLoginGenerateReqDTO() {
    }

    @Generated
    public Long getTargetAccountId() {
        return this.targetAccountId;
    }

    @Generated
    public void setTargetAccountId(Long targetAccountId) {
        this.targetAccountId = targetAccountId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof QRLoginGenerateReqDTO)) {
            return false;
        }
        QRLoginGenerateReqDTO other = (QRLoginGenerateReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$targetAccountId = this.getTargetAccountId();
        Long other$targetAccountId = other.getTargetAccountId();
        return !(this$targetAccountId == null ? other$targetAccountId != null : !((Object)this$targetAccountId).equals(other$targetAccountId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof QRLoginGenerateReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $targetAccountId = this.getTargetAccountId();
        result = result * 59 + ($targetAccountId == null ? 43 : ((Object)$targetAccountId).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "QRLoginGenerateReqDTO(targetAccountId=" + this.getTargetAccountId() + ")";
    }
}

