/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemDetailUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ItemDetailUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String extractDescFromDetailJson(String detailJson) {
        if (detailJson == null || detailJson.isEmpty()) {
            return detailJson;
        }
        try {
            JsonNode dataNode;
            JsonNode rootNode = objectMapper.readTree(detailJson);
            JsonNode itemDONode = rootNode.get("itemDO");
            if ((itemDONode == null || itemDONode.isNull()) && (dataNode = rootNode.get("data")) != null && !dataNode.isNull()) {
                itemDONode = dataNode.get("itemDO");
            }
            if (itemDONode != null && !itemDONode.isNull()) {
                JsonNode descNode = itemDONode.get("desc");
                if (descNode != null && !descNode.isNull()) {
                    String desc = descNode.asText();
                    log.info("\u6210\u529f\u63d0\u53d6desc\u5b57\u6bb5\uff0c\u957f\u5ea6: {}", (Object)desc.length());
                    return desc;
                }
                log.warn("itemDO\u4e2d\u672a\u627e\u5230desc\u5b57\u6bb5");
            } else {
                log.warn("\u672a\u627e\u5230itemDO\u5b57\u6bb5");
            }
            log.warn("\u65e0\u6cd5\u63d0\u53d6desc\u5b57\u6bb5\uff0c\u8fd4\u56de\u539f\u59cbJSON\uff0c\u957f\u5ea6: {}", (Object)detailJson.length());
            return detailJson;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790\u5546\u54c1\u8be6\u60c5JSON\u5931\u8d25\uff0c\u8fd4\u56de\u539f\u59cbJSON: {}", (Object)e.getMessage());
            return detailJson;
        }
    }

    public static List<XianyuGoodsSku> extractSkuList(String detailJson) {
        ArrayList<XianyuGoodsSku> result = new ArrayList<XianyuGoodsSku>();
        if (detailJson == null || detailJson.isEmpty()) {
            return result;
        }
        try {
            JsonNode dataNode;
            JsonNode rootNode = objectMapper.readTree(detailJson);
            JsonNode itemDONode = rootNode.get("itemDO");
            if ((itemDONode == null || itemDONode.isNull()) && (dataNode = rootNode.get("data")) != null && !dataNode.isNull()) {
                itemDONode = dataNode.get("itemDO");
            }
            if (itemDONode == null || itemDONode.isNull()) {
                log.warn("\u672a\u627e\u5230itemDO\u5b57\u6bb5\uff0c\u65e0\u6cd5\u89e3\u6790SKU");
                return result;
            }
            JsonNode skuListNode = itemDONode.get("skuList");
            if (skuListNode == null || !skuListNode.isArray()) {
                skuListNode = itemDONode.get("idleItemSkuList");
            }
            if (skuListNode == null || !skuListNode.isArray() || skuListNode.size() == 0) {
                log.info("\u5546\u54c1\u65e0SKU\u6570\u636e");
                return result;
            }
            for (JsonNode skuNode : skuListNode) {
                JsonNode propertyListNode;
                XianyuGoodsSku sku = new XianyuGoodsSku();
                if (skuNode.has("skuId") && !skuNode.get("skuId").isNull()) {
                    sku.setSkuId(String.valueOf(skuNode.get("skuId").asLong()));
                }
                if (skuNode.has("price") && !skuNode.get("price").isNull()) {
                    sku.setPrice(skuNode.get("price").asInt());
                }
                if (skuNode.has("quantity") && !skuNode.get("quantity").isNull()) {
                    sku.setQuantity(skuNode.get("quantity").asInt());
                }
                if ((propertyListNode = skuNode.get("propertyList")) != null && propertyListNode.isArray() && propertyListNode.size() > 0) {
                    StringBuilder propertyTextBuilder = new StringBuilder();
                    StringBuilder valueTextBuilder = new StringBuilder();
                    for (JsonNode propNode : propertyListNode) {
                        String valText;
                        if (!propNode.has("propertyText") || propNode.get("propertyText").isNull()) continue;
                        String propText = propNode.get("propertyText").asText();
                        String string = valText = propNode.has("valueText") ? propNode.get("valueText").asText() : "";
                        if (propertyTextBuilder.length() > 0) {
                            propertyTextBuilder.append(" ");
                            valueTextBuilder.append(" ");
                        }
                        propertyTextBuilder.append(propText).append(":").append(valText);
                        valueTextBuilder.append(valText);
                    }
                    sku.setPropertyText(propertyTextBuilder.toString());
                    sku.setValueText(valueTextBuilder.toString());
                    JsonNode firstProp = propertyListNode.get(0);
                    if (firstProp.has("propertyId") && !firstProp.get("propertyId").isNull()) {
                        sku.setPropertyId(firstProp.get("propertyId").asInt());
                    }
                    if (firstProp.has("valueId") && !firstProp.get("valueId").isNull()) {
                        sku.setValueId(firstProp.get("valueId").asInt());
                    }
                    if (firstProp.has("propertySortOrder") && !firstProp.get("propertySortOrder").isNull()) {
                        sku.setPropertySortOrder(firstProp.get("propertySortOrder").asInt());
                    }
                    if (firstProp.has("valueSortOrder") && !firstProp.get("valueSortOrder").isNull()) {
                        sku.setValueSortOrder(firstProp.get("valueSortOrder").asInt());
                    }
                }
                if (skuNode.has("features") && !skuNode.get("features").isNull()) {
                    sku.setFeatures(skuNode.get("features").toString());
                }
                result.add(sku);
            }
            log.info("\u89e3\u6790SKU\u5217\u8868\u6210\u529f\uff0c\u6570\u91cf: {}", (Object)result.size());
            return result;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790\u5546\u54c1SKU\u5931\u8d25: {}", (Object)e.getMessage());
            return result;
        }
    }

    public static List<XianyuGoodsSkuProperty> extractSkuPropertyList(String detailJson) {
        ArrayList<XianyuGoodsSkuProperty> result = new ArrayList<XianyuGoodsSkuProperty>();
        if (detailJson == null || detailJson.isEmpty()) {
            return result;
        }
        try {
            JsonNode dataNode;
            JsonNode rootNode = objectMapper.readTree(detailJson);
            JsonNode itemDONode = rootNode.get("itemDO");
            if ((itemDONode == null || itemDONode.isNull()) && (dataNode = rootNode.get("data")) != null && !dataNode.isNull()) {
                itemDONode = dataNode.get("itemDO");
            }
            if (itemDONode == null || itemDONode.isNull()) {
                return result;
            }
            JsonNode skuListNode = itemDONode.get("skuList");
            if (skuListNode == null || !skuListNode.isArray()) {
                skuListNode = itemDONode.get("idleItemSkuList");
            }
            if (skuListNode == null || !skuListNode.isArray() || skuListNode.size() == 0) {
                return result;
            }
            LinkedHashSet<CallSite> seen = new LinkedHashSet<CallSite>();
            for (JsonNode skuNode : skuListNode) {
                JsonNode propertyListNode = skuNode.get("propertyList");
                if (propertyListNode == null || !propertyListNode.isArray()) continue;
                for (JsonNode propNode : propertyListNode) {
                    int valueId;
                    int propertyId;
                    String key;
                    if (!propNode.has("propertyId") || !propNode.has("valueId") || seen.contains(key = (propertyId = propNode.get("propertyId").asInt()) + ":" + (valueId = propNode.get("valueId").asInt()))) continue;
                    seen.add((CallSite)((Object)key));
                    XianyuGoodsSkuProperty prop = new XianyuGoodsSkuProperty();
                    prop.setPropertyId(propertyId);
                    prop.setPropertyText(propNode.has("propertyText") ? propNode.get("propertyText").asText() : "");
                    prop.setPropertySortOrder(propNode.has("propertySortOrder") ? propNode.get("propertySortOrder").asInt() : 0);
                    prop.setValueId(valueId);
                    prop.setValueText(propNode.has("valueText") ? propNode.get("valueText").asText() : "");
                    prop.setValueSortOrder(propNode.has("valueSortOrder") ? propNode.get("valueSortOrder").asInt() : 0);
                    result.add(prop);
                }
            }
            log.info("\u89e3\u6790SKU\u5c5e\u6027\u7ef4\u5ea6\u6210\u529f\uff0c\u6570\u91cf: {}", (Object)result.size());
            return result;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790SKU\u5c5e\u6027\u7ef4\u5ea6\u5931\u8d25: {}", (Object)e.getMessage());
            return result;
        }
    }
}

