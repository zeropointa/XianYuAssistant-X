/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.boot.context.event.ApplicationReadyEvent
 *  org.springframework.context.event.EventListener
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.controller.dto.StartupStatusDTO;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class AccountStartupCoordinator {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountStartupCoordinator.class);
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private AccountRiskGuardService riskGuardService;
    private final Object statusLock = new Object();
    private final AtomicLong generation = new AtomicLong();
    private StartupStatusDTO currentStatus = AccountStartupCoordinator.idleStatus();

    @EventListener(value={ApplicationReadyEvent.class})
    public void onApplicationReady() {
        try {
            this.triggerStartAllEnabledAccounts();
        }
        catch (Exception e) {
            log.error("\u5e94\u7528\u542f\u52a8\u540e\u8c03\u5ea6\u8d26\u53f7 WebSocket \u81ea\u52a8\u8fde\u63a5\u5931\u8d25", (Throwable)e);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public StartupStatusDTO getStartupStatus() {
        Object object = this.statusLock;
        synchronized (object) {
            StartupStatusDTO snapshot = AccountStartupCoordinator.copy(this.currentStatus);
            snapshot.setConnectedCount(this.connectedCount());
            return snapshot;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public StartupStatusDTO triggerStartAllEnabledAccounts() {
        Object object = this.statusLock;
        synchronized (object) {
            if ("starting".equals(this.currentStatus.getStatus())) {
                this.currentStatus.setConnectedCount(this.connectedCount());
                return AccountStartupCoordinator.copy(this.currentStatus);
            }
            List accounts = this.accountMapper.selectList((Wrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuAccount::getStatus, (Object)1)).and(q -> ((LambdaQueryWrapper)((LambdaQueryWrapper)q.isNull(XianyuAccount::getAutoConnect)).or()).eq(XianyuAccount::getAutoConnect, (Object)1))).orderByAsc(XianyuAccount::getId));
            ArrayList<Long> eligibleAccountIds = new ArrayList<Long>();
            for (XianyuAccount account : accounts) {
                try {
                    if (this.riskGuardService.isOperationAllowed(account.getId(), "WS_CONNECT")) {
                        eligibleAccountIds.add(account.getId());
                        continue;
                    }
                    log.info("\u8d26\u53f7\u5904\u4e8e\u98ce\u63a7\u62e6\u622a\u72b6\u6001\uff0c\u8df3\u8fc7\u81ea\u52a8\u542f\u52a8: accountId={}", (Object)account.getId());
                }
                catch (Exception e) {
                    log.warn("\u8bfb\u53d6\u8d26\u53f7\u98ce\u63a7\u72b6\u6001\u5931\u8d25\uff0c\u8df3\u8fc7\u81ea\u52a8\u542f\u52a8: accountId={}", (Object)account.getId(), (Object)e);
                }
            }
            long runGeneration = this.generation.incrementAndGet();
            this.currentStatus = new StartupStatusDTO();
            this.currentStatus.setStatus(eligibleAccountIds.isEmpty() ? "completed" : "starting");
            this.currentStatus.setTotal(eligibleAccountIds.size());
            this.currentStatus.setProcessed(0);
            this.currentStatus.setConnectedCount(this.connectedCount());
            this.currentStatus.setMessage(eligibleAccountIds.isEmpty() ? "\u6ca1\u6709\u7b26\u5408\u81ea\u52a8\u8fde\u63a5\u6761\u4ef6\u7684\u8d26\u53f7" : "\u6b63\u5728\u6309\u95f4\u9694\u542f\u52a8\u8d26\u53f7");
            if (!eligibleAccountIds.isEmpty()) {
                try {
                    this.webSocketService.startAccountsStaggeredAsync(eligibleAccountIds, accountId -> this.markProcessed(runGeneration), () -> this.markCompleted(runGeneration));
                }
                catch (RuntimeException e) {
                    if (this.generation.get() == runGeneration) {
                        this.currentStatus.setStatus("completed");
                        this.currentStatus.setMessage("\u542f\u52a8\u4efb\u52a1\u8c03\u5ea6\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u670d\u52a1\u65e5\u5fd7");
                    }
                    log.error("\u8c03\u5ea6\u8d26\u53f7\u9519\u5cf0\u542f\u52a8\u5931\u8d25", (Throwable)e);
                }
            }
            return AccountStartupCoordinator.copy(this.currentStatus);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public int stopAllAccounts() {
        Object object = this.statusLock;
        synchronized (object) {
            int connectedBeforeStop = this.connectedCount();
            this.generation.incrementAndGet();
            if ("starting".equals(this.currentStatus.getStatus())) {
                this.currentStatus.setStatus("cancelled");
                this.currentStatus.setMessage("\u5df2\u53d6\u6d88\u540e\u53f0\u542f\u52a8\u5e76\u505c\u6b62\u5168\u90e8\u8d26\u53f7");
            }
            this.webSocketService.stopAllWebSockets();
            this.currentStatus.setConnectedCount(this.connectedCount());
            return connectedBeforeStop;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void markProcessed(long runGeneration) {
        Object object = this.statusLock;
        synchronized (object) {
            if (this.generation.get() != runGeneration || !"starting".equals(this.currentStatus.getStatus())) {
                return;
            }
            this.currentStatus.setProcessed(Math.min(this.currentStatus.getTotal(), this.currentStatus.getProcessed() + 1));
            this.currentStatus.setConnectedCount(this.connectedCount());
            this.currentStatus.setMessage("\u5df2\u5904\u7406 " + this.currentStatus.getProcessed() + "/" + this.currentStatus.getTotal() + " \u4e2a\u8d26\u53f7");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void markCompleted(long runGeneration) {
        Object object = this.statusLock;
        synchronized (object) {
            if (this.generation.get() != runGeneration || !"starting".equals(this.currentStatus.getStatus())) {
                return;
            }
            this.currentStatus.setStatus("completed");
            this.currentStatus.setProcessed(this.currentStatus.getTotal());
            this.currentStatus.setConnectedCount(this.connectedCount());
            this.currentStatus.setMessage("\u8d26\u53f7\u9519\u5cf0\u542f\u52a8\u5904\u7406\u5b8c\u6210");
        }
    }

    private int connectedCount() {
        Map<Long, Boolean> states = this.webSocketService.getAllConnectionStates();
        return (int)states.values().stream().filter(Boolean.TRUE::equals).count();
    }

    private static StartupStatusDTO idleStatus() {
        StartupStatusDTO status = new StartupStatusDTO();
        status.setStatus("idle");
        status.setTotal(0);
        status.setProcessed(0);
        status.setConnectedCount(0);
        status.setMessage("\u5c1a\u672a\u542f\u52a8\u540e\u53f0\u8d26\u53f7\u8fde\u63a5");
        return status;
    }

    private static StartupStatusDTO copy(StartupStatusDTO status) {
        StartupStatusDTO copy = new StartupStatusDTO();
        copy.setStatus(status.getStatus());
        copy.setTotal(status.getTotal());
        copy.setProcessed(status.getProcessed());
        copy.setConnectedCount(status.getConnectedCount());
        copy.setMessage(status.getMessage());
        return copy;
    }
}

