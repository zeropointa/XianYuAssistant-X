/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.enums;

import lombok.Generated;

public enum OrderStatusEnum {
    WAITING_PAYMENT(1, "\u7b49\u5f85\u4e70\u5bb6\u4ed8\u6b3e"),
    WAITING_DELIVERY(2, "\u7b49\u5f85\u5356\u5bb6\u53d1\u8d27"),
    DELIVERED(3, "\u5df2\u53d1\u8d27"),
    COMPLETED(4, "\u4ea4\u6613\u6210\u529f"),
    CLOSED(5, "\u4ea4\u6613\u5173\u95ed");

    private final Integer code;
    private final String description;

    private OrderStatusEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static OrderStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatusEnum status : OrderStatusEnum.values()) {
            if (!status.getCode().equals(code)) continue;
            return status;
        }
        return null;
    }

    public static String getDescriptionByCode(Integer code) {
        OrderStatusEnum status = OrderStatusEnum.getByCode(code);
        return status != null ? status.getDescription() : "\u672a\u77e5";
    }

    public static boolean isValidCode(Integer code) {
        return OrderStatusEnum.getByCode(code) != null;
    }

    @Generated
    public Integer getCode() {
        return this.code;
    }

    @Generated
    public String getDescription() {
        return this.description;
    }
}

