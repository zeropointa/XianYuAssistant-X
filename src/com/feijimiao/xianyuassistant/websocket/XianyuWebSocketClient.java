/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.java_websocket.client.WebSocketClient
 *  org.java_websocket.handshake.ServerHandshake
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.enums.WsSendStatus;
import com.feijimiao.xianyuassistant.utils.AccountDisplayNameUtils;
import com.feijimiao.xianyuassistant.utils.MessageDecryptUtils;
import com.feijimiao.xianyuassistant.utils.SensitiveMaskUtils;
import com.feijimiao.xianyuassistant.utils.XianyuDeviceUtils;
import com.feijimiao.xianyuassistant.websocket.WebSocketMessageHandler;
import java.io.Serializable;
import java.net.URI;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.Generated;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XianyuWebSocketClient
extends WebSocketClient {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(XianyuWebSocketClient.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String accountId;
    private final AccountDisplayNameUtils displayNameUtils;
    private boolean isConnected = false;
    private String myUserId = null;
    private final Semaphore messageSemaphore = new Semaphore(100);
    private static final ExecutorService FALLBACK_MESSAGE_EXECUTOR = new ThreadPoolExecutor(8, 16, 60L, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(500), new ThreadPoolExecutor.CallerRunsPolicy());
    private final ExecutorService messageExecutor;
    private WebSocketMessageHandler messageHandler;
    private long messageCount = 0L;
    private long lastMessageTime = 0L;
    private String sessionId = null;
    private final ConcurrentHashMap<String, CompletableFuture<Integer>> pendingResponses = new ConcurrentHashMap();
    private Runnable onRegistrationSuccess;
    private Runnable onTokenExpired;
    private Runnable onHeartbeatResponse;
    private Runnable onConnectionClosed;
    private volatile boolean intentionalClose = false;

    public XianyuWebSocketClient(URI serverUri, Map<String, String> headers, String accountId, AccountDisplayNameUtils displayNameUtils) {
        this(serverUri, headers, accountId, displayNameUtils, FALLBACK_MESSAGE_EXECUTOR);
    }

    public XianyuWebSocketClient(URI serverUri, Map<String, String> headers, String accountId, AccountDisplayNameUtils displayNameUtils, ExecutorService sharedMessageExecutor) {
        super(serverUri, headers);
        this.accountId = accountId;
        this.displayNameUtils = displayNameUtils;
        this.messageExecutor = sharedMessageExecutor == null ? FALLBACK_MESSAGE_EXECUTOR : sharedMessageExecutor;
    }

    private String getDisplayName() {
        return this.displayNameUtils != null ? this.displayNameUtils.getDisplayName(this.accountId) : "\u8d26\u53f7" + this.accountId;
    }

    private String logPrefix() {
        return "\u3010" + this.getDisplayName() + "\u3011";
    }

    public void setMessageHandler(WebSocketMessageHandler handler) {
        this.messageHandler = handler;
    }

    public void setOnRegistrationSuccess(Runnable callback) {
        this.onRegistrationSuccess = callback;
    }

    public void setMyUserId(String userId) {
        this.myUserId = userId;
    }

    public void setOnTokenExpired(Runnable callback) {
        this.onTokenExpired = callback;
    }

    public void setOnHeartbeatResponse(Runnable callback) {
        this.onHeartbeatResponse = callback;
    }

    public void setOnConnectionClosed(Runnable callback) {
        this.onConnectionClosed = callback;
    }

    public void setIntentionalClose(boolean intentional) {
        this.intentionalClose = intentional;
    }

    public void onOpen(ServerHandshake handshakedata) {
        this.isConnected = true;
        String displayName = this.getDisplayName();
        log.info("\u3010{}\u3011==================== WebSocket\u8fde\u63a5\u5efa\u7acb\u6210\u529f ====================", (Object)displayName);
        log.info("\u3010{}\u3011\u670d\u52a1\u5668\u63e1\u624b\u72b6\u6001: {}", (Object)displayName, (Object)handshakedata.getHttpStatus());
        log.info("\u3010{}\u3011\u670d\u52a1\u5668\u63e1\u624b\u6d88\u606f: {}", (Object)displayName, (Object)handshakedata.getHttpStatusMessage());
        log.info("\u3010{}\u3011\u8fde\u63a5\u5df2\u5c31\u7eea\uff0c\u7b49\u5f85\u521d\u59cb\u5316\u548c\u63a5\u6536\u6d88\u606f...", (Object)displayName);
        log.info("\u3010{}\u3011WebSocket\u8fde\u63a5\u72b6\u6001\u6b63\u5e38\uff0c\u7b49\u5f85\u670d\u52a1\u5668\u6d88\u606f...", (Object)displayName);
        log.info("\u3010{}\u3011\u51c6\u5907\u8fdb\u5165\u6d88\u606f\u63a5\u6536\u5faa\u73af...", (Object)displayName);
        log.info("\u3010{}\u3011================================================================", (Object)displayName);
    }

    public void onMessage(String message) {
        this.messageExecutor.submit(() -> this.handleMessageWithSemaphore(message));
    }

    private void handleMessageWithSemaphore(String message) {
        try {
            this.messageSemaphore.acquire();
            try {
                this.handleMessage(message);
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5904\u7406\u5f02\u5e38", (Object)this.accountId, (Object)e);
            }
            finally {
                this.messageSemaphore.release();
            }
        }
        catch (InterruptedException e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5904\u7406\u88ab\u4e2d\u65ad", (Object)this.accountId, (Object)e);
            Thread.currentThread().interrupt();
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u4fe1\u53f7\u91cf\u5904\u7406\u5f02\u5e38", (Object)this.accountId, (Object)e);
        }
    }

    private void handleMessage(String message) {
        block25: {
            try {
                ++this.messageCount;
                this.lastMessageTime = System.currentTimeMillis();
                if (message == null || message.isEmpty()) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u7a7a\u6d88\u606f", (Object)this.accountId);
                    return;
                }
                try {
                    String bodyStr;
                    String decryptedBody;
                    Map body;
                    Map messageData = (Map)this.objectMapper.readValue(message, Map.class);
                    Object lwpType = messageData.get("lwp");
                    Object codeType = messageData.get("code");
                    if (lwpType != null && !"/!".equals(lwpType.toString())) {
                        log.debug("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u6d88\u606f: lwp={}", (Object)this.accountId, lwpType);
                    }
                    this.tryCompletePendingResponse(messageData);
                    Object lwp = messageData.get("lwp");
                    if (("/s/para".equals(lwp) || "/s/sync".equals(lwp)) && messageData.containsKey("body")) {
                        try {
                            List dataList;
                            Map syncPushPackage;
                            body = (Map)messageData.get("body");
                            if (body != null && body.containsKey("syncPushPackage") && (syncPushPackage = (Map)body.get("syncPushPackage")) != null && syncPushPackage.containsKey("data") && (dataList = (List)syncPushPackage.get("data")) != null && !dataList.isEmpty()) {
                                for (int i = 0; i < dataList.size(); ++i) {
                                    String encryptedData;
                                    String decryptedData;
                                    Map syncData = (Map)dataList.get(i);
                                    if (syncData == null || !syncData.containsKey("data") || (decryptedData = MessageDecryptUtils.decrypt(encryptedData = syncData.get("data").toString())) == null) continue;
                                    syncData.put("decryptedData", decryptedData);
                                }
                            }
                        }
                        catch (Exception e) {
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u89e3\u5bc6\u540c\u6b65\u5305\u6d88\u606f\u5931\u8d25: {}", (Object)this.accountId, (Object)e.getMessage());
                        }
                    }
                    if (messageData.containsKey("body") && (body = messageData.get("body")) instanceof String && (decryptedBody = MessageDecryptUtils.tryDecrypt(bodyStr = (String)((Object)body))) != null && !decryptedBody.equals(bodyStr)) {
                        messageData.put("decryptedBody", decryptedBody);
                    }
                    this.sendAckMessage(messageData);
                    Object code = messageData.get("code");
                    if (code != null && (code.equals(401) || "401".equals(code.toString()))) {
                        log.error("\u3010\u8d26\u53f7{}\u3011\u274c Token\u5931\u6548(401)\uff0c\u9700\u8981\u91cd\u65b0\u83b7\u53d6Token\u5e76\u91cd\u8fde", (Object)this.accountId);
                        if (this.onTokenExpired != null) {
                            try {
                                log.info("\u3010\u8d26\u53f7{}\u3011\u89e6\u53d1Token\u5931\u6548\u56de\u8c03\uff0c\u51c6\u5907\u91cd\u65b0\u83b7\u53d6Token...", (Object)this.accountId);
                                this.onTokenExpired.run();
                            }
                            catch (Exception e) {
                                log.error("\u3010\u8d26\u53f7{}\u3011Token\u5931\u6548\u56de\u8c03\u6267\u884c\u5931\u8d25", (Object)this.accountId, (Object)e);
                            }
                        } else {
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u8bbe\u7f6eToken\u5931\u6548\u56de\u8c03\uff0c\u65e0\u6cd5\u81ea\u52a8\u91cd\u8fde", (Object)this.accountId);
                        }
                        return;
                    }
                    if (code != null && (code.equals(200) || "200".equals(code.toString()))) {
                        Map headers = (Map)messageData.get("headers");
                        if (headers != null && headers.containsKey("mid")) {
                            this.handleHeartbeatResponse();
                        }
                        if (headers != null && headers.containsKey("sid")) {
                            this.sessionId = headers.get("sid").toString();
                            log.info("\u3010\u8d26\u53f7{}\u3011\u5df2\u4fdd\u5b58\u4f1a\u8bddID: {}", (Object)this.accountId, (Object)SensitiveMaskUtils.maskToken(this.sessionId));
                        }
                        if (headers != null && headers.containsKey("reg-sid")) {
                            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u6ce8\u518c\u6210\u529f\uff0creg-sid: {}", (Object)this.accountId, (Object)SensitiveMaskUtils.maskToken(headers.get("reg-sid").toString()));
                            if (this.onRegistrationSuccess != null) {
                                try {
                                    log.info("\u3010\u8d26\u53f7{}\u3011\u89e6\u53d1\u6ce8\u518c\u6210\u529f\u56de\u8c03\uff0c\u51c6\u5907\u4fdd\u5b58Token...", (Object)this.accountId);
                                    this.onRegistrationSuccess.run();
                                }
                                catch (Exception e) {
                                    log.error("\u3010\u8d26\u53f7{}\u3011\u6ce8\u518c\u6210\u529f\u56de\u8c03\u6267\u884c\u5931\u8d25", (Object)this.accountId, (Object)e);
                                }
                            }
                        }
                    }
                    if (this.messageHandler != null) {
                        this.messageHandler.handleMessage(this.accountId, messageData);
                    }
                }
                catch (Exception e) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u89e3\u6790\u5931\u8d25: {}", (Object)this.accountId, (Object)e.getMessage());
                }
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5904\u7406\u5931\u8d25", (Object)this.accountId, (Object)e);
                if (this.messageHandler == null) break block25;
                this.messageHandler.handleError(this.accountId, e);
            }
        }
    }

    private String determineMessageDirection(String decryptedData, String accountId) {
        try {
            Map messageInfo;
            Object senderObj;
            Map data = (Map)this.objectMapper.readValue(decryptedData, Map.class);
            Object type = data.get("2");
            if (type != null && "2".equals(type.toString())) {
                return "\u3010\u8bfb\u3011";
            }
            Object field1 = data.get("1");
            if (field1 instanceof Map && (senderObj = (messageInfo = (Map)field1).get("1")) instanceof Map) {
                Map senderInfo = (Map)senderObj;
                String sender = (String)senderInfo.get("1");
                String receiver = (String)messageInfo.get("2");
                if (receiver != null && receiver.contains(accountId)) {
                    return "\u3010\u6536\u3011";
                }
                if (sender != null && sender.contains(accountId)) {
                    return "\u3010\u53d1\u3011";
                }
            }
            return "\u3010?\u3011";
        }
        catch (Exception e) {
            return "\u3010?\u3011";
        }
    }

    private void sendAckMessage(Map<String, Object> messageData) {
        try {
            if (!messageData.containsKey("headers")) {
                return;
            }
            Map headers = (Map)messageData.get("headers");
            HashMap<String, Serializable> ack = new HashMap<String, Serializable>();
            ack.put("code", Integer.valueOf(200));
            HashMap ackHeaders = new HashMap();
            if (headers.containsKey("mid")) {
                ackHeaders.put("mid", headers.get("mid"));
            } else {
                String mid = XianyuDeviceUtils.generateMid();
                ackHeaders.put("mid", mid);
            }
            if (headers.containsKey("sid")) {
                ackHeaders.put("sid", headers.get("sid"));
            } else {
                ackHeaders.put("sid", "");
            }
            if (headers.containsKey("app-key")) {
                ackHeaders.put("app-key", headers.get("app-key"));
            }
            if (headers.containsKey("ua")) {
                ackHeaders.put("ua", headers.get("ua"));
            }
            if (headers.containsKey("dt")) {
                ackHeaders.put("dt", headers.get("dt"));
            }
            ack.put("headers", ackHeaders);
            String ackJson = this.objectMapper.writeValueAsString(ack);
            this.send(ackJson);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001ACK\u5931\u8d25: {}", new Object[]{this.accountId, e.getMessage(), e});
        }
    }

    private void handleHeartbeatResponse() {
        log.debug("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u5fc3\u8df3\u54cd\u5e94", (Object)this.accountId);
        if (this.onHeartbeatResponse != null) {
            try {
                this.onHeartbeatResponse.run();
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u5fc3\u8df3\u54cd\u5e94\u56de\u8c03\u6267\u884c\u5931\u8d25", (Object)this.accountId, (Object)e);
            }
        }
        if (this.messageHandler != null) {
            this.messageHandler.handleHeartbeat(this.accountId);
        }
    }

    public void onClose(int code, String reason, boolean remote) {
        this.isConnected = false;
        String closeType = remote ? "\u670d\u52a1\u5668" : "\u5ba2\u6237\u7aef";
        log.info("{}WebSocket\u8fde\u63a5\u5173\u95ed - \u5173\u95ed\u65b9: {}, \u4ee3\u7801: {}, \u539f\u56e0: {}", new Object[]{this.logPrefix(), closeType, code, reason});
        this.pendingResponses.forEach((mid, future) -> future.completeExceptionally(new IllegalStateException("WebSocket\u8fde\u63a5\u5df2\u5173\u95ed")));
        this.pendingResponses.clear();
        if (!this.intentionalClose && this.onConnectionClosed != null) {
            try {
                log.info("{}\u89e6\u53d1\u8fde\u63a5\u5173\u95ed\u56de\u8c03\uff0c\u51c6\u5907\u81ea\u52a8\u91cd\u8fde...", (Object)this.logPrefix());
                this.onConnectionClosed.run();
            }
            catch (Exception e) {
                log.error("{}\u8fde\u63a5\u5173\u95ed\u56de\u8c03\u6267\u884c\u5931\u8d25", (Object)this.logPrefix(), (Object)e);
            }
        } else if (this.intentionalClose) {
            log.info("{}\u4e3b\u52a8\u5173\u95ed\u8fde\u63a5\uff0c\u4e0d\u89e6\u53d1\u81ea\u52a8\u91cd\u8fde\u56de\u8c03", (Object)this.logPrefix());
            this.intentionalClose = false;
        }
    }

    public void onError(Exception ex) {
        log.error("{}WebSocket\u53d1\u751f\u9519\u8bef", (Object)this.logPrefix(), (Object)ex);
        if (this.messageHandler != null) {
            this.messageHandler.handleError(this.accountId, ex);
        }
    }

    public void sendHeartbeat() {
        if (this.isConnected) {
            try {
                String mid = XianyuDeviceUtils.generateMid();
                String heartbeat = String.format("{\"lwp\":\"/!\",\"headers\":{\"mid\":\"%s\"}}", mid);
                this.send(heartbeat);
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001\u5fc3\u8df3\u5931\u8d25", (Object)this.accountId, (Object)e);
            }
        }
    }

    public boolean isConnected() {
        return !this.isClosed() && this.isOpen();
    }

    public void sendMessage(String cid, String toId, String text) {
        if (!this.isConnected) {
            log.error("\u3010\u8d26\u53f7{}\u3011WebSocket\u672a\u8fde\u63a5\uff0c\u65e0\u6cd5\u53d1\u9001\u6d88\u606f", (Object)this.accountId);
            return;
        }
        try {
            String cleanCid = this.normalizeGoofishId(cid);
            String cleanToId = this.normalizeGoofishId(toId);
            log.info("\u3010\u8d26\u53f7{}\u3011\u51c6\u5907\u53d1\u9001\u6d88\u606f: cleanCid={}, cleanToId={}, textLength={}", new Object[]{this.accountId, cleanCid, cleanToId, text == null ? 0 : text.length()});
            HashMap<String, Serializable> textContent = new HashMap<String, Serializable>();
            textContent.put("contentType", Integer.valueOf(1));
            HashMap<String, String> textData = new HashMap<String, String>();
            textData.put("text", text);
            textContent.put("text", textData);
            String textJson = this.objectMapper.writeValueAsString(textContent);
            String textBase64 = Base64.getEncoder().encodeToString(textJson.getBytes("UTF-8"));
            HashMap<String, Object> messageBody = new HashMap<String, Object>();
            messageBody.put("uuid", this.generateUuid());
            messageBody.put("cid", cleanCid + "@goofish");
            messageBody.put("conversationType", 1);
            HashMap<String, Serializable> content = new HashMap<String, Serializable>();
            content.put("contentType", Integer.valueOf(101));
            HashMap<String, Object> custom = new HashMap<String, Object>();
            custom.put("type", 1);
            custom.put("data", textBase64);
            content.put("custom", custom);
            messageBody.put("content", content);
            messageBody.put("redPointPolicy", 0);
            HashMap<String, String> extension = new HashMap<String, String>();
            extension.put("extJson", "{}");
            messageBody.put("extension", extension);
            HashMap<String, String> ctx = new HashMap<String, String>();
            ctx.put("appVersion", "1.0");
            ctx.put("platform", "web");
            messageBody.put("ctx", ctx);
            messageBody.put("mtags", new HashMap());
            messageBody.put("msgReadStatusSetting", 1);
            HashMap<String, List<String>> receivers = new HashMap<String, List<String>>();
            receivers.put("actualReceivers", this.buildActualReceivers(cleanToId));
            HashMap<String, Object> message = new HashMap<String, Object>();
            message.put("lwp", "/r/MessageSend/sendByReceiverScope");
            HashMap<String, String> headers = new HashMap<String, String>();
            headers.put("mid", this.generateMid());
            message.put("headers", headers);
            ArrayList<HashMap<String, Object>> body = new ArrayList<HashMap<String, Object>>();
            body.add(messageBody);
            body.add(receivers);
            message.put("body", body);
            String messageJson = this.objectMapper.writeValueAsString(message);
            this.send(messageJson);
            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u6d88\u606f\u5df2\u53d1\u9001\u5230WebSocket", (Object)this.accountId);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u53d1\u9001\u6d88\u606f\u5931\u8d25: cid={}, toId={}", new Object[]{this.accountId, cid, toId, e});
        }
    }

    public void completePendingResponse(String mid, int code) {
        CompletableFuture<Integer> future = this.pendingResponses.remove(mid);
        if (future != null && !future.isDone()) {
            future.complete(code);
            log.debug("\u3010\u8d26\u53f7{}\u3011\u5b8c\u6210pendingResponse: mid={}, code={}", new Object[]{this.accountId, mid, code});
        }
    }

    private void tryCompletePendingResponse(Map<String, Object> messageData) {
        if (messageData.get("lwp") != null || messageData.get("code") == null) {
            return;
        }
        Object headersObj = messageData.get("headers");
        if (!(headersObj instanceof Map)) {
            return;
        }
        Map headers = (Map)headersObj;
        Object mid = headers.get("mid");
        if (mid == null || mid.toString().isBlank()) {
            return;
        }
        try {
            int codeValue = Integer.parseInt(messageData.get("code").toString());
            this.completePendingResponse(mid.toString(), codeValue);
        }
        catch (NumberFormatException e) {
            log.debug("\u3010\u8d26\u53f7{}\u3011\u54cd\u5e94code\u4e0d\u662f\u6709\u6548\u6570\u5b57\uff0c\u8df3\u8fc7pendingResponse\u56de\u8c03: mid={}", (Object)this.accountId, mid);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WsSendStatus sendMessageAwaitAck(String cid, String toId, String text) {
        WsSendStatus wsSendStatus;
        if (!this.isConnected) {
            log.error("\u3010\u8d26\u53f7{}\u3011WebSocket\u672a\u8fde\u63a5\uff0c\u65e0\u6cd5\u53d1\u9001\u6d88\u606f", (Object)this.accountId);
            return WsSendStatus.NOT_CONNECTED;
        }
        String cleanCid = this.normalizeGoofishId(cid);
        String cleanToId = this.normalizeGoofishId(toId);
        log.info("\u3010\u8d26\u53f7{}\u3011\u51c6\u5907\u53d1\u9001\u6d88\u606f: cleanCid={}, cleanToId={}, textLength={}", new Object[]{this.accountId, cleanCid, cleanToId, text == null ? 0 : text.length()});
        HashMap<String, Serializable> textContent = new HashMap<String, Serializable>();
        textContent.put("contentType", Integer.valueOf(1));
        HashMap<String, String> textData = new HashMap<String, String>();
        textData.put("text", text);
        textContent.put("text", textData);
        String textJson = this.objectMapper.writeValueAsString(textContent);
        String textBase64 = Base64.getEncoder().encodeToString(textJson.getBytes("UTF-8"));
        HashMap<String, Object> messageBody = new HashMap<String, Object>();
        messageBody.put("uuid", this.generateUuid());
        messageBody.put("cid", cleanCid + "@goofish");
        messageBody.put("conversationType", 1);
        HashMap<String, Serializable> content = new HashMap<String, Serializable>();
        content.put("contentType", Integer.valueOf(101));
        HashMap<String, Object> custom = new HashMap<String, Object>();
        custom.put("type", 1);
        custom.put("data", textBase64);
        content.put("custom", custom);
        messageBody.put("content", content);
        messageBody.put("redPointPolicy", 0);
        HashMap<String, String> extension = new HashMap<String, String>();
        extension.put("extJson", "{}");
        messageBody.put("extension", extension);
        HashMap<String, String> ctx = new HashMap<String, String>();
        ctx.put("appVersion", "1.0");
        ctx.put("platform", "web");
        messageBody.put("ctx", ctx);
        messageBody.put("mtags", new HashMap());
        messageBody.put("msgReadStatusSetting", 1);
        HashMap<String, List<String>> receivers = new HashMap<String, List<String>>();
        List<String> actualReceivers = this.buildActualReceivers(cleanToId);
        receivers.put("actualReceivers", actualReceivers);
        log.info("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u63a5\u6536\u8005\u5217\u8868: {}", (Object)this.accountId, actualReceivers);
        HashMap<String, Object> message = new HashMap<String, Object>();
        message.put("lwp", "/r/MessageSend/sendByReceiverScope");
        String mid = this.generateMid();
        HashMap<String, String> headers = new HashMap<String, String>();
        headers.put("mid", mid);
        message.put("headers", headers);
        ArrayList<HashMap<String, Object>> body = new ArrayList<HashMap<String, Object>>();
        body.add(messageBody);
        body.add(receivers);
        message.put("body", body);
        CompletableFuture future = new CompletableFuture();
        this.pendingResponses.put(mid, future);
        try {
            boolean success;
            String messageJson = this.objectMapper.writeValueAsString(message);
            this.send(messageJson);
            log.info("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5df2\u53d1\u9001\u5230WebSocket\uff0c\u7b49\u5f85\u54cd\u5e94: mid={}", (Object)this.accountId, (Object)mid);
            Integer code = (Integer)future.get(10L, TimeUnit.SECONDS);
            boolean bl = success = code != null && code == 200;
            if (success) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u6d88\u606f\u53d1\u9001\u6210\u529f(\u670d\u52a1\u7aef\u8fd4\u56de200): mid={}", (Object)this.accountId, (Object)mid);
            } else {
                log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u6d88\u606f\u53d1\u9001\u5931\u8d25(\u670d\u52a1\u7aef\u8fd4\u56de{}): mid={}", new Object[]{this.accountId, code, mid});
            }
            wsSendStatus = success ? WsSendStatus.ACK_OK : WsSendStatus.ACK_FAIL;
            this.pendingResponses.remove(mid, future);
        }
        catch (TimeoutException e) {
            WsSendStatus wsSendStatus2;
            try {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u53d1\u9001ACK\u8d85\u65f6(10\u79d2)\uff0c\u7ed3\u679c\u5f85\u4eba\u5de5\u6838\u5bf9: mid={}", (Object)this.accountId, (Object)mid);
                wsSendStatus2 = WsSendStatus.ACK_TIMEOUT;
                this.pendingResponses.remove(mid, future);
            }
            catch (Throwable throwable) {
                try {
                    this.pendingResponses.remove(mid, future);
                    throw throwable;
                }
                catch (Exception e2) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u53d1\u9001\u6d88\u606f\u5931\u8d25: cid={}, toId={}", new Object[]{this.accountId, cid, toId, e2});
                    return WsSendStatus.ACK_FAIL;
                }
            }
            return wsSendStatus2;
        }
        return wsSendStatus;
    }

    public boolean sendMessageWithResult(String cid, String toId, String text) {
        return this.sendMessageAwaitAck(cid, toId, text) == WsSendStatus.ACK_OK;
    }

    public void sendImageMessage(String cid, String toId, String imageUrl, int width, int height) {
        int safeHeight;
        String cleanImageUrl;
        String cleanCid = this.normalizeGoofishId(cid);
        String cleanToId = this.normalizeGoofishId(toId);
        String string = cleanImageUrl = imageUrl == null ? "" : imageUrl.trim();
        if (cleanCid.isEmpty() || cleanToId.isEmpty() || cleanImageUrl.isEmpty()) {
            log.error("{}\u56fe\u7247\u6d88\u606f\u53c2\u6570\u65e0\u6548: cleanCid={}, cleanToId={}, imageUrl\u4e3a\u7a7a={}", new Object[]{this.logPrefix(), cleanCid, cleanToId, cleanImageUrl.isEmpty()});
            return;
        }
        int safeWidth = width <= 0 ? 800 : width;
        int n = safeHeight = height <= 0 ? 600 : height;
        if (!this.isConnected) {
            log.error("{}WebSocket\u672a\u8fde\u63a5\uff0c\u65e0\u6cd5\u53d1\u9001\u56fe\u7247\u6d88\u606f", (Object)this.logPrefix());
            return;
        }
        try {
            log.info("{}\u51c6\u5907\u53d1\u9001\u56fe\u7247\u6d88\u606f: cid={}, toId={}, size={}x{}", new Object[]{this.logPrefix(), cleanCid, cleanToId, safeWidth, safeHeight});
            HashMap<String, Serializable> imageContent = new HashMap<String, Serializable>();
            imageContent.put("contentType", Integer.valueOf(2));
            HashMap<String, Object> pics = new HashMap<String, Object>();
            pics.put("height", safeHeight);
            pics.put("type", 0);
            pics.put("url", cleanImageUrl);
            pics.put("width", safeWidth);
            HashMap imageData = new HashMap();
            imageData.put("pics", Collections.singletonList(pics));
            imageContent.put("image", imageData);
            String imageJson = this.objectMapper.writeValueAsString(imageContent);
            String imageBase64 = Base64.getEncoder().encodeToString(imageJson.getBytes("UTF-8"));
            HashMap<String, Object> messageBody = new HashMap<String, Object>();
            messageBody.put("uuid", this.generateUuid());
            messageBody.put("cid", cleanCid + "@goofish");
            messageBody.put("conversationType", 1);
            HashMap<String, Serializable> content = new HashMap<String, Serializable>();
            content.put("contentType", Integer.valueOf(101));
            HashMap<String, Object> custom = new HashMap<String, Object>();
            custom.put("type", 1);
            custom.put("data", imageBase64);
            content.put("custom", custom);
            messageBody.put("content", content);
            messageBody.put("redPointPolicy", 0);
            HashMap<String, String> extension = new HashMap<String, String>();
            extension.put("extJson", "{}");
            messageBody.put("extension", extension);
            HashMap<String, String> ctx = new HashMap<String, String>();
            ctx.put("appVersion", "1.0");
            ctx.put("platform", "web");
            messageBody.put("ctx", ctx);
            messageBody.put("mtags", new HashMap());
            messageBody.put("msgReadStatusSetting", 1);
            HashMap<String, List<String>> receivers = new HashMap<String, List<String>>();
            receivers.put("actualReceivers", this.buildActualReceivers(cleanToId));
            HashMap<String, Object> message = new HashMap<String, Object>();
            message.put("lwp", "/r/MessageSend/sendByReceiverScope");
            HashMap<String, String> headers = new HashMap<String, String>();
            headers.put("mid", this.generateMid());
            message.put("headers", headers);
            ArrayList<HashMap<String, Object>> body = new ArrayList<HashMap<String, Object>>();
            body.add(messageBody);
            body.add(receivers);
            message.put("body", body);
            String messageJson = this.objectMapper.writeValueAsString(message);
            this.send(messageJson);
            log.info("{}\u2705 \u56fe\u7247\u6d88\u606f\u5df2\u53d1\u9001", (Object)this.logPrefix());
        }
        catch (Exception e) {
            log.error("{}\u274c \u53d1\u9001\u56fe\u7247\u6d88\u606f\u5931\u8d25: cid={}, toId={}", new Object[]{this.logPrefix(), cid, toId, e});
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WsSendStatus sendImageMessageAwaitAck(String cid, String toId, String imageUrl, int width, int height) {
        WsSendStatus wsSendStatus;
        int safeHeight;
        String cleanImageUrl;
        String cleanCid = this.normalizeGoofishId(cid);
        String cleanToId = this.normalizeGoofishId(toId);
        String string = cleanImageUrl = imageUrl == null ? "" : imageUrl.trim();
        if (cleanCid.isEmpty() || cleanToId.isEmpty() || cleanImageUrl.isEmpty()) {
            log.error("{}\u56fe\u7247\u6d88\u606f\u53c2\u6570\u65e0\u6548: cleanCid={}, cleanToId={}, imageUrl\u4e3a\u7a7a={}", new Object[]{this.logPrefix(), cleanCid, cleanToId, cleanImageUrl.isEmpty()});
            return WsSendStatus.ACK_FAIL;
        }
        int safeWidth = width <= 0 ? 800 : width;
        int n = safeHeight = height <= 0 ? 600 : height;
        if (!this.isConnected) {
            log.error("{}WebSocket\u672a\u8fde\u63a5\uff0c\u65e0\u6cd5\u53d1\u9001\u56fe\u7247\u6d88\u606f", (Object)this.logPrefix());
            return WsSendStatus.NOT_CONNECTED;
        }
        log.info("{}\u51c6\u5907\u53d1\u9001\u56fe\u7247\u6d88\u606f(\u7b49\u5f85\u7ed3\u679c): cid={}, toId={}, size={}x{}", new Object[]{this.logPrefix(), cleanCid, cleanToId, safeWidth, safeHeight});
        HashMap<String, Serializable> imageContent = new HashMap<String, Serializable>();
        imageContent.put("contentType", Integer.valueOf(2));
        HashMap<String, Object> pics = new HashMap<String, Object>();
        pics.put("height", safeHeight);
        pics.put("type", 0);
        pics.put("url", cleanImageUrl);
        pics.put("width", safeWidth);
        HashMap imageData = new HashMap();
        imageData.put("pics", Collections.singletonList(pics));
        imageContent.put("image", imageData);
        String imageJson = this.objectMapper.writeValueAsString(imageContent);
        String imageBase64 = Base64.getEncoder().encodeToString(imageJson.getBytes("UTF-8"));
        HashMap<String, Object> messageBody = new HashMap<String, Object>();
        messageBody.put("uuid", this.generateUuid());
        messageBody.put("cid", cleanCid + "@goofish");
        messageBody.put("conversationType", 1);
        HashMap<String, Serializable> content = new HashMap<String, Serializable>();
        content.put("contentType", Integer.valueOf(101));
        HashMap<String, Object> custom = new HashMap<String, Object>();
        custom.put("type", 1);
        custom.put("data", imageBase64);
        content.put("custom", custom);
        messageBody.put("content", content);
        messageBody.put("redPointPolicy", 0);
        HashMap<String, String> extension = new HashMap<String, String>();
        extension.put("extJson", "{}");
        messageBody.put("extension", extension);
        HashMap<String, String> ctx = new HashMap<String, String>();
        ctx.put("appVersion", "1.0");
        ctx.put("platform", "web");
        messageBody.put("ctx", ctx);
        messageBody.put("mtags", new HashMap());
        messageBody.put("msgReadStatusSetting", 1);
        HashMap<String, List<String>> receivers = new HashMap<String, List<String>>();
        receivers.put("actualReceivers", this.buildActualReceivers(cleanToId));
        HashMap<String, Object> message = new HashMap<String, Object>();
        message.put("lwp", "/r/MessageSend/sendByReceiverScope");
        String mid = this.generateMid();
        HashMap<String, String> headers = new HashMap<String, String>();
        headers.put("mid", mid);
        message.put("headers", headers);
        ArrayList<HashMap<String, Object>> body = new ArrayList<HashMap<String, Object>>();
        body.add(messageBody);
        body.add(receivers);
        message.put("body", body);
        CompletableFuture future = new CompletableFuture();
        this.pendingResponses.put(mid, future);
        try {
            boolean success;
            String messageJson = this.objectMapper.writeValueAsString(message);
            this.send(messageJson);
            log.info("{}\u56fe\u7247\u6d88\u606f\u5df2\u53d1\u9001\uff0c\u7b49\u5f85\u54cd\u5e94: mid={}", (Object)this.logPrefix(), (Object)mid);
            Integer code = (Integer)future.get(10L, TimeUnit.SECONDS);
            boolean bl = success = code != null && code == 200;
            if (success) {
                log.info("{}\u2705 \u56fe\u7247\u6d88\u606f\u53d1\u9001\u6210\u529f(\u670d\u52a1\u7aef\u8fd4\u56de200): mid={}", (Object)this.logPrefix(), (Object)mid);
            } else {
                log.error("{}\u274c \u56fe\u7247\u6d88\u606f\u53d1\u9001\u5931\u8d25(\u670d\u52a1\u7aef\u8fd4\u56de{}): mid={}", new Object[]{this.logPrefix(), code, mid});
            }
            wsSendStatus = success ? WsSendStatus.ACK_OK : WsSendStatus.ACK_FAIL;
            this.pendingResponses.remove(mid, future);
        }
        catch (TimeoutException e) {
            WsSendStatus wsSendStatus2;
            try {
                log.warn("{}\u56fe\u7247\u6d88\u606f\u53d1\u9001ACK\u8d85\u65f6(10\u79d2)\uff0c\u7ed3\u679c\u5f85\u4eba\u5de5\u6838\u5bf9: mid={}", (Object)this.logPrefix(), (Object)mid);
                wsSendStatus2 = WsSendStatus.ACK_TIMEOUT;
                this.pendingResponses.remove(mid, future);
            }
            catch (Throwable throwable) {
                try {
                    this.pendingResponses.remove(mid, future);
                    throw throwable;
                }
                catch (Exception e2) {
                    log.error("{}\u274c \u53d1\u9001\u56fe\u7247\u6d88\u606f\u5931\u8d25: cid={}, toId={}", new Object[]{this.logPrefix(), cid, toId, e2});
                    return WsSendStatus.ACK_FAIL;
                }
            }
            return wsSendStatus2;
        }
        return wsSendStatus;
    }

    public boolean sendImageMessageWithResult(String cid, String toId, String imageUrl, int width, int height) {
        return this.sendImageMessageAwaitAck(cid, toId, imageUrl, width, height) == WsSendStatus.ACK_OK;
    }

    private List<String> buildActualReceivers(String cleanToId) {
        String senderReceiver;
        String senderId;
        ArrayList<String> actualReceivers = new ArrayList<String>();
        String buyerId = this.normalizeGoofishId(cleanToId);
        if (!buyerId.isEmpty()) {
            actualReceivers.add(buyerId + "@goofish");
        }
        if ((senderId = this.normalizeGoofishId(this.myUserId)).isEmpty()) {
            senderId = this.normalizeGoofishId(this.accountId);
        }
        if (!senderId.isEmpty() && !actualReceivers.contains(senderReceiver = senderId + "@goofish")) {
            actualReceivers.add(senderReceiver);
        }
        return actualReceivers;
    }

    private String normalizeGoofishId(String id) {
        if (id == null) {
            return "";
        }
        return id.replace("@goofish", "").trim();
    }

    private String generateMid() {
        return XianyuDeviceUtils.generateMid();
    }

    private String generateUuid() {
        return XianyuDeviceUtils.generateUuid();
    }
}

