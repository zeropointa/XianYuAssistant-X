/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.websocket;

import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.websocket.handler.AbstractLwpHandler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class WebSocketMessageRouter {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(WebSocketMessageRouter.class);
    private final Map<String, AbstractLwpHandler> handlerMap = new HashMap<String, AbstractLwpHandler>();
    private volatile boolean initialized = false;
    @Autowired(required=false)
    private List<AbstractLwpHandler> handlers;
    @Autowired
    private AccountService accountService;
    @Lazy
    @Autowired
    private WebSocketService webSocketService;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ensureInitialized() {
        if (!this.initialized) {
            WebSocketMessageRouter webSocketMessageRouter = this;
            synchronized (webSocketMessageRouter) {
                if (!this.initialized) {
                    this.registerHandlers();
                    this.initialized = true;
                }
            }
        }
    }

    private void registerHandlers() {
        if (this.handlers == null || this.handlers.isEmpty()) {
            log.warn("\u672a\u627e\u5230\u4efb\u4f55WebSocket\u6d88\u606f\u5904\u7406\u5668");
            return;
        }
        for (AbstractLwpHandler handler : this.handlers) {
            String lwpPath = handler.getLwpPath();
            this.handlerMap.put(lwpPath, handler);
            log.info("\u6ce8\u518cWebSocket\u5904\u7406\u5668: {} -> {}", (Object)lwpPath, (Object)handler.getClass().getSimpleName());
        }
        AbstractLwpHandler syncHandler = this.handlerMap.get("/s/para");
        if (syncHandler != null) {
            this.handlerMap.put("/s/sync", syncHandler);
            log.info("\u6ce8\u518cWebSocket\u5904\u7406\u5668: /s/sync -> {}", (Object)syncHandler.getClass().getSimpleName());
        }
        log.info("WebSocket\u6d88\u606f\u8def\u7531\u5668\u521d\u59cb\u5316\u5b8c\u6210\uff0c\u5171\u6ce8\u518c {} \u4e2a\u5904\u7406\u5668", (Object)this.handlerMap.size());
    }

    public void registerHandler(AbstractLwpHandler handler) {
        String lwpPath = handler.getLwpPath();
        this.handlerMap.put(lwpPath, handler);
        log.info("\u624b\u52a8\u6ce8\u518c\u5904\u7406\u5668: {} -> {}", (Object)lwpPath, (Object)handler.getClass().getSimpleName());
    }

    public void route(String accountId, Map<String, Object> messageData) {
        try {
            String lwp;
            this.ensureInitialized();
            Object lwpObj = messageData.get("lwp");
            String string = lwp = lwpObj != null ? lwpObj.toString() : null;
            if (lwp == null) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u65e0lwp\u5b57\u6bb5\u7684\u6d88\u606f\uff0c\u53ef\u80fd\u662f\u54cd\u5e94\u6d88\u606f", (Object)accountId);
                this.handleResponseMessage(accountId, messageData);
                return;
            }
            AbstractLwpHandler handler = this.handlerMap.get(lwp);
            if (handler != null) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u8def\u7531\u6d88\u606f: {} -> {}", new Object[]{accountId, lwp, handler.getClass().getSimpleName()});
                handler.handle(accountId, messageData);
            } else {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230\u5904\u7406\u5668: {}", (Object)accountId, (Object)lwp);
                this.handleUnknownMessage(accountId, messageData);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u8def\u7531\u6d88\u606f\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    private void handleResponseMessage(String accountId, Map<String, Object> messageData) {
        Object code = messageData.get("code");
        if (code == null) {
            this.handleUnknownMessage(accountId, messageData);
            return;
        }
        log.debug("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u54cd\u5e94\u6d88\u606f: code={}", (Object)accountId, code);
        try {
            Map headers;
            Object mid;
            Long accountIdLong = Long.parseLong(accountId);
            Object headersObj = messageData.get("headers");
            if (headersObj instanceof Map && (mid = (headers = (Map)headersObj).get("mid")) != null) {
                int codeValue = Integer.parseInt(code.toString());
                this.webSocketService.completePendingResponse(accountIdLong, mid.toString(), codeValue);
            }
        }
        catch (Exception e) {
            log.warn("\u5b8c\u6210pendingResponse\u5931\u8d25: accountId={}, error={}", (Object)accountId, (Object)e.getMessage());
        }
        try {
            int codeValue = Integer.parseInt(code.toString());
            if (codeValue == 200) {
                Map body;
                Object bodyObj = messageData.get("body");
                if (bodyObj instanceof Map && (body = (Map)bodyObj).containsKey("messageId")) {
                    log.debug("\u3010\u8d26\u53f7{}\u3011\u8bc6\u522b\u4e3a\u6d88\u606f\u53d1\u9001\u54cd\u5e94", (Object)accountId);
                    AbstractLwpHandler handler = this.handlerMap.get("/r/MessageSend/sendByReceiverScope");
                    if (handler != null) {
                        handler.handle(accountId, messageData);
                        return;
                    }
                }
                log.debug("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u6210\u529f\u54cd\u5e94(200)", (Object)accountId);
            } else if (codeValue == 401) {
                log.error("\u3010\u8d26\u53f7{}\u3011Token\u5931\u6548(401)\uff0c\u9700\u8981\u91cd\u65b0\u83b7\u53d6Token", (Object)accountId);
                this.updateCookieStatusIfPresent(accountId, 2);
            } else if (codeValue == 500) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u670d\u52a1\u5668\u9519\u8bef(500)", (Object)accountId);
                this.updateCookieStatusIfPresent(accountId, 2);
            } else {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u77e5\u54cd\u5e94\u7801: {}", (Object)accountId, code);
            }
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790\u54cd\u5e94\u7801\u5931\u8d25: {}", (Object)accountId, code);
        }
    }

    private void handleUnknownMessage(String accountId, Map<String, Object> messageData) {
        log.debug("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u672a\u77e5\u7c7b\u578b\u6d88\u606f", (Object)accountId);
        Object type = messageData.get("type");
        Object lwp = messageData.get("lwp");
        if (lwp != null) {
            log.debug("\u3010\u8d26\u53f7{}\u3011\u672a\u6ce8\u518c\u7684lwp\u8def\u5f84: {}", (Object)accountId, lwp);
        }
        if (type != null) {
            log.debug("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u7c7b\u578b: {}", (Object)accountId, type);
        }
    }

    private void updateCookieStatusIfPresent(String accountId, int status) {
        try {
            Long id = Long.parseLong(accountId);
            this.accountService.updateCookieStatus(id, status);
        }
        catch (NumberFormatException e) {
            log.warn("\u65e0\u6cd5\u89e3\u6790accountId: {}", (Object)accountId);
        }
    }

    public void unregisterHandler(String lwp) {
        this.handlerMap.remove(lwp);
        log.info("\u79fb\u9664\u5904\u7406\u5668: {}", (Object)lwp);
    }

    public Set<String> getRegisteredRoutes() {
        return this.handlerMap.keySet();
    }

    public AbstractLwpHandler getHandler(String lwp) {
        return this.handlerMap.get(lwp);
    }
}

