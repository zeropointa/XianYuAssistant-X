/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.springframework.boot.context.properties.ConfigurationProperties
 *  org.springframework.context.annotation.Configuration
 */
package com.feijimiao.xianyuassistant.config;

import lombok.Generated;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix="websocket")
public class WebSocketConfig {
    private int heartbeatInterval = 15;
    private int heartbeatTimeout = 5;
    private int tokenRefreshInterval = 3600;
    private int tokenRetryInterval = 300;
    private int credentialRefreshMinMinutes = 15;
    private int credentialRefreshMaxMinutes = 20;
    private long messageExpireTime = 300000L;
    private int manualModeTimeout = 3600;
    private String toggleKeywords = "\u3002";
    private boolean simulateHumanTyping = false;
    private int reconnectDelay = 5;
    private int maxReconnectAttempts = 10;
    private int messageRetryAttempts = 3;
    private long messageRetryDelay = 1000L;
    private boolean printRawMessage = false;

    @Generated
    public WebSocketConfig() {
    }

    @Generated
    public int getHeartbeatInterval() {
        return this.heartbeatInterval;
    }

    @Generated
    public int getHeartbeatTimeout() {
        return this.heartbeatTimeout;
    }

    @Generated
    public int getTokenRefreshInterval() {
        return this.tokenRefreshInterval;
    }

    @Generated
    public int getTokenRetryInterval() {
        return this.tokenRetryInterval;
    }

    @Generated
    public int getCredentialRefreshMinMinutes() {
        return this.credentialRefreshMinMinutes;
    }

    @Generated
    public int getCredentialRefreshMaxMinutes() {
        return this.credentialRefreshMaxMinutes;
    }

    @Generated
    public long getMessageExpireTime() {
        return this.messageExpireTime;
    }

    @Generated
    public int getManualModeTimeout() {
        return this.manualModeTimeout;
    }

    @Generated
    public String getToggleKeywords() {
        return this.toggleKeywords;
    }

    @Generated
    public boolean isSimulateHumanTyping() {
        return this.simulateHumanTyping;
    }

    @Generated
    public int getReconnectDelay() {
        return this.reconnectDelay;
    }

    @Generated
    public int getMaxReconnectAttempts() {
        return this.maxReconnectAttempts;
    }

    @Generated
    public int getMessageRetryAttempts() {
        return this.messageRetryAttempts;
    }

    @Generated
    public long getMessageRetryDelay() {
        return this.messageRetryDelay;
    }

    @Generated
    public boolean isPrintRawMessage() {
        return this.printRawMessage;
    }

    @Generated
    public void setHeartbeatInterval(int heartbeatInterval) {
        this.heartbeatInterval = heartbeatInterval;
    }

    @Generated
    public void setHeartbeatTimeout(int heartbeatTimeout) {
        this.heartbeatTimeout = heartbeatTimeout;
    }

    @Generated
    public void setTokenRefreshInterval(int tokenRefreshInterval) {
        this.tokenRefreshInterval = tokenRefreshInterval;
    }

    @Generated
    public void setTokenRetryInterval(int tokenRetryInterval) {
        this.tokenRetryInterval = tokenRetryInterval;
    }

    @Generated
    public void setCredentialRefreshMinMinutes(int credentialRefreshMinMinutes) {
        this.credentialRefreshMinMinutes = credentialRefreshMinMinutes;
    }

    @Generated
    public void setCredentialRefreshMaxMinutes(int credentialRefreshMaxMinutes) {
        this.credentialRefreshMaxMinutes = credentialRefreshMaxMinutes;
    }

    @Generated
    public void setMessageExpireTime(long messageExpireTime) {
        this.messageExpireTime = messageExpireTime;
    }

    @Generated
    public void setManualModeTimeout(int manualModeTimeout) {
        this.manualModeTimeout = manualModeTimeout;
    }

    @Generated
    public void setToggleKeywords(String toggleKeywords) {
        this.toggleKeywords = toggleKeywords;
    }

    @Generated
    public void setSimulateHumanTyping(boolean simulateHumanTyping) {
        this.simulateHumanTyping = simulateHumanTyping;
    }

    @Generated
    public void setReconnectDelay(int reconnectDelay) {
        this.reconnectDelay = reconnectDelay;
    }

    @Generated
    public void setMaxReconnectAttempts(int maxReconnectAttempts) {
        this.maxReconnectAttempts = maxReconnectAttempts;
    }

    @Generated
    public void setMessageRetryAttempts(int messageRetryAttempts) {
        this.messageRetryAttempts = messageRetryAttempts;
    }

