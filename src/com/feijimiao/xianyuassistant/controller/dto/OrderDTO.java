/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class OrderDTO {
    private Long id;
    private Long xianyuAccountId;
    private String xyGoodsId;
    private String orderId;
    private String buyerUserName;
    private String sid;
    private String content;
    private Integer state;
    private String failReason;
    private Integer confirmState;
    private String goodsTitle;
    private String skuName;
    private String orderCreateTime;
    private String paySuccessTime;
    private String consignTime;
    private String totalPrice;
    private Integer buyNum;
    private String createTime;

    @Generated
    public OrderDTO() {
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
    public String getXyGoodsId() {
        return this.xyGoodsId;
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
    public String getSid() {
        return this.sid;
    }

    @Generated
    public String getContent() {
        return this.content;
    }

    @Generated
    public Integer getState() {
        return this.state;
    }

    @Generated
    public String getFailReason() {
        return this.failReason;
    }

    @Generated
    public Integer getConfirmState() {
        return this.confirmState;
    }

    @Generated
    public String getGoodsTitle() {
        return this.goodsTitle;
    }

    @Generated
    public String getSkuName() {
        return this.skuName;
    }

    @Generated
    public String getOrderCreateTime() {
        return this.orderCreateTime;
    }

    @Generated
    public String getPaySuccessTime() {
        return this.paySuccessTime;
    }

    @Generated
    public String getConsignTime() {
        return this.consignTime;
    }

    @Generated
    public String getTotalPrice() {
        return this.totalPrice;
    }

    @Generated
    public Integer getBuyNum() {
        return this.buyNum;
    }

    @Generated
    public String getCreateTime() {
        return this.createTime;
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
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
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
    public void setSid(String sid) {
        this.sid = sid;
    }

    @Generated
    public void setContent(String content) {
        this.content = content;
    }

    @Generated
    public void setState(Integer state) {
        this.state = state;
    }

    @Generated
    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    @Generated
    public void setConfirmState(Integer confirmState) {
        this.confirmState = confirmState;
    }

    @Generated
    public void setGoodsTitle(String goodsTitle) {
        this.goodsTitle = goodsTitle;
    }

    @Generated
    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    @Generated
    public void setOrderCreateTime(String orderCreateTime) {
        this.orderCreateTime = orderCreateTime;
    }

    @Generated
    public void setPaySuccessTime(String paySuccessTime) {
        this.paySuccessTime = paySuccessTime;
    }

    @Generated
    public void setConsignTime(String consignTime) {
        this.consignTime = consignTime;
    }

    @Generated
    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }

    @Generated
    public void setBuyNum(Integer buyNum) {
        this.buyNum = buyNum;
    }

    @Generated
    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OrderDTO)) {
            return false;
        }
        OrderDTO other = (OrderDTO)o;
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
        Integer this$state = this.getState();
        Integer other$state = other.getState();
        if (this$state == null ? other$state != null : !((Object)this$state).equals(other$state)) {
            return false;
        }
        Integer this$confirmState = this.getConfirmState();
        Integer other$confirmState = other.getConfirmState();
        if (this$confirmState == null ? other$confirmState != null : !((Object)this$confirmState).equals(other$confirmState)) {
            return false;
        }
        Integer this$buyNum = this.getBuyNum();
        Integer other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !((Object)this$buyNum).equals(other$buyNum)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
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
        String this$sid = this.getSid();
        String other$sid = other.getSid();
        if (this$sid == null ? other$sid != null : !this$sid.equals(other$sid)) {
            return false;
        }
        String this$content = this.getContent();
        String other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) {
            return false;
        }
        String this$failReason = this.getFailReason();
        String other$failReason = other.getFailReason();
        if (this$failReason == null ? other$failReason != null : !this$failReason.equals(other$failReason)) {
            return false;
        }
        String this$goodsTitle = this.getGoodsTitle();
        String other$goodsTitle = other.getGoodsTitle();
        if (this$goodsTitle == null ? other$goodsTitle != null : !this$goodsTitle.equals(other$goodsTitle)) {
            return false;
        }
        String this$skuName = this.getSkuName();
        String other$skuName = other.getSkuName();
        if (this$skuName == null ? other$skuName != null : !this$skuName.equals(other$skuName)) {
            return false;
        }
        String this$orderCreateTime = this.getOrderCreateTime();
        String other$orderCreateTime = other.getOrderCreateTime();
        if (this$orderCreateTime == null ? other$orderCreateTime != null : !this$orderCreateTime.equals(other$orderCreateTime)) {
            return false;
        }
        String this$paySuccessTime = this.getPaySuccessTime();
        String other$paySuccessTime = other.getPaySuccessTime();
        if (this$paySuccessTime == null ? other$paySuccessTime != null : !this$paySuccessTime.equals(other$paySuccessTime)) {
            return false;
        }
        String this$consignTime = this.getConsignTime();
        String other$consignTime = other.getConsignTime();
        if (this$consignTime == null ? other$consignTime != null : !this$consignTime.equals(other$consignTime)) {
            return false;
        }
        String this$totalPrice = this.getTotalPrice();
        String other$totalPrice = other.getTotalPrice();
        if (this$totalPrice == null ? other$totalPrice != null : !this$totalPrice.equals(other$totalPrice)) {
            return false;
        }
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof OrderDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $state = this.getState();
        result = result * 59 + ($state == null ? 43 : ((Object)$state).hashCode());
        Integer $confirmState = this.getConfirmState();
        result = result * 59 + ($confirmState == null ? 43 : ((Object)$confirmState).hashCode());
        Integer $buyNum = this.getBuyNum();
        result = result * 59 + ($buyNum == null ? 43 : ((Object)$buyNum).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        String $buyerUserName = this.getBuyerUserName();
        result = result * 59 + ($buyerUserName == null ? 43 : $buyerUserName.hashCode());
        String $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : $sid.hashCode());
        String $content = this.getContent();
        result = result * 59 + ($content == null ? 43 : $content.hashCode());
        String $failReason = this.getFailReason();
        result = result * 59 + ($failReason == null ? 43 : $failReason.hashCode());
        String $goodsTitle = this.getGoodsTitle();
        result = result * 59 + ($goodsTitle == null ? 43 : $goodsTitle.hashCode());
        String $skuName = this.getSkuName();
        result = result * 59 + ($skuName == null ? 43 : $skuName.hashCode());
        String $orderCreateTime = this.getOrderCreateTime();
        result = result * 59 + ($orderCreateTime == null ? 43 : $orderCreateTime.hashCode());
        String $paySuccessTime = this.getPaySuccessTime();
        result = result * 59 + ($paySuccessTime == null ? 43 : $paySuccessTime.hashCode());
        String $consignTime = this.getConsignTime();
        result = result * 59 + ($consignTime == null ? 43 : $consignTime.hashCode());
        String $totalPrice = this.getTotalPrice();
        result = result * 59 + ($totalPrice == null ? 43 : $totalPrice.hashCode());
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "OrderDTO(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", orderId=" + this.getOrderId() + ", buyerUserName=" + this.getBuyerUserName() + ", sid=" + this.getSid() + ", content=" + this.getContent() + ", state=" + this.getState() + ", failReason=" + this.getFailReason() + ", confirmState=" + this.getConfirmState() + ", goodsTitle=" + this.getGoodsTitle() + ", skuName=" + this.getSkuName() + ", orderCreateTime=" + this.getOrderCreateTime() + ", paySuccessTime=" + this.getPaySuccessTime() + ", consignTime=" + this.getConsignTime() + ", totalPrice=" + this.getTotalPrice() + ", buyNum=" + this.getBuyNum() + ", createTime=" + this.getCreateTime() + ")";
    }
}

