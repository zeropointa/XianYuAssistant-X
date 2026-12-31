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

public class AutoDeliveryConfigReqDTO {
    @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a") Long xianyuAccountId;
    private Long xianyuGoodsId;
    @NotNull(message="\u95f2\u9c7c\u5546\u54c1ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u5546\u54c1ID\u4e0d\u80fd\u4e3a\u7a7a") String xyGoodsId;
    private Integer deliveryMode = 1;
    private String skuId;
    private String skuName;
    private String autoDeliveryContent;
    private String kamiConfigIds;
    private String kamiDeliveryTemplate;
    private String autoDeliveryImageUrl;
    private Integer autoConfirmShipment;
    private Integer autoBargainFreeShipping;

    @Generated
    public AutoDeliveryConfigReqDTO() {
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
    public Integer getDeliveryMode() {
        return this.deliveryMode;
    }

    @Generated
    public String getSkuId() {
        return this.skuId;
    }

    @Generated
    public String getSkuName() {
        return this.skuName;
    }

    @Generated
    public String getAutoDeliveryContent() {
        return this.autoDeliveryContent;
    }

    @Generated
    public String getKamiConfigIds() {
        return this.kamiConfigIds;
    }

    @Generated
    public String getKamiDeliveryTemplate() {
        return this.kamiDeliveryTemplate;
    }

    @Generated
    public String getAutoDeliveryImageUrl() {
        return this.autoDeliveryImageUrl;
    }

    @Generated
    public Integer getAutoConfirmShipment() {
        return this.autoConfirmShipment;
    }

    @Generated
    public Integer getAutoBargainFreeShipping() {
        return this.autoBargainFreeShipping;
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
    public void setDeliveryMode(Integer deliveryMode) {
        this.deliveryMode = deliveryMode;
    }

    @Generated
    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    @Generated
    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    @Generated
    public void setAutoDeliveryContent(String autoDeliveryContent) {
        this.autoDeliveryContent = autoDeliveryContent;
    }

    @Generated
    public void setKamiConfigIds(String kamiConfigIds) {
        this.kamiConfigIds = kamiConfigIds;
    }

    @Generated
    public void setKamiDeliveryTemplate(String kamiDeliveryTemplate) {
        this.kamiDeliveryTemplate = kamiDeliveryTemplate;
    }

    @Generated
    public void setAutoDeliveryImageUrl(String autoDeliveryImageUrl) {
        this.autoDeliveryImageUrl = autoDeliveryImageUrl;
    }

    @Generated
    public void setAutoConfirmShipment(Integer autoConfirmShipment) {
        this.autoConfirmShipment = autoConfirmShipment;
    }

    @Generated
    public void setAutoBargainFreeShipping(Integer autoBargainFreeShipping) {
        this.autoBargainFreeShipping = autoBargainFreeShipping;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AutoDeliveryConfigReqDTO)) {
            return false;
        }
        AutoDeliveryConfigReqDTO other = (AutoDeliveryConfigReqDTO)o;
        if (!other.canEqual(this)) {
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
        Integer this$deliveryMode = this.getDeliveryMode();
        Integer other$deliveryMode = other.getDeliveryMode();
        if (this$deliveryMode == null ? other$deliveryMode != null : !((Object)this$deliveryMode).equals(other$deliveryMode)) {
            return false;
        }
        Integer this$autoConfirmShipment = this.getAutoConfirmShipment();
        Integer other$autoConfirmShipment = other.getAutoConfirmShipment();
        if (this$autoConfirmShipment == null ? other$autoConfirmShipment != null : !((Object)this$autoConfirmShipment).equals(other$autoConfirmShipment)) {
            return false;
        }
        Integer this$autoBargainFreeShipping = this.getAutoBargainFreeShipping();
        Integer other$autoBargainFreeShipping = other.getAutoBargainFreeShipping();
        if (this$autoBargainFreeShipping == null ? other$autoBargainFreeShipping != null : !((Object)this$autoBargainFreeShipping).equals(other$autoBargainFreeShipping)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$skuId = this.getSkuId();
        String other$skuId = other.getSkuId();
        if (this$skuId == null ? other$skuId != null : !this$skuId.equals(other$skuId)) {
            return false;
        }
        String this$skuName = this.getSkuName();
        String other$skuName = other.getSkuName();
        if (this$skuName == null ? other$skuName != null : !this$skuName.equals(other$skuName)) {
            return false;
        }
        String this$autoDeliveryContent = this.getAutoDeliveryContent();
        String other$autoDeliveryContent = other.getAutoDeliveryContent();
        if (this$autoDeliveryContent == null ? other$autoDeliveryContent != null : !this$autoDeliveryContent.equals(other$autoDeliveryContent)) {
            return false;
        }
        String this$kamiConfigIds = this.getKamiConfigIds();
        String other$kamiConfigIds = other.getKamiConfigIds();
        if (this$kamiConfigIds == null ? other$kamiConfigIds != null : !this$kamiConfigIds.equals(other$kamiConfigIds)) {
            return false;
        }
        String this$kamiDeliveryTemplate = this.getKamiDeliveryTemplate();
        String other$kamiDeliveryTemplate = other.getKamiDeliveryTemplate();
        if (this$kamiDeliveryTemplate == null ? other$kamiDeliveryTemplate != null : !this$kamiDeliveryTemplate.equals(other$kamiDeliveryTemplate)) {
            return false;
        }
        String this$autoDeliveryImageUrl = this.getAutoDeliveryImageUrl();
        String other$autoDeliveryImageUrl = other.getAutoDeliveryImageUrl();
        return !(this$autoDeliveryImageUrl == null ? other$autoDeliveryImageUrl != null : !this$autoDeliveryImageUrl.equals(other$autoDeliveryImageUrl));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AutoDeliveryConfigReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Long $xianyuGoodsId = this.getXianyuGoodsId();
        result = result * 59 + ($xianyuGoodsId == null ? 43 : ((Object)$xianyuGoodsId).hashCode());
        Integer $deliveryMode = this.getDeliveryMode();
        result = result * 59 + ($deliveryMode == null ? 43 : ((Object)$deliveryMode).hashCode());
        Integer $autoConfirmShipment = this.getAutoConfirmShipment();
        result = result * 59 + ($autoConfirmShipment == null ? 43 : ((Object)$autoConfirmShipment).hashCode());
        Integer $autoBargainFreeShipping = this.getAutoBargainFreeShipping();
        result = result * 59 + ($autoBargainFreeShipping == null ? 43 : ((Object)$autoBargainFreeShipping).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $skuId = this.getSkuId();
        result = result * 59 + ($skuId == null ? 43 : $skuId.hashCode());
        String $skuName = this.getSkuName();
        result = result * 59 + ($skuName == null ? 43 : $skuName.hashCode());
        String $autoDeliveryContent = this.getAutoDeliveryContent();
        result = result * 59 + ($autoDeliveryContent == null ? 43 : $autoDeliveryContent.hashCode());
        String $kamiConfigIds = this.getKamiConfigIds();
        result = result * 59 + ($kamiConfigIds == null ? 43 : $kamiConfigIds.hashCode());
        String $kamiDeliveryTemplate = this.getKamiDeliveryTemplate();
        result = result * 59 + ($kamiDeliveryTemplate == null ? 43 : $kamiDeliveryTemplate.hashCode());
        String $autoDeliveryImageUrl = this.getAutoDeliveryImageUrl();
        result = result * 59 + ($autoDeliveryImageUrl == null ? 43 : $autoDeliveryImageUrl.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AutoDeliveryConfigReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xianyuGoodsId=" + this.getXianyuGoodsId() + ", xyGoodsId=" + this.getXyGoodsId() + ", deliveryMode=" + this.getDeliveryMode() + ", skuId=" + this.getSkuId() + ", skuName=" + this.getSkuName() + ", autoDeliveryContent=" + this.getAutoDeliveryContent() + ", kamiConfigIds=" + this.getKamiConfigIds() + ", kamiDeliveryTemplate=" + this.getKamiDeliveryTemplate() + ", autoDeliveryImageUrl=" + this.getAutoDeliveryImageUrl() + ", autoConfirmShipment=" + this.getAutoConfirmShipment() + ", autoBargainFreeShipping=" + this.getAutoBargainFreeShipping() + ")";
    }
}

