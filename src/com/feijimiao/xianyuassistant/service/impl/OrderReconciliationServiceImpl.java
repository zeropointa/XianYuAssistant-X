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
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.entity.XianyuOrderReconciliation;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuOrderReconciliationMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.OrderReconciliationService;
import com.feijimiao.xianyuassistant.service.OrderService;
import com.feijimiao.xianyuassistant.utils.SensitiveMaskUtils;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class OrderReconciliationServiceImpl
implements OrderReconciliationService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OrderReconciliationServiceImpl.class);
    private static final String CONFIRM_SHIPMENT_ONLY = "confirm_shipment_only";
    private static final String UNCERTAIN_WS_SEND = "uncertain_ws_send";
    private static final int BATCH_LIMIT = 100;
    @Autowired
    private XianyuOrderReconciliationMapper reconciliationMapper;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private OrderService orderService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    @Autowired
    private AccountRiskGuardService riskGuardService;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;

    @Override
    public void recordPendingReconciliation(Long accountId, String orderId, String kind, String reason) {
        if (accountId == null || orderId == null || orderId.isBlank() || kind == null || kind.isBlank()) {
            return;
        }
        XianyuOrderReconciliation item = new XianyuOrderReconciliation();
        item.setXianyuAccountId(accountId);
        item.setOrderId(orderId);
        item.setKind(kind);
        item.setStatus("pending");
        item.setAttemptCount(0);
        item.setLastError(this.safeReason(reason));
        this.reconciliationMapper.upsert(item);
    }

    @Override
    public void recordUncertainWsSend(Long accountId, String orderId, String reason) {
        if (accountId == null || orderId == null || orderId.isBlank()) {
            return;
        }
        XianyuOrderReconciliation item = new XianyuOrderReconciliation();
        item.setXianyuAccountId(accountId);
        item.setOrderId(orderId);
        item.setKind(UNCERTAIN_WS_SEND);
        item.setStatus("manual_required");
        item.setAttemptCount(0);
        item.setLastError(this.safeReason(reason));
        this.reconciliationMapper.upsert(item);
        String notificationReason = this.safeReason(reason);
        if (notificationReason == null || notificationReason.isBlank()) {
            notificationReason = "\u53d1\u8d27\u6d88\u606f ACK \u8d85\u65f6\uff0c\u9700\u4eba\u5de5\u6838\u5bf9\u662f\u5426\u5df2\u9001\u8fbe\uff1b\u7cfb\u7edf\u5df2\u6682\u505c\u81ea\u52a8\u91cd\u53d1";
        }
        this.notifyFailure(accountId, orderId, notificationReason);
    }

    @Override
    public boolean hasUncertainWsSend(Long accountId, String orderId) {
        return accountId != null && orderId != null && !orderId.isBlank() && this.reconciliationMapper.selectBlockingUncertainSend(accountId, orderId) != null;
    }

    @Override
    @Scheduled(fixedDelay=30000L, initialDelay=45000L)
    public void runReconciliationScan() {
        List<XianyuOrderReconciliation> pending = this.reconciliationMapper.selectPendingConfirmations(100);
        for (XianyuOrderReconciliation item : pending) {
            if (!CONFIRM_SHIPMENT_ONLY.equals(item.getKind())) continue;
            this.reconcileConfirmation(item);
        }
    }

    private void reconcileConfirmation(XianyuOrderReconciliation item) {
        try {
            XianyuGoodsOrder existing = this.orderMapper.selectByAccountIdAndOrderId(item.getXianyuAccountId(), item.getOrderId());
            // 只有「已发货」才算确认发货完成；confirm_state 表示买家确认收货，不能拿来判断
            if (existing != null && existing.getState() != null && existing.getState().intValue() == 1) {
                this.reconciliationMapper.markResolved(item.getId(), "\u672c\u5730\u786e\u8ba4\u72b6\u6001\u5df2\u5b8c\u6210");
                return;
            }
            if (!this.riskGuardService.isOperationAllowed(item.getXianyuAccountId(), "ORDER_CONFIRM")) {
                return;
            }
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(item.getXianyuAccountId()), AccountMtopPacer.PacingTier.BACKGROUND);
            String result = this.orderService.confirmShipment(item.getXianyuAccountId(), item.getOrderId());
            if (result != null) {
                this.reconciliationMapper.markResolved(item.getId(), "\u8865\u507f\u786e\u8ba4\u53d1\u8d27\u6210\u529f");
                log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u786e\u8ba4\u53d1\u8d27\u8865\u507f\u6210\u529f: orderId={}", (Object)item.getXianyuAccountId(), (Object)item.getOrderId());
                return;
            }
            this.recordRetryFailure(item, "\u786e\u8ba4\u53d1\u8d27\u63a5\u53e3\u8fd4\u56de\u5931\u8d25");
        }
        catch (Exception e) {
            this.recordRetryFailure(item, e.getMessage() == null ? "\u786e\u8ba4\u53d1\u8d27\u8865\u507f\u5f02\u5e38" : e.getMessage());
        }
    }

    private void recordRetryFailure(XianyuOrderReconciliation item, String error) {
        int nextAttempt = (item.getAttemptCount() == null ? 0 : item.getAttemptCount()) + 1;
        this.reconciliationMapper.recordRetryFailure(item.getId(), this.safeReason(error));
        if (nextAttempt >= 5) {
            this.notifyFailure(item.getXianyuAccountId(), item.getOrderId(), "\u786e\u8ba4\u53d1\u8d27\u8865\u507f\u8fde\u7eed\u5931\u8d25 5 \u6b21\uff0c\u5df2\u8f6c\u4eba\u5de5\u5904\u7406");
            log.error("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u786e\u8ba4\u53d1\u8d27\u8865\u507f\u8fbe\u5230\u91cd\u8bd5\u4e0a\u9650\uff0c\u8f6c\u4eba\u5de5: orderId={}", (Object)item.getXianyuAccountId(), (Object)item.getOrderId());
        }
    }

    private String safeReason(String reason) {
        if (reason == null) {
            return null;
        }
        String safe = SensitiveMaskUtils.maskText(reason);
        return safe.length() <= 1000 ? safe : safe.substring(0, 1000);
    }

    private void notifyFailure(Long accountId, String orderId, String reason) {
        log.error("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u8865\u507f\u544a\u8b66: orderId={}, reason={}", new Object[]{accountId, orderId, reason});
        if (this.emailNotifyService == null) {
            return;
        }
        try {
            this.emailNotifyService.sendAutoDeliveryFailEmail(null, null, orderId, reason);
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u8865\u507f\u544a\u8b66\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: orderId={}", new Object[]{accountId, orderId, e});
        }
    }
}

