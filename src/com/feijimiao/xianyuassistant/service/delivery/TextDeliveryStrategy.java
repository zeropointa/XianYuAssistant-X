/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.service.delivery;

import com.feijimiao.xianyuassistant.service.delivery.DeliveryContentStrategy;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryContext;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TextDeliveryStrategy
implements DeliveryContentStrategy {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(TextDeliveryStrategy.class);

    @Override
    public boolean supports(int deliveryMode) {
        return deliveryMode == 1;
    }

    @Override
    public String resolve(DeliveryContext context) {
        String content = context.getDeliveryConfig().getAutoDeliveryContent();
        if (content == null || content.isEmpty()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6587\u672c\u53d1\u8d27\u6a21\u5f0f\u4e0b\u672a\u914d\u7f6e\u53d1\u8d27\u5185\u5bb9: xyGoodsId={}", (Object)context.getAccountId(), (Object)context.getXyGoodsId());
            return null;
        }
        log.info("\u3010\u8d26\u53f7{}\u3011\u6587\u672c\u53d1\u8d27\u6a21\u5f0f", (Object)context.getAccountId());
        return content;
    }
}

