/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import lombok.Generated;

public class XianyuGoodsOrder {
    private Long id;
    private Long xianyuAccountId;
    private Long xianyuGoodsId;
    private String xyGoodsId;
    private String pnmId;
    private String orderId;
    private String buyerUserId;
    private String buyerUserName;
    private String sid;
    private String content;
    private Integer state;
    private String failReason;
    private Integer confirmState;
    private String createTime;
    private String goodsTitle;
    private String skuName;
    private String orderCreateTime;
    private String paySuccessTime;
    private String consignTime;
    private String totalPrice;
    private Integer buyNum;
    private Integer isBargain;
    private String bargainStage;

    @Generated
    public XianyuGoodsOrder() {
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
    public Long getXianyuGoodsId() {
        return this.xianyuGoodsId;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getPnmId() {
        return this.pnmId;
    }

    @Generated
    public String getOrderId() {
        return this.orderId;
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
    public String getCreateTime() {
        return this.createTime;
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
    public Integer getIsBargain() {
        return this.isBargain;
    }

    @Generated
    public String getBargainStage() {
        return this.bargainStage;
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
    public void setXianyuGoodsId(Long xianyuGoodsId) {
        this.xianyuGoodsId = xianyuGoodsId;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setPnmId(String pnmId) {
        this.pnmId = pnmId;
    }

    @Generated
    public void setOrderId(String orderId) {
        this.orderId = orderId;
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
    public void setCreateTime(String createTime) {
        this.createTime = createTime;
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
    public void setIsBargain(Integer isBargain) {
        this.isBargain = isBargain;
    }

    @Generated
    public void setBargainStage(String bargainStage) {
        this.bargainStage = bargainStage;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuGoodsOrder)) {
            return false;
        }
        XianyuGoodsOrder other = (XianyuGoodsOrder)o;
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
        Long this$xianyuGoodsId = this.getXianyuGoodsId();
        Long other$xianyuGoodsId = other.getXianyuGoodsId();
        if (this$xianyuGoodsId == null ? other$xianyuGoodsId != null : !((Object)this$xianyuGoodsId).equals(other$xianyuGoodsId)) {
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
        Integer this$isBargain = this.getIsBargain();
        Integer other$isBargain = other.getIsBargain();
        if (this$isBargain == null ? other$isBargain != null : !((Object)this$isBargain).equals(other$isBargain)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$pnmId = this.getPnmId();
        String other$pnmId = other.getPnmId();
        if (this$pnmId == null ? other$pnmId != null : !this$pnmId.equals(other$pnmId)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) {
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
        String this$createTime = this.getCreateTime();
        String other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) {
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
        String this$bargainStage = this.getBargainStage();
        String other$bargainStage = other.getBargainStage();
        return !(this$bargainStage == null ? other$bargainStage != null : !this$bargainStage.equals(other$bargainStage));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuGoodsOrder;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Long $xianyuGoodsId = this.getXianyuGoodsId();
        result = result * 59 + ($xianyuGoodsId == null ? 43 : ((Object)$xianyuGoodsId).hashCode());
        Integer $state = this.getState();
        result = result * 59 + ($state == null ? 43 : ((Object)$state).hashCode());
        Integer $confirmState = this.getConfirmState();
        result = result * 59 + ($confirmState == null ? 43 : ((Object)$confirmState).hashCode());
        Integer $buyNum = this.getBuyNum();
        result = result * 59 + ($buyNum == null ? 43 : ((Object)$buyNum).hashCode());
        Integer $isBargain = this.getIsBargain();
        result = result * 59 + ($isBargain == null ? 43 : ((Object)$isBargain).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $pnmId = this.getPnmId();
        result = result * 59 + ($pnmId == null ? 43 : $pnmId.hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        String $buyerUserId = this.getBuyerUserId();
        result = result * 59 + ($buyerUserId == null ? 43 : $buyerUserId.hashCode());
        String $buyerUserName = this.getBuyerUserName();
        result = result * 59 + ($buyerUserName == null ? 43 : $buyerUserName.hashCode());
        String $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : $sid.hashCode());
        String $content = this.getContent();
        result = result * 59 + ($content == null ? 43 : $content.hashCode());
        String $failReason = this.getFailReason();
        result = result * 59 + ($failReason == null ? 43 : $failReason.hashCode());
        String $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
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
        String $bargainStage = this.getBargainStage();
        result = result * 59 + ($bargainStage == null ? 43 : $bargainStage.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuGoodsOrder(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", xianyuGoodsId=" + this.getXianyuGoodsId() + ", xyGoodsId=" + this.getXyGoodsId() + ", pnmId=" + this.getPnmId() + ", orderId=" + this.getOrderId() + ", buyerUserId=" + this.getBuyerUserId() + ", buyerUserName=" + this.getBuyerUserName() + ", sid=" + this.getSid() + ", content=" + this.getContent() + ", state=" + this.getState() + ", failReason=" + this.getFailReason() + ", confirmState=" + this.getConfirmState() + ", createTime=" + this.getCreateTime() + ", goodsTitle=" + this.getGoodsTitle() + ", skuName=" + this.getSkuName() + ", orderCreateTime=" + this.getOrderCreateTime() + ", paySuccessTime=" + this.getPaySuccessTime() + ", consignTime=" + this.getConsignTime() + ", totalPrice=" + this.getTotalPrice() + ", buyNum=" + this.getBuyNum() + ", isBargain=" + this.getIsBargain() + ", bargainStage=" + this.getBargainStage() + ")";
    }
}

