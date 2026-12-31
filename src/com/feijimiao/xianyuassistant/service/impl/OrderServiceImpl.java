/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.OrderDeliveryLockRegistry;
import com.feijimiao.xianyuassistant.service.OrderReconciliationService;
import com.feijimiao.xianyuassistant.service.OrderService;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryContext;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryStrategyResolver;
import com.feijimiao.xianyuassistant.service.delivery.OrderDetailFetcher;
import com.feijimiao.xianyuassistant.utils.SensitiveMaskUtils;
import com.feijimiao.xianyuassistant.utils.XianyuApiCallUtils;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl
implements OrderService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    @Autowired
    private AccountService accountService;
    @Autowired
    private XianyuApiCallUtils xianyuApiCallUtils;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private DeliveryStrategyResolver deliveryStrategyResolver;
    @Autowired
    private OrderDetailFetcher orderDetailFetcher;
    @Lazy
    @Autowired
    private OrderReconciliationService reconciliationService;
    @Autowired
    private com.feijimiao.xianyuassistant.service.DeliveryChatPusher deliveryChatPusher;
    @Autowired
    private com.feijimiao.xianyuassistant.service.RemindReceiptService remindReceiptService;
    @Autowired
    private com.feijimiao.xianyuassistant.service.DeliveryTailService deliveryTailService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
    private static final String FREE_SHIPPING_API = "mtop.idle.groupon.activity.seller.freeshipping";
    private static final int FREE_SHIPPING_MAX_ATTEMPTS = 4;
    private static final List<String> FREE_SHIPPING_NO_RETRY_ERRORS = List.of("GROUPON_ACTIVITY_ITEM_CHECK_ERROR", "ITEM_NOT_FOUND", "ITEM_DELETED", "ORDER_NOT_EXIST", "BUYER_NOT_EXIST", "ORDER_STATUS_ERROR");
    long freeShippingRetryDelayMs = 1500L;
    private static final int CONSIGN_TEXT_LIMIT = 1000;
    private static final int CONSIGN_TEXT_FALLBACK_LIMIT = 200;

    @Override
    public String confirmShipment(Long accountId, String orderId) {
        return this.confirmShipmentToXianyu(accountId, orderId);
    }

    @Override
    public String consignDummyDelivery(Long accountId, String orderId, String tradeText, List<String> imageUrls) {
        try {
            String picListJson;
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u8c03\u7528\u95f2\u9c7c\u65b0\u53d1\u8d27API(\u865a\u62df\u53d1\u8d27): orderId={}", (Object)accountId, (Object)orderId);
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (cookieStr == null || cookieStr.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie", (Object)accountId);
                return null;
            }
            List<String> limitedImages = new ArrayList<String>();
            if (imageUrls != null && !imageUrls.isEmpty()) {
                int limit = Math.min(imageUrls.size(), 3);
                limitedImages = imageUrls.subList(0, limit);
                if (imageUrls.size() > 3) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u56fe\u7247\u8d85\u8fc73\u5f20\uff0c\u5df2\u622a\u65ad", (Object)accountId);
                }
            }
            if (limitedImages.isEmpty()) {
                picListJson = "[]";
            } else {
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < limitedImages.size(); ++i) {
                    if (i > 0) {
                        sb.append(",");
                    }
                    sb.append("\"").append((String)limitedImages.get(i)).append("\"");
                }
                sb.append("]");
                picListJson = sb.toString();
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("orderId", orderId);
            dataMap.put("tradeText", "");
            if (tradeText != null && !tradeText.trim().isEmpty()) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u51ed\u8bc1\u4e0d\u518d\u627f\u8f7d\u6587\u5b57\uff0c\u5b8c\u6574\u5185\u5bb9\u6539\u7531\u804a\u5929\u6846\u53d1\u9001: orderId={}, contentLen={}", new Object[]{accountId, orderId, Integer.valueOf(tradeText.length())});
            }
            dataMap.put("picList", picListJson);
            dataMap.put("newUnconsign", true);
            HashMap<String, String> extraHeaders = new HashMap<String, String>();
            extraHeaders.put("idle_site_biz_code", "COMMONPRO");
            extraHeaders.put("Origin", "https://seller.goofish.com");
            extraHeaders.put("Referer", "https://seller.goofish.com/?site=COMMONPRO");
            XianyuApiCallUtils.ApiCallResult result = this.xianyuApiCallUtils.callApiWithRetry(accountId, "mtop.taobao.idle.logistics.merchant.consign.dummy", dataMap, cookieStr, extraHeaders);
            if (!result.isSuccess()) {
                String errorMsg = result.getErrorMessage();
                log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u95f2\u9c7c\u65b0\u53d1\u8d27API\u5931\u8d25: {}", (Object)accountId, (Object)SensitiveMaskUtils.maskText(errorMsg));
                if (result.isTokenExpired()) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u865a\u62df\u53d1\u8d27\u5931\u8d25\uff1aCookie/\u4ee4\u724c\u5df2\u8fc7\u671f\uff0c\u9700\u66f4\u65b0Cookie\u540e\u91cd\u8bd5: orderId={}", (Object)accountId, (Object)orderId);
                    return null;
                }
                if (errorMsg != null && (errorMsg.contains("ORDER_ALREADY_DELIVERY") || errorMsg.contains("\u5df2\u53d1\u8d27\u6210\u529f"))) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u5df2\u53d1\u8d27\uff0c\u89c6\u4e3a\u865a\u62df\u53d1\u8d27\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                    this.pushDeliveryToChat(accountId, orderId, tradeText, imageUrls);
                    return "\u865a\u62df\u53d1\u8d27\u6210\u529f(\u5df2\u53d1\u8d27)";
                }
                return null;
            }
            Map<String, Object> responseData = result.extractData();
            if (responseData != null) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u95f2\u9c7c\u65b0\u53d1\u8d27API\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                this.pushDeliveryToChat(accountId, orderId, tradeText, imageUrls);
                return "\u865a\u62df\u53d1\u8d27\u6210\u529f";
            }
            log.error("\u3010\u8d26\u53f7{}\u3011\u54cd\u5e94\u6570\u636e\u683c\u5f0f\u9519\u8bef", (Object)accountId);
            return null;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u8c03\u7528\u95f2\u9c7c\u65b0\u53d1\u8d27API\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
            return null;
        }
    }

    private static boolean isConsignTextTooLong(String errorMsg) {
        if (errorMsg == null) {
            return false;
        }
        String msg = errorMsg.toUpperCase();
        return msg.contains("BIZPARAM") || msg.contains("PARAM_CHECK") || msg.contains("LENGTH") || msg.contains("TOO_LONG") || errorMsg.contains("\u8d85\u51fa") || errorMsg.contains("\u8fc7\u957f") || errorMsg.contains("\u5b57\u6570") || errorMsg.contains("\u6587\u5b57\u8d85");
    }

    private void pushDeliveryToChat(Long accountId, String orderId, String tradeText, List<String> imageUrls) {
        String xyGoodsId = null;
        try {
            com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (existing != null) {
                xyGoodsId = existing.getXyGoodsId();
            }
        }
        catch (Throwable ignore) {
        }
        try {
            Map<String, Object> pushResult = this.deliveryChatPusher.pushDelivery(accountId, orderId, xyGoodsId, tradeText, imageUrls);
            if (pushResult != null) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u4fe1\u606f\u63a8\u9001\u804a\u5929\u6846\u7ed3\u679c: orderId={}, result={}", new Object[]{accountId, orderId, pushResult});
            }
        }
        catch (Throwable t) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u4fe1\u606f\u63a8\u9001\u804a\u5929\u6846\u5f02\u5e38: orderId={}, {}", new Object[]{accountId, orderId, t.getMessage()});
        }
        try {
            this.remindReceiptService.scheduleAfterDelivery(accountId, orderId);
        }
        catch (Throwable t) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6392\u5165\u81ea\u52a8\u63d0\u9192\u6536\u8d27\u5931\u8d25: orderId={}, {}", new Object[]{accountId, orderId, t.getMessage()});
        }
    }

    @Override
    public String confirmShipmentToXianyu(Long accountId, String orderId) {
        try {
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u8c03\u7528\u95f2\u9c7cAPI\u786e\u8ba4\u53d1\u8d27: orderId={}", (Object)accountId, (Object)orderId);
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (cookieStr == null || cookieStr.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie", (Object)accountId);
                return null;
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("orderId", orderId);
            dataMap.put("tradeText", "");
            dataMap.put("picList", new ArrayList());
            dataMap.put("newUnconsign", true);
            log.info("\u3010\u8d26\u53f7{}\u3011data\u53c2\u6570: {}", (Object)accountId, dataMap);
            XianyuApiCallUtils.ApiCallResult result = this.xianyuApiCallUtils.callApiWithRetry(accountId, "mtop.taobao.idle.logistic.consign.dummy", dataMap, cookieStr);
            if (!result.isSuccess()) {
                String errorMsg = result.getErrorMessage();
                log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u95f2\u9c7cAPI\u786e\u8ba4\u53d1\u8d27\u5931\u8d25: {}", (Object)accountId, (Object)SensitiveMaskUtils.maskText(errorMsg));
                if (result.isTokenExpired()) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u786e\u8ba4\u53d1\u8d27\u5931\u8d25\uff1aCookie/\u4ee4\u724c\u5df2\u8fc7\u671f\uff0c\u9700\u66f4\u65b0Cookie\u540e\u91cd\u8bd5: orderId={}", (Object)accountId, (Object)orderId);
                    return null;
                }
                if (errorMsg != null && (errorMsg.contains("ORDER_ALREADY_DELIVERY") || errorMsg.contains("\u5df2\u53d1\u8d27\u6210\u529f"))) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u5df2\u53d1\u8d27\uff0c\u89c6\u4e3a\u786e\u8ba4\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                    return "\u786e\u8ba4\u53d1\u8d27\u6210\u529f(\u5df2\u53d1\u8d27)";
                }
                return null;
            }
            Map<String, Object> responseData = result.extractData();
            if (responseData != null) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u95f2\u9c7cAPI\u786e\u8ba4\u53d1\u8d27\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                return "\u786e\u8ba4\u53d1\u8d27\u6210\u529f";
            }
            log.error("\u3010\u8d26\u53f7{}\u3011\u54cd\u5e94\u6570\u636e\u683c\u5f0f\u9519\u8bef", (Object)accountId);
            return null;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u8c03\u7528\u95f2\u9c7cAPI\u786e\u8ba4\u53d1\u8d27\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
            return null;
        }
    }

    @Override
    public String getOrderDetail(Long accountId, String orderId) {
        try {
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5: orderId={}", (Object)accountId, (Object)orderId);
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (cookieStr == null || cookieStr.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie", (Object)accountId);
                return null;
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("tid", orderId);
            XianyuApiCallUtils.ApiCallResult result = this.xianyuApiCallUtils.callApiWithRetry(accountId, "mtop.taobao.idle.trade.merchant.full.info", dataMap, cookieStr);
            if (!result.isSuccess()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25: orderId={}, error={}", new Object[]{accountId, orderId, result.getErrorMessage()});
                return null;
            }
            Map<String, Object> responseData = result.extractData();
            if (responseData == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u8be6\u60c5\u54cd\u5e94\u6570\u636e\u4e3a\u7a7a: orderId={}", (Object)accountId, (Object)orderId);
                return null;
            }
            String json = this.objectMapper.writeValueAsString(responseData);
            log.info("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
            this.updateOrderDetailFromApi(accountId, orderId, responseData);
            return json;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
            return null;
        }
    }

    private void updateOrderDetailFromApi(Long accountId, String orderId, Map<String, Object> responseData) {
        try {
            Map merchantItem;
            Object title;
            Map buyer;
            Object userNick;
            XianyuGoodsOrder order = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (order == null) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u672c\u5730\u65e0\u6b64\u8ba2\u5355\u8bb0\u5f55\uff0c\u8df3\u8fc7\u66f4\u65b0: orderId={}", (Object)accountId, (Object)orderId);
                return;
            }
            Object moduleObj = responseData.get("module");
            if (!(moduleObj instanceof Map)) {
                return;
            }
            Map module = (Map)moduleObj;
            String buyerUserName = null;
            Object merchantBuyerVO = module.get("merchantBuyerVO");
            if (merchantBuyerVO instanceof Map && (userNick = (buyer = (Map)merchantBuyerVO).get("userNick")) instanceof String) {
                buyerUserName = (String)userNick;
            }
            String orderCreateTime = null;
            String paySuccessTime = null;
            String consignTime = null;
            Object merchantCommonData = module.get("merchantCommonData");
            if (merchantCommonData instanceof Map) {
                Object ct2;
                Object pt;
                Map commonData = (Map)merchantCommonData;
                Object ct = commonData.get("createTime");
                if (ct instanceof String) {
                    orderCreateTime = (String)ct;
                }
                if ((pt = commonData.get("paySuccessTime")) instanceof String) {
                    paySuccessTime = (String)pt;
                }
                if ((ct2 = commonData.get("consignTime")) instanceof String) {
                    consignTime = (String)ct2;
                }
            }
            String goodsTitle = null;
            Object merchantItemVO = module.get("merchantItemVO");
            if (merchantItemVO instanceof Map && (title = (merchantItem = (Map)merchantItemVO).get("title")) instanceof String) {
                goodsTitle = (String)title;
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
            this.orderMapper.updateOrderDetail(order.getId(), buyerUserName, orderCreateTime, paySuccessTime, consignTime, null, goodsTitle, totalPrice, buyNum);
            log.info("\u3010\u8d26\u53f7{}\u3011\u4eceAPI\u66f4\u65b0\u8ba2\u5355\u8be6\u60c5\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u66f4\u65b0\u8ba2\u5355\u8be6\u60c5\u5931\u8d25: orderId={}", new Object[]{accountId, orderId, e});
        }
    }

    @Override
    public String getOrderDetailFromLocal(Long accountId, String orderId) {
        try {
            XianyuGoodsOrder order = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (order == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u672c\u5730\u672a\u627e\u5230\u8ba2\u5355: orderId={}", (Object)accountId, (Object)orderId);
                return null;
            }
            HashMap<String, Object> result = new HashMap<String, Object>();
            result.put("orderId", order.getOrderId());
            result.put("xyGoodsId", order.getXyGoodsId());
            result.put("goodsTitle", order.getGoodsTitle());
            result.put("buyerUserName", order.getBuyerUserName());
            result.put("content", order.getContent());
            result.put("state", order.getState());
            result.put("failReason", order.getFailReason());
            result.put("confirmState", order.getConfirmState());
            result.put("createTime", order.getCreateTime());
            result.put("skuName", order.getSkuName());
            result.put("orderCreateTime", order.getOrderCreateTime());
            result.put("paySuccessTime", order.getPaySuccessTime());
            result.put("consignTime", order.getConsignTime());
            result.put("totalPrice", order.getTotalPrice());
            result.put("buyNum", order.getBuyNum());
            return this.objectMapper.writeValueAsString(result);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u672c\u5730\u8ba2\u5355\u8be6\u60c5\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
            return null;
        }
    }

    @Override
    public List<Map<String, Object>> queryPendingOrders(Long accountId) {
        try {
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (cookieStr == null || cookieStr.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie", (Object)accountId);
                return List.of();
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("pageNumber", 1);
            dataMap.put("rowsPerPage", 20);
            dataMap.put("orderIds", "");
            dataMap.put("queryCode", "NOT_SHIP");
            dataMap.put("orderSearchParam", "{}");
            HashMap<String, String> extraHeaders = new HashMap<String, String>();
            extraHeaders.put("idle_site_biz_code", "COMMONPRO");
            extraHeaders.put("Origin", "https://seller.goofish.com");
            extraHeaders.put("Referer", "https://seller.goofish.com/?site=COMMONPRO");
            HashMap<String, String> extraQueryParams = new HashMap<String, String>();
            extraQueryParams.put("type", "json");
            extraQueryParams.put("valueType", "string");
            XianyuApiCallUtils.ApiCallResult result = this.xianyuApiCallUtils.callApiWithRetry(accountId, "mtop.taobao.idle.trade.merchant.sold.get", dataMap, cookieStr, extraHeaders, extraQueryParams);
            if (!result.isSuccess()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u67e5\u8be2\u5f85\u53d1\u8d27\u8ba2\u5355\u5931\u8d25: {}", (Object)accountId, (Object)result.getErrorMessage());
                return List.of();
            }
            Map<String, Object> responseData = result.extractData();
            if (responseData == null) {
                return List.of();
            }
            Object moduleObj = responseData.get("module");
            if (!(moduleObj instanceof Map)) {
                return List.of();
            }
            Map module = (Map)moduleObj;
            Object itemsObj = module.get("items");
            if (!(itemsObj instanceof List)) {
                return List.of();
            }
            return (List)itemsObj;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u67e5\u8be2\u5f85\u53d1\u8d27\u8ba2\u5355\u5f02\u5e38", (Object)accountId, (Object)e);
            return List.of();
        }
    }

    @Override
    public Map<String, Object> getOrderDetailMap(Long accountId, String orderId) {
        try {
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (cookieStr == null || cookieStr.isEmpty()) {
                return null;
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("tid", orderId);
            XianyuApiCallUtils.ApiCallResult result = this.xianyuApiCallUtils.callApiWithRetry(accountId, "mtop.taobao.idle.trade.merchant.full.info", dataMap, cookieStr);
            if (!result.isSuccess()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25: orderId={}, error={}", new Object[]{accountId, orderId, result.getErrorMessage()});
                return null;
            }
            return result.extractData();
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
            return null;
        }
    }

    @Override
    public String consignDummyDeliveryWithConfig(Long accountId, String xyGoodsId, String orderId) {
        OrderService.ConsignDeliveryResult result = this.consignDummyDeliveryWithConfigDetailed(accountId, xyGoodsId, orderId);
        return result != null && result.isSuccess() ? result.getMessage() : null;
    }

    @Override
    public OrderService.ConsignDeliveryResult consignDummyDeliveryWithConfigDetailed(Long accountId, String xyGoodsId, String orderId) {
        if (accountId == null || xyGoodsId == null || xyGoodsId.isBlank() || orderId == null || orderId.isBlank()) {
            return OrderService.ConsignDeliveryResult.fail("\u8d26\u53f7ID\u3001\u5546\u54c1ID\u6216\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a", null);
        }
        try (OrderDeliveryLockRegistry.LockLease ignored = OrderDeliveryLockRegistry.acquire(accountId, orderId);){
            boolean truncated;
            String buyerUserName;
            String sId;
            XianyuGoodsOrder existingOrder = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (existingOrder != null && Integer.valueOf(1).equals(existingOrder.getState())) {
                OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.skipped("\u8ba2\u5355\u5df2\u5b8c\u6210\u53d1\u8d27");
                return consignDeliveryResult;
            }
            if (this.reconciliationService != null && this.reconciliationService.hasUncertainWsSend(accountId, orderId)) {
                OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.skipped("WS \u53d1\u8d27 ACK \u7ed3\u679c\u4e0d\u786e\u5b9a\uff0c\u9700\u4eba\u5de5\u6838\u5bf9");
                return consignDeliveryResult;
            }
            if (this.isBargainNotReadyForDelivery(existingOrder)) {
                OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.skipped("\u62fc\u4e00\u5200\u8ba2\u5355\u5c1a\u672a\u5b8c\u6210\u514d\u62fc\u6216\u5200\u6210");
                return consignDeliveryResult;
            }
            OrderDetailFetcher.OrderDetailInfo detail = this.orderDetailFetcher.fetch(accountId, xyGoodsId, orderId);
            if (detail == null) {
                String failReason = "\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25(\u53ef\u80fdCookie\u8fc7\u671f)\uff0c\u8bf7\u68c0\u67e5Cookie\u72b6\u6001";
                this.markConsignFailed(existingOrder, accountId, xyGoodsId, orderId, null, null, failReason);
                OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.fail(failReason, null);
                return consignDeliveryResult;
            }
            if (existingOrder != null) {
                this.orderMapper.updateOrderDetail(existingOrder.getId(), detail.buyerUserName, detail.orderCreateTime, detail.paySuccessTime, detail.consignTime, detail.skuName, detail.goodsTitle, detail.totalPrice, detail.buyNum);
            }
            String orderSkuId = detail.skuId;
            int buyNum = detail.buyNum != null && detail.buyNum > 0 ? detail.buyNum : 1;
            XianyuGoodsAutoDeliveryConfig deliveryConfig = null;
            if (orderSkuId != null && !orderSkuId.isBlank()) {
                deliveryConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdAndSkuId(accountId, xyGoodsId, orderSkuId);
            }
            if (deliveryConfig == null) {
                deliveryConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
            }
            if (deliveryConfig == null) {
                String failReason = "\u5546\u54c1\u65e0\u53d1\u8d27\u914d\u7f6e\uff0c\u8bf7\u5148\u914d\u7f6e\u81ea\u52a8\u53d1\u8d27";
                this.markConsignFailed(existingOrder, accountId, xyGoodsId, orderId, detail, null, failReason);
                OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.fail(failReason, null);
                return consignDeliveryResult;
            }
            int deliveryMode = deliveryConfig.getDeliveryMode() != null ? deliveryConfig.getDeliveryMode() : 1;
            String string = sId = existingOrder != null ? existingOrder.getSid() : null;
            if (sId == null || sId.isBlank()) {
                sId = orderId;
            }
            if (((buyerUserName = detail.buyerUserName) == null || buyerUserName.isBlank()) && existingOrder != null) {
                buyerUserName = existingOrder.getBuyerUserName();
            }
            DeliveryContext ctx = DeliveryContext.builder().accountId(accountId).xyGoodsId(xyGoodsId).orderId(orderId).sId(sId).buyerUserName(buyerUserName).deliveryConfig(deliveryConfig).build();
            StringBuilder combinedContent = new StringBuilder();
            for (int i = 0; i < buyNum; ++i) {
                String itemContent = this.deliveryStrategyResolver.resolve(deliveryMode, ctx);
                if (itemContent == null) {
                    String failReason;
                    String partialContent = null;
                    if (i == 0) {
                        failReason = deliveryMode == 1 ? "\u672a\u914d\u7f6e\u53d1\u8d27\u5185\u5bb9" : (deliveryMode == 2 ? "\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\uff0c\u65e0\u53ef\u7528\u5361\u5bc6" : "\u672a\u77e5\u7684\u53d1\u8d27\u6a21\u5f0f: " + deliveryMode);
                    } else {
                        failReason = "\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\uff0c\u5df2\u6263\u51fa\u90e8\u5206\u5185\u5bb9\u9700\u4eba\u5de5\u6838\u5bf9\u8865\u53d1";
                        partialContent = combinedContent.toString();
                    }
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u5185\u5bb9\u89e3\u6790\u5931\u8d25: orderId={}, buyNum={}, resolvedCount={}, reason={}", new Object[]{accountId, orderId, buyNum, i, failReason});
                    this.markConsignFailed(existingOrder, accountId, xyGoodsId, orderId, detail, partialContent, failReason);
                    OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.fail(failReason, partialContent);
                    return consignDeliveryResult;
                }
                if (i > 0) {
                    combinedContent.append('\n');
                }
                combinedContent.append(itemContent);
            }
            String content = combinedContent.toString();
            if (this.deliveryTailService != null) {
                content = this.deliveryTailService.applyTail(content, accountId, xyGoodsId, detail.goodsTitle);
            }
            truncated = false;
            ArrayList<String> imageUrls = new ArrayList<String>();
            String imageUrlStr = deliveryConfig.getAutoDeliveryImageUrl();
            if (imageUrlStr != null && !imageUrlStr.trim().isEmpty()) {
                for (String url : imageUrlStr.split(",")) {
                    String trimmed = url.trim();
                    if (trimmed.isEmpty()) continue;
                    imageUrls.add(trimmed);
                }
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u5e26\u914d\u7f6e\u515c\u5e95\u53d1\u8d27: orderId={}, deliveryMode={}, contentLen={}, imageCount={}, buyNum={}", new Object[]{accountId, orderId, deliveryMode, content.length(), imageUrls.size(), buyNum});
            String result = this.consignDummyDelivery(accountId, orderId, content, imageUrls);
            if (result != null) {
                if (existingOrder != null) {
                    this.orderMapper.updateStateContentAndFailReason(existingOrder.getId(), 1, content, null);
                } else {
                    XianyuGoodsOrder record = this.buildConsignOrderRecord(accountId, xyGoodsId, orderId, detail, content);
                    try {
                        this.orderMapper.insert(record);
                    }
                    catch (Exception dupEx) {
                        XianyuGoodsOrder concurrent = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
                        if (concurrent == null) {
                            throw dupEx;
                        }
                        this.orderMapper.updateStateContentAndFailReason(concurrent.getId(), 1, content, null);
                    }
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u5e26\u914d\u7f6e\u515c\u5e95\u53d1\u8d27\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                OrderService.ConsignDeliveryResult record = OrderService.ConsignDeliveryResult.ok(result, content, truncated);
                return record;
            }
            String failReason = "\u865a\u62df\u53d1\u8d27API\u5931\u8d25";
            this.markConsignFailed(existingOrder, accountId, xyGoodsId, orderId, detail, content, failReason);
            OrderService.ConsignDeliveryResult consignDeliveryResult = OrderService.ConsignDeliveryResult.fail(failReason, content);
            return consignDeliveryResult;
        }
    }

    private XianyuGoodsOrder buildConsignOrderRecord(Long accountId, String xyGoodsId, String orderId, OrderDetailFetcher.OrderDetailInfo detail, String content) {
        XianyuGoodsOrder record = new XianyuGoodsOrder();
        record.setXianyuAccountId(accountId);
        record.setXyGoodsId(xyGoodsId);
        record.setOrderId(orderId);
        record.setPnmId("api_" + orderId);
        record.setBuyerUserName(detail.buyerUserName);
        record.setGoodsTitle(detail.goodsTitle);
        record.setSkuName(detail.skuName);
        record.setOrderCreateTime(detail.orderCreateTime);
        record.setPaySuccessTime(detail.paySuccessTime);
        record.setConsignTime(detail.consignTime);
        record.setTotalPrice(detail.totalPrice);
        record.setBuyNum(detail.buyNum);
        record.setContent(content);
        record.setState(1);
        record.setConfirmState(0);
        return record;
    }

    private void markConsignFailed(XianyuGoodsOrder existingOrder, Long accountId, String xyGoodsId, String orderId, OrderDetailFetcher.OrderDetailInfo detail, String content, String failReason) {
        if (existingOrder != null) {
            this.orderMapper.updateStateContentAndFailReason(existingOrder.getId(), -1, content, failReason);
            return;
        }
        XianyuGoodsOrder record = new XianyuGoodsOrder();
        record.setXianyuAccountId(accountId);
        record.setXyGoodsId(xyGoodsId);
        record.setOrderId(orderId);
        record.setPnmId("api_" + orderId);
        if (detail != null) {
            record.setBuyerUserName(detail.buyerUserName);
            record.setGoodsTitle(detail.goodsTitle);
            record.setSkuName(detail.skuName);
            record.setOrderCreateTime(detail.orderCreateTime);
            record.setPaySuccessTime(detail.paySuccessTime);
            record.setConsignTime(detail.consignTime);
            record.setTotalPrice(detail.totalPrice);
            record.setBuyNum(detail.buyNum);
        }
        record.setContent(content);
        record.setState(-1);
        record.setConfirmState(0);
        record.setFailReason(failReason);
        try {
            this.orderMapper.insert(record);
        }
        catch (Exception dupEx) {
            XianyuGoodsOrder concurrent = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (concurrent == null) {
                throw dupEx;
            }
            this.orderMapper.updateStateContentAndFailReason(concurrent.getId(), -1, content, failReason);
        }
    }

    private boolean isBargainNotReadyForDelivery(XianyuGoodsOrder existingOrder) {
        if (existingOrder == null || !Integer.valueOf(1).equals(existingOrder.getIsBargain())) {
            return false;
        }
        String stage = existingOrder.getBargainStage();
        return !"free_shipping_succeeded".equals(stage) && !"ready".equals(stage);
    }

    @Override
    public OrderService.FreeShippingResult freeShippingBargainOrder(Long accountId, String orderId, String itemId, String buyerId) {
        long buyerIdNum;
        long itemIdNum;
        if (orderId == null || orderId.isBlank() || itemId == null || itemId.isBlank() || buyerId == null || buyerId.isBlank()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u514d\u62fc\u53d1\u8d27\u53c2\u6570\u4e0d\u5b8c\u6574: orderId={}, itemId={}, buyerId={}", new Object[]{accountId, orderId, itemId, buyerId});
            return OrderService.FreeShippingResult.fail("\u514d\u62fc\u53d1\u8d27\u7f3a\u5c11\u8ba2\u5355ID\u3001\u5546\u54c1ID\u6216\u4e70\u5bb6ID");
        }
        try {
            itemIdNum = Long.parseLong(itemId.trim());
        }
        catch (NumberFormatException e) {
            return OrderService.FreeShippingResult.fail("\u514d\u62fc\u53d1\u8d27\u5546\u54c1ID\u4e0d\u662f\u6709\u6548\u6570\u5b57: " + itemId);
        }
        try {
            buyerIdNum = Long.parseLong(buyerId.trim());
        }
        catch (NumberFormatException e) {
            return OrderService.FreeShippingResult.fail("\u514d\u62fc\u53d1\u8d27\u4e70\u5bb6ID\u4e0d\u662f\u6709\u6548\u6570\u5b57: " + buyerId);
        }
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie\uff0c\u65e0\u6cd5\u8c03\u7528\u514d\u62fc\u63a5\u53e3: orderId={}", (Object)accountId, (Object)orderId);
            return OrderService.FreeShippingResult.fail("\u672a\u627e\u5230\u8d26\u53f7Cookie");
        }
        LinkedHashMap<String, Object> dataMap = new LinkedHashMap<String, Object>();
        dataMap.put("bizOrderId", orderId.trim());
        dataMap.put("itemId", itemIdNum);
        dataMap.put("buyerId", buyerIdNum);
        Object lastError = "\u672a\u77e5\u9519\u8bef";
        for (int attempt = 1; attempt <= 4; ++attempt) {
            try {
                log.info("\u3010\u8d26\u53f7{}\u3011\u8c03\u7528\u62fc\u4e00\u5200\u514d\u62fc\u63a5\u53e3[{}/{}]: orderId={}, itemId={}, buyerId={}", new Object[]{accountId, attempt, 4, orderId, itemIdNum, buyerIdNum});
                XianyuApiCallUtils.ApiCallResult result = this.xianyuApiCallUtils.callApiWithRetry(accountId, FREE_SHIPPING_API, dataMap, cookieStr);
                if (result.isSuccess()) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u62fc\u4e00\u5200\u514d\u62fc\u53d1\u8d27\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                    return OrderService.FreeShippingResult.ok("\u514d\u62fc\u53d1\u8d27\u6210\u529f");
                }
                String errorMsg = result.getErrorMessage() != null ? result.getErrorMessage() : "\u672a\u77e5\u9519\u8bef";
                lastError = errorMsg;
                if (errorMsg.contains("ORDER_ALREADY_DELIVERY") || errorMsg.contains("\u5df2\u53d1\u8d27\u6210\u529f")) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u8ba2\u5355\u5df2\u53d1\u8d27\uff0c\u89c6\u4e3a\u514d\u62fc\u6210\u529f: orderId={}, msg={}", new Object[]{accountId, orderId, errorMsg});
                    return OrderService.FreeShippingResult.alreadyDelivered(errorMsg);
                }
                if (this.isFreeShippingNoRetryError(errorMsg)) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u274c \u514d\u62fc\u63a5\u53e3\u8fd4\u56de\u4e0d\u53ef\u6062\u590d\u4e1a\u52a1\u9519\u8bef\uff0c\u505c\u6b62\u91cd\u8bd5: orderId={}, error={}", new Object[]{accountId, orderId, errorMsg});
                    return OrderService.FreeShippingResult.fail(errorMsg);
                }
                if (this.isGrouponTransientSyncError(errorMsg) && attempt < 4) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u514d\u62fc\u63a5\u53e3\u9047\u5230\u56e2\u8d2d\u5b9e\u4f8b\u6682\u672a\u540c\u6b65({})\uff0c\u7b49\u5f85\u540e\u91cd\u8bd5[{}/{}]: orderId={}", new Object[]{accountId, errorMsg, attempt + 1, 4, orderId});
                    this.sleepQuietly(this.freeShippingRetryDelayMs);
                    String latestCookie = this.accountService.getCookieByAccountId(accountId);
                    if (latestCookie != null && !latestCookie.isEmpty()) {
                        cookieStr = latestCookie;
                    }
                    continue;
                }
                log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u62fc\u4e00\u5200\u514d\u62fc\u63a5\u53e3\u5931\u8d25: orderId={}, error={}", new Object[]{accountId, orderId, errorMsg});
                return OrderService.FreeShippingResult.fail(errorMsg);
            }
            catch (Exception e) {
                lastError = "\u514d\u62fc\u63a5\u53e3\u8c03\u7528\u5f02\u5e38: " + e.getMessage();
                log.error("\u3010\u8d26\u53f7{}\u3011\u8c03\u7528\u62fc\u4e00\u5200\u514d\u62fc\u63a5\u53e3\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
                return OrderService.FreeShippingResult.fail((String)lastError);
            }
        }
        log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u62fc\u4e00\u5200\u514d\u62fc\u63a5\u53e3\u91cd\u8bd5\u8017\u5c3d: orderId={}, lastError={}", new Object[]{accountId, orderId, lastError});
        return OrderService.FreeShippingResult.fail((String)lastError);
    }

    private boolean isFreeShippingNoRetryError(String errorMsg) {
        String upper = errorMsg.toUpperCase();
        for (String code : FREE_SHIPPING_NO_RETRY_ERRORS) {
            if (!upper.contains(code)) continue;
            return true;
        }
        return false;
    }

    private boolean isGrouponTransientSyncError(String errorMsg) {
        return errorMsg.toUpperCase().contains("GROUPON_INSTANCE_QUERY_ERROR");
    }

    private void sleepQuietly(long millis) {
        if (millis <= 0L) {
            return;
        }
        try {
            Thread.sleep(millis);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

