/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordDTO;
import java.util.List;
import lombok.Generated;

public class AutoDeliveryRecordRespDTO {
    private List<AutoDeliveryRecordDTO> records;
    private Long total;
    private Integer pageNum;
    private Integer pageSize;

    @Generated
    public AutoDeliveryRecordRespDTO() {
    }

    @Generated
    public List<AutoDeliveryRecordDTO> getRecords() {
        return this.records;
    }

    @Generated
    public Long getTotal() {
        return this.total;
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
    public void setRecords(List<AutoDeliveryRecordDTO> records) {
        this.records = records;
    }

    @Generated
    public void setTotal(Long total) {
        this.total = total;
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
        if (!(o instanceof AutoDeliveryRecordRespDTO)) {
            return false;
        }
        AutoDeliveryRecordRespDTO other = (AutoDeliveryRecordRespDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$total = this.getTotal();
        Long other$total = other.getTotal();
        if (this$total == null ? other$total != null : !((Object)this$total).equals(other$total)) {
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
        List<AutoDeliveryRecordDTO> this$records = this.getRecords();
        List<AutoDeliveryRecordDTO> other$records = other.getRecords();
        return !(this$records == null ? other$records != null : !((Object)this$records).equals(other$records));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AutoDeliveryRecordRespDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $total = this.getTotal();
        result = result * 59 + ($total == null ? 43 : ((Object)$total).hashCode());
        Integer $pageNum = this.getPageNum();
        result = result * 59 + ($pageNum == null ? 43 : ((Object)$pageNum).hashCode());
        Integer $pageSize = this.getPageSize();
        result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
        List<AutoDeliveryRecordDTO> $records = this.getRecords();
        result = result * 59 + ($records == null ? 43 : ((Object)$records).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AutoDeliveryRecordRespDTO(records=" + String.valueOf(this.getRecords()) + ", total=" + this.getTotal() + ", pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ")";
    }
}

