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

@TableName(value="xianyu_operation_log")
public class XianyuOperationLog {
    @TableId(type=IdType.AUTO)
    private Long id;
    private Long xianyuAccountId;
    private String operationType;
    private String operationModule;
    private String operationDesc;
    private Integer operationStatus;
    private String targetType;
    private String targetId;
    private String requestParams;
    private String responseResult;
    private String errorMessage;
    private String ipAddress;
    private String userAgent;
    private Integer durationMs;
    private Long createTime;

    @Generated
    public XianyuOperationLog() {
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
    public String getOperationType() {
        return this.operationType;
    }

    @Generated
    public String getOperationModule() {
        return this.operationModule;
    }

    @Generated
    public String getOperationDesc() {
        return this.operationDesc;
    }

    @Generated
    public Integer getOperationStatus() {
        return this.operationStatus;
    }

    @Generated
    public String getTargetType() {
        return this.targetType;
    }

    @Generated
    public String getTargetId() {
        return this.targetId;
    }

    @Generated
    public String getRequestParams() {
        return this.requestParams;
    }

    @Generated
    public String getResponseResult() {
        return this.responseResult;
    }

    @Generated
    public String getErrorMessage() {
        return this.errorMessage;
    }

    @Generated
    public String getIpAddress() {
        return this.ipAddress;
    }

    @Generated
    public String getUserAgent() {
        return this.userAgent;
    }

    @Generated
    public Integer getDurationMs() {
        return this.durationMs;
    }

    @Generated
    public Long getCreateTime() {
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
    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    @Generated
    public void setOperationModule(String operationModule) {
        this.operationModule = operationModule;
    }

    @Generated
    public void setOperationDesc(String operationDesc) {
        this.operationDesc = operationDesc;
    }

    @Generated
    public void setOperationStatus(Integer operationStatus) {
        this.operationStatus = operationStatus;
    }

    @Generated
    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    @Generated
    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    @Generated
    public void setRequestParams(String requestParams) {
        this.requestParams = requestParams;
    }

    @Generated
    public void setResponseResult(String responseResult) {
        this.responseResult = responseResult;
    }

    @Generated
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Generated
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Generated
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    @Generated
    public void setDurationMs(Integer durationMs) {
        this.durationMs = durationMs;
    }

    @Generated
    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuOperationLog)) {
            return false;
        }
        XianyuOperationLog other = (XianyuOperationLog)o;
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
        Integer this$operationStatus = this.getOperationStatus();
        Integer other$operationStatus = other.getOperationStatus();
        if (this$operationStatus == null ? other$operationStatus != null : !((Object)this$operationStatus).equals(other$operationStatus)) {
            return false;
        }
        Integer this$durationMs = this.getDurationMs();
        Integer other$durationMs = other.getDurationMs();
        if (this$durationMs == null ? other$durationMs != null : !((Object)this$durationMs).equals(other$durationMs)) {
            return false;
        }
        Long this$createTime = this.getCreateTime();
        Long other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !((Object)this$createTime).equals(other$createTime)) {
            return false;
        }
        String this$operationType = this.getOperationType();
        String other$operationType = other.getOperationType();
        if (this$operationType == null ? other$operationType != null : !this$operationType.equals(other$operationType)) {
            return false;
        }
        String this$operationModule = this.getOperationModule();
        String other$operationModule = other.getOperationModule();
        if (this$operationModule == null ? other$operationModule != null : !this$operationModule.equals(other$operationModule)) {
            return false;
        }
        String this$operationDesc = this.getOperationDesc();
        String other$operationDesc = other.getOperationDesc();
        if (this$operationDesc == null ? other$operationDesc != null : !this$operationDesc.equals(other$operationDesc)) {
            return false;
        }
        String this$targetType = this.getTargetType();
        String other$targetType = other.getTargetType();
        if (this$targetType == null ? other$targetType != null : !this$targetType.equals(other$targetType)) {
            return false;
        }
        String this$targetId = this.getTargetId();
        String other$targetId = other.getTargetId();
        if (this$targetId == null ? other$targetId != null : !this$targetId.equals(other$targetId)) {
            return false;
        }
        String this$requestParams = this.getRequestParams();
        String other$requestParams = other.getRequestParams();
        if (this$requestParams == null ? other$requestParams != null : !this$requestParams.equals(other$requestParams)) {
            return false;
        }
        String this$responseResult = this.getResponseResult();
        String other$responseResult = other.getResponseResult();
        if (this$responseResult == null ? other$responseResult != null : !this$responseResult.equals(other$responseResult)) {
            return false;
        }
        String this$errorMessage = this.getErrorMessage();
        String other$errorMessage = other.getErrorMessage();
        if (this$errorMessage == null ? other$errorMessage != null : !this$errorMessage.equals(other$errorMessage)) {
            return false;
        }
        String this$ipAddress = this.getIpAddress();
        String other$ipAddress = other.getIpAddress();
        if (this$ipAddress == null ? other$ipAddress != null : !this$ipAddress.equals(other$ipAddress)) {
            return false;
        }
        String this$userAgent = this.getUserAgent();
        String other$userAgent = other.getUserAgent();
        return !(this$userAgent == null ? other$userAgent != null : !this$userAgent.equals(other$userAgent));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuOperationLog;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $operationStatus = this.getOperationStatus();
        result = result * 59 + ($operationStatus == null ? 43 : ((Object)$operationStatus).hashCode());
        Integer $durationMs = this.getDurationMs();
        result = result * 59 + ($durationMs == null ? 43 : ((Object)$durationMs).hashCode());
        Long $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : ((Object)$createTime).hashCode());
        String $operationType = this.getOperationType();
        result = result * 59 + ($operationType == null ? 43 : $operationType.hashCode());
        String $operationModule = this.getOperationModule();
        result = result * 59 + ($operationModule == null ? 43 : $operationModule.hashCode());
        String $operationDesc = this.getOperationDesc();
        result = result * 59 + ($operationDesc == null ? 43 : $operationDesc.hashCode());
        String $targetType = this.getTargetType();
        result = result * 59 + ($targetType == null ? 43 : $targetType.hashCode());
        String $targetId = this.getTargetId();
        result = result * 59 + ($targetId == null ? 43 : $targetId.hashCode());
        String $requestParams = this.getRequestParams();
        result = result * 59 + ($requestParams == null ? 43 : $requestParams.hashCode());
        String $responseResult = this.getResponseResult();
        result = result * 59 + ($responseResult == null ? 43 : $responseResult.hashCode());
        String $errorMessage = this.getErrorMessage();
        result = result * 59 + ($errorMessage == null ? 43 : $errorMessage.hashCode());
        String $ipAddress = this.getIpAddress();
        result = result * 59 + ($ipAddress == null ? 43 : $ipAddress.hashCode());
        String $userAgent = this.getUserAgent();
        result = result * 59 + ($userAgent == null ? 43 : $userAgent.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuOperationLog(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", operationType=" + this.getOperationType() + ", operationModule=" + this.getOperationModule() + ", operationDesc=" + this.getOperationDesc() + ", operationStatus=" + this.getOperationStatus() + ", targetType=" + this.getTargetType() + ", targetId=" + this.getTargetId() + ", requestParams=" + this.getRequestParams() + ", responseResult=" + this.getResponseResult() + ", errorMessage=" + this.getErrorMessage() + ", ipAddress=" + this.getIpAddress() + ", userAgent=" + this.getUserAgent() + ", durationMs=" + this.getDurationMs() + ", createTime=" + this.getCreateTime() + ")";
    }
}

