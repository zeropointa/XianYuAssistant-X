/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service.delivery;

import com.feijimiao.xianyuassistant.service.delivery.DeliveryContext;

public interface DeliveryContentStrategy {
    public boolean supports(int var1);

    public String resolve(DeliveryContext var1);
}

