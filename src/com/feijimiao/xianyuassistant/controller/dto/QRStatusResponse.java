/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class QRStatusResponse {
    private String status;
    private String sessionId;
    private String cookies;
    private String unb;
    private String verificationUrl;
    private String message;
    private Long accountId;

    @Generated
    public QRStatusResponse() {
    }

    @Generated
    public String getStatus() {
        return this.status;
    }

    @Generated
    public String getSessionId() {
        return this.sessionId;
    }

    @Generated
    public String getCookies() {
        return this.cookies;
    }

    @Generated
    public String getUnb() {
        return this.unb;
    }

    @Generated
    public String getVerificationUrl() {
        return this.verificationUrl;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public Long getAccountId() {
        return this.accountId;
    }

    @Generated
    public void setStatus(String status) {
        this.status = status;
    }

    @Generated
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    @Generated
    public void setCookies(String cookies) {
        this.cookies = cookies;
    }

    @Generated
    public void setUnb(String unb) {
        this.unb = unb;
    }

    @Generated
    public void setVerificationUrl(String verificationUrl) {
        this.verificationUrl = verificationUrl;
    }

    @Generated
    public void setMessage(String message) {
        this.message = message;
    }

    @Generated
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof QRStatusResponse)) {
            return false;
        }
        QRStatusResponse other = (QRStatusResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$accountId = this.getAccountId();
        Long other$accountId = other.getAccountId();
        if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
            return false;
        }
        String this$status = this.getStatus();
        String other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) {
            return false;
        }
        String this$sessionId = this.getSessionId();
        String other$sessionId = other.getSessionId();
        if (this$sessionId == null ? other$sessionId != null : !this$sessionId.equals(other$sessionId)) {
            return false;
        }
        String this$cookies = this.getCookies();
        String other$cookies = other.getCookies();
        if (this$cookies == null ? other$cookies != null : !this$cookies.equals(other$cookies)) {
            return false;
        }
        String this$unb = this.getUnb();
        String other$unb = other.getUnb();
        if (this$unb == null ? other$unb != null : !this$unb.equals(other$unb)) {
            return false;
        }
        String this$verificationUrl = this.getVerificationUrl();
        String other$verificationUrl = other.getVerificationUrl();
        if (this$verificationUrl == null ? other$verificationUrl != null : !this$verificationUrl.equals(other$verificationUrl)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        return !(this$message == null ? other$message != null : !this$message.equals(other$message));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof QRStatusResponse;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
        String $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : $status.hashCode());
        String $sessionId = this.getSessionId();
        result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
        String $cookies = this.getCookies();
        result = result * 59 + ($cookies == null ? 43 : $cookies.hashCode());
        String $unb = this.getUnb();
        result = result * 59 + ($unb == null ? 43 : $unb.hashCode());
        String $verificationUrl = this.getVerificationUrl();
        result = result * 59 + ($verificationUrl == null ? 43 : $verificationUrl.hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "QRStatusResponse(status=" + this.getStatus() + ", sessionId=" + this.getSessionId() + ", cookies=" + this.getCookies() + ", unb=" + this.getUnb() + ", verificationUrl=" + this.getVerificationUrl() + ", message=" + this.getMessage() + ", accountId=" + this.getAccountId() + ")";
    }
}

