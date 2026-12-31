/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class BatchWebSocketStatusDTO {
    private Long xianyuAccountId;
    private String accountNote;
    private String unb;
    private Integer accountStatus;
    private Integer autoConnect;
    private Boolean connected;
    private Integer cookieStatus;
    private Boolean hasWebsocketToken;
    private Long tokenExpireTime;
    private String riskLevel;
    private String riskReason;
    private Boolean autoDeliveryOn;
    private Boolean autoReplyOn;

    @Generated
    public BatchWebSocketStatusDTO() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getAccountNote() {
        return this.accountNote;
    }

    @Generated
    public String getUnb() {
        return this.unb;
    }

    @Generated
    public Integer getAccountStatus() {
        return this.accountStatus;
    }

    @Generated
    public Integer getAutoConnect() {
        return this.autoConnect;
    }

    @Generated
    public Boolean getConnected() {
        return this.connected;
    }

    @Generated
    public Integer getCookieStatus() {
        return this.cookieStatus;
    }

    @Generated
    public Boolean getHasWebsocketToken() {
        return this.hasWebsocketToken;
    }

    @Generated
    public Long getTokenExpireTime() {
        return this.tokenExpireTime;
    }

    @Generated
    public String getRiskLevel() {
        return this.riskLevel;
    }

    @Generated
    public String getRiskReason() {
        return this.riskReason;
    }

    @Generated
    public Boolean getAutoDeliveryOn() {
        return this.autoDeliveryOn;
    }

    @Generated
    public Boolean getAutoReplyOn() {
        return this.autoReplyOn;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setAccountNote(String accountNote) {
        this.accountNote = accountNote;
    }

    @Generated
    public void setUnb(String unb) {
        this.unb = unb;
    }

    @Generated
    public void setAccountStatus(Integer accountStatus) {
        this.accountStatus = accountStatus;
    }

    @Generated
    public void setAutoConnect(Integer autoConnect) {
        this.autoConnect = autoConnect;
    }

    @Generated
    public void setConnected(Boolean connected) {
        this.connected = connected;
    }

    @Generated
    public void setCookieStatus(Integer cookieStatus) {
        this.cookieStatus = cookieStatus;
    }

    @Generated
    public void setHasWebsocketToken(Boolean hasWebsocketToken) {
        this.hasWebsocketToken = hasWebsocketToken;
    }

    @Generated
    public void setTokenExpireTime(Long tokenExpireTime) {
        this.tokenExpireTime = tokenExpireTime;
    }

    @Generated
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    @Generated
    public void setRiskReason(String riskReason) {
        this.riskReason = riskReason;
    }

    @Generated
    public void setAutoDeliveryOn(Boolean autoDeliveryOn) {
        this.autoDeliveryOn = autoDeliveryOn;
    }

    @Generated
    public void setAutoReplyOn(Boolean autoReplyOn) {
        this.autoReplyOn = autoReplyOn;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BatchWebSocketStatusDTO)) {
            return false;
        }
        BatchWebSocketStatusDTO other = (BatchWebSocketStatusDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$accountStatus = this.getAccountStatus();
        Integer other$accountStatus = other.getAccountStatus();
        if (this$accountStatus == null ? other$accountStatus != null : !((Object)this$accountStatus).equals(other$accountStatus)) {
            return false;
        }
        Integer this$autoConnect = this.getAutoConnect();
        Integer other$autoConnect = other.getAutoConnect();
        if (this$autoConnect == null ? other$autoConnect != null : !((Object)this$autoConnect).equals(other$autoConnect)) {
            return false;
        }
        Boolean this$connected = this.getConnected();
        Boolean other$connected = other.getConnected();
        if (this$connected == null ? other$connected != null : !((Object)this$connected).equals(other$connected)) {
            return false;
        }
        Integer this$cookieStatus = this.getCookieStatus();
        Integer other$cookieStatus = other.getCookieStatus();
        if (this$cookieStatus == null ? other$cookieStatus != null : !((Object)this$cookieStatus).equals(other$cookieStatus)) {
            return false;
        }
        Boolean this$hasWebsocketToken = this.getHasWebsocketToken();
        Boolean other$hasWebsocketToken = other.getHasWebsocketToken();
        if (this$hasWebsocketToken == null ? other$hasWebsocketToken != null : !((Object)this$hasWebsocketToken).equals(other$hasWebsocketToken)) {
            return false;
        }
        Long this$tokenExpireTime = this.getTokenExpireTime();
        Long other$tokenExpireTime = other.getTokenExpireTime();
        if (this$tokenExpireTime == null ? other$tokenExpireTime != null : !((Object)this$tokenExpireTime).equals(other$tokenExpireTime)) {
            return false;
        }
        Boolean this$autoDeliveryOn = this.getAutoDeliveryOn();
        Boolean other$autoDeliveryOn = other.getAutoDeliveryOn();
        if (this$autoDeliveryOn == null ? other$autoDeliveryOn != null : !((Object)this$autoDeliveryOn).equals(other$autoDeliveryOn)) {
            return false;
        }
        Boolean this$autoReplyOn = this.getAutoReplyOn();
        Boolean other$autoReplyOn = other.getAutoReplyOn();
        if (this$autoReplyOn == null ? other$autoReplyOn != null : !((Object)this$autoReplyOn).equals(other$autoReplyOn)) {
            return false;
        }
        String this$accountNote = this.getAccountNote();
        String other$accountNote = other.getAccountNote();
        if (this$accountNote == null ? other$accountNote != null : !this$accountNote.equals(other$accountNote)) {
            return false;
        }
        String this$unb = this.getUnb();
        String other$unb = other.getUnb();
        if (this$unb == null ? other$unb != null : !this$unb.equals(other$unb)) {
            return false;
        }
        String this$riskLevel = this.getRiskLevel();
        String other$riskLevel = other.getRiskLevel();
        if (this$riskLevel == null ? other$riskLevel != null : !this$riskLevel.equals(other$riskLevel)) {
            return false;
        }
        String this$riskReason = this.getRiskReason();
        String other$riskReason = other.getRiskReason();
        return !(this$riskReason == null ? other$riskReason != null : !this$riskReason.equals(other$riskReason));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BatchWebSocketStatusDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $accountStatus = this.getAccountStatus();
        result = result * 59 + ($accountStatus == null ? 43 : ((Object)$accountStatus).hashCode());
        Integer $autoConnect = this.getAutoConnect();
        result = result * 59 + ($autoConnect == null ? 43 : ((Object)$autoConnect).hashCode());
        Boolean $connected = this.getConnected();
        result = result * 59 + ($connected == null ? 43 : ((Object)$connected).hashCode());
        Integer $cookieStatus = this.getCookieStatus();
        result = result * 59 + ($cookieStatus == null ? 43 : ((Object)$cookieStatus).hashCode());
        Boolean $hasWebsocketToken = this.getHasWebsocketToken();
        result = result * 59 + ($hasWebsocketToken == null ? 43 : ((Object)$hasWebsocketToken).hashCode());
        Long $tokenExpireTime = this.getTokenExpireTime();
        result = result * 59 + ($tokenExpireTime == null ? 43 : ((Object)$tokenExpireTime).hashCode());
        Boolean $autoDeliveryOn = this.getAutoDeliveryOn();
        result = result * 59 + ($autoDeliveryOn == null ? 43 : ((Object)$autoDeliveryOn).hashCode());
        Boolean $autoReplyOn = this.getAutoReplyOn();
        result = result * 59 + ($autoReplyOn == null ? 43 : ((Object)$autoReplyOn).hashCode());
        String $accountNote = this.getAccountNote();
        result = result * 59 + ($accountNote == null ? 43 : $accountNote.hashCode());
        String $unb = this.getUnb();
        result = result * 59 + ($unb == null ? 43 : $unb.hashCode());
        String $riskLevel = this.getRiskLevel();
        result = result * 59 + ($riskLevel == null ? 43 : $riskLevel.hashCode());
        String $riskReason = this.getRiskReason();
        result = result * 59 + ($riskReason == null ? 43 : $riskReason.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BatchWebSocketStatusDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", accountNote=" + this.getAccountNote() + ", unb=" + this.getUnb() + ", accountStatus=" + this.getAccountStatus() + ", autoConnect=" + this.getAutoConnect() + ", connected=" + this.getConnected() + ", cookieStatus=" + this.getCookieStatus() + ", hasWebsocketToken=" + this.getHasWebsocketToken() + ", tokenExpireTime=" + this.getTokenExpireTime() + ", riskLevel=" + this.getRiskLevel() + ", riskReason=" + this.getRiskReason() + ", autoDeliveryOn=" + this.getAutoDeliveryOn() + ", autoReplyOn=" + this.getAutoReplyOn() + ")";
    }
}

