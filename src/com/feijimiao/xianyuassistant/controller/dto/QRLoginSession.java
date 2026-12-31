/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import java.util.HashMap;
import java.util.Map;
import lombok.Generated;

public class QRLoginSession {
    private String sessionId;
    private String status;
    private String qrCodeUrl;
    private String qrContent;
    private Map<String, String> cookies = new HashMap<String, String>();
    private String unb;
    private long createdTime;
    private long expireTime = 300000L;
    private Map<String, String> params = new HashMap<String, String>();
    private String verificationUrl;
    private Long targetAccountId;
    private Long accountId;
    private String errorMessage;

    public QRLoginSession(String sessionId) {
        this.sessionId = sessionId;
        this.status = "waiting";
        this.createdTime = System.currentTimeMillis();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - this.createdTime > this.expireTime;
    }

    @Generated
    public String getSessionId() {
        return this.sessionId;
    }

    @Generated
    public String getStatus() {
        return this.status;
    }

    @Generated
    public String getQrCodeUrl() {
        return this.qrCodeUrl;
    }

    @Generated
    public String getQrContent() {
        return this.qrContent;
    }

    @Generated
    public Map<String, String> getCookies() {
        return this.cookies;
    }

    @Generated
    public String getUnb() {
        return this.unb;
    }

    @Generated
    public long getCreatedTime() {
        return this.createdTime;
    }

    @Generated
    public long getExpireTime() {
        return this.expireTime;
    }

    @Generated
    public Map<String, String> getParams() {
        return this.params;
    }

    @Generated
    public String getVerificationUrl() {
        return this.verificationUrl;
    }

    @Generated
    public Long getTargetAccountId() {
        return this.targetAccountId;
    }

    @Generated
    public Long getAccountId() {
        return this.accountId;
    }

    @Generated
    public String getErrorMessage() {
        return this.errorMessage;
    }

    @Generated
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    @Generated
    public void setStatus(String status) {
        this.status = status;
    }

    @Generated
    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }

    @Generated
    public void setQrContent(String qrContent) {
        this.qrContent = qrContent;
    }

    @Generated
    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies;
    }

    @Generated
    public void setUnb(String unb) {
        this.unb = unb;
    }

    @Generated
    public void setCreatedTime(long createdTime) {
        this.createdTime = createdTime;
    }

    @Generated
    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    @Generated
    public void setParams(Map<String, String> params) {
        this.params = params;
    }

    @Generated
    public void setVerificationUrl(String verificationUrl) {
        this.verificationUrl = verificationUrl;
    }

    @Generated
    public void setTargetAccountId(Long targetAccountId) {
        this.targetAccountId = targetAccountId;
    }

    @Generated
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    @Generated
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof QRLoginSession)) {
            return false;
        }
        QRLoginSession other = (QRLoginSession)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getCreatedTime() != other.getCreatedTime()) {
            return false;
        }
        if (this.getExpireTime() != other.getExpireTime()) {
            return false;
        }
        Long this$targetAccountId = this.getTargetAccountId();
        Long other$targetAccountId = other.getTargetAccountId();
        if (this$targetAccountId == null ? other$targetAccountId != null : !((Object)this$targetAccountId).equals(other$targetAccountId)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
            return false;
        }
        String this$sessionId = this.getSessionId();
        String other$sessionId = other.getSessionId();
        if (this$sessionId == null ? other$sessionId != null : !this$sessionId.equals(other$sessionId)) {
            return false;
        }
        String this$status = this.getStatus();
        String other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) {
            return false;
        }
        String this$qrCodeUrl = this.getQrCodeUrl();
        String other$qrCodeUrl = other.getQrCodeUrl();
        if (this$qrCodeUrl == null ? other$qrCodeUrl != null : !this$qrCodeUrl.equals(other$qrCodeUrl)) {
            return false;
        }
        String this$qrContent = this.getQrContent();
        String other$qrContent = other.getQrContent();
        if (this$qrContent == null ? other$qrContent != null : !this$qrContent.equals(other$qrContent)) {
            return false;
        }
        Map<String, String> this$cookies = this.getCookies();
        Map<String, String> other$cookies = other.getCookies();
        if (this$cookies == null ? other$cookies != null : !((Object)this$cookies).equals(other$cookies)) {
            return false;
        }
        String this$unb = this.getUnb();
        String other$unb = other.getUnb();
        if (this$unb == null ? other$unb != null : !this$unb.equals(other$unb)) {
            return false;
        }
        Map<String, String> this$params = this.getParams();
        Map<String, String> other$params = other.getParams();
        if (this$params == null ? other$params != null : !((Object)this$params).equals(other$params)) {
            return false;
        }
        String this$verificationUrl = this.getVerificationUrl();
        String other$verificationUrl = other.getVerificationUrl();
        if (this$verificationUrl == null ? other$verificationUrl != null : !this$verificationUrl.equals(other$verificationUrl)) {
            return false;
        }
        String this$errorMessage = this.getErrorMessage();
        String other$errorMessage = other.getErrorMessage();
        return !(this$errorMessage == null ? other$errorMessage != null : !this$errorMessage.equals(other$errorMessage));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof QRLoginSession;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $createdTime = this.getCreatedTime();
        result = result * 59 + (int)($createdTime >>> 32 ^ $createdTime);
        long $expireTime = this.getExpireTime();
        result = result * 59 + (int)($expireTime >>> 32 ^ $expireTime);
        Long $targetAccountId = this.getTargetAccountId();
        result = result * 59 + ($targetAccountId == null ? 43 : ((Object)$targetAccountId).hashCode());
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        String $sessionId = this.getSessionId();
        result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
        String $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : $status.hashCode());
        String $qrCodeUrl = this.getQrCodeUrl();
        result = result * 59 + ($qrCodeUrl == null ? 43 : $qrCodeUrl.hashCode());
        String $qrContent = this.getQrContent();
        result = result * 59 + ($qrContent == null ? 43 : $qrContent.hashCode());
        Map<String, String> $cookies = this.getCookies();
        result = result * 59 + ($cookies == null ? 43 : ((Object)$cookies).hashCode());
        String $unb = this.getUnb();
        result = result * 59 + ($unb == null ? 43 : $unb.hashCode());
        Map<String, String> $params = this.getParams();
        result = result * 59 + ($params == null ? 43 : ((Object)$params).hashCode());
        String $verificationUrl = this.getVerificationUrl();
        result = result * 59 + ($verificationUrl == null ? 43 : $verificationUrl.hashCode());
        String $errorMessage = this.getErrorMessage();
        result = result * 59 + ($errorMessage == null ? 43 : $errorMessage.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "QRLoginSession(sessionId=" + this.getSessionId() + ", status=" + this.getStatus() + ", qrCodeUrl=" + this.getQrCodeUrl() + ", qrContent=" + this.getQrContent() + ", cookies=" + String.valueOf(this.getCookies()) + ", unb=" + this.getUnb() + ", createdTime=" + this.getCreatedTime() + ", expireTime=" + this.getExpireTime() + ", params=" + String.valueOf(this.getParams()) + ", verificationUrl=" + this.getVerificationUrl() + ", targetAccountId=" + this.getTargetAccountId() + ", accountId=" + this.getAccountId() + ", errorMessage=" + this.getErrorMessage() + ")";
    }
}

