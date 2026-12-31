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
package com.feijimiao.xianyuassistant.service.delivery;

import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.delivery.SkuResolver;
import com.feijimiao.xianyuassistant.utils.XianyuApiCallUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderDetailFetcher {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OrderDetailFetcher.class);
    @Autowired
    private AccountService accountService;
    @Autowired
    private XianyuApiCallUtils xianyuApiCallUtils;
    @Autowired
    private SkuResolver skuResolver;

    public OrderDetailInfo fetch(Long accountId, String xyGoodsId, String orderId) {
        if (orderId == null || orderId.isEmpty()) {
            return null;
        }
        OrderDetailInfo info = new OrderDetailInfo();
        try {
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (cookieStr == null || cookieStr.isEmpty()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie\uff0c\u65e0\u6cd5\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5", (Object)accountId);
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
            Object moduleObj = responseData.get("module");
            if (!(moduleObj instanceof Map)) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u8be6\u60c5module\u4e3a\u7a7a: orderId={}", (Object)accountId, (Object)orderId);
                return null;
            }
            Map module = (Map)moduleObj;
            this.parseBuyerInfo(module, info);
            this.parseCommonData(module, info);
            this.parseItemInfo(module, info);
            this.parsePriceInfo(module, info);
            this.parseSkuInfo(accountId, xyGoodsId, module, info);
            log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u8be6\u60c5\u89e3\u6790\u5b8c\u6210: orderId={}, skuId={}, buyerUserName={}, goodsTitle={}, totalPrice={}, buyNum={}", new Object[]{accountId, orderId, info.skuId, info.buyerUserName, info.goodsTitle, info.totalPrice, info.buyNum});
            return info;
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
            return null;
        }
    }

    private void parseBuyerInfo(Map<String, Object> module, OrderDetailInfo info) {
        Map buyer;
        Object userNick;
        Object merchantBuyerVO = module.get("merchantBuyerVO");
        if (merchantBuyerVO instanceof Map && (userNick = (buyer = (Map)merchantBuyerVO).get("userNick")) instanceof String) {
            info.buyerUserName = (String)userNick;
        }
    }

    private void parseCommonData(Map<String, Object> module, OrderDetailInfo info) {
        Object merchantCommonData = module.get("merchantCommonData");
        if (merchantCommonData instanceof Map) {
            Object consignTime;
            Object paySuccessTime;
            Map commonData = (Map)merchantCommonData;
            Object createTime = commonData.get("createTime");
            if (createTime instanceof String) {
                info.orderCreateTime = (String)createTime;
            }
            if ((paySuccessTime = commonData.get("paySuccessTime")) instanceof String) {
                info.paySuccessTime = (String)paySuccessTime;
            }
            if ((consignTime = commonData.get("consignTime")) instanceof String) {
                info.consignTime = (String)consignTime;
            }
        }
    }

    private void parseItemInfo(Map<String, Object> module, OrderDetailInfo info) {
        Map merchantItem;
        Object title;
        Object merchantItemVO = module.get("merchantItemVO");
        if (merchantItemVO instanceof Map && (title = (merchantItem = (Map)merchantItemVO).get("title")) instanceof String) {
            info.goodsTitle = (String)title;
        }
    }

    private void parsePriceInfo(Map<String, Object> module, OrderDetailInfo info) {
        Object merchantPriceVO = module.get("merchantPriceVO");
        if (merchantPriceVO instanceof Map) {
            Object buyNum;
            Map priceVO = (Map)merchantPriceVO;
            Object totalPrice = priceVO.get("totalPrice");
            if (totalPrice instanceof String) {
                info.totalPrice = (String)totalPrice;
            }
            if ((buyNum = priceVO.get("buyNum")) instanceof String) {
                try {
                    info.buyNum = Integer.parseInt((String)buyNum);
                }
                catch (NumberFormatException e) {
                    info.buyNum = 1;
                }
            } else if (buyNum instanceof Number) {
                info.buyNum = ((Number)buyNum).intValue();
            }
        }
    }

    private void parseSkuInfo(Long accountId, String xyGoodsId, Map<String, Object> module, OrderDetailInfo info) {
        Map merchantItem;
        Object itemInfoLinesObj;
        Object merchantItemVO;
        Map itemInfo;
        Object skuInfo;
        Map orderInfo;
        Object itemInfoObj;
        Object orderInfoVO = module.get("orderInfoVO");
        if (orderInfoVO instanceof Map && (itemInfoObj = (orderInfo = (Map)orderInfoVO).get("itemInfo")) instanceof Map && (skuInfo = (itemInfo = (Map)itemInfoObj).get("skuInfo")) instanceof String && !((String)skuInfo).isEmpty()) {
            String skuInfoStr = (String)skuInfo;
            log.info("\u3010\u8d26\u53f7{}\u3011\u4ece\u8ba2\u5355\u8be6\u60c5\u83b7\u53d6skuInfo: skuInfo={}", (Object)accountId, (Object)skuInfoStr);
            String skuValueText = this.skuResolver.parseSkuInfoToValueText(skuInfoStr);
            if (skuValueText != null && !skuValueText.isEmpty()) {
                info.skuName = skuValueText;
                String skuId = this.skuResolver.resolveSkuIdByText(accountId, xyGoodsId, skuValueText);
                if (skuId != null) {
                    info.skuId = skuId;
                }
            }
        }
        if (info.skuId == null && (merchantItemVO = module.get("merchantItemVO")) instanceof Map && (itemInfoLinesObj = (merchantItem = (Map)merchantItemVO).get("itemInfoLines")) instanceof List) {
            List lines = (List)itemInfoLinesObj;
            for (Map line : lines) {
                Object key = line.get("key");
                Object value = line.get("value");
                if (!"\u89c4\u683c".equals(key) || !(value instanceof String)) continue;
                log.info("\u3010\u8d26\u53f7{}\u3011\u4ecemerchantItemVO\u83b7\u53d6\u89c4\u683c: value={}", (Object)accountId, value);
                info.skuName = (String)value;
                String skuId = this.skuResolver.resolveSkuIdByText(accountId, xyGoodsId, (String)value);
                if (skuId == null) continue;
                info.skuId = skuId;
                break;
            }
        }
    }

    public static class OrderDetailInfo {
        public String skuId;
        public String skuName;
        public String buyerUserName;
        public String orderCreateTime;
        public String paySuccessTime;
        public String consignTime;
        public String goodsTitle;
        public String totalPrice;
        public Integer buyNum;
    }
}

