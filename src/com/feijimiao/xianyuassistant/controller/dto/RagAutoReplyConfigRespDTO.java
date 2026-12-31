/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class RagAutoReplyConfigRespDTO {
    private Integer ragDelaySeconds;

    @Generated
    public RagAutoReplyConfigRespDTO() {
    }

    @Generated
    public Integer getRagDelaySeconds() {
        return this.ragDelaySeconds;
    }

    @Generated
    public void setRagDelaySeconds(Integer ragDelaySeconds) {
        this.ragDelaySeconds = ragDelaySeconds;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RagAutoReplyConfigRespDTO)) {
            return false;
        }
        RagAutoReplyConfigRespDTO other = (RagAutoReplyConfigRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$ragDelaySeconds = this.getRagDelaySeconds();
        Integer other$ragDelaySeconds = other.getRagDelaySeconds();
        return !(this$ragDelaySeconds == null ? other$ragDelaySeconds != null : !((Object)this$ragDelaySeconds).equals(other$ragDelaySeconds));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RagAutoReplyConfigRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $ragDelaySeconds = this.getRagDelaySeconds();
        result = result * 59 + ($ragDelaySeconds == null ? 43 : ((Object)$ragDelaySeconds).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RagAutoReplyConfigRespDTO(ragDelaySeconds=" + this.getRagDelaySeconds() + ")";
    }
}

