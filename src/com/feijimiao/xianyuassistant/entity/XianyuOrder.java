/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import java.time.LocalDateTime;
import lombok.Generated;

public class XianyuOrder {
    private Long id;
    private Long xianyuAccountId;
    private String orderId;
    private String xyGoodsId;
    private String goodsTitle;
    private String buyerUserId;
    private String buyerUserName;
    private String sellerUserId;
    private String sellerUserName;
    private Integer orderStatus;
    private String orderStatusText;
    private Long orderAmount;
    private String orderAmountText;
    private String pnmId;
    private String sId;
    private String reminderUrl;
    private Long orderCreateTime;
    private Long orderPayTime;
    private Long orderDeliveryTime;
    private Long orderCompleteTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String completeMsg;

    @Generated
    public XianyuOrder() {
    }

    @Generated
    public Long getId() {
        return this.id;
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
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getGoodsTitle() {
        return this.goodsTitle;
    }

    @Generated
    public String getBuyerUserId() {
        return this.buyerUserId;
    }

    @Generated
    public String getBuyerUserName() {
        return this.buyerUserName;
    }

    @Generated
    public String getSellerUserId() {
        return this.sellerUserId;
    }

    @Generated
    public String getSellerUserName() {
        return this.sellerUserName;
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
    public Long getOrderAmount() {
        return this.orderAmount;
    }

    @Generated
    public String getOrderAmountText() {
        return this.orderAmountText;
    }

    @Generated
    public String getPnmId() {
        return this.pnmId;
    }

    @Generated
    public String getSId() {
        return this.sId;
    }

    @Generated
    public String getReminderUrl() {
        return this.reminderUrl;
    }

    @Generated
    public Long getOrderCreateTime() {
        return this.orderCreateTime;
    }

    @Generated
    public Long getOrderPayTime() {
        return this.orderPayTime;
    }

    @Generated
    public Long getOrderDeliveryTime() {
        return this.orderDeliveryTime;
    }

    @Generated
    public Long getOrderCompleteTime() {
        return this.orderCompleteTime;
    }

    @Generated
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    @Generated
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }

    @Generated
    public String getCompleteMsg() {
        return this.completeMsg;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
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
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setGoodsTitle(String goodsTitle) {
        this.goodsTitle = goodsTitle;
    }

    @Generated
    public void setBuyerUserId(String buyerUserId) {
        this.buyerUserId = buyerUserId;
    }

    @Generated
    public void setBuyerUserName(String buyerUserName) {
        this.buyerUserName = buyerUserName;
    }

    @Generated
    public void setSellerUserId(String sellerUserId) {
        this.sellerUserId = sellerUserId;
    }

    @Generated
    public void setSellerUserName(String sellerUserName) {
        this.sellerUserName = sellerUserName;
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
    public void setOrderAmount(Long orderAmount) {
        this.orderAmount = orderAmount;
    }

    @Generated
    public void setOrderAmountText(String orderAmountText) {
        this.orderAmountText = orderAmountText;
    }

    @Generated
    public void setPnmId(String pnmId) {
        this.pnmId = pnmId;
    }

    @Generated
    public void setSId(String sId) {
        this.sId = sId;
    }

    @Generated
    public void setReminderUrl(String reminderUrl) {
        this.reminderUrl = reminderUrl;
    }

    @Generated
    public void setOrderCreateTime(Long orderCreateTime) {
        this.orderCreateTime = orderCreateTime;
    }

    @Generated
    public void setOrderPayTime(Long orderPayTime) {
        this.orderPayTime = orderPayTime;
    }

    @Generated
    public void setOrderDeliveryTime(Long orderDeliveryTime) {
        this.orderDeliveryTime = orderDeliveryTime;
    }

    @Generated
    public void setOrderCompleteTime(Long orderCompleteTime) {
        this.orderCompleteTime = orderCompleteTime;
    }

    @Generated
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Generated
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Generated
    public void setCompleteMsg(String completeMsg) {
        this.completeMsg = completeMsg;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuOrder)) {
            return false;
        }
        XianyuOrder other = (XianyuOrder)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$orderStatus = this.getOrderStatus();
        Integer other$orderStatus = other.getOrderStatus();
        if (this$orderStatus == null ? other$orderStatus != null : !((Object)this$orderStatus).equals(other$orderStatus)) {
            return false;
        }
        Long this$orderAmount = this.getOrderAmount();
        Long other$orderAmount = other.getOrderAmount();
        if (this$orderAmount == null ? other$orderAmount != null : !((Object)this$orderAmount).equals(other$orderAmount)) {
            return false;
        }
        Long this$orderCreateTime = this.getOrderCreateTime();
        Long other$orderCreateTime = other.getOrderCreateTime();
        if (this$orderCreateTime == null ? other$orderCreateTime != null : !((Object)this$orderCreateTime).equals(other$orderCreateTime)) {
            return false;
        }
        Long this$orderPayTime = this.getOrderPayTime();
        Long other$orderPayTime = other.getOrderPayTime();
        if (this$orderPayTime == null ? other$orderPayTime != null : !((Object)this$orderPayTime).equals(other$orderPayTime)) {
            return false;
        }
        Long this$orderDeliveryTime = this.getOrderDeliveryTime();
        Long other$orderDeliveryTime = other.getOrderDeliveryTime();
        if (this$orderDeliveryTime == null ? other$orderDeliveryTime != null : !((Object)this$orderDeliveryTime).equals(other$orderDeliveryTime)) {
            return false;
        }
        Long this$orderCompleteTime = this.getOrderCompleteTime();
        Long other$orderCompleteTime = other.getOrderCompleteTime();
        if (this$orderCompleteTime == null ? other$orderCompleteTime != null : !((Object)this$orderCompleteTime).equals(other$orderCompleteTime)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$goodsTitle = this.getGoodsTitle();
        String other$goodsTitle = other.getGoodsTitle();
        if (this$goodsTitle == null ? other$goodsTitle != null : !this$goodsTitle.equals(other$goodsTitle)) {
            return false;
        }
        String this$buyerUserId = this.getBuyerUserId();
        String other$buyerUserId = other.getBuyerUserId();
        if (this$buyerUserId == null ? other$buyerUserId != null : !this$buyerUserId.equals(other$buyerUserId)) {
            return false;
        }
        String this$buyerUserName = this.getBuyerUserName();
        String other$buyerUserName = other.getBuyerUserName();
        if (this$buyerUserName == null ? other$buyerUserName != null : !this$buyerUserName.equals(other$buyerUserName)) {
            return false;
        }
        String this$sellerUserId = this.getSellerUserId();
        String other$sellerUserId = other.getSellerUserId();
        if (this$sellerUserId == null ? other$sellerUserId != null : !this$sellerUserId.equals(other$sellerUserId)) {
            return false;
        }
        String this$sellerUserName = this.getSellerUserName();
        String other$sellerUserName = other.getSellerUserName();
        if (this$sellerUserName == null ? other$sellerUserName != null : !this$sellerUserName.equals(other$sellerUserName)) {
            return false;
        }
        String this$orderStatusText = this.getOrderStatusText();
        String other$orderStatusText = other.getOrderStatusText();
        if (this$orderStatusText == null ? other$orderStatusText != null : !this$orderStatusText.equals(other$orderStatusText)) {
            return false;
        }
        String this$orderAmountText = this.getOrderAmountText();
        String other$orderAmountText = other.getOrderAmountText();
        if (this$orderAmountText == null ? other$orderAmountText != null : !this$orderAmountText.equals(other$orderAmountText)) {
            return false;
        }
        String this$pnmId = this.getPnmId();
        String other$pnmId = other.getPnmId();
        if (this$pnmId == null ? other$pnmId != null : !this$pnmId.equals(other$pnmId)) {
            return false;
        }
        String this$sId = this.getSId();
        String other$sId = other.getSId();
        if (this$sId == null ? other$sId != null : !this$sId.equals(other$sId)) {
            return false;
        }
        String this$reminderUrl = this.getReminderUrl();
        String other$reminderUrl = other.getReminderUrl();
        if (this$reminderUrl == null ? other$reminderUrl != null : !this$reminderUrl.equals(other$reminderUrl)) {
            return false;
        }
        LocalDateTime this$createTime = this.getCreateTime();
        LocalDateTime other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !((Object)this$createTime).equals(other$createTime)) {
            return false;
        }
        LocalDateTime this$updateTime = this.getUpdateTime();
        LocalDateTime other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !((Object)this$updateTime).equals(other$updateTime)) {
            return false;
        }
        String this$completeMsg = this.getCompleteMsg();
        String other$completeMsg = other.getCompleteMsg();
        return !(this$completeMsg == null ? other$completeMsg != null : !this$completeMsg.equals(other$completeMsg));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuOrder;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $orderStatus = this.getOrderStatus();
        result = result * 59 + ($orderStatus == null ? 43 : ((Object)$orderStatus).hashCode());
        Long $orderAmount = this.getOrderAmount();
        result = result * 59 + ($orderAmount == null ? 43 : ((Object)$orderAmount).hashCode());
        Long $orderCreateTime = this.getOrderCreateTime();
        result = result * 59 + ($orderCreateTime == null ? 43 : ((Object)$orderCreateTime).hashCode());
        Long $orderPayTime = this.getOrderPayTime();
        result = result * 59 + ($orderPayTime == null ? 43 : ((Object)$orderPayTime).hashCode());
        Long $orderDeliveryTime = this.getOrderDeliveryTime();
        result = result * 59 + ($orderDeliveryTime == null ? 43 : ((Object)$orderDeliveryTime).hashCode());
        Long $orderCompleteTime = this.getOrderCompleteTime();
        result = result * 59 + ($orderCompleteTime == null ? 43 : ((Object)$orderCompleteTime).hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $goodsTitle = this.getGoodsTitle();
        result = result * 59 + ($goodsTitle == null ? 43 : $goodsTitle.hashCode());
        String $buyerUserId = this.getBuyerUserId();
        result = result * 59 + ($buyerUserId == null ? 43 : $buyerUserId.hashCode());
        String $buyerUserName = this.getBuyerUserName();
        result = result * 59 + ($buyerUserName == null ? 43 : $buyerUserName.hashCode());
        String $sellerUserId = this.getSellerUserId();
        result = result * 59 + ($sellerUserId == null ? 43 : $sellerUserId.hashCode());
        String $sellerUserName = this.getSellerUserName();
        result = result * 59 + ($sellerUserName == null ? 43 : $sellerUserName.hashCode());
        String $orderStatusText = this.getOrderStatusText();
        result = result * 59 + ($orderStatusText == null ? 43 : $orderStatusText.hashCode());
        String $orderAmountText = this.getOrderAmountText();
        result = result * 59 + ($orderAmountText == null ? 43 : $orderAmountText.hashCode());
        String $pnmId = this.getPnmId();
        result = result * 59 + ($pnmId == null ? 43 : $pnmId.hashCode());
        String $sId = this.getSId();
        result = result * 59 + ($sId == null ? 43 : $sId.hashCode());
        String $reminderUrl = this.getReminderUrl();
        result = result * 59 + ($reminderUrl == null ? 43 : $reminderUrl.hashCode());
        LocalDateTime $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : ((Object)$createTime).hashCode());
        LocalDateTime $updateTime = this.getUpdateTime();
        result = result * 59 + ($updateTime == null ? 43 : ((Object)$updateTime).hashCode());
        String $completeMsg = this.getCompleteMsg();
        result = result * 59 + ($completeMsg == null ? 43 : $completeMsg.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuOrder(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", orderId=" + this.getOrderId() + ", xyGoodsId=" + this.getXyGoodsId() + ", goodsTitle=" + this.getGoodsTitle() + ", buyerUserId=" + this.getBuyerUserId() + ", buyerUserName=" + this.getBuyerUserName() + ", sellerUserId=" + this.getSellerUserId() + ", sellerUserName=" + this.getSellerUserName() + ", orderStatus=" + this.getOrderStatus() + ", orderStatusText=" + this.getOrderStatusText() + ", orderAmount=" + this.getOrderAmount() + ", orderAmountText=" + this.getOrderAmountText() + ", pnmId=" + this.getPnmId() + ", sId=" + this.getSId() + ", reminderUrl=" + this.getReminderUrl() + ", orderCreateTime=" + this.getOrderCreateTime() + ", orderPayTime=" + this.getOrderPayTime() + ", orderDeliveryTime=" + this.getOrderDeliveryTime() + ", orderCompleteTime=" + this.getOrderCompleteTime() + ", createTime=" + String.valueOf(this.getCreateTime()) + ", updateTime=" + String.valueOf(this.getUpdateTime()) + ", completeMsg=" + this.getCompleteMsg() + ")";
    }
}

