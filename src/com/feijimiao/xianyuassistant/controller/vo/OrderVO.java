/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.vo;

import lombok.Generated;

public class OrderVO {
    private Long id;
    private String accountRemark;
    private String orderId;
    private String goodsTitle;
    private String sId;
    private Long createTime;
    private Boolean autoDeliverySuccess;
    private Integer orderStatus;
    private String orderStatusText;
    private String buyerUserName;
    private String xyGoodsId;

    @Generated
    public OrderVO() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getAccountRemark() {
        return this.accountRemark;
    }

    @Generated
    public String getOrderId() {
        return this.orderId;
    }

    @Generated
    public String getGoodsTitle() {
        return this.goodsTitle;
    }

    @Generated
    public String getSId() {
        return this.sId;
    }

    @Generated
    public Long getCreateTime() {
        return this.createTime;
    }

    @Generated
    public Boolean getAutoDeliverySuccess() {
        return this.autoDeliverySuccess;
    }

    @Generated
    public Integer getOrderStatus() {
        return this.orderStatus;
    }

    @Generated
    public String getOrderStatusText() {
        return this.orderStatusText;
    }

    @Generated
    public String getBuyerUserName() {
        return this.buyerUserName;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setAccountRemark(String accountRemark) {
        this.accountRemark = accountRemark;
    }

    @Generated
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Generated
    public void setGoodsTitle(String goodsTitle) {
        this.goodsTitle = goodsTitle;
    }

    @Generated
    public void setSId(String sId) {
        this.sId = sId;
    }

    @Generated
    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    @Generated
    public void setAutoDeliverySuccess(Boolean autoDeliverySuccess) {
        this.autoDeliverySuccess = autoDeliverySuccess;
    }

    @Generated
    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    @Generated
    public void setOrderStatusText(String orderStatusText) {
        this.orderStatusText = orderStatusText;
    }

    @Generated
    public void setBuyerUserName(String buyerUserName) {
        this.buyerUserName = buyerUserName;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OrderVO)) {
            return false;
        }
        OrderVO other = (OrderVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$createTime = this.getCreateTime();
        Long other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !((Object)this$createTime).equals(other$createTime)) {
            return false;
        }
        Boolean this$autoDeliverySuccess = this.getAutoDeliverySuccess();
        Boolean other$autoDeliverySuccess = other.getAutoDeliverySuccess();
        if (this$autoDeliverySuccess == null ? other$autoDeliverySuccess != null : !((Object)this$autoDeliverySuccess).equals(other$autoDeliverySuccess)) {
            return false;
        }
        Integer this$orderStatus = this.getOrderStatus();
        Integer other$orderStatus = other.getOrderStatus();
        if (this$orderStatus == null ? other$orderStatus != null : !((Object)this$orderStatus).equals(other$orderStatus)) {
            return false;
        }
        String this$accountRemark = this.getAccountRemark();
        String other$accountRemark = other.getAccountRemark();
        if (this$accountRemark == null ? other$accountRemark != null : !this$accountRemark.equals(other$accountRemark)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) {
            return false;
        }
        String this$goodsTitle = this.getGoodsTitle();
        String other$goodsTitle = other.getGoodsTitle();
        if (this$goodsTitle == null ? other$goodsTitle != null : !this$goodsTitle.equals(other$goodsTitle)) {
            return false;
        }
        String this$sId = this.getSId();
        String other$sId = other.getSId();
        if (this$sId == null ? other$sId != null : !this$sId.equals(other$sId)) {
            return false;
        }
        String this$orderStatusText = this.getOrderStatusText();
        String other$orderStatusText = other.getOrderStatusText();
        if (this$orderStatusText == null ? other$orderStatusText != null : !this$orderStatusText.equals(other$orderStatusText)) {
            return false;
        }
        String this$buyerUserName = this.getBuyerUserName();
        String other$buyerUserName = other.getBuyerUserName();
        if (this$buyerUserName == null ? other$buyerUserName != null : !this$buyerUserName.equals(other$buyerUserName)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        return !(this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof OrderVO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : ((Object)$createTime).hashCode());
        Boolean $autoDeliverySuccess = this.getAutoDeliverySuccess();
        result = result * 59 + ($autoDeliverySuccess == null ? 43 : ((Object)$autoDeliverySuccess).hashCode());
        Integer $orderStatus = this.getOrderStatus();
        result = result * 59 + ($orderStatus == null ? 43 : ((Object)$orderStatus).hashCode());
        String $accountRemark = this.getAccountRemark();
        result = result * 59 + ($accountRemark == null ? 43 : $accountRemark.hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        String $goodsTitle = this.getGoodsTitle();
        result = result * 59 + ($goodsTitle == null ? 43 : $goodsTitle.hashCode());
        String $sId = this.getSId();
        result = result * 59 + ($sId == null ? 43 : $sId.hashCode());
        String $orderStatusText = this.getOrderStatusText();
        result = result * 59 + ($orderStatusText == null ? 43 : $orderStatusText.hashCode());
        String $buyerUserName = this.getBuyerUserName();
        result = result * 59 + ($buyerUserName == null ? 43 : $buyerUserName.hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "OrderVO(id=" + this.getId() + ", accountRemark=" + this.getAccountRemark() + ", orderId=" + this.getOrderId() + ", goodsTitle=" + this.getGoodsTitle() + ", sId=" + this.getSId() + ", createTime=" + this.getCreateTime() + ", autoDeliverySuccess=" + this.getAutoDeliverySuccess() + ", orderStatus=" + this.getOrderStatus() + ", orderStatusText=" + this.getOrderStatusText() + ", buyerUserName=" + this.getBuyerUserName() + ", xyGoodsId=" + this.getXyGoodsId() + ")";
    }
}

