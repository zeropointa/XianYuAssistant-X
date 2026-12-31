/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnoreProperties
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;
import lombok.Generated;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ItemDTO {
    private String id;
    private String title;
    private String auctionType;
    private Long categoryId;
    private Integer itemStatus;
    private String detailUrl;
    private PriceInfo priceInfo;
    private PicInfo picInfo;
    private DetailParams detailParams;
    private ItemLabelDataVO itemLabelDataVO;
    private TrackParams trackParams;

    @Generated
    public ItemDTO() {
    }

    @Generated
    public String getId() {
        return this.id;
    }

    @Generated
    public String getTitle() {
        return this.title;
    }

    @Generated
    public String getAuctionType() {
        return this.auctionType;
    }

    @Generated
    public Long getCategoryId() {
        return this.categoryId;
    }

    @Generated
    public Integer getItemStatus() {
        return this.itemStatus;
    }

    @Generated
    public String getDetailUrl() {
        return this.detailUrl;
    }

    @Generated
    public PriceInfo getPriceInfo() {
        return this.priceInfo;
    }

    @Generated
    public PicInfo getPicInfo() {
        return this.picInfo;
    }

    @Generated
    public DetailParams getDetailParams() {
        return this.detailParams;
    }

    @Generated
    public ItemLabelDataVO getItemLabelDataVO() {
        return this.itemLabelDataVO;
    }

    @Generated
    public TrackParams getTrackParams() {
        return this.trackParams;
    }

    @Generated
    public void setId(String id) {
        this.id = id;
    }

    @Generated
    public void setTitle(String title) {
        this.title = title;
    }

    @Generated
    public void setAuctionType(String auctionType) {
        this.auctionType = auctionType;
    }

    @Generated
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    @Generated
    public void setItemStatus(Integer itemStatus) {
        this.itemStatus = itemStatus;
    }

    @Generated
    public void setDetailUrl(String detailUrl) {
        this.detailUrl = detailUrl;
    }

    @Generated
    public void setPriceInfo(PriceInfo priceInfo) {
        this.priceInfo = priceInfo;
    }

    @Generated
    public void setPicInfo(PicInfo picInfo) {
        this.picInfo = picInfo;
    }

    @Generated
    public void setDetailParams(DetailParams detailParams) {
        this.detailParams = detailParams;
    }

    @Generated
    public void setItemLabelDataVO(ItemLabelDataVO itemLabelDataVO) {
        this.itemLabelDataVO = itemLabelDataVO;
    }

    @Generated
    public void setTrackParams(TrackParams trackParams) {
        this.trackParams = trackParams;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ItemDTO)) {
            return false;
        }
        ItemDTO other = (ItemDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$categoryId = this.getCategoryId();
        Long other$categoryId = other.getCategoryId();
        if (this$categoryId == null ? other$categoryId != null : !((Object)this$categoryId).equals(other$categoryId)) {
            return false;
        }
        Integer this$itemStatus = this.getItemStatus();
        Integer other$itemStatus = other.getItemStatus();
        if (this$itemStatus == null ? other$itemStatus != null : !((Object)this$itemStatus).equals(other$itemStatus)) {
            return false;
        }
        String this$id = this.getId();
        String other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) {
            return false;
        }
        String this$title = this.getTitle();
        String other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) {
            return false;
        }
        String this$auctionType = this.getAuctionType();
        String other$auctionType = other.getAuctionType();
        if (this$auctionType == null ? other$auctionType != null : !this$auctionType.equals(other$auctionType)) {
            return false;
        }
        String this$detailUrl = this.getDetailUrl();
        String other$detailUrl = other.getDetailUrl();
        if (this$detailUrl == null ? other$detailUrl != null : !this$detailUrl.equals(other$detailUrl)) {
            return false;
        }
        PriceInfo this$priceInfo = this.getPriceInfo();
        PriceInfo other$priceInfo = other.getPriceInfo();
        if (this$priceInfo == null ? other$priceInfo != null : !((Object)this$priceInfo).equals(other$priceInfo)) {
            return false;
        }
        PicInfo this$picInfo = this.getPicInfo();
        PicInfo other$picInfo = other.getPicInfo();
        if (this$picInfo == null ? other$picInfo != null : !((Object)this$picInfo).equals(other$picInfo)) {
            return false;
        }
        DetailParams this$detailParams = this.getDetailParams();
        DetailParams other$detailParams = other.getDetailParams();
        if (this$detailParams == null ? other$detailParams != null : !((Object)this$detailParams).equals(other$detailParams)) {
            return false;
        }
        ItemLabelDataVO this$itemLabelDataVO = this.getItemLabelDataVO();
        ItemLabelDataVO other$itemLabelDataVO = other.getItemLabelDataVO();
        if (this$itemLabelDataVO == null ? other$itemLabelDataVO != null : !((Object)this$itemLabelDataVO).equals(other$itemLabelDataVO)) {
            return false;
        }
        TrackParams this$trackParams = this.getTrackParams();
        TrackParams other$trackParams = other.getTrackParams();
        return !(this$trackParams == null ? other$trackParams != null : !((Object)this$trackParams).equals(other$trackParams));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ItemDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $categoryId = this.getCategoryId();
        result = result * 59 + ($categoryId == null ? 43 : ((Object)$categoryId).hashCode());
        Integer $itemStatus = this.getItemStatus();
        result = result * 59 + ($itemStatus == null ? 43 : ((Object)$itemStatus).hashCode());
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        String $title = this.getTitle();
        result = result * 59 + ($title == null ? 43 : $title.hashCode());
        String $auctionType = this.getAuctionType();
        result = result * 59 + ($auctionType == null ? 43 : $auctionType.hashCode());
        String $detailUrl = this.getDetailUrl();
        result = result * 59 + ($detailUrl == null ? 43 : $detailUrl.hashCode());
        PriceInfo $priceInfo = this.getPriceInfo();
        result = result * 59 + ($priceInfo == null ? 43 : ((Object)$priceInfo).hashCode());
        PicInfo $picInfo = this.getPicInfo();
        result = result * 59 + ($picInfo == null ? 43 : ((Object)$picInfo).hashCode());
        DetailParams $detailParams = this.getDetailParams();
        result = result * 59 + ($detailParams == null ? 43 : ((Object)$detailParams).hashCode());
        ItemLabelDataVO $itemLabelDataVO = this.getItemLabelDataVO();
        result = result * 59 + ($itemLabelDataVO == null ? 43 : ((Object)$itemLabelDataVO).hashCode());
        TrackParams $trackParams = this.getTrackParams();
        result = result * 59 + ($trackParams == null ? 43 : ((Object)$trackParams).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ItemDTO(id=" + this.getId() + ", title=" + this.getTitle() + ", auctionType=" + this.getAuctionType() + ", categoryId=" + this.getCategoryId() + ", itemStatus=" + this.getItemStatus() + ", detailUrl=" + this.getDetailUrl() + ", priceInfo=" + String.valueOf(this.getPriceInfo()) + ", picInfo=" + String.valueOf(this.getPicInfo()) + ", detailParams=" + String.valueOf(this.getDetailParams()) + ", itemLabelDataVO=" + String.valueOf(this.getItemLabelDataVO()) + ", trackParams=" + String.valueOf(this.getTrackParams()) + ")";
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class PriceInfo {
        private String preText;
        private String price;

        @Generated
        public PriceInfo() {
        }

        @Generated
        public String getPreText() {
            return this.preText;
        }

        @Generated
        public String getPrice() {
            return this.price;
        }

        @Generated
        public void setPreText(String preText) {
            this.preText = preText;
        }

        @Generated
        public void setPrice(String price) {
            this.price = price;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof PriceInfo)) {
                return false;
            }
            PriceInfo other = (PriceInfo)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$preText = this.getPreText();
            String other$preText = other.getPreText();
            if (this$preText == null ? other$preText != null : !this$preText.equals(other$preText)) {
                return false;
            }
            String this$price = this.getPrice();
            String other$price = other.getPrice();
            return !(this$price == null ? other$price != null : !this$price.equals(other$price));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof PriceInfo;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $preText = this.getPreText();
            result = result * 59 + ($preText == null ? 43 : $preText.hashCode());
            String $price = this.getPrice();
            result = result * 59 + ($price == null ? 43 : $price.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.PriceInfo(preText=" + this.getPreText() + ", price=" + this.getPrice() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class PicInfo {
        private String picUrl;
        private Integer width;
        private Integer height;
        private Boolean hasVideo;

        @Generated
        public PicInfo() {
        }

        @Generated
        public String getPicUrl() {
            return this.picUrl;
        }

        @Generated
        public Integer getWidth() {
            return this.width;
        }

        @Generated
        public Integer getHeight() {
            return this.height;
        }

        @Generated
        public Boolean getHasVideo() {
            return this.hasVideo;
        }

        @Generated
        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        @Generated
        public void setWidth(Integer width) {
            this.width = width;
        }

        @Generated
        public void setHeight(Integer height) {
            this.height = height;
        }

        @Generated
        public void setHasVideo(Boolean hasVideo) {
            this.hasVideo = hasVideo;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof PicInfo)) {
                return false;
            }
            PicInfo other = (PicInfo)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Integer this$width = this.getWidth();
            Integer other$width = other.getWidth();
            if (this$width == null ? other$width != null : !((Object)this$width).equals(other$width)) {
                return false;
            }
            Integer this$height = this.getHeight();
            Integer other$height = other.getHeight();
            if (this$height == null ? other$height != null : !((Object)this$height).equals(other$height)) {
                return false;
            }
            Boolean this$hasVideo = this.getHasVideo();
            Boolean other$hasVideo = other.getHasVideo();
            if (this$hasVideo == null ? other$hasVideo != null : !((Object)this$hasVideo).equals(other$hasVideo)) {
                return false;
            }
            String this$picUrl = this.getPicUrl();
            String other$picUrl = other.getPicUrl();
            return !(this$picUrl == null ? other$picUrl != null : !this$picUrl.equals(other$picUrl));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof PicInfo;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Integer $width = this.getWidth();
            result = result * 59 + ($width == null ? 43 : ((Object)$width).hashCode());
            Integer $height = this.getHeight();
            result = result * 59 + ($height == null ? 43 : ((Object)$height).hashCode());
            Boolean $hasVideo = this.getHasVideo();
            result = result * 59 + ($hasVideo == null ? 43 : ((Object)$hasVideo).hashCode());
            String $picUrl = this.getPicUrl();
            result = result * 59 + ($picUrl == null ? 43 : $picUrl.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.PicInfo(picUrl=" + this.getPicUrl() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", hasVideo=" + this.getHasVideo() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class DetailParams {
        private String itemId;
        private String title;
        private String picUrl;
        private String picWidth;
        private String picHeight;
        private String soldPrice;
        private String isVideo;
        private String imageInfos;

        @Generated
        public DetailParams() {
        }

        @Generated
        public String getItemId() {
            return this.itemId;
        }

        @Generated
        public String getTitle() {
            return this.title;
        }

        @Generated
        public String getPicUrl() {
            return this.picUrl;
        }

        @Generated
        public String getPicWidth() {
            return this.picWidth;
        }

        @Generated
        public String getPicHeight() {
            return this.picHeight;
        }

        @Generated
        public String getSoldPrice() {
            return this.soldPrice;
        }

        @Generated
        public String getIsVideo() {
            return this.isVideo;
        }

        @Generated
        public String getImageInfos() {
            return this.imageInfos;
        }

        @Generated
        public void setItemId(String itemId) {
            this.itemId = itemId;
        }

        @Generated
        public void setTitle(String title) {
            this.title = title;
        }

        @Generated
        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        @Generated
        public void setPicWidth(String picWidth) {
            this.picWidth = picWidth;
        }

        @Generated
        public void setPicHeight(String picHeight) {
            this.picHeight = picHeight;
        }

        @Generated
        public void setSoldPrice(String soldPrice) {
            this.soldPrice = soldPrice;
        }

        @Generated
        public void setIsVideo(String isVideo) {
            this.isVideo = isVideo;
        }

        @Generated
        public void setImageInfos(String imageInfos) {
            this.imageInfos = imageInfos;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof DetailParams)) {
                return false;
            }
            DetailParams other = (DetailParams)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$itemId = this.getItemId();
            String other$itemId = other.getItemId();
            if (this$itemId == null ? other$itemId != null : !this$itemId.equals(other$itemId)) {
                return false;
            }
            String this$title = this.getTitle();
            String other$title = other.getTitle();
            if (this$title == null ? other$title != null : !this$title.equals(other$title)) {
                return false;
            }
            String this$picUrl = this.getPicUrl();
            String other$picUrl = other.getPicUrl();
            if (this$picUrl == null ? other$picUrl != null : !this$picUrl.equals(other$picUrl)) {
                return false;
            }
            String this$picWidth = this.getPicWidth();
            String other$picWidth = other.getPicWidth();
            if (this$picWidth == null ? other$picWidth != null : !this$picWidth.equals(other$picWidth)) {
                return false;
            }
            String this$picHeight = this.getPicHeight();
            String other$picHeight = other.getPicHeight();
            if (this$picHeight == null ? other$picHeight != null : !this$picHeight.equals(other$picHeight)) {
                return false;
            }
            String this$soldPrice = this.getSoldPrice();
            String other$soldPrice = other.getSoldPrice();
            if (this$soldPrice == null ? other$soldPrice != null : !this$soldPrice.equals(other$soldPrice)) {
                return false;
            }
            String this$isVideo = this.getIsVideo();
            String other$isVideo = other.getIsVideo();
            if (this$isVideo == null ? other$isVideo != null : !this$isVideo.equals(other$isVideo)) {
                return false;
            }
            String this$imageInfos = this.getImageInfos();
            String other$imageInfos = other.getImageInfos();
            return !(this$imageInfos == null ? other$imageInfos != null : !this$imageInfos.equals(other$imageInfos));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof DetailParams;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $itemId = this.getItemId();
            result = result * 59 + ($itemId == null ? 43 : $itemId.hashCode());
            String $title = this.getTitle();
            result = result * 59 + ($title == null ? 43 : $title.hashCode());
            String $picUrl = this.getPicUrl();
            result = result * 59 + ($picUrl == null ? 43 : $picUrl.hashCode());
            String $picWidth = this.getPicWidth();
            result = result * 59 + ($picWidth == null ? 43 : $picWidth.hashCode());
            String $picHeight = this.getPicHeight();
            result = result * 59 + ($picHeight == null ? 43 : $picHeight.hashCode());
            String $soldPrice = this.getSoldPrice();
            result = result * 59 + ($soldPrice == null ? 43 : $soldPrice.hashCode());
            String $isVideo = this.getIsVideo();
            result = result * 59 + ($isVideo == null ? 43 : $isVideo.hashCode());
            String $imageInfos = this.getImageInfos();
            result = result * 59 + ($imageInfos == null ? 43 : $imageInfos.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.DetailParams(itemId=" + this.getItemId() + ", title=" + this.getTitle() + ", picUrl=" + this.getPicUrl() + ", picWidth=" + this.getPicWidth() + ", picHeight=" + this.getPicHeight() + ", soldPrice=" + this.getSoldPrice() + ", isVideo=" + this.getIsVideo() + ", imageInfos=" + this.getImageInfos() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class ItemLabelDataVO {
        private LabelData labelData;
        private String serviceUtParams;
        private TrackParams trackParams;
        private String unShowLabelUtParams;

        @Generated
        public ItemLabelDataVO() {
        }

        @Generated
        public LabelData getLabelData() {
            return this.labelData;
        }

        @Generated
        public String getServiceUtParams() {
            return this.serviceUtParams;
        }

        @Generated
        public TrackParams getTrackParams() {
            return this.trackParams;
        }

        @Generated
        public String getUnShowLabelUtParams() {
            return this.unShowLabelUtParams;
        }

        @Generated
        public void setLabelData(LabelData labelData) {
            this.labelData = labelData;
        }

        @Generated
        public void setServiceUtParams(String serviceUtParams) {
            this.serviceUtParams = serviceUtParams;
        }

        @Generated
        public void setTrackParams(TrackParams trackParams) {
            this.trackParams = trackParams;
        }

        @Generated
        public void setUnShowLabelUtParams(String unShowLabelUtParams) {
            this.unShowLabelUtParams = unShowLabelUtParams;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof ItemLabelDataVO)) {
                return false;
            }
            ItemLabelDataVO other = (ItemLabelDataVO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            LabelData this$labelData = this.getLabelData();
            LabelData other$labelData = other.getLabelData();
            if (this$labelData == null ? other$labelData != null : !((Object)this$labelData).equals(other$labelData)) {
                return false;
            }
            String this$serviceUtParams = this.getServiceUtParams();
            String other$serviceUtParams = other.getServiceUtParams();
            if (this$serviceUtParams == null ? other$serviceUtParams != null : !this$serviceUtParams.equals(other$serviceUtParams)) {
                return false;
            }
            TrackParams this$trackParams = this.getTrackParams();
            TrackParams other$trackParams = other.getTrackParams();
            if (this$trackParams == null ? other$trackParams != null : !((Object)this$trackParams).equals(other$trackParams)) {
                return false;
            }
            String this$unShowLabelUtParams = this.getUnShowLabelUtParams();
            String other$unShowLabelUtParams = other.getUnShowLabelUtParams();
            return !(this$unShowLabelUtParams == null ? other$unShowLabelUtParams != null : !this$unShowLabelUtParams.equals(other$unShowLabelUtParams));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof ItemLabelDataVO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            LabelData $labelData = this.getLabelData();
            result = result * 59 + ($labelData == null ? 43 : ((Object)$labelData).hashCode());
            String $serviceUtParams = this.getServiceUtParams();
            result = result * 59 + ($serviceUtParams == null ? 43 : $serviceUtParams.hashCode());
            TrackParams $trackParams = this.getTrackParams();
            result = result * 59 + ($trackParams == null ? 43 : ((Object)$trackParams).hashCode());
            String $unShowLabelUtParams = this.getUnShowLabelUtParams();
            result = result * 59 + ($unShowLabelUtParams == null ? 43 : $unShowLabelUtParams.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.ItemLabelDataVO(labelData=" + String.valueOf(this.getLabelData()) + ", serviceUtParams=" + this.getServiceUtParams() + ", trackParams=" + String.valueOf(this.getTrackParams()) + ", unShowLabelUtParams=" + this.getUnShowLabelUtParams() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class TrackParams {
        private String isShopUser;
        private String XyhBucketInfo;
        private String XyhBucketId;
        private String labelBucketId;
        private String serviceUtParams;
        private String couponUsageType;

        @Generated
        public TrackParams() {
        }

        @Generated
        public String getIsShopUser() {
            return this.isShopUser;
        }

        @Generated
        public String getXyhBucketInfo() {
            return this.XyhBucketInfo;
        }

        @Generated
        public String getXyhBucketId() {
            return this.XyhBucketId;
        }

        @Generated
        public String getLabelBucketId() {
            return this.labelBucketId;
        }

        @Generated
        public String getServiceUtParams() {
            return this.serviceUtParams;
        }

        @Generated
        public String getCouponUsageType() {
            return this.couponUsageType;
        }

        @Generated
        public void setIsShopUser(String isShopUser) {
            this.isShopUser = isShopUser;
        }

        @Generated
        public void setXyhBucketInfo(String XyhBucketInfo) {
            this.XyhBucketInfo = XyhBucketInfo;
        }

        @Generated
        public void setXyhBucketId(String XyhBucketId) {
            this.XyhBucketId = XyhBucketId;
        }

        @Generated
        public void setLabelBucketId(String labelBucketId) {
            this.labelBucketId = labelBucketId;
        }

        @Generated
        public void setServiceUtParams(String serviceUtParams) {
            this.serviceUtParams = serviceUtParams;
        }

        @Generated
        public void setCouponUsageType(String couponUsageType) {
            this.couponUsageType = couponUsageType;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TrackParams)) {
                return false;
            }
            TrackParams other = (TrackParams)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$isShopUser = this.getIsShopUser();
            String other$isShopUser = other.getIsShopUser();
            if (this$isShopUser == null ? other$isShopUser != null : !this$isShopUser.equals(other$isShopUser)) {
                return false;
            }
            String this$XyhBucketInfo = this.getXyhBucketInfo();
            String other$XyhBucketInfo = other.getXyhBucketInfo();
            if (this$XyhBucketInfo == null ? other$XyhBucketInfo != null : !this$XyhBucketInfo.equals(other$XyhBucketInfo)) {
                return false;
            }
            String this$XyhBucketId = this.getXyhBucketId();
            String other$XyhBucketId = other.getXyhBucketId();
            if (this$XyhBucketId == null ? other$XyhBucketId != null : !this$XyhBucketId.equals(other$XyhBucketId)) {
                return false;
            }
            String this$labelBucketId = this.getLabelBucketId();
            String other$labelBucketId = other.getLabelBucketId();
            if (this$labelBucketId == null ? other$labelBucketId != null : !this$labelBucketId.equals(other$labelBucketId)) {
                return false;
            }
            String this$serviceUtParams = this.getServiceUtParams();
            String other$serviceUtParams = other.getServiceUtParams();
            if (this$serviceUtParams == null ? other$serviceUtParams != null : !this$serviceUtParams.equals(other$serviceUtParams)) {
                return false;
            }
            String this$couponUsageType = this.getCouponUsageType();
            String other$couponUsageType = other.getCouponUsageType();
            return !(this$couponUsageType == null ? other$couponUsageType != null : !this$couponUsageType.equals(other$couponUsageType));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TrackParams;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $isShopUser = this.getIsShopUser();
            result = result * 59 + ($isShopUser == null ? 43 : $isShopUser.hashCode());
            String $XyhBucketInfo = this.getXyhBucketInfo();
            result = result * 59 + ($XyhBucketInfo == null ? 43 : $XyhBucketInfo.hashCode());
            String $XyhBucketId = this.getXyhBucketId();
            result = result * 59 + ($XyhBucketId == null ? 43 : $XyhBucketId.hashCode());
            String $labelBucketId = this.getLabelBucketId();
            result = result * 59 + ($labelBucketId == null ? 43 : $labelBucketId.hashCode());
            String $serviceUtParams = this.getServiceUtParams();
            result = result * 59 + ($serviceUtParams == null ? 43 : $serviceUtParams.hashCode());
            String $couponUsageType = this.getCouponUsageType();
            result = result * 59 + ($couponUsageType == null ? 43 : $couponUsageType.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.TrackParams(isShopUser=" + this.getIsShopUser() + ", XyhBucketInfo=" + this.getXyhBucketInfo() + ", XyhBucketId=" + this.getXyhBucketId() + ", labelBucketId=" + this.getLabelBucketId() + ", serviceUtParams=" + this.getServiceUtParams() + ", couponUsageType=" + this.getCouponUsageType() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class UtParams {
        private String arg1;
        private Map<String, String> args;

        @Generated
        public UtParams() {
        }

        @Generated
        public String getArg1() {
            return this.arg1;
        }

        @Generated
        public Map<String, String> getArgs() {
            return this.args;
        }

        @Generated
        public void setArg1(String arg1) {
            this.arg1 = arg1;
        }

        @Generated
        public void setArgs(Map<String, String> args) {
            this.args = args;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof UtParams)) {
                return false;
            }
            UtParams other = (UtParams)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$arg1 = this.getArg1();
            String other$arg1 = other.getArg1();
            if (this$arg1 == null ? other$arg1 != null : !this$arg1.equals(other$arg1)) {
                return false;
            }
            Map<String, String> this$args = this.getArgs();
            Map<String, String> other$args = other.getArgs();
            return !(this$args == null ? other$args != null : !((Object)this$args).equals(other$args));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof UtParams;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $arg1 = this.getArg1();
            result = result * 59 + ($arg1 == null ? 43 : $arg1.hashCode());
            Map<String, String> $args = this.getArgs();
            result = result * 59 + ($args == null ? 43 : ((Object)$args).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.UtParams(arg1=" + this.getArg1() + ", args=" + String.valueOf(this.getArgs()) + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class TagConfig {
        private String mutualLabelBizGroup;

        @Generated
        public TagConfig() {
        }

        @Generated
        public String getMutualLabelBizGroup() {
            return this.mutualLabelBizGroup;
        }

        @Generated
        public void setMutualLabelBizGroup(String mutualLabelBizGroup) {
            this.mutualLabelBizGroup = mutualLabelBizGroup;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TagConfig)) {
                return false;
            }
            TagConfig other = (TagConfig)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$mutualLabelBizGroup = this.getMutualLabelBizGroup();
            String other$mutualLabelBizGroup = other.getMutualLabelBizGroup();
            return !(this$mutualLabelBizGroup == null ? other$mutualLabelBizGroup != null : !this$mutualLabelBizGroup.equals(other$mutualLabelBizGroup));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TagConfig;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $mutualLabelBizGroup = this.getMutualLabelBizGroup();
            result = result * 59 + ($mutualLabelBizGroup == null ? 43 : $mutualLabelBizGroup.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.TagConfig(mutualLabelBizGroup=" + this.getMutualLabelBizGroup() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class TagImage {
        private String url;
        private String width;
        private String height;
        private String marginLeft;
        private String marginRight;

        @Generated
        public TagImage() {
        }

        @Generated
        public String getUrl() {
            return this.url;
        }

        @Generated
        public String getWidth() {
            return this.width;
        }

        @Generated
        public String getHeight() {
            return this.height;
        }

        @Generated
        public String getMarginLeft() {
            return this.marginLeft;
        }

        @Generated
        public String getMarginRight() {
            return this.marginRight;
        }

        @Generated
        public void setUrl(String url) {
            this.url = url;
        }

        @Generated
        public void setWidth(String width) {
            this.width = width;
        }

        @Generated
        public void setHeight(String height) {
            this.height = height;
        }

        @Generated
        public void setMarginLeft(String marginLeft) {
            this.marginLeft = marginLeft;
        }

        @Generated
        public void setMarginRight(String marginRight) {
            this.marginRight = marginRight;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TagImage)) {
                return false;
            }
            TagImage other = (TagImage)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$url = this.getUrl();
            String other$url = other.getUrl();
            if (this$url == null ? other$url != null : !this$url.equals(other$url)) {
                return false;
            }
            String this$width = this.getWidth();
            String other$width = other.getWidth();
            if (this$width == null ? other$width != null : !this$width.equals(other$width)) {
                return false;
            }
            String this$height = this.getHeight();
            String other$height = other.getHeight();
            if (this$height == null ? other$height != null : !this$height.equals(other$height)) {
                return false;
            }
            String this$marginLeft = this.getMarginLeft();
            String other$marginLeft = other.getMarginLeft();
            if (this$marginLeft == null ? other$marginLeft != null : !this$marginLeft.equals(other$marginLeft)) {
                return false;
            }
            String this$marginRight = this.getMarginRight();
            String other$marginRight = other.getMarginRight();
            return !(this$marginRight == null ? other$marginRight != null : !this$marginRight.equals(other$marginRight));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TagImage;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $url = this.getUrl();
            result = result * 59 + ($url == null ? 43 : $url.hashCode());
            String $width = this.getWidth();
            result = result * 59 + ($width == null ? 43 : $width.hashCode());
            String $height = this.getHeight();
            result = result * 59 + ($height == null ? 43 : $height.hashCode());
            String $marginLeft = this.getMarginLeft();
            result = result * 59 + ($marginLeft == null ? 43 : $marginLeft.hashCode());
            String $marginRight = this.getMarginRight();
            result = result * 59 + ($marginRight == null ? 43 : $marginRight.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.TagImage(url=" + this.getUrl() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", marginLeft=" + this.getMarginLeft() + ", marginRight=" + this.getMarginRight() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class TagData {
        private String labelId;
        private String type;
        private String content;
        private String color;
        private String size;
        private String lineHeight;
        private String marginLeft;
        private String marginRight;
        private String bold;
        private String isStrikeThrough;
        private String borderColor;
        private String borderRadius;
        private String gradientDirection;
        private String gradientType;
        private List<String> gradientColors;
        private TagImage leftImage;
        private TagImage rightImage;
        private String height;

        @Generated
        public TagData() {
        }

        @Generated
        public String getLabelId() {
            return this.labelId;
        }

        @Generated
        public String getType() {
            return this.type;
        }

        @Generated
        public String getContent() {
            return this.content;
        }

        @Generated
        public String getColor() {
            return this.color;
        }

        @Generated
        public String getSize() {
            return this.size;
        }

        @Generated
        public String getLineHeight() {
            return this.lineHeight;
        }

        @Generated
        public String getMarginLeft() {
            return this.marginLeft;
        }

        @Generated
        public String getMarginRight() {
            return this.marginRight;
        }

        @Generated
        public String getBold() {
            return this.bold;
        }

        @Generated
        public String getIsStrikeThrough() {
            return this.isStrikeThrough;
        }

        @Generated
        public String getBorderColor() {
            return this.borderColor;
        }

        @Generated
        public String getBorderRadius() {
            return this.borderRadius;
        }

        @Generated
        public String getGradientDirection() {
            return this.gradientDirection;
        }

        @Generated
        public String getGradientType() {
            return this.gradientType;
        }

        @Generated
        public List<String> getGradientColors() {
            return this.gradientColors;
        }

        @Generated
        public TagImage getLeftImage() {
            return this.leftImage;
        }

        @Generated
        public TagImage getRightImage() {
            return this.rightImage;
        }

        @Generated
        public String getHeight() {
            return this.height;
        }

        @Generated
        public void setLabelId(String labelId) {
            this.labelId = labelId;
        }

        @Generated
        public void setType(String type) {
            this.type = type;
        }

        @Generated
        public void setContent(String content) {
            this.content = content;
        }

        @Generated
        public void setColor(String color) {
            this.color = color;
        }

        @Generated
        public void setSize(String size) {
            this.size = size;
        }

        @Generated
        public void setLineHeight(String lineHeight) {
            this.lineHeight = lineHeight;
        }

        @Generated
        public void setMarginLeft(String marginLeft) {
            this.marginLeft = marginLeft;
        }

        @Generated
        public void setMarginRight(String marginRight) {
            this.marginRight = marginRight;
        }

        @Generated
        public void setBold(String bold) {
            this.bold = bold;
        }

        @Generated
        public void setIsStrikeThrough(String isStrikeThrough) {
            this.isStrikeThrough = isStrikeThrough;
        }

        @Generated
        public void setBorderColor(String borderColor) {
            this.borderColor = borderColor;
        }

        @Generated
        public void setBorderRadius(String borderRadius) {
            this.borderRadius = borderRadius;
        }

        @Generated
        public void setGradientDirection(String gradientDirection) {
            this.gradientDirection = gradientDirection;
        }

        @Generated
        public void setGradientType(String gradientType) {
            this.gradientType = gradientType;
        }

        @Generated
        public void setGradientColors(List<String> gradientColors) {
            this.gradientColors = gradientColors;
        }

        @Generated
        public void setLeftImage(TagImage leftImage) {
            this.leftImage = leftImage;
        }

        @Generated
        public void setRightImage(TagImage rightImage) {
            this.rightImage = rightImage;
        }

        @Generated
        public void setHeight(String height) {
            this.height = height;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TagData)) {
                return false;
            }
            TagData other = (TagData)o;
            if (!other.canEqual(this)) {
                return false;
            }
            String this$labelId = this.getLabelId();
            String other$labelId = other.getLabelId();
            if (this$labelId == null ? other$labelId != null : !this$labelId.equals(other$labelId)) {
                return false;
            }
            String this$type = this.getType();
            String other$type = other.getType();
            if (this$type == null ? other$type != null : !this$type.equals(other$type)) {
                return false;
            }
            String this$content = this.getContent();
            String other$content = other.getContent();
            if (this$content == null ? other$content != null : !this$content.equals(other$content)) {
                return false;
            }
            String this$color = this.getColor();
            String other$color = other.getColor();
            if (this$color == null ? other$color != null : !this$color.equals(other$color)) {
                return false;
            }
            String this$size = this.getSize();
            String other$size = other.getSize();
            if (this$size == null ? other$size != null : !this$size.equals(other$size)) {
                return false;
            }
            String this$lineHeight = this.getLineHeight();
            String other$lineHeight = other.getLineHeight();
            if (this$lineHeight == null ? other$lineHeight != null : !this$lineHeight.equals(other$lineHeight)) {
                return false;
            }
            String this$marginLeft = this.getMarginLeft();
            String other$marginLeft = other.getMarginLeft();
            if (this$marginLeft == null ? other$marginLeft != null : !this$marginLeft.equals(other$marginLeft)) {
                return false;
            }
            String this$marginRight = this.getMarginRight();
            String other$marginRight = other.getMarginRight();
            if (this$marginRight == null ? other$marginRight != null : !this$marginRight.equals(other$marginRight)) {
                return false;
            }
            String this$bold = this.getBold();
            String other$bold = other.getBold();
            if (this$bold == null ? other$bold != null : !this$bold.equals(other$bold)) {
                return false;
            }
            String this$isStrikeThrough = this.getIsStrikeThrough();
            String other$isStrikeThrough = other.getIsStrikeThrough();
            if (this$isStrikeThrough == null ? other$isStrikeThrough != null : !this$isStrikeThrough.equals(other$isStrikeThrough)) {
                return false;
            }
            String this$borderColor = this.getBorderColor();
            String other$borderColor = other.getBorderColor();
            if (this$borderColor == null ? other$borderColor != null : !this$borderColor.equals(other$borderColor)) {
                return false;
            }
            String this$borderRadius = this.getBorderRadius();
            String other$borderRadius = other.getBorderRadius();
            if (this$borderRadius == null ? other$borderRadius != null : !this$borderRadius.equals(other$borderRadius)) {
                return false;
            }
            String this$gradientDirection = this.getGradientDirection();
            String other$gradientDirection = other.getGradientDirection();
            if (this$gradientDirection == null ? other$gradientDirection != null : !this$gradientDirection.equals(other$gradientDirection)) {
                return false;
            }
            String this$gradientType = this.getGradientType();
            String other$gradientType = other.getGradientType();
            if (this$gradientType == null ? other$gradientType != null : !this$gradientType.equals(other$gradientType)) {
                return false;
            }
            List<String> this$gradientColors = this.getGradientColors();
            List<String> other$gradientColors = other.getGradientColors();
            if (this$gradientColors == null ? other$gradientColors != null : !((Object)this$gradientColors).equals(other$gradientColors)) {
                return false;
            }
            TagImage this$leftImage = this.getLeftImage();
            TagImage other$leftImage = other.getLeftImage();
            if (this$leftImage == null ? other$leftImage != null : !((Object)this$leftImage).equals(other$leftImage)) {
                return false;
            }
            TagImage this$rightImage = this.getRightImage();
            TagImage other$rightImage = other.getRightImage();
            if (this$rightImage == null ? other$rightImage != null : !((Object)this$rightImage).equals(other$rightImage)) {
                return false;
            }
            String this$height = this.getHeight();
            String other$height = other.getHeight();
            return !(this$height == null ? other$height != null : !this$height.equals(other$height));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TagData;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            String $labelId = this.getLabelId();
            result = result * 59 + ($labelId == null ? 43 : $labelId.hashCode());
            String $type = this.getType();
            result = result * 59 + ($type == null ? 43 : $type.hashCode());
            String $content = this.getContent();
            result = result * 59 + ($content == null ? 43 : $content.hashCode());
            String $color = this.getColor();
            result = result * 59 + ($color == null ? 43 : $color.hashCode());
            String $size = this.getSize();
            result = result * 59 + ($size == null ? 43 : $size.hashCode());
            String $lineHeight = this.getLineHeight();
            result = result * 59 + ($lineHeight == null ? 43 : $lineHeight.hashCode());
            String $marginLeft = this.getMarginLeft();
            result = result * 59 + ($marginLeft == null ? 43 : $marginLeft.hashCode());
            String $marginRight = this.getMarginRight();
            result = result * 59 + ($marginRight == null ? 43 : $marginRight.hashCode());
            String $bold = this.getBold();
            result = result * 59 + ($bold == null ? 43 : $bold.hashCode());
            String $isStrikeThrough = this.getIsStrikeThrough();
            result = result * 59 + ($isStrikeThrough == null ? 43 : $isStrikeThrough.hashCode());
            String $borderColor = this.getBorderColor();
            result = result * 59 + ($borderColor == null ? 43 : $borderColor.hashCode());
            String $borderRadius = this.getBorderRadius();
            result = result * 59 + ($borderRadius == null ? 43 : $borderRadius.hashCode());
            String $gradientDirection = this.getGradientDirection();
            result = result * 59 + ($gradientDirection == null ? 43 : $gradientDirection.hashCode());
            String $gradientType = this.getGradientType();
            result = result * 59 + ($gradientType == null ? 43 : $gradientType.hashCode());
            List<String> $gradientColors = this.getGradientColors();
            result = result * 59 + ($gradientColors == null ? 43 : ((Object)$gradientColors).hashCode());
            TagImage $leftImage = this.getLeftImage();
            result = result * 59 + ($leftImage == null ? 43 : ((Object)$leftImage).hashCode());
            TagImage $rightImage = this.getRightImage();
            result = result * 59 + ($rightImage == null ? 43 : ((Object)$rightImage).hashCode());
            String $height = this.getHeight();
            result = result * 59 + ($height == null ? 43 : $height.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.TagData(labelId=" + this.getLabelId() + ", type=" + this.getType() + ", content=" + this.getContent() + ", color=" + this.getColor() + ", size=" + this.getSize() + ", lineHeight=" + this.getLineHeight() + ", marginLeft=" + this.getMarginLeft() + ", marginRight=" + this.getMarginRight() + ", bold=" + this.getBold() + ", isStrikeThrough=" + this.getIsStrikeThrough() + ", borderColor=" + this.getBorderColor() + ", borderRadius=" + this.getBorderRadius() + ", gradientDirection=" + this.getGradientDirection() + ", gradientType=" + this.getGradientType() + ", gradientColors=" + String.valueOf(this.getGradientColors()) + ", leftImage=" + String.valueOf(this.getLeftImage()) + ", rightImage=" + String.valueOf(this.getRightImage()) + ", height=" + this.getHeight() + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class Tag {
        private TagData data;
        private UtParams utParams;

        @Generated
        public Tag() {
        }

        @Generated
        public TagData getData() {
            return this.data;
        }

        @Generated
        public UtParams getUtParams() {
            return this.utParams;
        }

        @Generated
        public void setData(TagData data) {
            this.data = data;
        }

        @Generated
        public void setUtParams(UtParams utParams) {
            this.utParams = utParams;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof Tag)) {
                return false;
            }
            Tag other = (Tag)o;
            if (!other.canEqual(this)) {
                return false;
            }
            TagData this$data = this.getData();
            TagData other$data = other.getData();
            if (this$data == null ? other$data != null : !((Object)this$data).equals(other$data)) {
                return false;
            }
            UtParams this$utParams = this.getUtParams();
            UtParams other$utParams = other.getUtParams();
            return !(this$utParams == null ? other$utParams != null : !((Object)this$utParams).equals(other$utParams));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof Tag;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            TagData $data = this.getData();
            result = result * 59 + ($data == null ? 43 : ((Object)$data).hashCode());
            UtParams $utParams = this.getUtParams();
            result = result * 59 + ($utParams == null ? 43 : ((Object)$utParams).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.Tag(data=" + String.valueOf(this.getData()) + ", utParams=" + String.valueOf(this.getUtParams()) + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class TagGroup {
        private List<Tag> tagList;
        private TagConfig config;

        @Generated
        public TagGroup() {
        }

        @Generated
        public List<Tag> getTagList() {
            return this.tagList;
        }

        @Generated
        public TagConfig getConfig() {
            return this.config;
        }

        @Generated
        public void setTagList(List<Tag> tagList) {
            this.tagList = tagList;
        }

        @Generated
        public void setConfig(TagConfig config) {
            this.config = config;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TagGroup)) {
                return false;
            }
            TagGroup other = (TagGroup)o;
            if (!other.canEqual(this)) {
                return false;
            }
            List<Tag> this$tagList = this.getTagList();
            List<Tag> other$tagList = other.getTagList();
            if (this$tagList == null ? other$tagList != null : !((Object)this$tagList).equals(other$tagList)) {
                return false;
            }
            TagConfig this$config = this.getConfig();
            TagConfig other$config = other.getConfig();
            return !(this$config == null ? other$config != null : !((Object)this$config).equals(other$config));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TagGroup;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            List<Tag> $tagList = this.getTagList();
            result = result * 59 + ($tagList == null ? 43 : ((Object)$tagList).hashCode());
            TagConfig $config = this.getConfig();
            result = result * 59 + ($config == null ? 43 : ((Object)$config).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.TagGroup(tagList=" + String.valueOf(this.getTagList()) + ", config=" + String.valueOf(this.getConfig()) + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class LabelData {
        private TagGroup r2;
        private TagGroup r3;
        private TagGroup r4;

        @Generated
        public LabelData() {
        }

        @Generated
        public TagGroup getR2() {
            return this.r2;
        }

        @Generated
        public TagGroup getR3() {
            return this.r3;
        }

        @Generated
        public TagGroup getR4() {
            return this.r4;
        }

        @Generated
        public void setR2(TagGroup r2) {
            this.r2 = r2;
        }

        @Generated
        public void setR3(TagGroup r3) {
            this.r3 = r3;
        }

        @Generated
        public void setR4(TagGroup r4) {
            this.r4 = r4;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof LabelData)) {
                return false;
            }
            LabelData other = (LabelData)o;
            if (!other.canEqual(this)) {
                return false;
            }
            TagGroup this$r2 = this.getR2();
            TagGroup other$r2 = other.getR2();
            if (this$r2 == null ? other$r2 != null : !((Object)this$r2).equals(other$r2)) {
                return false;
            }
            TagGroup this$r3 = this.getR3();
            TagGroup other$r3 = other.getR3();
            if (this$r3 == null ? other$r3 != null : !((Object)this$r3).equals(other$r3)) {
                return false;
            }
            TagGroup this$r4 = this.getR4();
            TagGroup other$r4 = other.getR4();
            return !(this$r4 == null ? other$r4 != null : !((Object)this$r4).equals(other$r4));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof LabelData;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            TagGroup $r2 = this.getR2();
            result = result * 59 + ($r2 == null ? 43 : ((Object)$r2).hashCode());
            TagGroup $r3 = this.getR3();
            result = result * 59 + ($r3 == null ? 43 : ((Object)$r3).hashCode());
            TagGroup $r4 = this.getR4();
            result = result * 59 + ($r4 == null ? 43 : ((Object)$r4).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "ItemDTO.LabelData(r2=" + String.valueOf(this.getR2()) + ", r3=" + String.valueOf(this.getR3()) + ", r4=" + String.valueOf(this.getR4()) + ")";
        }
    }
}

