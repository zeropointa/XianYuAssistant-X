/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.delivery;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import lombok.Generated;

public class DeliveryContext {
    private Long recordId;
    private Long accountId;
    private String xyGoodsId;
    private String sId;
    private String orderId;
    private String buyerUserName;
    private XianyuGoodsAutoDeliveryConfig deliveryConfig;

    @Generated
    DeliveryContext(Long recordId, Long accountId, String xyGoodsId, String sId, String orderId, String buyerUserName, XianyuGoodsAutoDeliveryConfig deliveryConfig) {
        this.recordId = recordId;
        this.accountId = accountId;
        this.xyGoodsId = xyGoodsId;
        this.sId = sId;
        this.orderId = orderId;
        this.buyerUserName = buyerUserName;
        this.deliveryConfig = deliveryConfig;
    }

    @Generated
    public static DeliveryContextBuilder builder() {
        return new DeliveryContextBuilder();
    }

    @Generated
    public Long getRecordId() {
        return this.recordId;
    }

    @Generated
    public Long getAccountId() {
        return this.accountId;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getSId() {
        return this.sId;
    }

    @Generated
    public String getOrderId() {
        return this.orderId;
    }

    @Generated
    public String getBuyerUserName() {
        return this.buyerUserName;
    }

    @Generated
    public XianyuGoodsAutoDeliveryConfig getDeliveryConfig() {
        return this.deliveryConfig;
    }

    @Generated
    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    @Generated
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setSId(String sId) {
        this.sId = sId;
    }

    @Generated
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Generated
    public void setBuyerUserName(String buyerUserName) {
        this.buyerUserName = buyerUserName;
    }

    @Generated
    public void setDeliveryConfig(XianyuGoodsAutoDeliveryConfig deliveryConfig) {
        this.deliveryConfig = deliveryConfig;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DeliveryContext)) {
            return false;
        }
        DeliveryContext other = (DeliveryContext)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$recordId = this.getRecordId();
        Long other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !((Object)this$recordId).equals(other$recordId)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$sId = this.getSId();
        String other$sId = other.getSId();
        if (this$sId == null ? other$sId != null : !this$sId.equals(other$sId)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) {
            return false;
        }
        String this$buyerUserName = this.getBuyerUserName();
        String other$buyerUserName = other.getBuyerUserName();
        if (this$buyerUserName == null ? other$buyerUserName != null : !this$buyerUserName.equals(other$buyerUserName)) {
            return false;
        }
        XianyuGoodsAutoDeliveryConfig this$deliveryConfig = this.getDeliveryConfig();
        XianyuGoodsAutoDeliveryConfig other$deliveryConfig = other.getDeliveryConfig();
        return !(this$deliveryConfig == null ? other$deliveryConfig != null : !((Object)this$deliveryConfig).equals(other$deliveryConfig));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof DeliveryContext;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $recordId = this.getRecordId();
        result = result * 59 + ($recordId == null ? 43 : ((Object)$recordId).hashCode());
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $sId = this.getSId();
        result = result * 59 + ($sId == null ? 43 : $sId.hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        String $buyerUserName = this.getBuyerUserName();
        result = result * 59 + ($buyerUserName == null ? 43 : $buyerUserName.hashCode());
        XianyuGoodsAutoDeliveryConfig $deliveryConfig = this.getDeliveryConfig();
        result = result * 59 + ($deliveryConfig == null ? 43 : ((Object)$deliveryConfig).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "DeliveryContext(recordId=" + this.getRecordId() + ", accountId=" + this.getAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", sId=" + this.getSId() + ", orderId=" + this.getOrderId() + ", buyerUserName=" + this.getBuyerUserName() + ", deliveryConfig=" + String.valueOf(this.getDeliveryConfig()) + ")";
    }

    @Generated
    public static class DeliveryContextBuilder {
        @Generated
        private Long recordId;
        @Generated
        private Long accountId;
        @Generated
        private String xyGoodsId;
        @Generated
        private String sId;
        @Generated
        private String orderId;
        @Generated
        private String buyerUserName;
        @Generated
        private XianyuGoodsAutoDeliveryConfig deliveryConfig;

        @Generated
        DeliveryContextBuilder() {
        }

        @Generated
        public DeliveryContextBuilder recordId(Long recordId) {
            this.recordId = recordId;
            return this;
        }

        @Generated
        public DeliveryContextBuilder accountId(Long accountId) {
            this.accountId = accountId;
            return this;
        }

        @Generated
        public DeliveryContextBuilder xyGoodsId(String xyGoodsId) {
            this.xyGoodsId = xyGoodsId;
            return this;
        }

        @Generated
        public DeliveryContextBuilder sId(String sId) {
            this.sId = sId;
            return this;
        }

        @Generated
        public DeliveryContextBuilder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        @Generated
        public DeliveryContextBuilder buyerUserName(String buyerUserName) {
            this.buyerUserName = buyerUserName;
            return this;
        }

        @Generated
        public DeliveryContextBuilder deliveryConfig(XianyuGoodsAutoDeliveryConfig deliveryConfig) {
            this.deliveryConfig = deliveryConfig;
            return this;
        }

        @Generated
        public DeliveryContext build() {
            return new DeliveryContext(this.recordId, this.accountId, this.xyGoodsId, this.sId, this.orderId, this.buyerUserName, this.deliveryConfig);
        }

        @Generated
        public String toString() {
            return "DeliveryContext.DeliveryContextBuilder(recordId=" + this.recordId + ", accountId=" + this.accountId + ", xyGoodsId=" + this.xyGoodsId + ", sId=" + this.sId + ", orderId=" + this.orderId + ", buyerUserName=" + this.buyerUserName + ", deliveryConfig=" + String.valueOf(this.deliveryConfig) + ")";
        }
    }
}

