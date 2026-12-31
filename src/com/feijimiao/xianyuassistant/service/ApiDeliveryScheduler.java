/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.OrderDeliveryLockRegistry;
import com.feijimiao.xianyuassistant.service.OrderReconciliationService;
import com.feijimiao.xianyuassistant.service.OrderService;
import com.feijimiao.xianyuassistant.service.PendingOrderPollService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ApiDeliveryScheduler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ApiDeliveryScheduler.class);
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private PendingOrderPollService pendingOrderPollService;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    @Autowired
    private OrderReconciliationService reconciliationService;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;
    private final AtomicBoolean running = new AtomicBoolean();
    private final ConcurrentHashMap<Long, Long> nextPollTime = new ConcurrentHashMap();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Scheduled(fixedDelay=5000L, initialDelay=60000L)
    public void scheduledApiDelivery() {
        if (!this.running.compareAndSet(false, true)) {
            return;
        }
        try {
            List accounts = this.accountMapper.selectList(null);
            if (accounts == null || accounts.isEmpty()) {
                return;
            }
            long now = System.currentTimeMillis();
            for (XianyuAccount account : accounts) {
                long dueAt;
                Long accountId = account.getId();
                if (accountId == null || !Integer.valueOf(1).equals(account.getStatus()) || !this.riskGuardService.isOperationAllowed(accountId, "ORDER_POLL") || now < (dueAt = this.nextPollTime.getOrDefault(accountId, 0L).longValue())) continue;
                this.nextPollTime.put(accountId, now + ThreadLocalRandom.current().nextLong(30000L, 55001L));
                if (this.webSocketService.isConnected(accountId)) continue;
                try {
                    this.pollAndDeliver(accountId);
                    this.staggerAccounts();
                }
                catch (Exception e) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011API\u53d1\u8d27\u8f6e\u8be2\u5f02\u5e38: {}", (Object)accountId, (Object)e.getMessage());
                }
            }
        }
        finally {
            this.running.set(false);
        }
    }

    /*
     * WARNING - void declaration
     */
    private void pollAndDeliver(Long accountId) {
        void var7_12;
        String orderId;
        Map commonData;
        if (!this.riskGuardService.isOperationAllowed(accountId, "ORDER_POLL")) {
            return;
        }
        this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.BACKGROUND);
        List<Map<String, Object>> pendingOrders = this.orderService.queryPendingOrders(accountId);
        if (pendingOrders == null || pendingOrders.isEmpty()) {
            return;
        }
        this.pendingOrderPollService.syncOrdersToDb(accountId, pendingOrders);
        List<XianyuGoodsConfig> goodsConfigs = this.goodsConfigMapper.selectByAccountId(accountId);
        HashSet<String> autoDeliveryGoodsIds = new HashSet<String>();
        if (goodsConfigs != null) {
            for (XianyuGoodsConfig xianyuGoodsConfig : goodsConfigs) {
                if (!Integer.valueOf(1).equals(xianyuGoodsConfig.getXianyuAutoDeliveryOn())) continue;
                autoDeliveryGoodsIds.add(xianyuGoodsConfig.getXyGoodsId());
            }
        }
        if (autoDeliveryGoodsIds.isEmpty()) {
            return;
        }
        ArrayList<Map<String, Object>> toDeliver = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> map : pendingOrders) {
            try {
                XianyuGoodsOrder existing;
                Object commonDataObj = map.get("commonData");
                if (!(commonDataObj instanceof Map)) continue;
                commonData = (Map)commonDataObj;
                orderId = this.stringValue(commonData.get("orderId"));
                String orderStatus = this.stringValue(commonData.get("orderStatus"));
                String itemId = this.stringValue(commonData.get("itemId"));
                if (orderId == null || !"\u5f85\u53d1\u8d27".equals(orderStatus) || itemId == null || !autoDeliveryGoodsIds.contains(itemId) || (existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId)) != null && (Integer.valueOf(1).equals(existing.getState()) || Integer.valueOf(-1).equals(existing.getState())) || this.reconciliationService.hasUncertainWsSend(accountId, orderId) || this.isBargainNotReadyForDelivery(existing)) continue;
                toDeliver.add(map);
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u7b5b\u9009\u5f85\u53d1\u8d27\u8ba2\u5355\u5f02\u5e38: {}", (Object)accountId, (Object)e.getMessage());
            }
        }
        if (toDeliver.isEmpty()) {
            return;
        }
        log.info("\u3010\u8d26\u53f7{}\u3011API\u53d1\u8d27: \u53d1\u73b0{}\u7b14\u5f85\u53d1\u8d27\u8ba2\u5355(WS\u672a\u8fde\u63a5)", (Object)accountId, (Object)toDeliver.size());
        int n = this.firstDeliveryDelaySeconds();
        try {
            Thread.sleep((long)n * 1000L);
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return;
        }
        boolean bl = false;
        while (var7_12 < toDeliver.size()) {
            block27: {
                Map order = (Map)toDeliver.get((int)var7_12);
                try {
                    commonData = (Map)order.get("commonData");
                    orderId = this.stringValue(commonData.get("orderId"));
                    String itemId = this.stringValue(commonData.get("itemId"));
                    try (OrderDeliveryLockRegistry.LockLease ignored = OrderDeliveryLockRegistry.acquire(accountId, orderId);){
                        XianyuGoodsOrder latest = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
                        if (latest != null && (Integer.valueOf(1).equals(latest.getState()) || Integer.valueOf(-1).equals(latest.getState())) || this.reconciliationService.hasUncertainWsSend(accountId, orderId) || this.isBargainNotReadyForDelivery(latest)) break block27;
                        log.info("\u3010\u8d26\u53f7{}\u3011API\u53d1\u8d27[{}/{}]: orderId={}, itemId={}", new Object[]{accountId, (int)(var7_12 + true), toDeliver.size(), orderId, itemId});
                        this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.INTERACTIVE);
                        OrderService.ConsignDeliveryResult result = this.orderService.consignDummyDeliveryWithConfigDetailed(accountId, itemId, orderId);
                        if (result != null && result.isSuccess()) {
                            if (result.isTruncated()) {
                                log.warn("\u3010\u8d26\u53f7{}\u3011API\u515c\u5e95\u53d1\u8d27\u6210\u529f\u4f46\u5185\u5bb9\u5df2\u622a\u65ad: orderId={}", (Object)accountId, (Object)orderId);
                                this.notifyDeliveryFailureSafely(itemId, orderId, "API\u515c\u5e95\u53d1\u8d27\u6210\u529f\u4f46\u5185\u5bb9\u8d85\u8fc7\u95f2\u9c7c200\u5b57\u9650\u5236\u5df2\u622a\u65ad\uff0c\u8bf7\u767b\u5f55\u540e\u53f0\u6838\u5bf9\u5b8c\u6574\u5185\u5bb9\u5e76\u8054\u7cfb\u4e70\u5bb6\u8865\u53d1");
                            }
                        } else if (result != null && result.isSkipped()) {
                            log.info("\u3010\u8d26\u53f7{}\u3011API\u53d1\u8d27\u8df3\u8fc7: orderId={}, reason={}", new Object[]{accountId, orderId, result.getFailReason()});
                        } else {
                            String failReason = result != null ? result.getFailReason() : "\u865a\u62df\u53d1\u8d27\u7ed3\u679c\u4e3a\u7a7a";
                            log.error("\u3010\u8d26\u53f7{}\u3011API\u53d1\u8d27\u5931\u8d25: orderId={}, reason={}", new Object[]{accountId, orderId, failReason});
                            this.notifyDeliveryFailureSafely(itemId, orderId, failReason);
                        }
                    }
                    if (var7_12 < toDeliver.size() - 1) {
                        this.staggerOrders();
                    }
                }
                catch (Exception e) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011API\u53d1\u8d27\u5f02\u5e38: {}", (Object)accountId, (Object)e.getMessage());
                }
            }
            ++var7_12;
        }
    }

    int firstDeliveryDelaySeconds() {
        return ThreadLocalRandom.current().nextInt(20, 31);
    }

    void staggerAccounts() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(2000L, 5001L));
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    void staggerOrders() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(5000L, 10001L));
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void notifyDeliveryFailureSafely(String itemId, String orderId, String failReason) {
        if (this.emailNotifyService == null) {
            return;
        }
        try {
            this.emailNotifyService.sendAutoDeliveryFailEmail(null, itemId, orderId, failReason);
        }
        catch (Exception e) {
            log.warn("\u3010\u8ba2\u5355{}\u3011\u53d1\u9001\u81ea\u52a8\u53d1\u8d27\u544a\u8b66\u90ae\u4ef6\u5931\u8d25: {}", (Object)orderId, (Object)e.getMessage());
        }
    }

    private boolean isBargainNotReadyForDelivery(XianyuGoodsOrder existing) {
        if (existing == null || !Integer.valueOf(1).equals(existing.getIsBargain())) {
            return false;
        }
        String stage = existing.getBargainStage();
        return !"free_shipping_succeeded".equals(stage) && !"ready".equals(stage);
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}

