/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.websocket;

import com.feijimiao.xianyuassistant.websocket.WebSocketMessageHandler;
import com.feijimiao.xianyuassistant.websocket.WebSocketMessageRouter;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DefaultWebSocketMessageHandler
implements WebSocketMessageHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DefaultWebSocketMessageHandler.class);
    @Autowired
    private WebSocketMessageRouter messageRouter;

    @Override
    public void handleMessage(String accountId, Map<String, Object> message) {
        try {
            this.messageRouter.route(accountId, message);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u6d88\u606f\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    @Override
    public void handleHeartbeat(String accountId) {
        log.debug("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u5fc3\u8df3\u54cd\u5e94", (Object)accountId);
    }

    @Override
    public void handleError(String accountId, Exception error) {
        log.error("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5904\u7406\u9519\u8bef: {}", new Object[]{accountId, error.getMessage(), error});
    }
}

