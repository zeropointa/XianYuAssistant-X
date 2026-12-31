/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class QRLoginResponse {
    private boolean success;
    private String sessionId;
    private String qrCodeUrl;
    private String message;

    public QRLoginResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    @Generated
    public boolean isSuccess() {
        return this.success;
    }

    @Generated
    public String getSessionId() {
        return this.sessionId;
    }

    @Generated
    public String getQrCodeUrl() {
        return this.qrCodeUrl;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Generated
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    @Generated
    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }

    @Generated
    public void setMessage(String message) {
        this.message = message;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof QRLoginResponse)) {
            return false;
        }
        QRLoginResponse other = (QRLoginResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isSuccess() != other.isSuccess()) {
            return false;
        }
        String this$sessionId = this.getSessionId();
        String other$sessionId = other.getSessionId();
        if (this$sessionId == null ? other$sessionId != null : !this$sessionId.equals(other$sessionId)) {
            return false;
        }
        String this$qrCodeUrl = this.getQrCodeUrl();
        String other$qrCodeUrl = other.getQrCodeUrl();
        if (this$qrCodeUrl == null ? other$qrCodeUrl != null : !this$qrCodeUrl.equals(other$qrCodeUrl)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        return !(this$message == null ? other$message != null : !this$message.equals(other$message));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof QRLoginResponse;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isSuccess() ? 79 : 97);
        String $sessionId = this.getSessionId();
        result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
        String $qrCodeUrl = this.getQrCodeUrl();
        result = result * 59 + ($qrCodeUrl == null ? 43 : $qrCodeUrl.hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "QRLoginResponse(success=" + this.isSuccess() + ", sessionId=" + this.getSessionId() + ", qrCodeUrl=" + this.getQrCodeUrl() + ", message=" + this.getMessage() + ")";
    }

    @Generated
    public QRLoginResponse() {
    }

    @Generated
    public QRLoginResponse(boolean success, String sessionId, String qrCodeUrl, String message) {
        this.success = success;
        this.sessionId = sessionId;
        this.qrCodeUrl = qrCodeUrl;
        this.message = message;
    }
}

