/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import java.util.List;
import java.util.Map;

public interface OrderService {
    public String confirmShipment(Long var1, String var2);

    public String confirmShipmentToXianyu(Long var1, String var2);

    public String consignDummyDelivery(Long var1, String var2, String var3, List<String> var4);

    public String consignDummyDeliveryWithConfig(Long var1, String var2, String var3);

    public ConsignDeliveryResult consignDummyDeliveryWithConfigDetailed(Long var1, String var2, String var3);

    public String getOrderDetail(Long var1, String var2);

    public String getOrderDetailFromLocal(Long var1, String var2);

    public List<Map<String, Object>> queryPendingOrders(Long var1);

    public Map<String, Object> getOrderDetailMap(Long var1, String var2);

    public FreeShippingResult freeShippingBargainOrder(Long var1, String var2, String var3, String var4);

    public static class FreeShippingResult {
        private final boolean success;
        private final boolean alreadyDelivered;
        private final String message;
        private final String errorMessage;

        public FreeShippingResult(boolean success, boolean alreadyDelivered, String message, String errorMessage) {
            this.success = success;
            this.alreadyDelivered = alreadyDelivered;
            this.message = message;
            this.errorMessage = errorMessage;
        }

        public static FreeShippingResult ok(String message) {
            return new FreeShippingResult(true, false, message, null);
        }

        public static FreeShippingResult alreadyDelivered(String message) {
            return new FreeShippingResult(true, true, message, null);
        }

        public static FreeShippingResult fail(String errorMessage) {
            return new FreeShippingResult(false, false, null, errorMessage);
        }

        public boolean isSuccess() {
            return this.success;
        }

        public boolean isAlreadyDelivered() {
            return this.alreadyDelivered;
        }

        public String getMessage() {
            return this.message;
        }

        public String getErrorMessage() {
            return this.errorMessage;
        }
    }

    public static class ConsignDeliveryResult {
        private final boolean success;
        private final boolean skipped;
        private final String message;
        private final String content;
        private final String failReason;
        private final boolean truncated;

        private ConsignDeliveryResult(boolean success, boolean skipped, String message, String content, String failReason, boolean truncated) {
            this.success = success;
            this.skipped = skipped;
            this.message = message;
            this.content = content;
            this.failReason = failReason;
            this.truncated = truncated;
        }

        public static ConsignDeliveryResult ok(String message, String content, boolean truncated) {
            return new ConsignDeliveryResult(true, false, message, content, null, truncated);
        }

        public static ConsignDeliveryResult skipped(String reason) {
            return new ConsignDeliveryResult(false, true, null, null, reason, false);
        }

        public static ConsignDeliveryResult fail(String failReason, String content) {
            return new ConsignDeliveryResult(false, false, null, content, failReason, false);
        }

        public boolean isSuccess() {
            return this.success;
        }

        public boolean isSkipped() {
            return this.skipped;
        }

        public String getMessage() {
            return this.message;
        }

        public String getContent() {
            return this.content;
        }

        public String getFailReason() {
            return this.failReason;
        }

        public boolean isTruncated() {
            return this.truncated;
        }
    }
}