    @Generated
    public void setMessageRetryDelay(long messageRetryDelay) {
        this.messageRetryDelay = messageRetryDelay;
    }

    @Generated
    public void setPrintRawMessage(boolean printRawMessage) {
        this.printRawMessage = printRawMessage;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof WebSocketConfig)) {
            return false;
        }
        WebSocketConfig other = (WebSocketConfig)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getHeartbeatInterval() != other.getHeartbeatInterval()) {
            return false;
        }
        if (this.getHeartbeatTimeout() != other.getHeartbeatTimeout()) {
            return false;
        }
        if (this.getTokenRefreshInterval() != other.getTokenRefreshInterval()) {
            return false;
        }
        if (this.getTokenRetryInterval() != other.getTokenRetryInterval()) {
            return false;
        }
        if (this.getCredentialRefreshMinMinutes() != other.getCredentialRefreshMinMinutes()) {
            return false;
        }
        if (this.getCredentialRefreshMaxMinutes() != other.getCredentialRefreshMaxMinutes()) {
            return false;
        }
        if (this.getMessageExpireTime() != other.getMessageExpireTime()) {
            return false;
        }
        if (this.getManualModeTimeout() != other.getManualModeTimeout()) {
            return false;
        }
        if (this.isSimulateHumanTyping() != other.isSimulateHumanTyping()) {
            return false;
        }
        if (this.getReconnectDelay() != other.getReconnectDelay()) {
            return false;
        }
        if (this.getMaxReconnectAttempts() != other.getMaxReconnectAttempts()) {
            return false;
        }
        if (this.getMessageRetryAttempts() != other.getMessageRetryAttempts()) {
            return false;
        }
        if (this.getMessageRetryDelay() != other.getMessageRetryDelay()) {
            return false;
        }
        if (this.isPrintRawMessage() != other.isPrintRawMessage()) {
            return false;
        }
        String this$toggleKeywords = this.getToggleKeywords();
        String other$toggleKeywords = other.getToggleKeywords();
        return !(this$toggleKeywords == null ? other$toggleKeywords != null : !this$toggleKeywords.equals(other$toggleKeywords));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof WebSocketConfig;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getHeartbeatInterval();
        result = result * 59 + this.getHeartbeatTimeout();
        result = result * 59 + this.getTokenRefreshInterval();
        result = result * 59 + this.getTokenRetryInterval();
        result = result * 59 + this.getCredentialRefreshMinMinutes();
        result = result * 59 + this.getCredentialRefreshMaxMinutes();
        long $messageExpireTime = this.getMessageExpireTime();
        result = result * 59 + (int)($messageExpireTime >>> 32 ^ $messageExpireTime);
        result = result * 59 + this.getManualModeTimeout();
        result = result * 59 + (this.isSimulateHumanTyping() ? 79 : 97);
        result = result * 59 + this.getReconnectDelay();
        result = result * 59 + this.getMaxReconnectAttempts();
        result = result * 59 + this.getMessageRetryAttempts();
        long $messageRetryDelay = this.getMessageRetryDelay();
        result = result * 59 + (int)($messageRetryDelay >>> 32 ^ $messageRetryDelay);
        result = result * 59 + (this.isPrintRawMessage() ? 79 : 97);
        String $toggleKeywords = this.getToggleKeywords();
        result = result * 59 + ($toggleKeywords == null ? 43 : $toggleKeywords.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "WebSocketConfig(heartbeatInterval=" + this.getHeartbeatInterval() + ", heartbeatTimeout=" + this.getHeartbeatTimeout() + ", tokenRefreshInterval=" + this.getTokenRefreshInterval() + ", tokenRetryInterval=" + this.getTokenRetryInterval() + ", credentialRefreshMinMinutes=" + this.getCredentialRefreshMinMinutes() + ", credentialRefreshMaxMinutes=" + this.getCredentialRefreshMaxMinutes() + ", messageExpireTime=" + this.getMessageExpireTime() + ", manualModeTimeout=" + this.getManualModeTimeout() + ", toggleKeywords=" + this.getToggleKeywords() + ", simulateHumanTyping=" + this.isSimulateHumanTyping() + ", reconnectDelay=" + this.getReconnectDelay() + ", maxReconnectAttempts=" + this.getMaxReconnectAttempts() + ", messageRetryAttempts=" + this.getMessageRetryAttempts() + ", messageRetryDelay=" + this.getMessageRetryDelay() + ", printRawMessage=" + this.isPrintRawMessage() + ")";
    }
}

