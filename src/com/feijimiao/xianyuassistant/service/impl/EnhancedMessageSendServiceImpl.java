/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.config.WebSocketConfig;
import com.feijimiao.xianyuassistant.enums.WsSendStatus;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.EnhancedMessageSendService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EnhancedMessageSendServiceImpl
implements EnhancedMessageSendService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(EnhancedMessageSendServiceImpl.class);
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private WebSocketConfig config;
    @Autowired
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    private final Map<Long, Long> messageSendCounts = new ConcurrentHashMap<Long, Long>();
    private final Map<Long, Long> messageSendSuccessCounts = new ConcurrentHashMap<Long, Long>();
    private final Map<Long, Long> messageSendFailCounts = new ConcurrentHashMap<Long, Long>();
    private final Random random = new Random();

    @Override
    public EnhancedMessageSendService.MessageSendResult sendMessageWithRetry(Long accountId, String chatId, String toUserId, String message) {
        return this.sendMessageWithRetry(accountId, chatId, toUserId, message, this.config.isSimulateHumanTyping());
    }

    @Override
    public EnhancedMessageSendService.MessageSendResult sendMessageWithRetry(Long accountId, String chatId, String toUserId, String message, boolean simulateHumanDelay) {
        this.messageSendCounts.merge(accountId, 1L, Long::sum);
        if (!this.riskGuardService.isOperationAllowed(accountId, "WS_SEND")) {
            this.messageSendFailCounts.merge(accountId, 1L, Long::sum);
            return EnhancedMessageSendService.MessageSendResult.FAILED;
        }
        if (!this.webSocketService.isConnected(accountId)) {
            log.error("\u3010\u8d26\u53f7{}\u3011WebSocket\u672a\u8fde\u63a5\uff0c\u65e0\u6cd5\u53d1\u9001\u6d88\u606f", (Object)accountId);
            this.messageSendFailCounts.merge(accountId, 1L, Long::sum);
            return EnhancedMessageSendService.MessageSendResult.NOT_CONNECTED;
        }
        if (simulateHumanDelay) {
            this.simulateHumanTypingDelay(message);
        }
        int maxAttempts = this.config.getMessageRetryAttempts();
        long retryDelay = this.config.getMessageRetryDelay();
        for (int attempt = 1; attempt <= maxAttempts; ++attempt) {
            try {
                log.info("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001\u6d88\u606f (\u5c1d\u8bd5 {}/{}): chatId={}, toUserId={}, messageLength={}", new Object[]{accountId, attempt, maxAttempts, chatId, toUserId, message == null ? 0 : message.length()});
                this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.WS_SEND);
                WsSendStatus status = this.webSocketService.sendMessageAwaitAck(accountId, chatId, toUserId, message);
                if (status == WsSendStatus.ACK_OK) {
                    this.messageSendSuccessCounts.merge(accountId, 1L, Long::sum);
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u6d88\u606f\u53d1\u9001\u6210\u529f: chatId={}, toUserId={}", new Object[]{accountId, chatId, toUserId});
                    return EnhancedMessageSendService.MessageSendResult.SUCCESS;
                }
                if (status == WsSendStatus.ACK_TIMEOUT) {
                    this.messageSendFailCounts.merge(accountId, 1L, Long::sum);
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f ACK \u8d85\u65f6\uff0c\u7ed3\u679c\u4e0d\u786e\u5b9a\uff0c\u4e0d\u6267\u884c\u91cd\u8bd5", (Object)accountId);
                    return EnhancedMessageSendService.MessageSendResult.ACK_TIMEOUT;
                }
                if (status == WsSendStatus.NOT_CONNECTED) {
                    this.messageSendFailCounts.merge(accountId, 1L, Long::sum);
                    return EnhancedMessageSendService.MessageSendResult.NOT_CONNECTED;
                }
                if (status != WsSendStatus.ACK_FAIL) continue;
                log.warn("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u53d1\u9001\u5931\u8d25 (\u5c1d\u8bd5 {}/{})", new Object[]{accountId, attempt, maxAttempts});
                if (attempt >= maxAttempts) continue;
                long backoff = retryDelay * (long)attempt + ThreadLocalRandom.current().nextLong(0L, 401L);
                Thread.sleep(backoff);
                continue;
            }
            catch (InterruptedException e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u53d1\u9001\u88ab\u4e2d\u65ad", (Object)accountId, (Object)e);
                Thread.currentThread().interrupt();
                break;
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u53d1\u9001\u5f02\u5e38 (\u5c1d\u8bd5 {}/{})", new Object[]{accountId, attempt, maxAttempts, e});
                if (attempt >= maxAttempts) continue;
                try {
                    Thread.sleep(retryDelay);
                    continue;
                }
                catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        this.messageSendFailCounts.merge(accountId, 1L, Long::sum);
        log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u6d88\u606f\u53d1\u9001\u5931\u8d25\uff0c\u91cd\u8bd5\u6b21\u6570\u8017\u5c3d: chatId={}, toUserId={}", new Object[]{accountId, chatId, toUserId});
        return EnhancedMessageSendService.MessageSendResult.RETRY_EXHAUSTED;
    }

    private void simulateHumanTypingDelay(String message) {
        try {
            double baseDelay = this.random.nextDouble();
            double typingDelay = (double)message.length() * (0.1 + this.random.nextDouble() * 0.2);
            double totalDelay = baseDelay + typingDelay;
            totalDelay = Math.min(totalDelay, 10.0);
            log.debug("\u6a21\u62df\u4eba\u5de5\u8f93\u5165\u5ef6\u8fdf: {}\u79d2 (\u6d88\u606f\u957f\u5ea6: {})", (Object)String.format("%.2f", totalDelay), (Object)message.length());
            Thread.sleep((long)(totalDelay * 1000.0));
        }
        catch (InterruptedException e) {
            log.warn("\u4eba\u5de5\u5ef6\u8fdf\u88ab\u4e2d\u65ad", (Throwable)e);
            Thread.currentThread().interrupt();
        }
    }

    public long[] getMessageSendStats(Long accountId) {
        return new long[]{this.messageSendCounts.getOrDefault(accountId, 0L), this.messageSendSuccessCounts.getOrDefault(accountId, 0L), this.messageSendFailCounts.getOrDefault(accountId, 0L)};
    }

    public void resetMessageSendStats(Long accountId) {
        this.messageSendCounts.remove(accountId);
        this.messageSendSuccessCounts.remove(accountId);
        this.messageSendFailCounts.remove(accountId);
    }
}

