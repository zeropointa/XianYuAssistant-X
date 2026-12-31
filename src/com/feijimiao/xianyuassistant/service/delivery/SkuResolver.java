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

import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.service.GoodsSkuService;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SkuResolver {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SkuResolver.class);
    @Autowired
    private GoodsSkuService goodsSkuService;

    public String parseSkuInfoToValueText(String skuInfoStr) {
        String[] props;
        if (skuInfoStr == null || skuInfoStr.isEmpty()) {
            return null;
        }
        StringBuilder valueText = new StringBuilder();
        for (String prop : props = skuInfoStr.split(";")) {
            String[] kv = prop.split(":");
            if (kv.length >= 2) {
                if (valueText.length() > 0) {
                    valueText.append(" ");
                }
                valueText.append(kv[1].trim());
                continue;
            }
            if (kv.length != 1 || kv[0].trim().isEmpty()) continue;
            if (valueText.length() > 0) {
                valueText.append(" ");
            }
            valueText.append(kv[0].trim());
        }
        return valueText.toString();
    }

    public String resolveSkuIdByText(Long accountId, String xyGoodsId, String skuValueText) {
        if (xyGoodsId == null || skuValueText == null || skuValueText.isEmpty()) {
            return null;
        }
        try {
            List<XianyuGoodsSku> skus = this.goodsSkuService.listByAccountIdAndXyGoodsId(accountId, xyGoodsId);
            if (skus == null || skus.isEmpty()) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u65e0SKU\u6570\u636e: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                return null;
            }
            String normalizedInput = this.normalize(skuValueText);
            log.info("\u3010\u8d26\u53f7{}\u3011SKU\u5339\u914d: \u8f93\u5165={}, \u6807\u51c6\u5316={}", new Object[]{accountId, skuValueText, normalizedInput});
            for (XianyuGoodsSku sku : skus) {
                String dbValueText = sku.getValueText();
                if (dbValueText == null || dbValueText.isEmpty() || !normalizedInput.equals(this.normalize(dbValueText))) continue;
                log.info("\u3010\u8d26\u53f7{}\u3011SKU\u6587\u672c\u5339\u914d\u6210\u529f: input={}, dbValueText={}, skuId={}", new Object[]{accountId, skuValueText, dbValueText, sku.getSkuId()});
                return sku.getSkuId();
            }
            log.info("\u3010\u8d26\u53f7{}\u3011SKU\u6587\u672c\u672a\u5339\u914d\u5230skuId: xyGoodsId={}, valueText={}", new Object[]{accountId, xyGoodsId, skuValueText});
            return null;
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790SKU ID\u5f02\u5e38: xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return null;
        }
    }

    private String normalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.replace("/", " ").replace(";", " ").replaceAll("\\s+", " ").trim();
    }
}

