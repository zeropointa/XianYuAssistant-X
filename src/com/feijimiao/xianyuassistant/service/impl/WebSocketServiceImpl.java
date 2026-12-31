/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PreDestroy
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.config.WebSocketConfig;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.enums.WsSendStatus;
import com.feijimiao.xianyuassistant.exception.CaptchaRequiredException;
import com.feijimiao.xianyuassistant.exception.CookieExpiredException;
import com.feijimiao.xianyuassistant.exception.CookieNotFoundException;
import com.feijimiao.xianyuassistant.exception.TokenInvalidException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.CookieRefreshService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.service.WebSocketTokenService;
import com.feijimiao.xianyuassistant.utils.AccountDisplayNameUtils;
import com.feijimiao.xianyuassistant.utils.SensitiveMaskUtils;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import com.feijimiao.xianyuassistant.websocket.WebSocketInitializer;
import com.feijimiao.xianyuassistant.websocket.WebSocketMessageHandler;
import com.feijimiao.xianyuassistant.websocket.XianyuWebSocketClient;
import jakarta.annotation.PreDestroy;
import java.net.URI;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class WebSocketServiceImpl
implements WebSocketService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(WebSocketServiceImpl.class);
    @Autowired
    @Lazy
    private AccountService accountService;
    @Autowired
    private WebSocketMessageHandler messageHandler;
    @Autowired
    @Lazy
    private WebSocketTokenService tokenService;
    @Autowired
    private WebSocketInitializer initializer;
    @Autowired
    private WebSocketConfig config;
    @Autowired
    private AccountDisplayNameUtils displayNameUtils;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private CookieRefreshService cookieRefreshService;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;
    @Autowired
    private XianyuAccountMapper xianyuAccountMapper;
    private final Map<Long, XianyuWebSocketClient> webSocketClients = new ConcurrentHashMap<Long, XianyuWebSocketClient>();
    private final ScheduledExecutorService heartbeatScheduler = Executors.newScheduledThreadPool(4);
    private final Map<Long, ScheduledFuture<?>> heartbeatTasks = new ConcurrentHashMap();
    private final ScheduledExecutorService tokenRefreshScheduler = Executors.newScheduledThreadPool(2);
    private final Map<Long, ScheduledFuture<?>> tokenRefreshTasks = new ConcurrentHashMap();
    private final Map<Long, Long> lastHeartbeatResponseTimes = new ConcurrentHashMap<Long, Long>();
    private final Map<Long, Long> lastHeartbeatSendTimes = new ConcurrentHashMap<Long, Long>();
    private final Map<Long, Long> lastTokenRefreshTimes = new ConcurrentHashMap<Long, Long>();
    private final Map<Long, Boolean> connectionRestartFlags = new ConcurrentHashMap<Long, Boolean>();
    private final Map<Long, Future<?>> reconnectTasks = new ConcurrentHashMap();
    private final ScheduledExecutorService reconnectExecutor = Executors.newScheduledThreadPool(Math.max(4, Runtime.getRuntime().availableProcessors()));
    private final ExecutorService startupExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "account-startup");
        thread.setDaemon(true);
        return thread;
    });
    private final Object startupTaskLock = new Object();
    private final Object stopAllLock = new Object();
    private volatile Future<?> startupTask;
    private volatile boolean stoppingAll;
    private final AtomicLong stopAllGeneration = new AtomicLong();
    private final Set<Long> startsInFlight = ConcurrentHashMap.newKeySet();
    private final ExecutorService wsMessageExecutor = new ThreadPoolExecutor(8, 16, 60L, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(500), new ThreadPoolExecutor.CallerRunsPolicy());
    private final ConcurrentHashMap<Long, ReentrantLock> accountLifecycleLocks = new ConcurrentHashMap();
    private final Set<Long> stoppingAccounts = ConcurrentHashMap.newKeySet();
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    private final Map<Long, AtomicInteger> reconnectAttemptCounts = new ConcurrentHashMap<Long, AtomicInteger>();
    private final Map<Long, Long> lastDisconnectNotifyTimes = new ConcurrentHashMap<Long, Long>();
    private static final int RECONNECT_NOTIFY_THRESHOLD = 3;
    private static final long NOTIFY_INTERVAL_MS = 600000L;
    private static final String WEBSOCKET_URL = "wss://wss-goofish.dingtalk.com/";

    @Override
    public boolean beginStopping(Long accountId) {
        return accountId != null && accountId > 0L && this.stoppingAccounts.add(accountId);
    }

    @Override
    public void endStopping(Long accountId) {
        if (accountId != null) {
            this.stoppingAccounts.remove(accountId);
        }
    }

    @Override
    public boolean startWebSocket(Long accountId) {
        return this.startWebSocketForGeneration(accountId, this.stopAllGeneration.get());
    }

    private boolean startWebSocketForGeneration(Long accountId, long expectedGeneration) {
        return this.withAccountLifecycleLock(accountId, () -> {
            if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
                log.info("\u8d26\u53f7\u542f\u52a8\u88ab\u5168\u5c40\u505c\u673a\u6216\u5220\u9664\u6805\u680f\u62e6\u622a: accountId={}", (Object)accountId);
                return false;
            }
            this.startsInFlight.add(accountId);
            try {
                boolean bl = this.startWebSocketInternal(accountId);
                return bl;
            }
            finally {
                this.startsInFlight.remove(accountId);
            }
        });
    }

    boolean startWebSocketInternal(Long accountId) {
        try {
            String cookieStr;
            if (this.stoppingAll || this.stoppingAccounts.contains(accountId)) {
                log.info("\u8d26\u53f7\u6b63\u5728\u5220\u9664\uff0c\u62d2\u7edd\u542f\u52a8WebSocket: accountId={}", (Object)accountId);
                return false;
            }
            log.info("\u542f\u52a8WebSocket\u8fde\u63a5: accountId={}", (Object)accountId);
            if (!this.riskGuardService.isOperationAllowed(accountId, "WS_CONNECT")) {
                this.forceStopForRiskControl(accountId, "\u8d26\u53f7\u5904\u4e8e\u98ce\u63a7\u62e6\u622a\u72b6\u6001");
                return false;
            }
            if (this.webSocketClients.containsKey(accountId)) {
                XianyuWebSocketClient existingClient = this.webSocketClients.get(accountId);
                if (existingClient.isConnected()) {
                    log.info("WebSocket\u5df2\u8fde\u63a5: accountId={}", (Object)accountId);
                    return true;
                }
                this.stopWebSocket(accountId);
            }
            if ((cookieStr = this.accountService.getCookieByAccountId(accountId)) == null || cookieStr.isEmpty()) {
                log.error("\u672a\u627e\u5230\u8d26\u53f7Cookie: accountId={}", (Object)accountId);
                throw new CookieNotFoundException("\u672a\u627e\u5230\u8d26\u53f7Cookie\uff0c\u8bf7\u5148\u914d\u7f6eCookie");
            }
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookieStr);
            String unb = cookies.get("unb");
            if (unb == null || unb.isEmpty()) {
                log.error("Cookie\u4e2d\u7f3a\u5c11unb\u5b57\u6bb5: accountId={}", (Object)accountId);
                throw new CookieExpiredException("Cookie\u4e2d\u7f3a\u5c11unb\u5b57\u6bb5\uff0cCookie\u53ef\u80fd\u5df2\u8fc7\u671f\u6216\u65e0\u6548");
            }
            String deviceId = this.accountService.getOrGenerateDeviceId(accountId, unb);
            if (deviceId == null || deviceId.isEmpty()) {
                log.error("\u83b7\u53d6\u6216\u751f\u6210\u8bbe\u5907ID\u5931\u8d25: accountId={}", (Object)accountId);
                throw new RuntimeException("\u65e0\u6cd5\u83b7\u53d6\u6216\u751f\u6210\u8bbe\u5907ID");
            }
            log.info("\u4f7f\u7528\u8bbe\u5907ID: accountId={}, deviceId={}", (Object)accountId, (Object)deviceId);
            log.info("\u6b63\u5728\u83b7\u53d6accessToken: accountId={}", (Object)accountId);
            String accessToken = this.tokenService.getAccessToken(accountId);
            if (accessToken == null || accessToken.isEmpty()) {
                log.error("\u83b7\u53d6accessToken\u5931\u8d25: accountId={}", (Object)accountId);
                log.error("\u65e0\u6cd5\u7ee7\u7eedWebSocket\u8fde\u63a5\uff0c\u8bf7\u68c0\u67e5Cookie\u662f\u5426\u6709\u6548");
                throw new TokenInvalidException("\u65e0\u6cd5\u83b7\u53d6WebSocket Token\uff0c\u8bf7\u68c0\u67e5Cookie\u662f\u5426\u6709\u6548");
            }
            log.info("accessToken\u83b7\u53d6\u6210\u529f: accountId={}, token\u957f\u5ea6={}", (Object)accountId, (Object)accessToken.length());
            return this.connectWebSocket(accountId, cookieStr, deviceId, accessToken, unb);
        }
        catch (CaptchaRequiredException e) {
            log.warn("\u542f\u52a8WebSocket\u9700\u8981\u6ed1\u5757\u9a8c\u8bc1: accountId={}, url={}", (Object)accountId, (Object)e.getCaptchaUrl());
            throw e;
        }
        catch (Exception e) {
            log.error("\u542f\u52a8WebSocket\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return false;
        }
    }

    @Override
    public boolean startWebSocketWithToken(Long accountId, String accessToken) {
        long expectedGeneration = this.stopAllGeneration.get();
        return this.withAccountLifecycleLock(accountId, () -> {
            if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
                return false;
            }
            this.startsInFlight.add(accountId);
            try {
                boolean bl = this.startWebSocketWithTokenInternal(accountId, accessToken);
                return bl;
            }
            finally {
                this.startsInFlight.remove(accountId);
            }
        });
    }

    private boolean startWebSocketWithTokenInternal(Long accountId, String accessToken) {
        try {
            String cookieStr;
            if (this.stoppingAll || this.stoppingAccounts.contains(accountId)) {
                log.info("\u8d26\u53f7\u6b63\u5728\u5220\u9664\uff0c\u62d2\u7edd\u4f7f\u7528Token\u542f\u52a8WebSocket: accountId={}", (Object)accountId);
                return false;
            }
            log.info("========== \u4f7f\u7528\u624b\u52a8Token\u542f\u52a8WebSocket\u8fde\u63a5 ==========");
            if (!this.riskGuardService.isOperationAllowed(accountId, "WS_CONNECT")) {
                this.forceStopForRiskControl(accountId, "\u8d26\u53f7\u5904\u4e8e\u98ce\u63a7\u62e6\u622a\u72b6\u6001");
                return false;
            }
            log.info("\u3010\u8d26\u53f7{}\u3011accountId={}", (Object)accountId, (Object)accountId);
            log.info("\u3010\u8d26\u53f7{}\u3011accessToken\u957f\u5ea6={}", (Object)accountId, (Object)(accessToken != null ? accessToken.length() : 0));
            log.info("\u3010\u8d26\u53f7{}\u3011\u624b\u52a8Token\u5df2\u63d0\u4f9b\uff0c\u957f\u5ea6={}", (Object)accountId, (Object)(accessToken != null ? accessToken.length() : 0));
            if (this.webSocketClients.containsKey(accountId)) {
                XianyuWebSocketClient existingClient = this.webSocketClients.get(accountId);
                if (existingClient.isConnected()) {
                    log.info("\u3010\u8d26\u53f7{}\u3011WebSocket\u5df2\u8fde\u63a5", (Object)accountId);
                    return true;
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u5173\u95ed\u65e7\u8fde\u63a5", (Object)accountId);
                this.stopWebSocket(accountId);
            }
            if ((cookieStr = this.accountService.getCookieByAccountId(accountId)) == null || cookieStr.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230\u8d26\u53f7Cookie", (Object)accountId);
                throw new CookieNotFoundException("\u672a\u627e\u5230\u8d26\u53f7Cookie\uff0c\u8bf7\u5148\u914d\u7f6eCookie");
            }
            log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u957f\u5ea6={}", (Object)accountId, (Object)cookieStr.length());
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookieStr);
            log.info("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790\u5230{}\u4e2aCookie\u5b57\u6bb5", (Object)accountId, (Object)cookies.size());
            String unb = cookies.get("unb");
            if (unb == null || unb.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011Cookie\u4e2d\u7f3a\u5c11unb\u5b57\u6bb5", (Object)accountId);
                throw new CookieExpiredException("Cookie\u4e2d\u7f3a\u5c11unb\u5b57\u6bb5\uff0cCookie\u53ef\u80fd\u5df2\u8fc7\u671f\u6216\u65e0\u6548");
            }
            String deviceId = this.accountService.getOrGenerateDeviceId(accountId, unb);
            if (deviceId == null || deviceId.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u6216\u751f\u6210\u8bbe\u5907ID\u5931\u8d25", (Object)accountId);
                throw new RuntimeException("\u65e0\u6cd5\u83b7\u53d6\u6216\u751f\u6210\u8bbe\u5907ID");
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u8bbe\u5907ID={}", (Object)accountId, (Object)deviceId);
            log.info("\u3010\u8d26\u53f7{}\u3011\u51c6\u5907\u8c03\u7528\u901a\u7528\u8fde\u63a5\u65b9\u6cd5\uff08Token\u5c06\u5728\u6ce8\u518c\u6210\u529f\u540e\u4fdd\u5b58\uff09...", (Object)accountId);
            boolean result = this.connectWebSocket(accountId, cookieStr, deviceId, accessToken, unb);
            log.info("\u3010\u8d26\u53f7{}\u3011\u8fde\u63a5\u7ed3\u679c={}", (Object)accountId, (Object)result);
            log.info("========== \u624b\u52a8Token\u542f\u52a8\u6d41\u7a0b\u7ed3\u675f ==========");
            return result;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u4f7f\u7528\u624b\u52a8Token\u542f\u52a8WebSocket\u5931\u8d25", (Object)accountId, (Object)e);
            return false;
        }
    }

    private boolean connectWebSocket(Long accountId, String cookieStr, String deviceId, String accessToken, String unb) throws Exception {
        try {
            long connectionGeneration = this.stopAllGeneration.get();
            HashMap<String, String> headers = new HashMap<String, String>();
            headers.put("Cookie", cookieStr);
            headers.put("User-Agent", BrowserFingerprintProvider.userAgent());
            headers.put("Origin", "https://www.goofish.com");
            headers.put("Host", "wss-goofish.dingtalk.com");
            headers.put("Accept-Encoding", "gzip, deflate, br, zstd");
            headers.put("Accept-Language", "zh-CN,zh;q=0.9");
            headers.put("Cache-Control", "no-cache");
            headers.put("Pragma", "no-cache");
            headers.put("Connection", "Upgrade");
            headers.put("Upgrade", "websocket");
            URI serverUri = new URI(WEBSOCKET_URL);
            XianyuWebSocketClient client = new XianyuWebSocketClient(serverUri, headers, String.valueOf(accountId), this.displayNameUtils, this.wsMessageExecutor);
            client.setMyUserId(unb);
            client.setMessageHandler(this.messageHandler);
            String finalAccessToken = accessToken;
            client.setOnRegistrationSuccess(() -> {
                log.info("\u3010\u8d26\u53f7{}\u3011\u6ce8\u518c\u6210\u529f\u56de\u8c03\u88ab\u89e6\u53d1\uff0c\u5f00\u59cb\u4fdd\u5b58Token\u5230\u6570\u636e\u5e93", (Object)accountId);
                this.tokenService.saveToken(accountId, finalAccessToken);
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Token\u5df2\u6210\u529f\u4fdd\u5b58\u5230\u6570\u636e\u5e93", (Object)accountId);
            });
            client.setOnTokenExpired(() -> this.reconnectExecutor.execute(() -> {
                if (this.isFenced(connectionGeneration)) {
                    return;
                }
                log.warn("\u3010\u8d26\u53f7{}\u3011Token\u5931\u6548(401)\uff0c\u5f02\u6b65\u63d0\u4ea4\u91cd\u8fde\u4efb\u52a1", (Object)accountId);
                if (!this.riskGuardService.isOperationAllowed(accountId, "WS_CONNECT")) {
                    this.forceStopForRiskControl(accountId, "Token\u5931\u6548\u65f6\u8d26\u53f7\u88ab\u98ce\u63a7\u62e6\u622a");
                    return;
                }
                this.connectionRestartFlags.put(accountId, true);
                this.refreshTokenAndReconnect(accountId, connectionGeneration);
            }));
            client.setOnHeartbeatResponse(() -> this.updateHeartbeatResponseTime(accountId));
            client.setOnConnectionClosed(() -> {
                log.warn("\u3010\u8d26\u53f7{}\u3011WebSocket\u8fde\u63a5\u88ab\u5173\u95ed\uff0c\u89e6\u53d1\u81ea\u52a8\u91cd\u8fde...", (Object)accountId);
                Boolean restartFlag = this.connectionRestartFlags.get(accountId);
                boolean isManualRestart = restartFlag != null && restartFlag != false;
                int delay = isManualRestart ? 0 : this.config.getReconnectDelay();
                this.scheduleReconnect(accountId, delay, isManualRestart, connectionGeneration);
            });
            log.info("\u6b63\u5728\u8fde\u63a5WebSocket: {}", (Object)WEBSOCKET_URL);
            log.info("\u8bf7\u6c42\u5934(\u654f\u611f\u5b57\u6bb5\u5df2\u8131\u654f): {}", SensitiveMaskUtils.maskHeaders(headers));
            boolean connected = client.connectBlocking(10L, TimeUnit.SECONDS);
            if (connected) {
                this.webSocketClients.put(accountId, client);
                log.info("\u5f00\u59cbWebSocket\u521d\u59cb\u5316\u6d41\u7a0b: accountId={}", (Object)accountId);
                this.initializer.initialize(client, accessToken, deviceId, String.valueOf(accountId));
                this.startHeartbeat(accountId, client);
                log.info("WebSocket\u8fde\u63a5\u6210\u529f: accountId={}", (Object)accountId);
                log.info("\u8fde\u63a5\u72b6\u6001: isOpen={}, isClosed={}", (Object)client.isOpen(), (Object)client.isClosed());
                this.operationLogService.log(accountId, "CONNECT", "WEBSOCKET", "WebSocket\u8fde\u63a5\u6210\u529f", 1, "WEBSOCKET", String.valueOf(accountId), null, null, null, null);
                return true;
            }
            log.error("WebSocket\u8fde\u63a5\u5931\u8d25: accountId={}", (Object)accountId);
            log.error("\u8fde\u63a5\u72b6\u6001: isOpen={}, isClosed={}", (Object)client.isOpen(), (Object)client.isClosed());
            this.operationLogService.log(accountId, "CONNECT", "WEBSOCKET", "WebSocket\u8fde\u63a5\u5931\u8d25", 0, "WEBSOCKET", String.valueOf(accountId), null, null, null, null);
            return false;
        }
        catch (Exception e) {
            log.error("\u8fde\u63a5WebSocket\u5f02\u5e38: accountId={}", (Object)accountId, (Object)e);
            this.operationLogService.log(accountId, "CONNECT", "WEBSOCKET", "WebSocket\u8fde\u63a5\u5f02\u5e38: " + e.getMessage(), 0, "WEBSOCKET", String.valueOf(accountId), null, null, null, null);
            throw e;
        }
    }

    @Override
    public boolean stopWebSocket(Long accountId) {
        return this.withAccountLifecycleLock(accountId, () -> this.stopWebSocketInternal(accountId));
    }

    private boolean stopWebSocketInternal(Long accountId) {
        try {
            log.info("\u505c\u6b62WebSocket\u8fde\u63a5: accountId={}", (Object)accountId);
            Future<?> reconnectTask = this.reconnectTasks.remove(accountId);
            if (reconnectTask != null) {
                reconnectTask.cancel(false);
            }
            this.reconnectAttemptCounts.remove(accountId);
            this.lastDisconnectNotifyTimes.remove(accountId);
            this.lastHeartbeatResponseTimes.remove(accountId);
            this.lastHeartbeatSendTimes.remove(accountId);
            this.lastTokenRefreshTimes.remove(accountId);
            this.connectionRestartFlags.remove(accountId);
            this.stopHeartbeat(accountId);
            XianyuWebSocketClient client = this.webSocketClients.remove(accountId);
            if (client != null) {
                client.setIntentionalClose(true);
                client.close();
                log.info("WebSocket\u8fde\u63a5\u5df2\u5173\u95ed: accountId={}", (Object)accountId);
                this.operationLogService.log(accountId, "DISCONNECT", "WEBSOCKET", "WebSocket\u8fde\u63a5\u5df2\u5173\u95ed", 1, "WEBSOCKET", String.valueOf(accountId), null, null, null, null);
                return true;
            }
            log.warn("WebSocket\u8fde\u63a5\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
            return false;
        }
        catch (Exception e) {
            log.error("\u505c\u6b62WebSocket\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return false;
        }
    }

    @Override
    public boolean isConnected(Long accountId) {
        XianyuWebSocketClient client = this.webSocketClients.get(accountId);
        return client != null && client.isConnected();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void stopAllWebSockets() {
        Object object = this.stopAllLock;
        synchronized (object) {
            this.stoppingAll = true;
            long fenceGeneration = this.stopAllGeneration.incrementAndGet();
            log.info("\u505c\u6b62\u6240\u6709WebSocket\u8fde\u63a5\u5e76\u5efa\u7acb\u5168\u5c40\u542f\u52a8\u6805\u680f: generation={}", (Object)fenceGeneration);
            Object object2 = this.startupTaskLock;
            synchronized (object2) {
                if (this.startupTask != null && !this.startupTask.isDone()) {
                    this.startupTask.cancel(true);
                }
            }
            java.util.Set<Long> accountIds = ConcurrentHashMap.newKeySet();
            accountIds.addAll(this.webSocketClients.keySet());
            accountIds.addAll(this.startsInFlight);
            accountIds.addAll(this.reconnectTasks.keySet());
            accountIds.addAll(this.tokenRefreshTasks.keySet());
            try {
                for (Long accountId : accountIds) {
                    this.stopWebSocket(accountId);
                }
            }
            finally {
                this.stoppingAll = false;
            }
        }
    }

    @Override
    public Map<Long, Boolean> getAllConnectionStates() {
        LinkedHashMap<Long, Boolean> states = new LinkedHashMap<Long, Boolean>();
        this.webSocketClients.forEach((accountId, client) -> states.put((Long)accountId, client != null && client.isConnected()));
        return states;
    }

    @Override
    public void forceStopForRiskControl(Long accountId, String reason) {
        if (accountId == null || accountId <= 0L) {
            return;
        }
        this.withAccountLifecycleLock(accountId, () -> {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u98ce\u63a7\u7194\u65ad\uff0c\u505c\u6b62WebSocket\u5e76\u53d6\u6d88\u91cd\u8fde: {}", (Object)accountId, (Object)reason);
            this.stopWebSocketInternal(accountId);
            return true;
        });
    }

    @Override
    public void startAccountsStaggeredAsync(List<Long> accountIds) {
        this.startAccountsStaggeredAsync(accountIds, ignored -> {}, () -> {});
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public Future<?> startAccountsStaggeredAsync(List<Long> accountIds, Consumer<Long> onAccountProcessed, final Runnable onComplete) {
        if (accountIds == null || accountIds.isEmpty()) {
            if (onComplete != null) {
                onComplete.run();
            }
            return CompletableFuture.completedFuture(null);
        }
        List<Long> accountSnapshot = accountIds.stream().filter(Objects::nonNull).distinct().toList();
        if (accountSnapshot.isEmpty()) {
            if (onComplete != null) {
                onComplete.run();
            }
            return CompletableFuture.completedFuture(null);
        }
        final long runGeneration = this.stopAllGeneration.get();
        FutureTask<Void> task = new FutureTask<Void>(() -> {
            for (int index = 0; index < accountSnapshot.size(); ++index) {
                Long accountId = (Long)accountSnapshot.get(index);
                if (Thread.currentThread().isInterrupted() || this.isFenced(runGeneration)) {
                    return null;
                }
                try {
                    if (this.stoppingAccounts.contains(accountId)) {
                        log.info("\u8d26\u53f7\u6b63\u5728\u5220\u9664\uff0c\u8df3\u8fc7\u540e\u53f0\u9519\u5cf0\u542f\u52a8: accountId={}", (Object)accountId);
                    } else if (this.riskGuardService.isOperationAllowed(accountId, "WS_CONNECT")) {
                        this.startWebSocketForGeneration(accountId, runGeneration);
                    } else {
                        log.info("\u8d26\u53f7\u98ce\u63a7\u72b6\u6001\u7981\u6b62\u540e\u53f0\u542f\u52a8: accountId={}", (Object)accountId);
                    }
                }
                catch (Throwable e) {
                    log.warn("\u540e\u53f0\u9519\u5cf0\u542f\u52a8\u5355\u4e2a\u8d26\u53f7\u5931\u8d25\uff0c\u7ee7\u7eed\u5904\u7406\u540e\u7eed\u8d26\u53f7: accountId={}", (Object)accountId, (Object)e);
                }
                finally {
                    if (onAccountProcessed != null) {
                        try {
                            onAccountProcessed.accept(accountId);
                        }
                        catch (Throwable e) {
                            log.warn("\u66f4\u65b0\u8d26\u53f7\u542f\u52a8\u8fdb\u5ea6\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
                        }
                    }
                }
                if (index >= accountSnapshot.size() - 1) continue;
                try {
                    Thread.sleep(this.nextStartupDelayMillis());
                    continue;
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            return null;
        }){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            protected void done() {
                Object object = WebSocketServiceImpl.this.startupTaskLock;
                synchronized (object) {
                    if (WebSocketServiceImpl.this.startupTask == this) {
                        WebSocketServiceImpl.this.startupTask = null;
                    }
                }
                if (!this.isCancelled() && !WebSocketServiceImpl.this.isFenced(runGeneration) && onComplete != null) {
                    try {
                        onComplete.run();
                    }
                    catch (Throwable e) {
                        log.warn("\u5b8c\u6210\u8d26\u53f7\u542f\u52a8\u540e\u7684\u56de\u8c03\u5931\u8d25", e);
                    }
                }
            }
        };
        Object object = this.startupTaskLock;
        synchronized (object) {
            if (this.stoppingAll) {
                task.cancel(false);
                return task;
            }
            if (this.startupTask != null && !this.startupTask.isDone()) {
                return this.startupTask;
            }
            this.startupTask = task;
            this.startupExecutor.execute(task);
        }
        return task;
    }

    long nextStartupDelayMillis() {
        return ThreadLocalRandom.current().nextLong(3000L, 8001L);
    }

    private boolean isFenced(long expectedGeneration) {
        return this.stoppingAll || this.stopAllGeneration.get() != expectedGeneration;
    }

    private void startHeartbeat(Long accountId, XianyuWebSocketClient client) {
        long taskGeneration = this.stopAllGeneration.get();
        long currentTime = System.currentTimeMillis() / 1000L;
        this.lastHeartbeatResponseTimes.put(accountId, currentTime);
        this.lastHeartbeatSendTimes.put(accountId, currentTime);
        try {
            if (client.isConnected()) {
                client.sendHeartbeat();
                log.info("\u3010\u8d26\u53f7{}\u3011\u5df2\u53d1\u9001\u521d\u59cb\u5fc3\u8df3", (Object)accountId);
            }
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u521d\u59cb\u5fc3\u8df3\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
        }
        ScheduledFuture<?> heartbeatTask = this.heartbeatScheduler.scheduleAtFixedRate(() -> {
            try {
                Long lastResponseTime;
                long now = System.currentTimeMillis() / 1000L;
                Long lastSendTime = this.lastHeartbeatSendTimes.get(accountId);
                int heartbeatJitter = ThreadLocalRandom.current().nextInt(-2, 3);
                long heartbeatInterval = Math.max(10, this.config.getHeartbeatInterval() + heartbeatJitter);
                if ((lastSendTime == null || now - lastSendTime >= heartbeatInterval) && client.isConnected()) {
                    client.sendHeartbeat();
                    this.lastHeartbeatSendTimes.put(accountId, now);
                    log.debug("\u3010\u8d26\u53f7{}\u3011\u5fc3\u8df3\u5df2\u53d1\u9001", (Object)accountId);
                }
                if ((lastResponseTime = this.lastHeartbeatResponseTimes.get(accountId)) != null) {
                    long timeout = this.config.getHeartbeatInterval() + this.config.getHeartbeatTimeout();
                    if (now - lastResponseTime > timeout) {
                        log.warn("\u3010\u8d26\u53f7{}\u3011\u5fc3\u8df3\u54cd\u5e94\u8d85\u65f6\uff08{}\u79d2\u65e0\u54cd\u5e94\uff0c\u8d85\u65f6\u9608\u503c{}\u79d2\uff09\uff0c\u8fde\u63a5\u53ef\u80fd\u5df2\u65ad\u5f00", new Object[]{accountId, now - lastResponseTime, timeout});
                        this.handleConnectionLost(accountId, taskGeneration);
                    }
                }
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u5fc3\u8df3\u4efb\u52a1\u5f02\u5e38", (Object)accountId, (Object)e);
            }
        }, 1L, 1L, TimeUnit.SECONDS);
        this.heartbeatTasks.put(accountId, heartbeatTask);
        log.info("\u5fc3\u8df3\u4efb\u52a1\u5df2\u542f\u52a8: accountId={}, \u5fc3\u8df3\u95f4\u9694{}\u79d2, \u8d85\u65f6\u9608\u503c{}+{}\u79d2", new Object[]{accountId, this.config.getHeartbeatInterval(), this.config.getHeartbeatInterval(), this.config.getHeartbeatTimeout()});
        this.startTokenRefresh(accountId);
    }

    private void startTokenRefresh(Long accountId) {
        long taskGeneration = this.stopAllGeneration.get();
        long currentTime = System.currentTimeMillis() / 1000L;
        this.lastTokenRefreshTimes.put(accountId, currentTime);
        log.info("\u3010\u8d26\u53f7{}\u3011Token\u5237\u65b0\u4efb\u52a1\u5df2\u542f\u52a8: \u5237\u65b0\u95f4\u9694{}\u79d2({}\u5c0f\u65f6), \u9996\u6b21\u5237\u65b0\u5c06\u5728{}\u5c0f\u65f6\u540e", new Object[]{accountId, this.config.getTokenRefreshInterval(), this.config.getTokenRefreshInterval() / 3600, this.config.getTokenRefreshInterval() / 3600});
        ScheduledFuture<?> tokenRefreshTask = this.tokenRefreshScheduler.scheduleAtFixedRate(() -> {
            try {
                if (this.isFenced(taskGeneration) || this.stoppingAccounts.contains(accountId)) {
                    return;
                }
                Long lastRefreshTime = this.lastTokenRefreshTimes.get(accountId);
                if (lastRefreshTime == null) {
                    return;
                }
                long now = System.currentTimeMillis() / 1000L;
                long elapsedSeconds = now - lastRefreshTime;
                if (elapsedSeconds >= (long)this.config.getTokenRefreshInterval()) {
                    long elapsedHours = elapsedSeconds / 3600L;
                    log.info("\u3010\u8d26\u53f7{}\u3011Token\u5df2\u4f7f\u7528{}\u5c0f\u65f6\uff08\u5237\u65b0\u95f4\u9694{}\u5c0f\u65f6\uff09\uff0c\u51c6\u5907\u5237\u65b0\u5e76\u91cd\u8fde...", new Object[]{accountId, elapsedHours, this.config.getTokenRefreshInterval() / 3600});
                    this.connectionRestartFlags.put(accountId, true);
                    this.refreshTokenAndReconnect(accountId, taskGeneration);
                } else if (elapsedSeconds % 600L == 0L) {
                    long remainingSeconds = (long)this.config.getTokenRefreshInterval() - elapsedSeconds;
                    log.debug("\u3010\u8d26\u53f7{}\u3011Token\u5237\u65b0\u5012\u8ba1\u65f6: \u8fd8\u6709{}\u5206\u949f", (Object)accountId, (Object)(remainingSeconds / 60L));
                }
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011Token\u5237\u65b0\u68c0\u67e5\u5931\u8d25", (Object)accountId, (Object)e);
            }
        }, 60L, 60L, TimeUnit.SECONDS);
        this.tokenRefreshTasks.put(accountId, tokenRefreshTask);
    }

    private void refreshTokenAndReconnect(Long accountId) {
        this.refreshTokenAndReconnect(accountId, this.stopAllGeneration.get());
    }

    private void refreshTokenAndReconnect(Long accountId, long expectedGeneration) {
        if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
            return;
        }
        this.withAccountLifecycleLock(accountId, () -> {
            if (!this.isFenced(expectedGeneration) && !this.stoppingAccounts.contains(accountId)) {
                this.refreshTokenAndReconnectLocked(accountId, expectedGeneration);
            }
            return true;
        });
    }

    private void refreshTokenAndReconnectLocked(Long accountId, long expectedGeneration) {
        try {
            if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
                log.info("\u8d26\u53f7\u5904\u4e8e\u5220\u9664\u6216\u5168\u5c40\u505c\u6b62\u671f\u95f4\uff0c\u8df3\u8fc7Token\u5237\u65b0\u4e0e\u91cd\u8fde: accountId={}", (Object)accountId);
                return;
            }
            if (!this.riskGuardService.isOperationAllowed(accountId, "WS_CONNECT")) {
                this.forceStopForRiskControl(accountId, "Token\u7eed\u671f\u65f6\u8d26\u53f7\u5904\u4e8e\u98ce\u63a7\u62e6\u622a\u72b6\u6001");
                return;
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0Token\u5e76\u91cd\u8fde...", (Object)accountId);
            try {
                if (this.cookieRefreshService != null) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u5237\u65b0Token\u524d\u5148\u68c0\u67e5Cookie\u767b\u5f55\u72b6\u6001...", (Object)accountId);
                    boolean cookieOk = this.cookieRefreshService.checkLoginStatusQuietly(accountId);
                    if (!cookieOk) {
                        log.warn("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u5931\u6548(hasLogin)\uff0c\u89e6\u53d1\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\uff08\u5bf9\u9f50Python\u7684_refresh_cookies_via_browser\uff09...", (Object)accountId);
                        boolean browserRefreshOk = this.cookieRefreshService.refreshCookie(accountId);
                        if (browserRefreshOk) {
                            log.info("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u6210\u529f\uff0c\u7ee7\u7eed\u91cd\u8fde", (Object)accountId);
                        } else {
                            log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u548c\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5747\u5931\u8d25\uff0cCookie\u53ef\u80fd\u5df2\u5f7b\u5e95\u8fc7\u671f", (Object)accountId);
                        }
                    }
                }
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u5237\u65b0Token\u524dCookie\u68c0\u67e5/\u515c\u5e95\u5237\u65b0\u5f02\u5e38\uff0c\u7ee7\u7eed\u5c1d\u8bd5\u91cd\u8fde: {}", (Object)accountId, (Object)e.getMessage());
            }
            this.stopWebSocket(accountId);
            this.tokenService.clearToken(accountId);
            boolean success = this.startWebSocketForGeneration(accountId, expectedGeneration);
            if (success) {
                this.lastTokenRefreshTimes.put(accountId, System.currentTimeMillis() / 1000L);
                AtomicInteger attemptCount = this.reconnectAttemptCounts.get(accountId);
                if (attemptCount != null) {
                    attemptCount.set(0);
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Token\u5237\u65b0\u5e76\u91cd\u8fde\u6210\u529f", (Object)accountId);
            } else {
                log.error("\u3010\u8d26\u53f7{}\u3011\u274c Token\u5237\u65b0\u5e76\u91cd\u8fde\u5931\u8d25\uff0c\u5c06\u5728{}\u79d2\u540e\u91cd\u8bd5", (Object)accountId, (Object)this.config.getTokenRetryInterval());
                this.reconnectExecutor.schedule(() -> {
                    if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
                        return;
                    }
                    log.info("\u3010\u8d26\u53f7{}\u3011Token\u5237\u65b0\u91cd\u8bd5\u95f4\u9694\u5df2\u5230\uff0c\u5f00\u59cb\u91cd\u8bd5...", (Object)accountId);
                    this.refreshTokenAndReconnect(accountId, expectedGeneration);
                }, (long)this.config.getTokenRetryInterval(), TimeUnit.SECONDS);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011Token\u5237\u65b0\u5e76\u91cd\u8fde\u5f02\u5e38\uff0c\u5c06\u5728{}\u79d2\u540e\u91cd\u8bd5", new Object[]{accountId, this.config.getTokenRetryInterval(), e});
            this.reconnectExecutor.schedule(() -> {
                if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
                    return;
                }
                log.info("\u3010\u8d26\u53f7{}\u3011Token\u5237\u65b0\u91cd\u8bd5\u95f4\u9694\u5df2\u5230\uff0c\u5f00\u59cb\u91cd\u8bd5...", (Object)accountId);
                this.refreshTokenAndReconnect(accountId, expectedGeneration);
            }, (long)this.config.getTokenRetryInterval(), TimeUnit.SECONDS);
        }
    }

    private void handleConnectionLost(Long accountId) {
        log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u8fde\u63a5\u4e22\u5931\uff08\u5fc3\u8df3\u8d85\u65f6\uff09\uff0c\u51c6\u5907\u91cd\u8fde...", (Object)accountId);
        this.scheduleReconnect(accountId, this.config.getReconnectDelay(), false);
    }

    private void handleConnectionLost(Long accountId, long expectedGeneration) {
        log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u8fde\u63a5\u4e22\u5931\uff08\u5fc3\u8df3\u8d85\u65f6\uff09\uff0c\u51c6\u5907\u91cd\u8fde...", (Object)accountId);
        this.scheduleReconnect(accountId, this.config.getReconnectDelay(), false, expectedGeneration);
    }

    private void scheduleReconnect(Long accountId, int delaySeconds, boolean isManualRestart) {
        this.scheduleReconnect(accountId, delaySeconds, isManualRestart, this.stopAllGeneration.get());
    }

    private void scheduleReconnect(Long accountId, int delaySeconds, boolean isManualRestart, long expectedGeneration) {
        if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
            log.info("\u8d26\u53f7\u6b63\u5728\u5220\u9664\uff0c\u8df3\u8fc7\u91cd\u8fde\u8c03\u5ea6: accountId={}", (Object)accountId);
            return;
        }
        if (!this.riskGuardService.isOperationAllowed(accountId, "WS_CONNECT")) {
            this.forceStopForRiskControl(accountId, "\u98ce\u63a7\u72b6\u6001\u7981\u6b62WebSocket\u91cd\u8fde");
            return;
        }
        Future<?> existingTask = this.reconnectTasks.get(accountId);
        if (existingTask != null && !existingTask.isDone()) {
            log.debug("\u3010\u8d26\u53f7{}\u3011\u5df2\u6709\u91cd\u8fde\u4efb\u52a1\u5728\u6267\u884c\uff0c\u8df3\u8fc7", (Object)accountId);
            return;
        }
        if (isManualRestart) {
            this.connectionRestartFlags.put(accountId, false);
        }
        AtomicInteger attemptCount = this.reconnectAttemptCounts.computeIfAbsent(accountId, k -> new AtomicInteger(0));
        int currentAttempt = attemptCount.incrementAndGet();
        int actualDelay = isManualRestart ? delaySeconds : Math.min(delaySeconds * (int)Math.pow(2.0, Math.min(currentAttempt - 1, 6)), 300);
        log.info("\u3010\u8d26\u53f7{}\u3011\u8ba1\u5212{}\u79d2\u540e\u6267\u884c\u91cd\u8fde\uff08\u7b2c{}\u6b21\u5c1d\u8bd5\uff09...", new Object[]{accountId, actualDelay, currentAttempt});
        ScheduledFuture<?> reconnectTask = this.reconnectExecutor.schedule(() -> {
            try {
                if (this.isFenced(expectedGeneration) || this.stoppingAccounts.contains(accountId)) {
                    this.reconnectTasks.remove(accountId);
                    return;
                }
                this.reconnectTasks.remove(accountId);
                this.stopWebSocket(accountId);
                try {
                    if (this.cookieRefreshService != null) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u91cd\u8fde\u524d\u5148\u68c0\u67e5Cookie\u767b\u5f55\u72b6\u6001...", (Object)accountId);
                        boolean cookieOk = this.cookieRefreshService.checkLoginStatusQuietly(accountId);
                        if (!cookieOk) {
                            log.warn("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u5931\u6548(hasLogin)\uff0c\u91cd\u8fde\u524d\u89e6\u53d1\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\uff08\u5bf9\u9f50Python\uff09...", (Object)accountId);
                            boolean browserRefreshOk = this.cookieRefreshService.refreshCookie(accountId);
                            if (browserRefreshOk) {
                                log.info("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u6210\u529f\uff0c\u7ee7\u7eed\u91cd\u8fde", (Object)accountId);
                            } else {
                                log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u548c\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5747\u5931\u8d25\uff0c\u91cd\u8fde\u53ef\u80fd\u5931\u8d25", (Object)accountId);
                            }
                        }
                    }
                }
                catch (Exception e) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u91cd\u8fde\u524dCookie\u68c0\u67e5/\u515c\u5e95\u5237\u65b0\u5f02\u5e38\uff0c\u7ee7\u7eed\u5c1d\u8bd5\u91cd\u8fde: {}", (Object)accountId, (Object)e.getMessage());
                }
                boolean success = this.startWebSocketForGeneration(accountId, expectedGeneration);
                if (success) {
                    attemptCount.set(0);
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u91cd\u8fde\u6210\u529f", (Object)accountId);
                    this.operationLogService.log(accountId, "RECONNECT", "WEBSOCKET", isManualRestart ? "\u4e3b\u52a8\u91cd\u542f\u8fde\u63a5\u6210\u529f" : "\u5f02\u5e38\u65ad\u5f00\u540e\u91cd\u8fde\u6210\u529f", 1, "WEBSOCKET", String.valueOf(accountId), null, null, null, null);
                } else {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u91cd\u8fde\u5931\u8d25\uff08\u7b2c{}\u6b21\uff09\uff0c\u5c06\u7ee7\u7eed\u5c1d\u8bd5...", (Object)accountId, (Object)currentAttempt);
                    this.operationLogService.log(accountId, "RECONNECT", "WEBSOCKET", "\u91cd\u8fde\u5931\u8d25\uff08\u7b2c" + currentAttempt + "\u6b21\uff09", 0, "WEBSOCKET", String.valueOf(accountId), null, null, null, null);
                    if (currentAttempt >= 3) {
                        this.triggerWsDisconnectNotify(accountId);
                    }
                    this.scheduleReconnect(accountId, this.config.getReconnectDelay(), false, expectedGeneration);
                }
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u91cd\u8fde\u5f02\u5e38\uff0c\u5c06\u7ee7\u7eed\u5c1d\u8bd5...", (Object)accountId, (Object)e);
                this.scheduleReconnect(accountId, this.config.getReconnectDelay(), false, expectedGeneration);
            }
        }, (long)actualDelay, TimeUnit.SECONDS);
        this.reconnectTasks.put(accountId, reconnectTask);
    }

    public void updateHeartbeatResponseTime(Long accountId) {
        this.lastHeartbeatResponseTimes.put(accountId, System.currentTimeMillis() / 1000L);
    }

    private void stopHeartbeat(Long accountId) {
        Future<?> reconnectTask;
        ScheduledFuture<?> tokenRefreshTask;
        ScheduledFuture<?> heartbeatTask = this.heartbeatTasks.remove(accountId);
        if (heartbeatTask != null) {
            heartbeatTask.cancel(false);
            log.info("\u5fc3\u8df3\u4efb\u52a1\u5df2\u505c\u6b62: accountId={}", (Object)accountId);
        }
        if ((tokenRefreshTask = this.tokenRefreshTasks.remove(accountId)) != null) {
            tokenRefreshTask.cancel(false);
            log.info("Token\u5237\u65b0\u4efb\u52a1\u5df2\u505c\u6b62: accountId={}", (Object)accountId);
        }
        if ((reconnectTask = this.reconnectTasks.remove(accountId)) != null) {
            reconnectTask.cancel(false);
            log.info("\u91cd\u8fde\u4efb\u52a1\u5df2\u53d6\u6d88: accountId={}", (Object)accountId);
        }
        this.lastHeartbeatResponseTimes.remove(accountId);
        this.lastHeartbeatSendTimes.remove(accountId);
        this.lastTokenRefreshTimes.remove(accountId);
        this.connectionRestartFlags.remove(accountId);
    }

    @Override
    public boolean sendMessage(Long accountId, String cid, String toId, String text) {
        try {
            log.info("\u53d1\u9001\u6d88\u606f: accountId={}, cid={}, toId={}, textLength={}", new Object[]{accountId, cid, toId, text == null ? 0 : text.length()});
            XianyuWebSocketClient client = this.webSocketClients.get(accountId);
            if (client == null) {
                log.error("WebSocket\u5ba2\u6237\u7aef\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return false;
            }
            if (!client.isConnected()) {
                log.error("WebSocket\u672a\u8fde\u63a5: accountId={}", (Object)accountId);
                return false;
            }
            client.sendMessage(cid, toId, text);
            return true;
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u6d88\u606f\u5931\u8d25: accountId={}, cid={}, toId={}", new Object[]{accountId, cid, toId, e});
            return false;
        }
    }

    @Override
    public boolean sendMessageWithResult(Long accountId, String cid, String toId, String text) {
        return this.sendMessageAwaitAck(accountId, cid, toId, text) == WsSendStatus.ACK_OK;
    }

    @Override
    public WsSendStatus sendMessageAwaitAck(Long accountId, String cid, String toId, String text) {
        try {
            log.info("\u53d1\u9001\u6d88\u606f(\u7b49\u5f85ACK): accountId={}, cid={}, toId={}, textLength={}", new Object[]{accountId, cid, toId, text == null ? 0 : text.length()});
            XianyuWebSocketClient client = this.webSocketClients.get(accountId);
            if (client == null) {
                log.error("WebSocket\u5ba2\u6237\u7aef\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return WsSendStatus.NOT_CONNECTED;
            }
            if (!client.isConnected()) {
                log.error("WebSocket\u672a\u8fde\u63a5: accountId={}", (Object)accountId);
                return WsSendStatus.NOT_CONNECTED;
            }
            return client.sendMessageAwaitAck(cid, toId, text);
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u6d88\u606f\u5931\u8d25: accountId={}, cid={}, toId={}", new Object[]{accountId, cid, toId, e});
            return WsSendStatus.ACK_FAIL;
        }
    }

    @Override
    public void completePendingResponse(Long accountId, String mid, int code) {
        XianyuWebSocketClient client = this.webSocketClients.get(accountId);
        if (client != null) {
            client.completePendingResponse(mid, code);
        }
    }

    @Override
    public boolean sendImageMessage(Long accountId, String cid, String toId, String imageUrl, int width, int height) {
        try {
            log.info("\u53d1\u9001\u56fe\u7247\u6d88\u606f: accountId={}, cid={}, toId={}, size={}x{}", new Object[]{accountId, cid, toId, width, height});
            XianyuWebSocketClient client = this.webSocketClients.get(accountId);
            if (client == null) {
                log.error("WebSocket\u5ba2\u6237\u7aef\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return false;
            }
            if (!client.isConnected()) {
                log.error("WebSocket\u672a\u8fde\u63a5: accountId={}", (Object)accountId);
                return false;
            }
            client.sendImageMessage(cid, toId, imageUrl, width, height);
            return true;
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u56fe\u7247\u6d88\u606f\u5931\u8d25: accountId={}, cid={}, toId={}", new Object[]{accountId, cid, toId, e});
            return false;
        }
    }

    @Override
    public boolean sendImageMessageWithResult(Long accountId, String cid, String toId, String imageUrl, int width, int height) {
        return this.sendImageMessageAwaitAck(accountId, cid, toId, imageUrl, width, height) == WsSendStatus.ACK_OK;
    }

    @Override
    public WsSendStatus sendImageMessageAwaitAck(Long accountId, String cid, String toId, String imageUrl, int width, int height) {
        try {
            log.info("\u53d1\u9001\u56fe\u7247\u6d88\u606f(\u7b49\u5f85ACK): accountId={}, cid={}, toId={}, size={}x{}", new Object[]{accountId, cid, toId, width, height});
            XianyuWebSocketClient client = this.webSocketClients.get(accountId);
            if (client == null) {
                log.error("WebSocket\u5ba2\u6237\u7aef\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return WsSendStatus.NOT_CONNECTED;
            }
            if (!client.isConnected()) {
                log.error("WebSocket\u672a\u8fde\u63a5: accountId={}", (Object)accountId);
                return WsSendStatus.NOT_CONNECTED;
            }
            return client.sendImageMessageAwaitAck(cid, toId, imageUrl, width, height);
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u56fe\u7247\u6d88\u606f\u5931\u8d25: accountId={}, cid={}, toId={}", new Object[]{accountId, cid, toId, e});
            return WsSendStatus.ACK_FAIL;
        }
    }

    @PreDestroy
    public void cleanup() {
        log.info("\u5e94\u7528\u5173\u95ed\uff0c\u6e05\u7406WebSocket\u8d44\u6e90");
        this.stopAllWebSockets();
        this.shutdownGracefully(this.startupExecutor);
        this.shutdownGracefully(this.heartbeatScheduler);
        this.shutdownGracefully(this.tokenRefreshScheduler);
        this.shutdownGracefully(this.reconnectExecutor);
        this.shutdownGracefully(this.wsMessageExecutor);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean withAccountLifecycleLock(Long accountId, BooleanSupplier action) {
        if (accountId == null || accountId <= 0L) {
            return false;
        }
        ReentrantLock lifecycleLock = this.accountLifecycleLocks.computeIfAbsent(accountId, ignored -> new ReentrantLock());
        lifecycleLock.lock();
        try {
            boolean bl = action.getAsBoolean();
            return bl;
        }
        finally {
            lifecycleLock.unlock();
        }
    }

    private void shutdownGracefully(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30L, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }
        catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void triggerWsDisconnectNotify(Long accountId) {
        try {
            if (this.emailNotifyService == null || !this.emailNotifyService.isWsDisconnectNotifyEnabled()) {
                return;
            }
            Long lastNotifyTime = this.lastDisconnectNotifyTimes.get(accountId);
            long now = System.currentTimeMillis();
            if (lastNotifyTime != null && now - lastNotifyTime < 600000L) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u90ae\u4ef6\u901a\u77e5\u9632\u6296\u4e2d\uff0c\u8df3\u8fc7\u672c\u6b21\u53d1\u9001", (Object)accountId);
                return;
            }
            this.lastDisconnectNotifyTimes.put(accountId, now);
            String accountNote = "";
            try {
                XianyuAccount account = (XianyuAccount)this.xianyuAccountMapper.selectById(accountId);
                if (account != null) {
                    accountNote = account.getAccountNote() != null ? account.getAccountNote() : "";
                }
            }
            catch (Exception e) {
                log.debug("\u83b7\u53d6\u8d26\u53f7\u5907\u6ce8\u5931\u8d25: {}", (Object)e.getMessage());
            }
            this.emailNotifyService.sendWsDisconnectNotifyEmail(accountId, accountNote);
        }
        catch (Exception e) {
            log.warn("\u89e6\u53d1WebSocket\u65ad\u5f00\u8fde\u63a5\u90ae\u4ef6\u901a\u77e5\u5f02\u5e38: {}", (Object)e.getMessage());
        }
    }
}

