/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PostConstruct
 *  jakarta.annotation.PreDestroy
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.reply;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.service.AutoReplyDelayService;
import com.feijimiao.xianyuassistant.service.AutoReplyService;
import com.feijimiao.xianyuassistant.service.reply.HumanTakeoverManager;
import com.feijimiao.xianyuassistant.service.reply.ReplyConfigProvider;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntSupplier;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AutoReplyDelayServiceImpl
implements AutoReplyDelayService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoReplyDelayServiceImpl.class);
    @Autowired
    private AutoReplyService autoReplyService;
    @Autowired
    private HumanTakeoverManager takeoverManager;
    @Autowired
    private ReplyConfigProvider configProvider;
    private ScheduledExecutorService scheduler;
    private ThreadPoolExecutor replyExecutor;
    private final Map<String, ScheduledFuture<?>> pendingTasks = new ConcurrentHashMap();
    private final Map<String, List<ChatMessageData>> pendingMessages = new ConcurrentHashMap<String, List<ChatMessageData>>();
    private final ConcurrentHashMap<String, Object> sessionLocks = new ConcurrentHashMap();
    private IntSupplier delayJitterSeconds = () -> ThreadLocalRandom.current().nextInt(3);

    @PostConstruct
    public void init() {
        this.scheduler = Executors.newScheduledThreadPool(2, r -> {
            Thread t = new Thread(r, "auto-reply-delay-scheduler");
            t.setDaemon(true);
            return t;
        });
        this.replyExecutor = new ThreadPoolExecutor(6, 12, 60L, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(200), r -> {
            Thread t = new Thread(r, "auto-reply-worker");
            t.setDaemon(true);
            return t;
        }, new ThreadPoolExecutor.CallerRunsPolicy());
        log.info("\u81ea\u52a8\u56de\u590d\u5ef6\u65f6\u8c03\u5ea6\u5668\u521d\u59cb\u5316\u5b8c\u6210");
    }

    @Override
    @PreDestroy
    public void shutdown() {
        log.info("\u5173\u95ed\u81ea\u52a8\u56de\u590d\u5ef6\u65f6\u8c03\u5ea6\u5668...");
        this.pendingTasks.forEach((key, future) -> {
            if (future != null && !future.isDone()) {
                future.cancel(false);
            }
        });
        this.pendingTasks.clear();
        this.pendingMessages.clear();
        if (this.scheduler != null) {
            this.scheduler.shutdown();
            try {
                if (!this.scheduler.awaitTermination(5L, TimeUnit.SECONDS)) {
                    this.scheduler.shutdownNow();
                }
            }
            catch (InterruptedException e) {
                this.scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        if (this.replyExecutor != null) {
            this.replyExecutor.shutdown();
            try {
                if (!this.replyExecutor.awaitTermination(30L, TimeUnit.SECONDS)) {
                    this.replyExecutor.shutdownNow();
                }
            }
            catch (InterruptedException e) {
                this.replyExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        log.info("\u81ea\u52a8\u56de\u590d\u5ef6\u65f6\u8c03\u5ea6\u5668\u5df2\u5173\u95ed");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void submitDelayTask(ChatMessageData messageData) {
        Object sessionLock;
        if (messageData == null || messageData.getSId() == null) {
            log.warn("\u6d88\u606f\u6570\u636e\u65e0\u6548\uff0c\u65e0\u6cd5\u63d0\u4ea4\u5ef6\u65f6\u4efb\u52a1");
            return;
        }
        Long accountId = messageData.getXianyuAccountId();
        String sId = messageData.getSId();
        String taskKey = this.buildTaskKey(accountId, sId);
        Object object = sessionLock = this.sessionLocks.computeIfAbsent(taskKey, ignored -> new Object());
        synchronized (object) {
            boolean isTakenOver = this.takeoverManager.isTakenOver(accountId, sId);
            if (isTakenOver) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u4f1a\u8bdd\u5df2\u88ab\u4eba\u5de5\u63a5\u7ba1\uff0c\u8df3\u8fc7\u81ea\u52a8\u56de\u590d: sId={}", (Object)accountId, (Object)sId);
                return;
            }
            int delaySeconds = Math.max(0, this.configProvider.getDelaySeconds(accountId, messageData.getXyGoodsId()));
            log.info("\u3010\u8d26\u53f7{}\u3011\u63d0\u4ea4\u5ef6\u65f6\u56de\u590d\u4efb\u52a1: sId={}, delay={}s", new Object[]{accountId, sId, delaySeconds += Math.max(0, Math.min(2, this.delayJitterSeconds.getAsInt()))});
            ScheduledFuture<?> previous = this.pendingTasks.remove(taskKey);
            if (previous != null && !previous.isDone()) {
                previous.cancel(false);
            }
            this.pendingMessages.compute(taskKey, (key, existingList) -> {
                List messages = existingList == null ? new ArrayList() : existingList;
                messages.add(messageData);
                return messages;
            });
            AtomicReference selfFuture = new AtomicReference();
            ScheduledFuture<?> future = this.scheduler.schedule(() -> {
                List<ChatMessageData> messageList;
                Object object = sessionLock;
                synchronized (object) {
                    ScheduledFuture ownFuture = (ScheduledFuture)selfFuture.get();
                    if (ownFuture == null || !this.pendingTasks.remove(taskKey, ownFuture)) {
                        return;
                    }
                    if (this.takeoverManager.isTakenOver(accountId, sId)) {
                        this.pendingMessages.remove(taskKey);
                        return;
                    }
                    messageList = this.pendingMessages.remove(taskKey);
                }
                if (messageList != null && !messageList.isEmpty()) {
                    try {
                        this.replyExecutor.execute(() -> this.autoReplyService.executeAutoReply(messageList));
                    }
                    catch (RejectedExecutionException e) {
                        log.error("\u3010\u8d26\u53f7{}\u3011\u56de\u590d\u6267\u884c\u7ebf\u7a0b\u6c60\u5df2\u5173\u95ed\uff0c\u672a\u80fd\u63d0\u4ea4\u4f1a\u8bdd\u56de\u590d: sId={}", new Object[]{accountId, sId, e});
                    }
                }
            }, (long)delaySeconds, TimeUnit.SECONDS);
            selfFuture.set(future);
            this.pendingTasks.put(taskKey, future);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void cancelDelayTask(Long accountId, String sId) {
        Object sessionLock;
        if (accountId == null || sId == null) {
            return;
        }
        String taskKey = this.buildTaskKey(accountId, sId);
        Object object = sessionLock = this.sessionLocks.computeIfAbsent(taskKey, ignored -> new Object());
        synchronized (object) {
            ScheduledFuture<?> future = this.pendingTasks.remove(taskKey);
            if (future != null && !future.isDone()) {
                future.cancel(false);
            }
        }
    }

    @Override
    public int getPendingTaskCount() {
        return this.pendingTasks.size();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void recordSellerManualReply(Long accountId, String xyGoodsId, String sId) {
        Object sessionLock;
        if (accountId == null || sId == null) {
            log.warn("recordSellerManualReply\u53c2\u6570\u65e0\u6548: accountId={}, sId={}, xyGoodsId={}", new Object[]{accountId, sId, xyGoodsId});
            return;
        }
        boolean interventionEnabled = this.configProvider.isHumanInterventionEnabled(accountId, xyGoodsId);
        log.info("\u3010\u8d26\u53f7{}\u3011\u5356\u5bb6\u624b\u52a8\u56de\u590d\uff0c\u68c0\u67e5\u4eba\u5de5\u5e72\u9884\u5f00\u5173: sId={}, xyGoodsId={}, enabled={}", new Object[]{accountId, sId, xyGoodsId, interventionEnabled});
        if (!interventionEnabled) {
            log.info("\u3010\u8d26\u53f7{}\u3011\u4eba\u5de5\u5e72\u9884\u672a\u5f00\u542f\u6216xyGoodsId\u65e0\u6548\uff0c\u8df3\u8fc7\u63a5\u7ba1: sId={}, xyGoodsId={}", new Object[]{accountId, sId, xyGoodsId});
            return;
        }
        int minutes = this.configProvider.getInterventionMinutes(accountId, xyGoodsId);
        String taskKey = this.buildTaskKey(accountId, sId);
        Object object = sessionLock = this.sessionLocks.computeIfAbsent(taskKey, ignored -> new Object());
        synchronized (object) {
            this.takeoverManager.takeover(accountId, sId, minutes);
            ScheduledFuture<?> future = this.pendingTasks.remove(taskKey);
            if (future != null && !future.isDone()) {
                future.cancel(false);
            }
            this.pendingMessages.remove(taskKey);
        }
        log.info("\u3010\u8d26\u53f7{}\u3011\u5356\u5bb6\u624b\u52a8\u56de\u590d\uff0c\u4eba\u5de5\u63a5\u7ba1: sId={}, xyGoodsId={}, {}\u5206\u949f\u540e\u6062\u590d", new Object[]{accountId, sId, xyGoodsId, minutes});
    }

    private String buildTaskKey(Long accountId, String sId) {
        return accountId + "_" + sId;
    }
}

