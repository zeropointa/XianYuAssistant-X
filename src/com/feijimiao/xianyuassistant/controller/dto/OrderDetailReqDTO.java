/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotNull
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Generated;

public class OrderDetailReqDTO {
    @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a") Long xianyuAccountId;
    @NotNull(message="\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a") String orderId;
    private Boolean fromServer;

    @Generated
    public OrderDetailReqDTO() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getOrderId() {
        return this.orderId;
    }

    @Generated
    public Boolean getFromServer() {
        return this.fromServer;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Generated
    public void setFromServer(Boolean fromServer) {
        this.fromServer = fromServer;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OrderDetailReqDTO)) {
            return false;
        }
        OrderDetailReqDTO other = (OrderDetailReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Boolean this$fromServer = this.getFromServer();
        Boolean other$fromServer = other.getFromServer();
        if (this$fromServer == null ? other$fromServer != null : !((Object)this$fromServer).equals(other$fromServer)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        return !(this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof OrderDetailReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Boolean $fromServer = this.getFromServer();
        result = result * 59 + ($fromServer == null ? 43 : ((Object)$fromServer).hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "OrderDetailReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", orderId=" + this.getOrderId() + ", fromServer=" + this.getFromServer() + ")";
    }
}

