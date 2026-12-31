/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.annotation.IdType
 *  com.baomidou.mybatisplus.annotation.TableId
 *  com.baomidou.mybatisplus.annotation.TableName
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Generated;

@TableName(value="xianyu_goods")
public class XianyuGoodsInfo {
    @TableId(type=IdType.ASSIGN_ID)
    private Long id;
    private String xyGoodId;
    private String title;
    private String coverPic;
    private String infoPic;
    private String detailInfo;
    private String detailUrl;
    private Long xianyuAccountId;
    private String soldPrice;
    private Integer skuCount;
    private Integer status;
    private String createdTime;
    private String updatedTime;

    @Generated
    public XianyuGoodsInfo() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getXyGoodId() {
        return this.xyGoodId;
    }

    @Generated
    public String getTitle() {
        return this.title;
    }

    @Generated
    public String getCoverPic() {
        return this.coverPic;
    }

    @Generated
    public String getInfoPic() {
        return this.infoPic;
    }

    @Generated
    public String getDetailInfo() {
        return this.detailInfo;
    }

    @Generated
    public String getDetailUrl() {
        return this.detailUrl;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getSoldPrice() {
        return this.soldPrice;
    }

    @Generated
    public Integer getSkuCount() {
        return this.skuCount;
    }

    @Generated
    public Integer getStatus() {
        return this.status;
    }

    @Generated
    public String getCreatedTime() {
        return this.createdTime;
    }

    @Generated
    public String getUpdatedTime() {
        return this.updatedTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setXyGoodId(String xyGoodId) {
        this.xyGoodId = xyGoodId;
    }

    @Generated
    public void setTitle(String title) {
        this.title = title;
    }

    @Generated
    public void setCoverPic(String coverPic) {
        this.coverPic = coverPic;
    }

    @Generated
    public void setInfoPic(String infoPic) {
        this.infoPic = infoPic;
    }

    @Generated
    public void setDetailInfo(String detailInfo) {
        this.detailInfo = detailInfo;
    }

    @Generated
    public void setDetailUrl(String detailUrl) {
        this.detailUrl = detailUrl;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setSoldPrice(String soldPrice) {
        this.soldPrice = soldPrice;
    }

    @Generated
    public void setSkuCount(Integer skuCount) {
        this.skuCount = skuCount;
    }

    @Generated
    public void setStatus(Integer status) {
        this.status = status;
    }

    @Generated
    public void setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
    }

    @Generated
    public void setUpdatedTime(String updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuGoodsInfo)) {
            return false;
        }
        XianyuGoodsInfo other = (XianyuGoodsInfo)o;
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
        Integer this$skuCount = this.getSkuCount();
        Integer other$skuCount = other.getSkuCount();
        if (this$skuCount == null ? other$skuCount != null : !((Object)this$skuCount).equals(other$skuCount)) {
            return false;
        }
        Integer this$status = this.getStatus();
        Integer other$status = other.getStatus();
        if (this$status == null ? other$status != null : !((Object)this$status).equals(other$status)) {
            return false;
        }
        String this$xyGoodId = this.getXyGoodId();
        String other$xyGoodId = other.getXyGoodId();
        if (this$xyGoodId == null ? other$xyGoodId != null : !this$xyGoodId.equals(other$xyGoodId)) {
            return false;
        }
        String this$title = this.getTitle();
        String other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) {
            return false;
        }
        String this$coverPic = this.getCoverPic();
        String other$coverPic = other.getCoverPic();
        if (this$coverPic == null ? other$coverPic != null : !this$coverPic.equals(other$coverPic)) {
            return false;
        }
        String this$infoPic = this.getInfoPic();
        String other$infoPic = other.getInfoPic();
        if (this$infoPic == null ? other$infoPic != null : !this$infoPic.equals(other$infoPic)) {
            return false;
        }
        String this$detailInfo = this.getDetailInfo();
        String other$detailInfo = other.getDetailInfo();
        if (this$detailInfo == null ? other$detailInfo != null : !this$detailInfo.equals(other$detailInfo)) {
            return false;
        }
        String this$detailUrl = this.getDetailUrl();
        String other$detailUrl = other.getDetailUrl();
        if (this$detailUrl == null ? other$detailUrl != null : !this$detailUrl.equals(other$detailUrl)) {
            return false;
        }
        String this$soldPrice = this.getSoldPrice();
        String other$soldPrice = other.getSoldPrice();
        if (this$soldPrice == null ? other$soldPrice != null : !this$soldPrice.equals(other$soldPrice)) {
            return false;
        }
        String this$createdTime = this.getCreatedTime();
        String other$createdTime = other.getCreatedTime();
        if (this$createdTime == null ? other$createdTime != null : !this$createdTime.equals(other$createdTime)) {
            return false;
        }
        String this$updatedTime = this.getUpdatedTime();
        String other$updatedTime = other.getUpdatedTime();
        return !(this$updatedTime == null ? other$updatedTime != null : !this$updatedTime.equals(other$updatedTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuGoodsInfo;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $skuCount = this.getSkuCount();
        result = result * 59 + ($skuCount == null ? 43 : ((Object)$skuCount).hashCode());
        Integer $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : ((Object)$status).hashCode());
        String $xyGoodId = this.getXyGoodId();
        result = result * 59 + ($xyGoodId == null ? 43 : $xyGoodId.hashCode());
        String $title = this.getTitle();
        result = result * 59 + ($title == null ? 43 : $title.hashCode());
        String $coverPic = this.getCoverPic();
        result = result * 59 + ($coverPic == null ? 43 : $coverPic.hashCode());
        String $infoPic = this.getInfoPic();
        result = result * 59 + ($infoPic == null ? 43 : $infoPic.hashCode());
        String $detailInfo = this.getDetailInfo();
        result = result * 59 + ($detailInfo == null ? 43 : $detailInfo.hashCode());
        String $detailUrl = this.getDetailUrl();
        result = result * 59 + ($detailUrl == null ? 43 : $detailUrl.hashCode());
        String $soldPrice = this.getSoldPrice();
        result = result * 59 + ($soldPrice == null ? 43 : $soldPrice.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuGoodsInfo(id=" + this.getId() + ", xyGoodId=" + this.getXyGoodId() + ", title=" + this.getTitle() + ", coverPic=" + this.getCoverPic() + ", infoPic=" + this.getInfoPic() + ", detailInfo=" + this.getDetailInfo() + ", detailUrl=" + this.getDetailUrl() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", soldPrice=" + this.getSoldPrice() + ", skuCount=" + this.getSkuCount() + ", status=" + this.getStatus() + ", createdTime=" + this.getCreatedTime() + ", updatedTime=" + this.getUpdatedTime() + ")";
    }
}

