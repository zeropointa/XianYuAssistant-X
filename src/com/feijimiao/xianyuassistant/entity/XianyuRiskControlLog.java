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

@TableName(value="xianyu_risk_control_log")
public class XianyuRiskControlLog {
    @TableId(type=IdType.AUTO)
    private Long id;
    private Long xianyuAccountId;
    private String eventType;
    private String operation;
    private String riskCode;
    private String reason;
    private String createdTime;

    @Generated
    public XianyuRiskControlLog() {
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
    public String getEventType() {
        return this.eventType;
    }

    @Generated
    public String getOperation() {
        return this.operation;
    }

    @Generated
    public String getRiskCode() {
        return this.riskCode;
    }

    @Generated
    public String getReason() {
        return this.reason;
    }

    @Generated
    public String getCreatedTime() {
        return this.createdTime;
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
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    @Generated
    public void setOperation(String operation) {
        this.operation = operation;
    }

    @Generated
    public void setRiskCode(String riskCode) {
        this.riskCode = riskCode;
    }

    @Generated
    public void setReason(String reason) {
        this.reason = reason;
    }

    @Generated
    public void setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuRiskControlLog)) {
            return false;
        }
        XianyuRiskControlLog other = (XianyuRiskControlLog)o;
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
        String this$eventType = this.getEventType();
        String other$eventType = other.getEventType();
        if (this$eventType == null ? other$eventType != null : !this$eventType.equals(other$eventType)) {
            return false;
        }
        String this$operation = this.getOperation();
        String other$operation = other.getOperation();
        if (this$operation == null ? other$operation != null : !this$operation.equals(other$operation)) {
            return false;
        }
        String this$riskCode = this.getRiskCode();
        String other$riskCode = other.getRiskCode();
        if (this$riskCode == null ? other$riskCode != null : !this$riskCode.equals(other$riskCode)) {
            return false;
        }
        String this$reason = this.getReason();
        String other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) {
            return false;
        }
        String this$createdTime = this.getCreatedTime();
        String other$createdTime = other.getCreatedTime();
        return !(this$createdTime == null ? other$createdTime != null : !this$createdTime.equals(other$createdTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuRiskControlLog;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $eventType = this.getEventType();
        result = result * 59 + ($eventType == null ? 43 : $eventType.hashCode());
        String $operation = this.getOperation();
        result = result * 59 + ($operation == null ? 43 : $operation.hashCode());
        String $riskCode = this.getRiskCode();
        result = result * 59 + ($riskCode == null ? 43 : $riskCode.hashCode());
        String $reason = this.getReason();
        result = result * 59 + ($reason == null ? 43 : $reason.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuRiskControlLog(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", eventType=" + this.getEventType() + ", operation=" + this.getOperation() + ", riskCode=" + this.getRiskCode() + ", reason=" + this.getReason() + ", createdTime=" + this.getCreatedTime() + ")";
    }
}

