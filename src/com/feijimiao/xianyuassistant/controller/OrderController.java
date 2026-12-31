/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.ConfirmShipmentReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.OrderDTO;
import com.feijimiao.xianyuassistant.controller.dto.OrderDetailReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.OrderListReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.OrderListRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.service.OrderService;
import com.feijimiao.xianyuassistant.service.PendingOrderPollService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/order"})
@CrossOrigin(origins={"*"})
public class OrderController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    @Autowired
    private OrderService orderService;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private PendingOrderPollService pendingOrderPollService;
    @Autowired
    private com.feijimiao.xianyuassistant.service.TradeSyncService tradeSyncService;
    @Autowired
    private com.feijimiao.xianyuassistant.service.RemindReceiptService remindReceiptService;
    @Autowired
    private com.feijimiao.xianyuassistant.service.DeliveryTailService deliveryTailService;

    @PostMapping(value={"/list"})
    public ResultObject<OrderListRespDTO> listOrders(@RequestBody OrderListReqDTO reqDTO) {
        try {
            int pageNum;
            int rawSize = reqDTO.getPageSize() != null ? reqDTO.getPageSize() : 20;
            int pageSize = Math.max(1, Math.min(rawSize, 200));
            int n = pageNum = reqDTO.getPageNum() != null ? reqDTO.getPageNum() : 1;
            if (pageNum < 1) {
                pageNum = 1;
            }
            int offset = (pageNum - 1) * pageSize;
            long total = this.orderMapper.countByCondition(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getOrderStatus(), reqDTO.getKeyword());
            List<XianyuGoodsOrder> orders = this.orderMapper.selectByConditionWithPage(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getOrderStatus(), reqDTO.getKeyword(), pageSize, offset);
            OrderListRespDTO respDTO = new OrderListRespDTO();
            respDTO.setTotal(total);
            respDTO.setPageNum(pageNum);
            respDTO.setPageSize(pageSize);
            ArrayList<OrderDTO> orderDTOs = new ArrayList<OrderDTO>();
            for (XianyuGoodsOrder order : orders) {
                OrderDTO dto = new OrderDTO();
                dto.setId(order.getId());
                dto.setXianyuAccountId(order.getXianyuAccountId());
                dto.setXyGoodsId(order.getXyGoodsId());
                dto.setOrderId(order.getOrderId());
                dto.setBuyerUserName(order.getBuyerUserName());
                dto.setSid(order.getSid());
                dto.setContent(order.getContent());
                dto.setState(order.getState());
                dto.setFailReason(order.getFailReason());
                dto.setConfirmState(order.getConfirmState());
                dto.setGoodsTitle(order.getGoodsTitle());
                dto.setSkuName(order.getSkuName());
                dto.setOrderCreateTime(order.getOrderCreateTime());
                dto.setPaySuccessTime(order.getPaySuccessTime());
                dto.setConsignTime(order.getConsignTime());
                dto.setTotalPrice(order.getTotalPrice());
                dto.setBuyNum(order.getBuyNum());
                dto.setCreateTime(order.getCreateTime());
                orderDTOs.add(dto);
            }
            respDTO.setRecords(orderDTOs);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u8ba2\u5355\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u8ba2\u5355\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/confirmShipment"})
    public ResultObject<String> confirmShipment(@RequestBody ConfirmShipmentReqDTO reqDTO) {
        try {
            log.info("\u786e\u8ba4\u53d1\u8d27\u8bf7\u6c42: xianyuAccountId={}, orderId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getOrderId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getOrderId() == null || reqDTO.getOrderId().isEmpty()) {
                return ResultObject.failed("\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            String result = this.orderService.confirmShipment(reqDTO.getXianyuAccountId(), reqDTO.getOrderId());
            if (result != null) {
                return ResultObject.success(result);
            }
            return ResultObject.failed("\u786e\u8ba4\u53d1\u8d27\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u786e\u8ba4\u53d1\u8d27\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u786e\u8ba4\u53d1\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/detail"})
    public ResultObject<String> getOrderDetail(@RequestBody OrderDetailReqDTO reqDTO) {
        try {
            log.info("\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u8bf7\u6c42: xianyuAccountId={}, orderId={}, fromServer={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getOrderId(), reqDTO.getFromServer()});
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getOrderId() == null || reqDTO.getOrderId().isEmpty()) {
                return ResultObject.failed("\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean fromServer = reqDTO.getFromServer() != null && reqDTO.getFromServer() != false;
            String detail = fromServer ? this.orderService.getOrderDetail(reqDTO.getXianyuAccountId(), reqDTO.getOrderId()) : this.orderService.getOrderDetailFromLocal(reqDTO.getXianyuAccountId(), reqDTO.getOrderId());
            if (detail != null) {
                return ResultObject.success(detail);
            }
            return ResultObject.failed("\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/pendingOrders"})
    public ResultObject<List<Map<String, Object>>> getPendingOrders(@RequestBody PendingOrdersReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            List<Map<String, Object>> orders = this.orderService.queryPendingOrders(reqDTO.getXianyuAccountId());
            this.pendingOrderPollService.syncOrdersToDb(reqDTO.getXianyuAccountId(), orders);
            return ResultObject.success(orders);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5f85\u53d1\u8d27\u8ba2\u5355\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5f85\u53d1\u8d27\u8ba2\u5355\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/deliverPendingOrders"})
    public ResultObject<Integer> deliverPendingOrders(@RequestBody PendingOrdersReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            int count = this.pendingOrderPollService.deliverPendingOrders(reqDTO.getXianyuAccountId());
            return ResultObject.success(count);
        }
        catch (Exception e) {
            log.error("\u81ea\u52a8\u53d1\u8d27\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u81ea\u52a8\u53d1\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/consignDummyDelivery"})
    public ResultObject<String> consignDummyDelivery(@RequestBody ConsignDummyReqDTO reqDTO) {
        try {
            log.info("\u51ed\u8bc1\u53d1\u8d27\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, orderId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getOrderId()});
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getOrderId() == null || reqDTO.getOrderId().isEmpty()) {
                return ResultObject.failed("\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getXyGoodsId() == null || reqDTO.getXyGoodsId().isEmpty()) {
                return ResultObject.failed("\u5546\u54c1ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            OrderService.ConsignDeliveryResult result = this.orderService.consignDummyDeliveryWithConfigDetailed(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getOrderId());
            if (result != null && result.isSuccess()) {
                log.info("\u51ed\u8bc1\u53d1\u8d27\u6210\u529f: xianyuAccountId={}, orderId={}, result={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getOrderId(), result.getMessage()});
                return ResultObject.success(result.getMessage());
            }
            if (result != null && result.isSkipped()) {
                log.info("\u51ed\u8bc1\u53d1\u8d27\u8df3\u8fc7: xianyuAccountId={}, orderId={}, reason={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getOrderId(), result.getFailReason()});
                return ResultObject.failed(result.getFailReason());
            }
            String failReason = result != null ? result.getFailReason() : null;
            log.error("\u51ed\u8bc1\u53d1\u8d27\u5931\u8d25: xianyuAccountId={}, orderId={}, reason={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getOrderId(), failReason});
            return ResultObject.failed(failReason != null ? failReason : "\u51ed\u8bc1\u53d1\u8d27\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u51ed\u8bc1\u53d1\u8d27\u5f02\u5e38: xianyuAccountId={}, orderId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getOrderId(), e});
            return ResultObject.failed("\u51ed\u8bc1\u53d1\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/syncTradeStates"})
    public ResultObject<Map<String, Object>> syncTradeStates(@RequestBody AutoRateReqDTO reqDTO) {
        try {
            Long accountId = reqDTO.getXianyuAccountId();
            if (accountId == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            return ResultObject.success(this.tradeSyncService.syncTradeStates(accountId, reqDTO.getMaxPages()));
        }
        catch (Exception e) {
            log.error("\u540c\u6b65\u786e\u8ba4\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u540c\u6b65\u786e\u8ba4\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    /** 好评扫描状态：前端轮询，避免点按钮干等 */
    @PostMapping(value={"/rateScanStatus"})
    public ResultObject<Map<String, Object>> rateScanStatus(@RequestBody(required=false) AutoRateReqDTO reqDTO) {
        Long accountId = reqDTO == null ? null : reqDTO.getXianyuAccountId();
        return ResultObject.success(this.tradeSyncService.scanStatus(accountId));
    }

    /** 页面加载时预热好评扫描，点「一键好评」能秒出弹窗 */
    @PostMapping(value={"/primeRateScan"})
    public ResultObject<String> primeRateScan(@RequestBody(required=false) AutoRateReqDTO reqDTO) {
        Long accountId = reqDTO == null ? null : reqDTO.getXianyuAccountId();
        this.tradeSyncService.primeScanAsync(accountId);
        return ResultObject.success("started");
    }

    @PostMapping(value={"/autoRate"})
    public ResultObject<Map<String, Object>> autoRate(@RequestBody AutoRateReqDTO reqDTO) {
        try {
            Long accountId = reqDTO.getXianyuAccountId();
            if (accountId == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            return ResultObject.success(this.tradeSyncService.autoRateOrders(accountId, reqDTO.getFeedback(), reqDTO.getMaxPages(), reqDTO.getMaxCount(), reqDTO.getDryRun()));
        }
        catch (Exception e) {
            log.error("\u81ea\u52a8\u597d\u8bc4\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u81ea\u52a8\u597d\u8bc4\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/remindReceipt"})
    public ResultObject<Map<String, Object>> remindReceipt(@RequestBody AutoRateReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null || reqDTO.getOrderId() == null || reqDTO.getOrderId().trim().isEmpty()) {
                return ResultObject.failed("\u8d26\u53f7ID\u548c\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            return ResultObject.success(this.remindReceiptService.remindOne(reqDTO.getXianyuAccountId(), reqDTO.getOrderId().trim()));
        }
        catch (Exception e) {
            log.error("\u63d0\u9192\u6536\u8d27\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u63d0\u9192\u6536\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/remindReceipts"})
    public ResultObject<Map<String, Object>> remindReceipts(@RequestBody AutoRateReqDTO reqDTO) {
        try {
            Long accountId = reqDTO.getXianyuAccountId();
            if (accountId == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            return ResultObject.success(this.remindReceiptService.remindBatch(accountId, reqDTO.getMaxPages(), reqDTO.getDryRun()));
        }
        catch (Exception e) {
            log.error("\u6279\u91cf\u63d0\u9192\u6536\u8d27\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6279\u91cf\u63d0\u9192\u6536\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/getEnhanceSettings"})
    public ResultObject<Map<String, Object>> getEnhanceSettings() {
        try {
            return ResultObject.success(this.remindReceiptService.getSettings());
        }
        catch (Exception e) {
            return ResultObject.failed("\u8bfb\u53d6\u8bbe\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/enhanceSettings"})
    public ResultObject<Map<String, Object>> enhanceSettings(@RequestBody EnhanceSettingsReqDTO reqDTO) {
        try {
            return ResultObject.success(this.remindReceiptService.saveSettings(reqDTO.getAutoRemindReceipt(), reqDTO.getRemindDelayMinutes(), reqDTO.getRateFeedback(), reqDTO.getAutoRateOnCard()));
        }
        catch (Exception e) {
            return ResultObject.failed("\u4fdd\u5b58\u8bbe\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/getDeliveryTail"})
    public ResultObject<Map<String, Object>> getDeliveryTail() {
        try {
            return ResultObject.success(this.deliveryTailService.getSettings());
        }
        catch (Exception e) {
            return ResultObject.failed("\u8bfb\u53d6\u53d1\u8d27\u5c3e\u5df4\u8bbe\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/saveDeliveryTail"})
    public ResultObject<Map<String, Object>> saveDeliveryTail(@RequestBody DeliveryTailReqDTO reqDTO) {
        try {
            return ResultObject.success(this.deliveryTailService.saveSettings(reqDTO.getDefaultTail(), reqDTO.getGroups()));
        }
        catch (Exception e) {
            return ResultObject.failed("\u4fdd\u5b58\u53d1\u8d27\u5c3e\u5df4\u8bbe\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    public static class DeliveryTailReqDTO {
        private String defaultTail;
        private List<Map<String, Object>> groups;

        public String getDefaultTail() { return this.defaultTail; }
        public void setDefaultTail(String defaultTail) { this.defaultTail = defaultTail; }
        public List<Map<String, Object>> getGroups() { return this.groups; }
        public void setGroups(List<Map<String, Object>> groups) { this.groups = groups; }
    }

    public static class AutoRateReqDTO {
        private Long xianyuAccountId;
        private String feedback;
        private Integer maxPages;
        private Integer maxCount;
        private Boolean dryRun;
        private String orderId;

        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        public String getFeedback() {
            return this.feedback;
        }

        public void setFeedback(String feedback) {
            this.feedback = feedback;
        }

        public Integer getMaxPages() {
            return this.maxPages;
        }

        public void setMaxPages(Integer maxPages) {
            this.maxPages = maxPages;
        }

        public Integer getMaxCount() {
            return this.maxCount;
        }

        public void setMaxCount(Integer maxCount) {
            this.maxCount = maxCount;
        }

        public Boolean getDryRun() {
            return this.dryRun;
        }

        public void setDryRun(Boolean dryRun) {
            this.dryRun = dryRun;
        }

        public String getOrderId() {
            return this.orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
    }

    public static class EnhanceSettingsReqDTO {
        private Boolean autoRemindReceipt;
        private Integer remindDelayMinutes;
        private String rateFeedback;
        private Boolean autoRateOnCard;

        public Boolean getAutoRateOnCard() {
            return this.autoRateOnCard;
        }

        public void setAutoRateOnCard(Boolean autoRateOnCard) {
            this.autoRateOnCard = autoRateOnCard;
        }

        public Boolean getAutoRemindReceipt() {
            return this.autoRemindReceipt;
        }

        public void setAutoRemindReceipt(Boolean autoRemindReceipt) {
            this.autoRemindReceipt = autoRemindReceipt;
        }

        public Integer getRemindDelayMinutes() {
            return this.remindDelayMinutes;
        }

        public void setRemindDelayMinutes(Integer remindDelayMinutes) {
            this.remindDelayMinutes = remindDelayMinutes;
        }

        public String getRateFeedback() {
            return this.rateFeedback;
        }

        public void setRateFeedback(String rateFeedback) {
            this.rateFeedback = rateFeedback;
        }
    }

    public static class PendingOrdersReqDTO {
        private Long xianyuAccountId;

        @Generated
        public PendingOrdersReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof PendingOrdersReqDTO)) {
                return false;
            }
            PendingOrdersReqDTO other = (PendingOrdersReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof PendingOrdersReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "OrderController.PendingOrdersReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class ConsignDummyReqDTO {
        private Long xianyuAccountId;
        private String xyGoodsId;
        private String orderId;

        @Generated
        public ConsignDummyReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public String getXyGoodsId() {
            return this.xyGoodsId;
        }

        @Generated
        public String getOrderId() {
            return this.orderId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public void setXyGoodsId(String xyGoodsId) {
            this.xyGoodsId = xyGoodsId;
        }

        @Generated
        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof ConsignDummyReqDTO)) {
                return false;
            }
            ConsignDummyReqDTO other = (ConsignDummyReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            String this$xyGoodsId = this.getXyGoodsId();
            String other$xyGoodsId = other.getXyGoodsId();
            if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
                return false;
            }
            String this$orderId = this.getOrderId();
            String other$orderId = other.getOrderId();
            return !(this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof ConsignDummyReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            String $xyGoodsId = this.getXyGoodsId();
            result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
            String $orderId = this.getOrderId();
            result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "OrderController.ConsignDummyReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", xyGoodsId=" + this.getXyGoodsId() + ", orderId=" + this.getOrderId() + ")";
        }
    }
}
