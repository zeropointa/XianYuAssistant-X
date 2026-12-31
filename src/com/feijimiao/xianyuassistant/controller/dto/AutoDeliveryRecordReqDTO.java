/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class AutoDeliveryRecordReqDTO {
    private Long xianyuAccountId;
    private String xyGoodsId;
    private String keyword;
    private Integer pageNum = 1;
    private Integer pageSize = 20;

    @Generated
    public AutoDeliveryRecordReqDTO() {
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
    public String getKeyword() {
        return this.keyword;
    }

    @Generated
    public Integer getPageNum() {
        return this.pageNum;
    }

    @Generated
    public Integer getPageSize() {
        return this.pageSize;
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
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    @Generated
    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    @Generated
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AutoDeliveryRecordReqDTO)) {
            return false;
        }
        AutoDeliveryRecordReqDTO other = (AutoDeliveryRecordReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$pageNum = this.getPageNum();
        Integer other$pageNum = other.getPageNum();
        if (this$pageNum == null ? other$pageNum != null : !((Object)this$pageNum).equals(other$pageNum)) {
            return false;
        }
        Integer this$pageSize = this.getPageSize();
        Integer other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !((Object)this$pageSize).equals(other$pageSize)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$keyword = this.getKeyword();
        String other$keyword = other.getKeyword();
        return !(this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AutoDeliveryRecordReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $pageNum = this.getPageNum();
        result = result * 59 + ($pageNum == null ? 43 : ((Object)$pageNum).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $keyword = this.getKeyword();
        result = result * 59 + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AutoDeliveryRecordReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", keyword=" + this.getKeyword() + ", pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ")";
    }
}

