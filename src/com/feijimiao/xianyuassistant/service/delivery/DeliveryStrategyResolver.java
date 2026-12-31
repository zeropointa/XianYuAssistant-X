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

import com.feijimiao.xianyuassistant.service.delivery.DeliveryContentStrategy;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryContext;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DeliveryStrategyResolver {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DeliveryStrategyResolver.class);
    @Autowired
    private List<DeliveryContentStrategy> strategies;

    public String resolve(int deliveryMode, DeliveryContext context) {
        for (DeliveryContentStrategy strategy : this.strategies) {
            if (!strategy.supports(deliveryMode)) continue;
            return strategy.resolve(context);
        }
        log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u77e5\u7684\u53d1\u8d27\u6a21\u5f0f: deliveryMode={}", (Object)context.getAccountId(), (Object)deliveryMode);
        return null;
    }
}

