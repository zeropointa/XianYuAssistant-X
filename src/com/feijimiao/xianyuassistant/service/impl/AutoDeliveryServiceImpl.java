/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Qualifier
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.TriggerAutoDeliveryReqDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoReplyRecord;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.enums.WsSendStatus;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoReplyRecordMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiConfigMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AutoDeliveryService;
import com.feijimiao.xianyuassistant.service.DeliveryTailService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.OrderDeliveryLockRegistry;
import com.feijimiao.xianyuassistant.service.OrderReconciliationService;
import com.feijimiao.xianyuassistant.service.OrderService;
import com.feijimiao.xianyuassistant.service.SentMessageSaveService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryContext;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryStrategyResolver;
import com.feijimiao.xianyuassistant.service.delivery.OrderDetailFetcher;
import com.feijimiao.xianyuassistant.service.impl.KamiConfigOwnershipValidator;
import com.feijimiao.xianyuassistant.utils.HumanLikeDelayUtils;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import javax.imageio.ImageIO;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class AutoDeliveryServiceImpl
implements AutoDeliveryService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoDeliveryServiceImpl.class);
    private static final int MAX_IMAGE_BYTES = 0x500000;
    private static final Duration IMAGE_FETCH_TIMEOUT = Duration.ofSeconds(5L);
    private static final HttpClient IMAGE_PROBE_HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(IMAGE_FETCH_TIMEOUT).followRedirects(HttpClient.Redirect.NEVER).proxy(HttpClient.Builder.NO_PROXY).build();
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private XianyuGoodsAutoReplyRecordMapper autoReplyRecordMapper;
    @Autowired
    private XianyuKamiConfigMapper kamiConfigMapper;
    @Lazy
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private SentMessageSaveService sentMessageSaveService;
    @Autowired
    private EmailNotifyService emailNotifyService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderReconciliationService reconciliationService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    @Autowired
    private AccountRiskGuardService riskGuardService;
    @Autowired
    @Qualifier(value="taskExecutor")
    private Executor taskExecutor;
    @Autowired
    private OrderDetailFetcher orderDetailFetcher;
    @Autowired
    private DeliveryStrategyResolver deliveryStrategyResolver;
    /** 发货成功后按设置排队「提醒买家确认收货」。 */
    @Autowired
    private com.feijimiao.xianyuassistant.service.RemindReceiptService remindReceiptService;
    /** 自动发货收货小尾巴（默认+品类分组）。 */
    @Autowired
    private DeliveryTailService deliveryTailService;

    @Override
    public XianyuGoodsConfig getGoodsConfig(Long accountId, String xyGoodsId) {
        return this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
    }

    @Override
    public XianyuGoodsAutoDeliveryConfig getAutoDeliveryConfig(Long accountId, String xyGoodsId) {
        return this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
    }

    @Override
    public void saveOrUpdateGoodsConfig(XianyuGoodsConfig config) {
        XianyuGoodsConfig existing = this.goodsConfigMapper.selectByAccountAndGoodsId(config.getXianyuAccountId(), config.getXyGoodsId());
        if (existing == null) {
            this.goodsConfigMapper.insert(config);
        } else {
            config.setId(existing.getId());
            this.goodsConfigMapper.update(config);
        }
    }

    @Override
    public void saveOrUpdateAutoDeliveryConfig(XianyuGoodsAutoDeliveryConfig config) {
        XianyuGoodsAutoDeliveryConfig existingConfig;
        KamiConfigOwnershipValidator.validate(config.getXianyuAccountId(), config.getDeliveryMode(), config.getKamiConfigIds(), this.kamiConfigMapper);
        String skuId = config.getSkuId();
        if (skuId != null && skuId.isEmpty()) {
            skuId = null;
            config.setSkuId(null);
        }
        if ((existingConfig = skuId != null ? this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdAndSkuId(config.getXianyuAccountId(), config.getXyGoodsId(), skuId) : this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(config.getXianyuAccountId(), config.getXyGoodsId())) == null) {
            this.autoDeliveryConfigMapper.insert(config);
        } else {
            config.setId(existingConfig.getId());
            this.autoDeliveryConfigMapper.updateById(config);
        }
    }

    @Override
    public void recordAutoDelivery(Long accountId, String xyGoodsId, String buyerUserId, String buyerUserName, String content, Integer state) {
        this.recordAutoDelivery(accountId, xyGoodsId, buyerUserId, buyerUserName, content, state, null, null);
    }

    public void recordAutoDelivery(Long accountId, String xyGoodsId, String buyerUserId, String buyerUserName, String content, Integer state, String pnmId, String orderId) {
        if (orderId != null && !orderId.isBlank()) {
            XianyuGoodsOrder existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (existing != null) {
                if (content != null || (state != null && state > (existing.getState() == null ? 0 : existing.getState()))) {
                    int nextState = existing.getState() == null ? 0 : existing.getState();
                    if (state != null && state > nextState) {
                        nextState = state;
                    }
                    this.orderMapper.updateStateAndContent(existing.getId(), nextState, content != null ? content : existing.getContent());
                }
                return;
            }
        }
        XianyuGoodsOrder record = new XianyuGoodsOrder();
        record.setXianyuAccountId(accountId);
        record.setXyGoodsId(xyGoodsId);
        record.setBuyerUserId(buyerUserId);
        record.setBuyerUserName(buyerUserName);
        record.setContent(content);
        record.setState(state);
        record.setPnmId(pnmId != null ? pnmId : "");
        record.setOrderId(orderId != null ? orderId : "");
        record.setConfirmState(0);
        try {
            this.orderMapper.insert(record);
        }
        catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u5df2\u5b58\u5728\uff0c\u8df3\u8fc7\u91cd\u590d\u5199\u5165: orderId={}, pnmId={}", new Object[]{accountId, orderId, pnmId});
                return;
            }
            throw e;
        }
    }

    @Override
    public void handleAutoDelivery(Long accountId, String xyGoodsId, String sId, String buyerUserId, String buyerUserName) {
        this.handleAutoDelivery(accountId, xyGoodsId, sId, buyerUserId, buyerUserName, null);
    }

    public void handleAutoDelivery(Long accountId, String xyGoodsId, String sId, String buyerUserId, String buyerUserName, String orderId) {
        try {
            boolean success;
            String cid;
            log.info("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u81ea\u52a8\u53d1\u8d27: xyGoodsId={}, sId={}, buyerUserId={}, buyerUserName={}, orderId={}", new Object[]{accountId, xyGoodsId, sId, buyerUserId, buyerUserName, orderId});
            XianyuGoodsConfig goodsConfig = this.getGoodsConfig(accountId, xyGoodsId);
            if (goodsConfig == null || goodsConfig.getXianyuAutoDeliveryOn() != 1) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u53d1\u8d27: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                return;
            }
            XianyuGoodsAutoDeliveryConfig deliveryConfig = this.getAutoDeliveryConfig(accountId, xyGoodsId);
            if (deliveryConfig == null || deliveryConfig.getAutoDeliveryContent() == null || deliveryConfig.getAutoDeliveryContent().isEmpty()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u914d\u7f6e\u81ea\u52a8\u53d1\u8d27\u5185\u5bb9: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                this.recordAutoDelivery(accountId, xyGoodsId, buyerUserId, buyerUserName, null, 0, null, orderId);
                return;
            }
            String content = this.deliveryTailService.applyTail(deliveryConfig.getAutoDeliveryContent(), accountId, xyGoodsId, null);
            log.info("\u3010\u8d26\u53f7{}\u3011\u51c6\u5907\u53d1\u9001\u81ea\u52a8\u53d1\u8d27\u6d88\u606f: contentLength={}", (Object)accountId, (Object)content.length());
            HumanLikeDelayUtils.mediumDelay();
            HumanLikeDelayUtils.thinkingDelay();
            HumanLikeDelayUtils.typingDelay(content.length());
            String toId = cid = sId.replace("@goofish", "");
            if (orderId != null && this.reconciliationService.hasUncertainWsSend(accountId, orderId)) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u53d1\u8d27\u7ed3\u679c\u5f85\u4eba\u5de5\u6838\u5bf9\uff0c\u8df3\u8fc7\u91cd\u590d\u53d1\u9001: orderId={}", (Object)accountId, (Object)orderId);
                return;
            }
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.WS_SEND);
            WsSendStatus sendStatus = this.webSocketService.sendMessageAwaitAck(accountId, cid, toId, content);
            boolean bl = success = sendStatus == WsSendStatus.ACK_OK;
            if (sendStatus == WsSendStatus.ACK_TIMEOUT && orderId != null) {
                this.reconciliationService.recordUncertainWsSend(accountId, orderId, "\u81ea\u52a8\u53d1\u8d27\u6d88\u606f ACK \u8d85\u65f6");
            }
            this.recordAutoDelivery(accountId, xyGoodsId, buyerUserId, buyerUserName, content, success ? 1 : 0, null, orderId);
            if (success) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u53d1\u8d27\u6210\u529f: xyGoodsId={}, buyerUserName={}, contentLength={}", new Object[]{accountId, xyGoodsId, buyerUserName, content.length()});
                this.sentMessageSaveService.saveAiAssistantReply(accountId, cid, toId, content, xyGoodsId);
            } else {
                log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u53d1\u8d27\u5931\u8d25: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u53d1\u8d27\u5f02\u5e38: xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            this.recordAutoDelivery(accountId, xyGoodsId, buyerUserId, buyerUserName, null, 0, null, orderId);
        }
    }

    @Override
    public void handleAutoReply(Long accountId, String xyGoodsId, String sId, String buyerMessage) {
        log.info("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u56de\u590d\u529f\u80fd\u5df2\u79fb\u9664: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
    }

    private void recordAutoReply(Long accountId, String xyGoodsId, String buyerMessage, String replyContent, String matchedKeyword, Integer state) {
        try {
            XianyuGoodsAutoReplyRecord record = new XianyuGoodsAutoReplyRecord();
            record.setXianyuAccountId(accountId);
            record.setXyGoodsId(xyGoodsId);
            record.setBuyerMessage(buyerMessage);
            record.setReplyContent(replyContent);
            record.setMatchedKeyword(matchedKeyword);
            record.setState(state);
            this.autoReplyRecordMapper.insert(record);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u8bb0\u5f55\u81ea\u52a8\u56de\u590d\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    @Override
    public AutoDeliveryRecordRespDTO getAutoDeliveryRecords(AutoDeliveryRecordReqDTO reqDTO) {
        Long accountId = reqDTO.getXianyuAccountId();
        String xyGoodsId = reqDTO.getXyGoodsId();
        String keyword = reqDTO.getKeyword();
        int pageNum = reqDTO.getPageNum() != null ? reqDTO.getPageNum() : 1;
        int pageSize = reqDTO.getPageSize() != null ? reqDTO.getPageSize() : 20;
        int offset = (pageNum - 1) * pageSize;
        List<XianyuGoodsOrder> records = this.orderMapper.selectByAccountIdWithPage(accountId, xyGoodsId, keyword, pageSize, offset);
        long total = this.orderMapper.countByAccountId(accountId, xyGoodsId, keyword);
        ArrayList<AutoDeliveryRecordDTO> recordDTOs = new ArrayList<AutoDeliveryRecordDTO>();
        for (XianyuGoodsOrder record : records) {
            AutoDeliveryRecordDTO dto = new AutoDeliveryRecordDTO();
            dto.setId(record.getId());
            dto.setXianyuAccountId(record.getXianyuAccountId());
            dto.setXyGoodsId(record.getXyGoodsId());
            dto.setGoodsTitle(record.getGoodsTitle());
            dto.setBuyerUserName(record.getBuyerUserName());
            dto.setContent(record.getContent());
            dto.setState(record.getState());
            dto.setConfirmState(record.getConfirmState());
            dto.setOrderId(record.getOrderId());
            dto.setSkuName(record.getSkuName());
            dto.setOrderCreateTime(record.getOrderCreateTime());
            dto.setPaySuccessTime(record.getPaySuccessTime());
            dto.setConsignTime(record.getConsignTime());
            dto.setTotalPrice(record.getTotalPrice());
            dto.setBuyNum(record.getBuyNum());
            dto.setCreateTime(record.getCreateTime());
            recordDTOs.add(dto);
        }
        AutoDeliveryRecordRespDTO respDTO = new AutoDeliveryRecordRespDTO();
        respDTO.setRecords(recordDTOs);
        respDTO.setTotal(total);
        respDTO.setPageNum(pageNum);
        respDTO.setPageSize(pageSize);
        return respDTO;
    }

    @Override
    public ResultObject<String> triggerAutoDelivery(TriggerAutoDeliveryReqDTO reqDTO) {
        try {
            Long accountId = reqDTO.getXianyuAccountId();
            String xyGoodsId = reqDTO.getXyGoodsId();
            String orderId = reqDTO.getOrderId();
            Boolean needHumanLikeDelay = reqDTO.getNeedHumanLikeDelay() != null ? reqDTO.getNeedHumanLikeDelay() : false;
            log.info("\u3010\u8d26\u53f7{}\u3011\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27: xyGoodsId={}, orderId={}, needHumanLikeDelay={}", new Object[]{accountId, xyGoodsId, orderId, needHumanLikeDelay});
            XianyuGoodsOrder record = this.orderMapper.selectByOrderId(accountId, xyGoodsId, orderId);
            if (record == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u8bb0\u5f55\u4e0d\u5b58\u5728: orderId={}", (Object)accountId, (Object)orderId);
                return ResultObject.failed("\u53d1\u8d27\u8bb0\u5f55\u4e0d\u5b58\u5728");
            }
            String pnmId = record.getPnmId();
            if (pnmId == null || pnmId.isEmpty()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u8bb0\u5f55\u6ca1\u6709pnmId: orderId={}", (Object)accountId, (Object)orderId);
                return ResultObject.failed("\u53d1\u8d27\u8bb0\u5f55\u6ca1\u6709pnmId");
            }
            Long recordId = record.getId();
            Object sId = record.getSid() != null ? record.getSid() : record.getBuyerUserId() + "@goofish";
            String buyerUserName = record.getBuyerUserName();
            XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            if (goodsConfig == null || goodsConfig.getXianyuAutoDeliveryOn() != 1) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u53d1\u8d27: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                return ResultObject.failed("\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u53d1\u8d27");
            }
            this.executeDelivery(recordId, accountId, xyGoodsId, (String)sId, orderId, buyerUserName, needHumanLikeDelay);
            XianyuGoodsOrder updatedRecord = this.orderMapper.selectByOrderId(accountId, xyGoodsId, orderId);
            if (updatedRecord != null && updatedRecord.getState() == 1) {
                return ResultObject.success("\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27\u6210\u529f");
            }
            String failReason = updatedRecord != null ? updatedRecord.getFailReason() : "\u672a\u77e5\u9519\u8bef";
            return ResultObject.failed(failReason != null ? failReason : "\u53d1\u8d27\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27\u5931\u8d25: xyGoodsId={}, orderId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getOrderId(), e});
            return ResultObject.failed("\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public void executeDelivery(Long recordId, Long accountId, String xyGoodsId, String sId, String orderId, String buyerUserName, boolean needHumanLikeDelay) {
        if (orderId == null || orderId.isBlank()) {
            this.updateRecordState(recordId, -1, null, "\u8ba2\u5355ID\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u8fdb\u884c\u5e76\u53d1\u5b89\u5168\u53d1\u8d27");
            return;
        }
        try (OrderDeliveryLockRegistry.LockLease ignored = OrderDeliveryLockRegistry.acquire(accountId, orderId);){
            XianyuGoodsOrder latest = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
            if (latest == null) {
                latest = this.orderMapper.selectByOrderId(accountId, xyGoodsId, orderId);
            }
            if (latest != null && Integer.valueOf(1).equals(latest.getState())) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355\u5df2\u5b8c\u6210\u53d1\u8d27\uff0c\u8df3\u8fc7\u91cd\u590d\u6267\u884c: orderId={}", (Object)accountId, (Object)orderId);
                return;
            }
            if (this.reconciliationService.hasUncertainWsSend(accountId, orderId)) {
                this.updateRecordState(recordId, -1, null, "WS \u53d1\u8d27 ACK \u7ed3\u679c\u4e0d\u786e\u5b9a\uff0c\u9700\u4eba\u5de5\u6838\u5bf9");
                return;
            }
            String cid = this.normalizeGoofishId(sId);
            String buyerUserId = this.resolveBuyerToId(latest, cid);
            this.executeDeliveryLocked(recordId, accountId, xyGoodsId, sId, orderId, buyerUserName, needHumanLikeDelay, buyerUserId);
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private void executeDeliveryLocked(Long recordId, Long accountId, String xyGoodsId, String sId, String orderId, String buyerUserName, boolean needHumanLikeDelay, String buyerUserId) {
        StringBuilder allContent;
        String goodsTitle = null;
        boolean dummyDeliveryConfirmed;
        boolean anySuccess;
        XianyuGoodsAutoDeliveryConfig deliveryConfig;
        block26: {
            StringBuilder combinedContent;
            DeliveryContext ctx;
            String toId;
            String cid;
            int deliveryMode;
            int buyNum;
            block25: {
                try {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u6267\u884c\u81ea\u52a8\u53d1\u8d27: recordId={}, xyGoodsId={}, orderId={}", new Object[]{accountId, recordId, xyGoodsId, orderId});
                    XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
                    if (goodsConfig == null || goodsConfig.getXianyuAutoDeliveryOn() == null || goodsConfig.getXianyuAutoDeliveryOn() != 1) {
                        log.warn("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u53d1\u8d27: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
                        this.updateRecordState(recordId, -1, null, "\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u53d1\u8d27");
                        return;
                    }
                    OrderDetailFetcher.OrderDetailInfo orderDetail = this.orderDetailFetcher.fetch(accountId, xyGoodsId, orderId);
                    if (orderDetail == null && orderId != null && !orderId.isEmpty()) {
                        log.warn("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25(\u53ef\u80fdCookie\u8fc7\u671f\u6216API\u5f02\u5e38)\uff0c\u4e2d\u65ad\u53d1\u8d27: orderId={}", (Object)accountId, (Object)orderId);
                        String failReason = "\u83b7\u53d6\u8ba2\u5355\u8be6\u60c5\u5931\u8d25(\u53ef\u80fdCookie\u8fc7\u671f)\uff0c\u8bf7\u68c0\u67e5Cookie\u72b6\u6001";
                        this.updateRecordState(recordId, -1, null, failReason);
                        this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, failReason);
                        return;
                    }
                    String orderSkuId = orderDetail != null ? orderDetail.skuId : null;
                    buyNum = orderDetail != null && orderDetail.buyNum != null && orderDetail.buyNum > 0 ? orderDetail.buyNum : 1;
                    log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355SKU: orderId={}, skuId={}, buyNum={}", new Object[]{accountId, orderId, orderSkuId, buyNum});
                    if (orderDetail != null) {
                        this.orderMapper.updateOrderDetail(recordId, orderDetail.buyerUserName, orderDetail.orderCreateTime, orderDetail.paySuccessTime, orderDetail.consignTime, orderDetail.skuName, orderDetail.goodsTitle, orderDetail.totalPrice, orderDetail.buyNum);
                    }
                    deliveryConfig = null;
                    if (orderSkuId != null && !orderSkuId.isEmpty()) {
                        deliveryConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdAndSkuId(accountId, xyGoodsId, orderSkuId);
                    }
                    if (deliveryConfig == null) {
                        deliveryConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
                    }
                    if (deliveryConfig == null) {
                        log.warn("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u65e0\u5339\u914d\u7684\u53d1\u8d27\u914d\u7f6e: xyGoodsId={}, skuId={}", new Object[]{accountId, xyGoodsId, orderSkuId});
                        this.updateRecordState(recordId, -1, null, "\u65e0\u5339\u914d\u7684\u53d1\u8d27\u914d\u7f6e");
                        return;
                    }
                    deliveryMode = deliveryConfig.getDeliveryMode() != null ? deliveryConfig.getDeliveryMode() : 1;
                    cid = this.normalizeGoofishId(sId);
                    toId = this.resolveBuyerToId(buyerUserId, cid);
                    boolean wsConnected = this.webSocketService.isConnected(accountId);
                    anySuccess = false;
                    dummyDeliveryConfirmed = false;
                    allContent = new StringBuilder();
                    goodsTitle = orderDetail != null ? orderDetail.goodsTitle : null;
                    ctx = DeliveryContext.builder().recordId(recordId).accountId(accountId).xyGoodsId(xyGoodsId).sId(sId).orderId(orderId).buyerUserName(buyerUserName).deliveryConfig(deliveryConfig).build();
                    if (!wsConnected) {
                        log.info("\u3010\u8d26\u53f7{}\u3011WebSocket\u672a\u8fde\u63a5\uff0c\u4f7f\u7528\u865a\u62df\u53d1\u8d27API: orderId={}", (Object)accountId, (Object)orderId);
                        combinedContent = new StringBuilder();
                        break block25;
                    }
                    int sentImageCount = this.sendDeliveryImages(accountId, xyGoodsId, cid, toId, deliveryConfig, needHumanLikeDelay);
                    if (sentImageCount > 0 && needHumanLikeDelay) {
                        HumanLikeDelayUtils.thinkingDelay();
                    }
                    for (int i = 0; i < buyNum; ++i) {
                        boolean success;
                        log.info("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u7b2c{}/{}\u6b21: orderId={}", new Object[]{accountId, i + 1, buyNum, orderId});
                        String content = this.deliveryStrategyResolver.resolve(deliveryMode, ctx);
                        if (content == null) {
                            String failMsg = deliveryMode == 1 ? "\u672a\u914d\u7f6e\u53d1\u8d27\u5185\u5bb9" : (deliveryMode == 2 ? "\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\uff0c\u65e0\u53ef\u7528\u5361\u5bc6" : "\u672a\u77e5\u7684\u53d1\u8d27\u6a21\u5f0f: " + deliveryMode);
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u5185\u5bb9\u89e3\u6790\u5931\u8d25: {}", (Object)accountId, (Object)failMsg);
                            this.updateRecordState(recordId, -1, null, failMsg);
                            this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, failMsg);
                            return;
                        }
                        if (i == buyNum - 1) {
                            content = this.deliveryTailService.applyTail(content, accountId, xyGoodsId, goodsTitle);
                        }
                        if (needHumanLikeDelay) {
                            if (i > 0) {
                                HumanLikeDelayUtils.thinkingDelay();
                            }
                            HumanLikeDelayUtils.mediumDelay();
                            HumanLikeDelayUtils.thinkingDelay();
                            HumanLikeDelayUtils.typingDelay(content.length());
                        }
                        log.info("\u3010\u8d26\u53f7{}\u3011\u51c6\u5907\u53d1\u9001\u53d1\u8d27\u6587\u672c[{}/{}]: content\u957f\u5ea6={}, deliveryMode={}", new Object[]{accountId, i + 1, buyNum, content.length(), deliveryMode});
                        this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.WS_SEND);
                        WsSendStatus sendStatus = this.webSocketService.sendMessageAwaitAck(accountId, cid, toId, content);
                        if (sendStatus == WsSendStatus.ACK_TIMEOUT) {
                            String failReason = deliveryMode == 2 ? "\u5361\u5bc6\u53d1\u8d27 ACK \u8d85\u65f6\uff0c\u9700\u4eba\u5de5\u6838\u5bf9\uff1b\u7cfb\u7edf\u4e0d\u4f1a\u91cd\u53d1\u5361\u5bc6" : "\u53d1\u8d27\u6d88\u606f ACK \u8d85\u65f6\uff0c\u9700\u4eba\u5de5\u6838\u5bf9\u662f\u5426\u5df2\u9001\u8fbe\uff1b\u7cfb\u7edf\u5df2\u6682\u505c\u81ea\u52a8\u91cd\u53d1";
                            String reconciliationReason = deliveryMode == 2 ? failReason : "\u81ea\u52a8\u53d1\u8d27\u6d88\u606f ACK \u8d85\u65f6";
                            this.reconciliationService.recordUncertainWsSend(accountId, orderId, reconciliationReason);
                            this.updateRecordState(recordId, -1, null, failReason);
                            return;
                        }
                        boolean bl = success = sendStatus == WsSendStatus.ACK_OK;
                        if (success && needHumanLikeDelay) {
                            HumanLikeDelayUtils.thinkingDelay();
                        }
                        if (success) {
                            anySuccess = true;
                            if (allContent.length() > 0) {
                                allContent.append("\n");
                            }
                            allContent.append(content);
                            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u53d1\u8d27\u6210\u529f[{}/{}]: recordId={}, deliveryMode={}", new Object[]{accountId, i + 1, buyNum, recordId, deliveryMode});
                            this.sentMessageSaveService.saveAiAssistantReply(accountId, cid, toId, content, xyGoodsId);
                            continue;
                        }
                        log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u53d1\u8d27\u5931\u8d25[{}/{}]: recordId={}", new Object[]{accountId, i + 1, buyNum, recordId});
                        if (i == 0) {
                            this.updateRecordState(recordId, -1, content, "\u6d88\u606f\u53d1\u9001\u5931\u8d25");
                            this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, "\u6d88\u606f\u53d1\u9001\u5931\u8d25");
                            return;
                        }
                        this.reconciliationService.recordUncertainWsSend(accountId, orderId, "\u90e8\u5206\u53d1\u8d27\u5185\u5bb9\u5df2\u786e\u8ba4\uff0c\u540e\u7eed\u6d88\u606f\u53d1\u9001\u5931\u8d25");
                        this.updateRecordState(recordId, -1, allContent.toString(), "\u90e8\u5206\u53d1\u8d27\u5931\u8d25\uff0c\u9700\u4eba\u5de5\u6838\u5bf9");
                        this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, "\u90e8\u5206\u53d1\u8d27\u5931\u8d25\uff0c\u9700\u4eba\u5de5\u6838\u5bf9");
                        return;
                    }
                    break block26;
                }
                catch (Exception e) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u6267\u884c\u81ea\u52a8\u53d1\u8d27\u5f02\u5e38: recordId={}, xyGoodsId={}", new Object[]{accountId, recordId, xyGoodsId, e});
                    String failReason = "\u53d1\u8d27\u5f02\u5e38: " + e.getMessage();
                    this.updateRecordState(recordId, -1, null, failReason);
                    this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, failReason);
                }
                return;
            }
            for (int i = 0; i < buyNum; ++i) {
                String piece = this.deliveryStrategyResolver.resolve(deliveryMode, ctx);
                if (piece == null) {
                    String failMsg = deliveryMode == 1 ? "\u672a\u914d\u7f6e\u53d1\u8d27\u5185\u5bb9" : (deliveryMode == 2 ? "\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\uff0c\u65e0\u53ef\u7528\u5361\u5bc6" : "\u672a\u77e5\u7684\u53d1\u8d27\u6a21\u5f0f: " + deliveryMode);
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u8d27\u5185\u5bb9\u89e3\u6790\u5931\u8d25: {}", (Object)accountId, (Object)failMsg);
                    this.updateRecordState(recordId, -1, null, failMsg);
                    this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, failMsg);
                    return;
                }
                if (combinedContent.length() > 0) {
                    combinedContent.append("\n");
                }
                combinedContent.append(piece);
            }
            String content = this.deliveryTailService.applyTail(combinedContent.toString(), accountId, xyGoodsId, goodsTitle);
            ArrayList<String> imageUrls = new ArrayList<String>();
            String imageUrlStr = deliveryConfig.getAutoDeliveryImageUrl();
            if (imageUrlStr != null && !imageUrlStr.trim().isEmpty()) {
                for (String url : imageUrlStr.split(",")) {
                    String trimmed = url.trim();
                    if (trimmed.isEmpty()) continue;
                    imageUrls.add(trimmed);
                }
            }
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.INTERACTIVE);
            String deliveryResult = this.orderService.consignDummyDelivery(accountId, orderId, content, imageUrls);
            if (deliveryResult == null) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u865a\u62df\u53d1\u8d27API\u5931\u8d25: recordId={}", (Object)accountId, (Object)recordId);
                this.updateRecordState(recordId, -1, content, "\u865a\u62df\u53d1\u8d27API\u5931\u8d25");
                this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, "\u865a\u62df\u53d1\u8d27API\u5931\u8d25");
                return;
            }
            anySuccess = true;
            dummyDeliveryConfirmed = true;
            allContent.append(content);
            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u865a\u62df\u53d1\u8d27API\u6210\u529f: recordId={}, result={}", new Object[]{accountId, recordId, deliveryResult});
            // 发货内容统一由 OrderServiceImpl 推送聊天框（并落聊记录），此处不再重复发送
        }
        if (!anySuccess) return;
        this.updateRecordState(recordId, 1, allContent.toString(), null);
        this.scheduleRemindAfterDelivery(accountId, orderId);
        XianyuGoodsAutoDeliveryConfig baseConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
        boolean autoConfirm = !dummyDeliveryConfirmed && this.isAutoConfirmShipmentEnabled(baseConfig, deliveryConfig);
        if (!autoConfirm) return;
        log.info("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u5f00\u5173\u5df2\u5f00\u542f\uff0c\u51c6\u5907\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27: orderId={}", (Object)accountId, (Object)orderId);
        this.executeAutoConfirmShipment(accountId, orderId);
    }

    /** 发货成功后，若开启了「自动提醒收货」，按延迟配置排队提醒。 */
    private void scheduleRemindAfterDelivery(Long accountId, String orderId) {
        try {
            if (this.remindReceiptService == null) {
                return;
            }
            this.remindReceiptService.scheduleAfterDelivery(accountId, orderId);
        } catch (Throwable e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6392\u961f\u81ea\u52a8\u63d0\u9192\u6536\u8d27\u5931\u8d25: orderId={}, err={}", new Object[]{accountId, orderId, e.getMessage()});
        }
    }

    private int sendDeliveryImages(Long accountId, String xyGoodsId, String cid, String toId, XianyuGoodsAutoDeliveryConfig deliveryConfig, boolean needHumanLikeDelay) {
        String imageUrlStr = deliveryConfig.getAutoDeliveryImageUrl();
        if (imageUrlStr == null || imageUrlStr.trim().isEmpty()) {
            return 0;
        }
        ArrayList<String> imageUrls = new ArrayList<String>();
        for (String url : imageUrlStr.split(",")) {
            String trimmed = url.trim();
            if (!trimmed.isEmpty()) {
                imageUrls.add(trimmed);
            }
            if (imageUrls.size() >= 3) break;
        }
        int sentCount = 0;
        for (int i = 0; i < imageUrls.size(); ++i) {
            try {
                String url = (String)imageUrls.get(i);
                if (i > 0) {
                    if (needHumanLikeDelay) {
                        HumanLikeDelayUtils.thinkingDelay();
                    } else {
                        try {
                            Thread.sleep(500L);
                        }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.WS_SEND);
                int[] dimensions = this.resolveImageDimensions(url);
                WsSendStatus imageStatus = this.webSocketService.sendImageMessageAwaitAck(accountId, cid, toId, url, dimensions[0], dimensions[1]);
                if (imageStatus == WsSendStatus.ACK_OK) {
                    ++sentCount;
                    log.info("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u53d1\u8d27\u56fe\u7247[{}/{}]\u53d1\u9001\u6210\u529f: xyGoodsId={}", new Object[]{accountId, i + 1, imageUrls.size(), xyGoodsId});
                    this.sentMessageSaveService.saveManualImageReply(accountId, cid, toId, url, xyGoodsId);
                    continue;
                }
                log.warn("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u53d1\u8d27\u56fe\u7247[{}/{}]\u53d1\u9001\u5931\u8d25\uff0c\u7ee7\u7eed\u6267\u884c\u6587\u672c\u53d1\u8d27: xyGoodsId={}, status={}", new Object[]{accountId, i + 1, imageUrls.size(), xyGoodsId, imageStatus});
                continue;
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u53d1\u8d27\u56fe\u7247[{}/{}]\u53d1\u9001\u5f02\u5e38\uff0c\u7ee7\u7eed\u6267\u884c\u6587\u672c\u53d1\u8d27: xyGoodsId={}", new Object[]{accountId, i + 1, imageUrls.size(), xyGoodsId, e});
            }
        }
        return sentCount;
    }

    private String resolveBuyerToId(XianyuGoodsOrder order, String fallbackCid) {
        String buyerUserId;
        String string = buyerUserId = order == null ? "" : this.normalizeGoofishId(order.getBuyerUserId());
        if (buyerUserId.isEmpty()) {
            log.warn("\u8ba2\u5355\u7f3a\u5c11\u4e70\u5bb6\u7528\u6237ID\uff0c\u56de\u9000\u4f7f\u7528\u4f1a\u8bddID\u4f5c\u4e3a\u63a5\u6536\u65b9: orderId={}", (Object)(order != null ? order.getOrderId() : null));
            return this.normalizeGoofishId(fallbackCid);
        }
        return buyerUserId;
    }

    private String resolveBuyerToId(String buyerUserId, String fallbackCid) {
        String resolved = this.normalizeGoofishId(buyerUserId);
        return resolved.isEmpty() ? this.normalizeGoofishId(fallbackCid) : resolved;
    }

    private String normalizeGoofishId(String id) {
        if (id == null) {
            return "";
        }
        return id.replace("@goofish", "").trim();
    }

    private boolean isAutoConfirmShipmentEnabled(XianyuGoodsAutoDeliveryConfig baseConfig, XianyuGoodsAutoDeliveryConfig deliveryConfig) {
        boolean skuEnabled;
        boolean bl = skuEnabled = deliveryConfig != null && Integer.valueOf(1).equals(deliveryConfig.getAutoConfirmShipment());
        if (baseConfig != null && baseConfig.getAutoConfirmShipment() != null) {
            if (Integer.valueOf(1).equals(baseConfig.getAutoConfirmShipment())) {
                return true;
            }
            if (skuEnabled) {
                log.warn("\u68c0\u6d4b\u5230\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u5f00\u5173\u57fa\u7840\u884c\u4e3a\u5173\u95ed\u4f46SKU\u884c\u4e3a\u5f00\u542f\uff0c\u6309\u5b58\u91cf\u6570\u636e\u517c\u5bb9\u7b56\u7565\u5141\u8bb8\u89e6\u53d1: xyGoodsId={}, skuId={}", (Object)baseConfig.getXyGoodsId(), (Object)deliveryConfig.getSkuId());
                return true;
            }
            return false;
        }
        return skuEnabled;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private int[] resolveImageDimensions(String imageUrl) {
        int[] fallback = new int[]{800, 600};
        try {
            URI uri = URI.create(imageUrl.trim());
            String scheme = uri.getScheme();
            if (scheme == null) return fallback;
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                return fallback;
            }
            String host = uri.getHost();
            if (host == null) return fallback;
            if (host.isBlank()) return fallback;
            if (this.isBlockedImageHost(host)) {
                return fallback;
            }
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(IMAGE_FETCH_TIMEOUT).GET().build();
            HttpResponse<InputStream> response = IMAGE_PROBE_HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                response.body().close();
                return fallback;
            }
            long contentLength = response.headers().firstValueAsLong("Content-Length").orElse(-1L);
            if (contentLength > 0x500000L) {
                response.body().close();
                return fallback;
            }
            try (InputStream inputStream = response.body();){
                byte[] bytes = inputStream.readNBytes(0x500001);
                if (bytes.length > 0x500000) {
                    int[] nArray = fallback;
                    return nArray;
                }
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
                if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                    int[] nArray = fallback;
                    return nArray;
                }
                int[] nArray = new int[]{image.getWidth(), image.getHeight()};
                return nArray;
            }
        }
        catch (Exception e) {
            log.debug("\u89e3\u6790\u53d1\u8d27\u56fe\u7247\u5bbd\u9ad8\u5931\u8d25\uff0c\u4f7f\u7528\u9ed8\u8ba4\u5c3a\u5bf8800x600: {}", (Object)e.getClass().getSimpleName());
            return fallback;
        }
    }

    private boolean isBlockedImageHost(String host) {
        String normalizedHost = host.trim().toLowerCase();
        if (normalizedHost.startsWith("[") && normalizedHost.endsWith("]")) {
            normalizedHost = normalizedHost.substring(1, normalizedHost.length() - 1);
        }
        if (normalizedHost.endsWith(".")) {
            normalizedHost = normalizedHost.substring(0, normalizedHost.length() - 1);
        }
        if ("localhost".equals(normalizedHost) || normalizedHost.endsWith(".localhost")) {
            return true;
        }
        try {
            for (InetAddress address : InetAddress.getAllByName(normalizedHost)) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress() || address.isSiteLocalAddress()) {
                    return true;
                }
                byte[] bytes = address.getAddress();
                if (bytes.length != 4) continue;
                int first = bytes[0] & 0xFF;
                int second = bytes[1] & 0xFF;
                if (!(first == 127 || first == 10 || first == 0 || first == 172 && second >= 16 && second <= 31 || first == 192 && second == 168) && (first != 169 || second != 254)) continue;
                return true;
            }
        }
        catch (Exception e) {
            return true;
        }
        return false;
    }

    private void executeAutoConfirmShipment(Long accountId, String orderId) {
        if (orderId == null || orderId.isEmpty()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355ID\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27", (Object)accountId);
            return;
        }
        log.info("\u3010\u8d26\u53f7{}\u3011\u63d0\u4ea4\u5f02\u6b65\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27: orderId={}", (Object)accountId, (Object)orderId);
        try {
            this.taskExecutor.execute(() -> {
                try {
                    HumanLikeDelayUtils.longDelay();
                    if (!this.riskGuardService.isOperationAllowed(accountId, "ORDER_CONFIRM")) {
                        this.reconciliationService.recordPendingReconciliation(accountId, orderId, "confirm_shipment_only", "\u8d26\u53f7\u98ce\u63a7\u72b6\u6001\u7981\u6b62\u786e\u8ba4\u53d1\u8d27");
                        return;
                    }
                    this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.BACKGROUND);
                    String result = this.orderService.confirmShipment(accountId, orderId);
                    if (result != null) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u6210\u529f: orderId={}", (Object)accountId, (Object)orderId);
                    } else {
                        log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u5931\u8d25: orderId={}", (Object)accountId, (Object)orderId);
                        this.reconciliationService.recordPendingReconciliation(accountId, orderId, "confirm_shipment_only", "\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u63a5\u53e3\u8fd4\u56de\u5931\u8d25");
                    }
                }
                catch (Exception e) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u5f02\u5e38: orderId={}", new Object[]{accountId, orderId, e});
                    this.reconciliationService.recordPendingReconciliation(accountId, orderId, "confirm_shipment_only", e.getMessage());
                }
            });
        }
        catch (RuntimeException e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u63d0\u4ea4\u786e\u8ba4\u53d1\u8d27\u4efb\u52a1\u5931\u8d25\uff0c\u5199\u5165\u8865\u507f: orderId={}", new Object[]{accountId, orderId, e});
            this.reconciliationService.recordPendingReconciliation(accountId, orderId, "confirm_shipment_only", e.getMessage());
        }
    }

    private void updateRecordState(Long recordId, Integer state, String content, String failReason) {
        try {
            this.orderMapper.updateStateContentAndFailReason(recordId, state, content, failReason);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u8ba2\u5355\u72b6\u6001\u5931\u8d25: recordId={}, state={}", new Object[]{recordId, state, e});
        }
    }

    @Override
    public void updateAutoConfirmShipment(Long accountId, String xyGoodsId, Integer autoConfirmShipment) {
        XianyuGoodsAutoDeliveryConfig config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
        if (config == null) {
            config = new XianyuGoodsAutoDeliveryConfig();
            config.setXianyuAccountId(accountId);
            config.setXyGoodsId(xyGoodsId);
            config.setAutoConfirmShipment(autoConfirmShipment);
            this.autoDeliveryConfigMapper.insert(config);
        } else {
            config.setAutoConfirmShipment(autoConfirmShipment);
            this.autoDeliveryConfigMapper.updateById(config);
        }
    }

    @Override
    public void updateAutoBargainFreeShipping(Long accountId, String xyGoodsId, Integer autoBargainFreeShipping) {
        XianyuGoodsAutoDeliveryConfig config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
        if (config == null) {
            config = new XianyuGoodsAutoDeliveryConfig();
            config.setXianyuAccountId(accountId);
            config.setXyGoodsId(xyGoodsId);
            config.setAutoBargainFreeShipping(autoBargainFreeShipping);
            this.autoDeliveryConfigMapper.insert(config);
        } else {
            config.setAutoBargainFreeShipping(autoBargainFreeShipping);
            this.autoDeliveryConfigMapper.updateById(config);
        }
    }

    @Override
    public void executeBargainFreeShipping(Long recordId, Long accountId, String xyGoodsId, String orderId, String buyerId) {
        block26: {
            if (orderId == null || orderId.isBlank()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u62fc\u4e00\u5200\u514d\u62fc\u7f3a\u5c11\u8ba2\u5355ID\uff0c\u8df3\u8fc7: recordId={}, xyGoodsId={}", new Object[]{accountId, recordId, xyGoodsId});
                if (recordId != null) {
                    this.orderMapper.updateBargainStage(recordId, 1, "free_shipping_failed", "\u514d\u62fc\u9636\u6bb5\u7f3a\u5c11\u8ba2\u5355ID");
                }
                return;
            }
            try (OrderDeliveryLockRegistry.LockLease ignored = OrderDeliveryLockRegistry.acquire(accountId, orderId);){
                String failReason;
                Long targetRecordId;
                XianyuGoodsOrder latest = this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
                Long l = targetRecordId = latest != null ? latest.getId() : recordId;
                if (latest != null) {
                    if (Integer.valueOf(1).equals(latest.getState())) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u62fc\u4e00\u5200\u8ba2\u5355\u5df2\u5b8c\u6210\u53d1\u8d27\uff0c\u8df3\u8fc7\u514d\u62fc: orderId={}", (Object)accountId, (Object)orderId);
                        return;
                    }
                    String stage = latest.getBargainStage();
                    if ("free_shipping_running".equals(stage) || "free_shipping_succeeded".equals(stage) || "ready".equals(stage)) {
                        log.info("\u3010\u8d26\u53f7{}\u3011\u62fc\u4e00\u5200\u8ba2\u5355\u5df2\u5904\u4e8e\u9636\u6bb5({})\uff0c\u8df3\u8fc7\u91cd\u590d\u514d\u62fc: orderId={}", new Object[]{accountId, stage, orderId});
                        return;
                    }
                }
                if (buyerId == null || buyerId.isBlank()) {
                    failReason = "\u514d\u62fc\u53d1\u8d27\u7f3a\u5c11\u4e70\u5bb6ID\uff0c\u65e0\u6cd5\u8c03\u7528\u514d\u62fc\u63a5\u53e3";
                    log.warn("\u3010\u8d26\u53f7{}\u3011{}: orderId={}, xyGoodsId={}", new Object[]{accountId, failReason, orderId, xyGoodsId});
                    if (targetRecordId != null) {
                        this.orderMapper.updateBargainStage(targetRecordId, 1, "free_shipping_failed", failReason);
                    }
                    return;
                }
                if (targetRecordId != null) {
                    this.orderMapper.updateBargainStage(targetRecordId, 1, "free_shipping_running", null);
                }
                if (!this.riskGuardService.isOperationAllowed(accountId, "ORDER_CONFIRM")) {
                    failReason = "\u8d26\u53f7\u5f53\u524d\u5904\u4e8e\u98ce\u63a7\u72b6\u6001\uff0c\u8df3\u8fc7\u514d\u62fc\u8c03\u7528";
                    log.warn("\u3010\u8d26\u53f7{}\u3011{}: orderId={}", new Object[]{accountId, failReason, orderId});
                    if (targetRecordId != null) {
                        this.orderMapper.updateBargainStage(targetRecordId, 1, "free_shipping_failed", failReason);
                    }
                    return;
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u6267\u884c\u62fc\u4e00\u5200\u514d\u62fc\uff08\u4ec5\u514d\u62fc\u4e0d\u53d1\u5361\uff09: orderId={}, xyGoodsId={}, buyerId={}", new Object[]{accountId, orderId, xyGoodsId, buyerId});
                OrderService.FreeShippingResult result = this.orderService.freeShippingBargainOrder(accountId, orderId, xyGoodsId, buyerId);
                if (result != null && result.isSuccess()) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u62fc\u4e00\u5200\u514d\u62fc\u6210\u529f\uff0c\u7b49\u5f85\u300c\u6211\u5df2\u6210\u529f\u5c0f\u5200\uff0c\u5f85\u53d1\u8d27\u300d\u6d88\u606f\u540e\u53d1\u5361: orderId={}", (Object)accountId, (Object)orderId);
                    if (targetRecordId != null) {
                        this.orderMapper.updateBargainStage(targetRecordId, 1, "free_shipping_succeeded", null);
                    }
                } else {
                    String failReason2 = result != null && result.getErrorMessage() != null ? "\u62fc\u4e00\u5200\u514d\u62fc\u5931\u8d25: " + result.getErrorMessage() : "\u62fc\u4e00\u5200\u514d\u62fc\u5931\u8d25";
                    log.error("\u3010\u8d26\u53f7{}\u3011\u274c {}: orderId={}", new Object[]{accountId, failReason2, orderId});
                    if (targetRecordId != null) {
                        this.orderMapper.updateBargainStage(targetRecordId, 1, "free_shipping_failed", failReason2);
                    }
                    this.emailNotifyService.sendAutoDeliveryFailEmail(null, xyGoodsId, orderId, failReason2);
                }
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u6267\u884c\u62fc\u4e00\u5200\u514d\u62fc\u5f02\u5e38: orderId={}, xyGoodsId={}", new Object[]{accountId, orderId, xyGoodsId, e});
                if (recordId == null) break block26;
                this.orderMapper.updateBargainStage(recordId, 1, "free_shipping_failed", "\u514d\u62fc\u5f02\u5e38: " + e.getMessage());
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public ResultObject<String> manualDelivery(Long xianyuAccountId, String orderId, String content) {
        try {
            if (orderId == null) return ResultObject.failed("\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a");
            if (orderId.isEmpty()) {
                return ResultObject.failed("\u8ba2\u5355ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (content == null) return ResultObject.failed("\u53d1\u8d27\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a");
            if (content.trim().isEmpty()) {
                return ResultObject.failed("\u53d1\u8d27\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a");
            }
            XianyuGoodsOrder record = this.orderMapper.selectByAccountIdAndOrderId(xianyuAccountId, orderId);
            if (record == null) {
                return ResultObject.failed("\u8ba2\u5355\u8bb0\u5f55\u4e0d\u5b58\u5728");
            }
            try (OrderDeliveryLockRegistry.LockLease ignored = OrderDeliveryLockRegistry.acquire(xianyuAccountId, orderId);){
                XianyuGoodsOrder latest = this.orderMapper.selectByAccountIdAndOrderId(xianyuAccountId, orderId);
                if (latest != null && Integer.valueOf(1).equals(latest.getState())) {
                    ResultObject<String> resultObject = ResultObject.failed("\u8be5\u8ba2\u5355\u5df2\u5b8c\u6210\u53d1\u8d27");
                    return resultObject;
                }
                if (this.reconciliationService.hasUncertainWsSend(xianyuAccountId, orderId)) {
                    ResultObject<String> resultObject = ResultObject.failed("\u8be5\u8ba2\u5355\u53d1\u8d27\u7ed3\u679c\u5f85\u4eba\u5de5\u6838\u5bf9");
                    return resultObject;
                }
                String sId = record.getSid() != null && !record.getSid().isBlank() ? record.getSid() : (record.getBuyerUserId() != null ? record.getBuyerUserId() + "@goofish" : orderId);
                String cid = this.normalizeGoofishId(sId);
                String toId = this.resolveBuyerToId(latest != null ? latest : record, cid);
                this.accountMtopPacer.acquireSlotAndWait(String.valueOf(xianyuAccountId), AccountMtopPacer.PacingTier.WS_SEND);
                WsSendStatus sendStatus = this.webSocketService.sendMessageAwaitAck(xianyuAccountId, cid, toId, content);
                boolean success = sendStatus == WsSendStatus.ACK_OK;
                String timeoutReason = "\u624b\u5de5\u53d1\u8d27 ACK \u8d85\u65f6\uff0c\u9700\u4eba\u5de5\u6838\u5bf9\u662f\u5426\u5df2\u9001\u8fbe";
                if (sendStatus == WsSendStatus.ACK_TIMEOUT) {
                    this.reconciliationService.recordUncertainWsSend(xianyuAccountId, orderId, timeoutReason);
                }
                if (success) {
                    this.updateRecordState(record.getId(), 1, content, null);
                    this.sentMessageSaveService.saveAiAssistantReply(xianyuAccountId, cid, toId, content, record.getXyGoodsId());
                    log.info("\u3010\u8d26\u53f7{}\u3011\u81ea\u5b9a\u4e49\u53d1\u8d27\u6210\u529f: orderId={}", (Object)xianyuAccountId, (Object)orderId);
                    ResultObject<String> resultObject = ResultObject.success("\u81ea\u5b9a\u4e49\u53d1\u8d27\u6210\u529f");
                    return resultObject;
                }
                this.updateRecordState(record.getId(), -1, null, sendStatus == WsSendStatus.ACK_TIMEOUT ? timeoutReason : "\u6d88\u606f\u53d1\u9001\u5931\u8d25");
                log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u5b9a\u4e49\u53d1\u8d27\u5931\u8d25: orderId={}", (Object)xianyuAccountId, (Object)orderId);
                ResultObject<String> resultObject = ResultObject.failed(sendStatus == WsSendStatus.ACK_TIMEOUT ? "\u53d1\u8d27\u7ed3\u679c\u4e0d\u786e\u5b9a\uff0c\u8bf7\u4eba\u5de5\u6838\u5bf9" : "\u6d88\u606f\u53d1\u9001\u5931\u8d25");
                return resultObject;
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u81ea\u5b9a\u4e49\u53d1\u8d27\u5f02\u5e38: orderId={}", new Object[]{xianyuAccountId, orderId, e});
            return ResultObject.failed("\u81ea\u5b9a\u4e49\u53d1\u8d27\u5f02\u5e38: " + e.getMessage());
        }
    }
}
