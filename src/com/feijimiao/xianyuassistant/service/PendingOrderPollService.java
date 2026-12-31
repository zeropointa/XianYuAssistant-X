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
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.OrderDeliveryLockRegistry;
import com.feijimiao.xianyuassistant.service.OrderReconciliationService;
import com.feijimiao.xianyuassistant.service.OrderService;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PendingOrderPollService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(PendingOrderPollService.class);
    @Autowired
    private OrderService orderService;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    @Autowired
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private OrderReconciliationService reconciliationService;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;

    public int deliverPendingOrders(Long accountId) {
        if (!this.riskGuardService.isOperationAllowed(accountId, "ORDER_POLL")) {
            return 0;
        }
        this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.BACKGROUND);
        List<Map<String, Object>> pendingOrders = this.orderService.queryPendingOrders(accountId);
        if (pendingOrders == null || pendingOrders.isEmpty()) {
            return 0;
        }
        this.syncOrdersToDb(accountId, pendingOrders);
        List<XianyuGoodsConfig> goodsConfigs = this.goodsConfigMapper.selectByAccountId(accountId);
        HashSet<String> autoDeliveryGoodsIds = new HashSet<String>();
        if (goodsConfigs != null) {
            for (XianyuGoodsConfig config : goodsConfigs) {
                if (!Integer.valueOf(1).equals(config.getXianyuAutoDeliveryOn())) continue;
                autoDeliveryGoodsIds.add(config.getXyGoodsId());
            }
        }
        if (autoDeliveryGoodsIds.isEmpty()) {
            return 0;
        }
        int deliveryCount = 0;
        for (Map<String, Object> order : pendingOrders) {
            try {
                Object commonDataObj = order.get("commonData");
                if (!(commonDataObj instanceof Map)) continue;
                Map commonData = (Map)commonDataObj;
                String orderId = this.stringValue(commonData.get("orderId"));
                String orderStatus = this.stringValue(commonData.get("orderStatus"));
                if (orderId == null || !"\u5f85\u53d1\u8d27".equals(orderStatus)) continue;
                String itemId = this.stringValue(commonData.get("itemId"));
                if (itemId == null || itemId.isBlank() || !autoDeliveryGoodsIds.contains(itemId)) {
                    log.debug("\u3010\u8d26\u53f7{}\u3011\u8df3\u8fc7\u65e0\u9700\u81ea\u52a8\u53d1\u8d27\u8ba2\u5355: orderId={}, itemId={}", new Object[]{accountId, orderId, itemId});
                    continue;
                }
                OrderDeliveryLockRegistry.LockLease ignored = OrderDeliveryLockRegistry.acquire(accountId, orderId);
                try {
                    XianyuGoodsOrder existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
                    if (existing != null && Integer.valueOf(1).equals(existing.getState()) || this.reconciliationService.hasUncertainWsSend(accountId, orderId)) continue;
                    if (this.isBargainNotReadyForDelivery(existing)) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u62fc\u4e00\u5200\u8ba2\u5355\u5c1a\u672a\u5b8c\u6210\u514d\u62fc\u6216\u672a\u6536\u5230\u5f85\u53d1\u8d27\u9636\u6bb5\uff0c\u8df3\u8fc7\u515c\u5e95\u53d1\u8d27: orderId={}, stage={}", new Object[]{accountId, orderId, existing.getBargainStage()});
                        continue;
                    }
                    log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u53d1\u8d27: orderId={}, itemId={}", new Object[]{accountId, orderId, itemId});
                    this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.INTERACTIVE);
                    OrderService.ConsignDeliveryResult result = this.orderService.consignDummyDeliveryWithConfigDetailed(accountId, itemId, orderId);
                    if (result != null && result.isSuccess()) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u51ed\u8bc1\u53d1\u8d27\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                        ++deliveryCount;
                        continue;
                    }
                    if (result != null && result.isSkipped()) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u51ed\u8bc1\u53d1\u8d27\u8df3\u8fc7: orderId={}, reason={}", new Object[]{accountId, orderId, result.getFailReason()});
                        continue;
                    }
                    String failReason = result != null ? result.getFailReason() : "\u865a\u62df\u53d1\u8d27\u7ed3\u679c\u4e3a\u7a7a";
                    log.error("\u3010\u8d26\u53f7{}\u3011\u51ed\u8bc1\u53d1\u8d27\u5931\u8d25: orderId={}, reason={}", new Object[]{accountId, orderId, failReason});
                }
                finally {
                    if (ignored == null) continue;
                    ignored.close();
                }
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u5f85\u53d1\u8d27\u8ba2\u5355\u5f02\u5e38: {}", (Object)accountId, (Object)e.getMessage());
            }
        }
        return deliveryCount;
    }

    public void syncOrdersToDb(Long accountId, List<Map<String, Object>> pendingOrders) {
        for (Map<String, Object> order : pendingOrders) {
            try {
                Map commonData;
                String orderId;
                Object commonDataObj = order.get("commonData");
                if (!(commonDataObj instanceof Map) || (orderId = (String)(commonData = (Map)commonDataObj).get("orderId")) == null) continue;
                XianyuGoodsOrder existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
                if (existing != null) {
                    if (this.isOrderDetailComplete(existing)) continue;
                    this.enrichFromDetailApi(accountId, orderId, existing);
                    continue;
                }
                XianyuGoodsOrder record = this.buildOrderRecord(accountId, order);
                this.orderMapper.insert(record);
                log.info("\u3010\u8d26\u53f7{}\u3011\u540c\u6b65\u65b0\u8ba2\u5355\u5230DB: orderId={}", (Object)accountId, (Object)orderId);
                if (this.isOrderDetailComplete(record)) continue;
                this.enrichFromDetailApi(accountId, orderId, record);
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u540c\u6b65\u8ba2\u5355\u5f02\u5e38: {}", (Object)accountId, (Object)e.getMessage());
            }
        }
    }

    private XianyuGoodsOrder buildOrderRecord(Long accountId, Map<String, Object> order) {
        Object commonDataObj = order.get("commonData");
        Map commonData = (Map)commonDataObj;
        String orderId = (String)commonData.get("orderId");
        String itemId = (String)commonData.get("itemId");
        String orderStatus = (String)commonData.get("orderStatus");
        String buyerNick = null;
        String buyerUserId = null;
        Object buyerInfoObj = order.get("buyerInfoVO");
        if (buyerInfoObj instanceof Map) {
            Map buyerInfo = (Map)buyerInfoObj;
            buyerNick = (String)buyerInfo.get("userNick");
            buyerUserId = (String)buyerInfo.get("userId");
        }
        String goodsTitle = null;
        Object itemVOObj = order.get("itemVO");
        if (itemVOObj instanceof Map) {
            Map itemVO = (Map)itemVOObj;
            goodsTitle = (String)itemVO.get("title");
        }
        String totalPrice = null;
        Integer buyNum = null;
        Object priceVOObj = order.get("priceVO");
        if (priceVOObj instanceof Map) {
            Object bn;
            Map priceVO = (Map)priceVOObj;
            Object tp = priceVO.get("totalPrice");
            if (tp instanceof String) {
                totalPrice = (String)tp;
            }
            if ((bn = priceVO.get("buyNum")) instanceof String) {
                try {
                    buyNum = Integer.parseInt((String)bn);
                }
                catch (Exception e) {
                    buyNum = 1;
                }
            } else if (bn instanceof Number) {
                buyNum = ((Number)bn).intValue();
            }
        }
        XianyuGoodsOrder record = new XianyuGoodsOrder();
        record.setXianyuAccountId(accountId);
        record.setOrderId(orderId);
        record.setXyGoodsId(itemId);
        record.setPnmId("api_" + orderId);
        record.setBuyerUserId(buyerUserId);
        record.setBuyerUserName(buyerNick);
        record.setGoodsTitle(goodsTitle);
        record.setTotalPrice(totalPrice);
        record.setBuyNum(buyNum);
        record.setState("\u5f85\u53d1\u8d27".equals(orderStatus) ? 0 : 1);
        record.setConfirmState(0);
        String createTime = (String)commonData.get("createTime");
        String payTime = (String)commonData.get("paySuccessTime");
        if (createTime != null) {
            record.setOrderCreateTime(createTime);
        }
        if (payTime != null) {
            record.setPaySuccessTime(payTime);
        }
        return record;
    }

    private void enrichFromDetailApi(Long accountId, String orderId, XianyuGoodsOrder existing) {
        try {
            if (existing != null && this.isOrderDetailComplete(existing)) {
                return;
            }
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.BACKGROUND);
            Map<String, Object> detailMap = this.orderService.getOrderDetailMap(accountId, orderId);
            if (detailMap == null) {
                return;
            }
            Object moduleObj = detailMap.get("module");
            if (!(moduleObj instanceof Map)) {
                return;
            }
            Map module = (Map)moduleObj;
            String buyerUserName = null;
            String buyerUserId = null;
            Object merchantBuyerVO = module.get("merchantBuyerVO");
            if (merchantBuyerVO instanceof Map) {
                Object uid;
                Map buyer = (Map)merchantBuyerVO;
                Object userNick = buyer.get("userNick");
                if (userNick instanceof String) {
                    buyerUserName = (String)userNick;
                }
                if ((uid = buyer.get("userId")) instanceof String) {
                    buyerUserId = (String)uid;
                }
            }
            String orderCreateTime = null;
            String paySuccessTime = null;
            String consignTime = null;
            Object merchantCommonData = module.get("merchantCommonData");
            if (merchantCommonData instanceof Map) {
                Object ct2;
                Object pt;
                Map cd = (Map)merchantCommonData;
                Object ct = cd.get("createTime");
                if (ct instanceof String) {
                    orderCreateTime = (String)ct;
                }
                if ((pt = cd.get("paySuccessTime")) instanceof String) {
                    paySuccessTime = (String)pt;
                }
                if ((ct2 = cd.get("consignTime")) instanceof String) {
                    consignTime = (String)ct2;
                }
            }
            String goodsTitle = null;
            String skuName = null;
            Object merchantItemVO = module.get("merchantItemVO");
            if (merchantItemVO instanceof Map) {
                Object sku;
                Map merchantItem = (Map)merchantItemVO;
                Object title = merchantItem.get("title");
                if (title instanceof String) {
                    goodsTitle = (String)title;
                }
                if ((sku = merchantItem.get("skuText")) instanceof String) {
                    skuName = (String)sku;
                }
            }
            String totalPrice = null;
            Integer buyNum = null;
            Object merchantPriceVO = module.get("merchantPriceVO");
            if (merchantPriceVO instanceof Map) {
                Object bn;
                Map priceVO = (Map)merchantPriceVO;
                Object tp = priceVO.get("totalPrice");
                if (tp instanceof String) {
                    totalPrice = (String)tp;
                }
                if ((bn = priceVO.get("buyNum")) instanceof String) {
                    try {
                        buyNum = Integer.parseInt((String)bn);
                    }
                    catch (Exception e) {
                        buyNum = 1;
                    }
                } else if (bn instanceof Number) {
                    buyNum = ((Number)bn).intValue();
                }
            }
            if (existing == null) {
                existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            }
            if (existing == null) {
                return;
            }
            this.orderMapper.updateOrderDetail(existing.getId(), buyerUserName, orderCreateTime, paySuccessTime, consignTime, skuName, goodsTitle, totalPrice, buyNum);
            log.info("\u3010\u8d26\u53f7{}\u3011\u4ece\u8be6\u60c5API\u8865\u5145\u8ba2\u5355\u5b57\u6bb5: orderId={}", (Object)accountId, (Object)orderId);
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u8865\u5145\u8ba2\u5355\u8be6\u60c5\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
        }
    }

    private boolean isOrderDetailComplete(XianyuGoodsOrder existing) {
        return existing != null && existing.getBuyerUserName() != null && !existing.getBuyerUserName().isBlank() && existing.getPaySuccessTime() != null && !existing.getPaySuccessTime().isBlank() && existing.getGoodsTitle() != null && !existing.getGoodsTitle().isBlank();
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

