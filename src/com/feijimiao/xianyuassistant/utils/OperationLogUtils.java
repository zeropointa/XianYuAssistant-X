/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OperationLogUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OperationLogUtils.class);
    @Autowired
    private OperationLogService operationLogService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void logWebSocketConnect(Long accountId, boolean success, String errorMessage) {
        this.operationLogService.log(accountId, "CONNECT", "WEBSOCKET", success ? "WebSocket\u8fde\u63a5\u6210\u529f" : "WebSocket\u8fde\u63a5\u5931\u8d25", success ? 1 : 0, "WEBSOCKET", String.valueOf(accountId), null, null, errorMessage, null);
    }

    public void logWebSocketReconnect(Long accountId, boolean success, boolean isManual, String errorMessage) {
        String desc = isManual ? (success ? "\u4e3b\u52a8\u91cd\u542f\u8fde\u63a5\u6210\u529f" : "\u4e3b\u52a8\u91cd\u542f\u8fde\u63a5\u5931\u8d25") : (success ? "\u5f02\u5e38\u65ad\u5f00\u540e\u91cd\u8fde\u6210\u529f" : "\u5f02\u5e38\u65ad\u5f00\u540e\u91cd\u8fde\u5931\u8d25");
        this.operationLogService.log(accountId, "RECONNECT", "WEBSOCKET", desc, success ? 1 : 0, "WEBSOCKET", String.valueOf(accountId), null, null, errorMessage, null);
    }

    public void logAccountAdd(Long accountId, String accountNote, boolean success, String errorMessage) {
        this.operationLogService.log(accountId, "ADD", "ACCOUNT", (String)(success ? "\u8d26\u53f7\u6dfb\u52a0\u6210\u529f: " + accountNote : "\u8d26\u53f7\u6dfb\u52a0\u5931\u8d25"), success ? 1 : 0, "ACCOUNT", String.valueOf(accountId), null, null, errorMessage, null);
    }

    public void logQRLogin(Long accountId, boolean success, String errorMessage) {
        this.operationLogService.log(accountId, "LOGIN", "QR_LOGIN", success ? "\u626b\u7801\u767b\u5f55\u6210\u529f" : "\u626b\u7801\u767b\u5f55\u5931\u8d25", success ? 1 : 0, "ACCOUNT", String.valueOf(accountId), null, null, errorMessage, null);
    }

    public void logCookieUpdate(Long accountId, boolean success, String errorMessage) {
        this.operationLogService.log(accountId, "UPDATE", "COOKIE", success ? "Cookie\u66f4\u65b0\u6210\u529f" : "Cookie\u66f4\u65b0\u5931\u8d25", success ? 1 : 0, "COOKIE", String.valueOf(accountId), null, null, errorMessage, null);
    }

    public void logTokenRefresh(Long accountId, String tokenType, boolean success, String errorMessage) {
        this.operationLogService.log(accountId, "REFRESH", "TOKEN", success ? tokenType + " Token\u5237\u65b0\u6210\u529f" : tokenType + " Token\u5237\u65b0\u5931\u8d25", success ? 1 : 0, "TOKEN", String.valueOf(accountId), null, null, errorMessage, null);
    }

    public void logMessageSend(Long accountId, String cid, String toId, String text, boolean success, String errorMessage) {
        try {
            Map<String, String> params = Map.of("cid", cid, "toId", toId, "text", text.length() > 100 ? text.substring(0, 100) + "..." : text);
            this.operationLogService.log(accountId, "SEND", "MESSAGE", success ? "\u6d88\u606f\u53d1\u9001\u6210\u529f" : "\u6d88\u606f\u53d1\u9001\u5931\u8d25", success ? 1 : 0, "MESSAGE", cid, this.objectMapper.writeValueAsString(params), null, errorMessage, null);
        }
        catch (Exception e) {
            log.error("\u8bb0\u5f55\u6d88\u606f\u53d1\u9001\u65e5\u5fd7\u5931\u8d25", (Throwable)e);
        }
    }

    public void logQuickReply(Long accountId, String cid, String toId, String text, boolean success, String errorMessage) {
        try {
            Map<String, String> params = Map.of("cid", cid, "toId", toId, "text", text.length() > 100 ? text.substring(0, 100) + "..." : text);
            this.operationLogService.log(accountId, "SEND", "MESSAGE", success ? "\u5feb\u901f\u56de\u590d\u6210\u529f" : "\u5feb\u901f\u56de\u590d\u5931\u8d25", success ? 1 : 0, "MESSAGE", cid, this.objectMapper.writeValueAsString(params), null, errorMessage, null);
        }
        catch (Exception e) {
            log.error("\u8bb0\u5f55\u5feb\u901f\u56de\u590d\u65e5\u5fd7\u5931\u8d25", (Throwable)e);
        }
    }
}

