/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.event.EventListener
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent.lister;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.service.AutoDeliveryService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageEventAutoDeliveryListener {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ChatMessageEventAutoDeliveryListener.class);
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private AutoDeliveryService autoDeliveryService;

    @Async
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        ChatMessageData message = event.getMessageData();
        Long accountId = message.getXianyuAccountId();
        log.info("\u3010\u8d26\u53f7{}\u3011[AutoDeliveryListener]\u6536\u5230\u4e8b\u4ef6: pnmId={}, contentType={}, cardTitle={}, system={}, role={}, xyGoodsId={}, sId={}, orderId={}", new Object[]{accountId, message.getPnmId(), message.getContentType(), message.getCardTitle(), message.getSystemMessage(), message.getOrderRole(), message.getXyGoodsId(), message.getSId(), message.getOrderId()});
        try {
            Long recordId;
            if ("buyer".equalsIgnoreCase(message.getOrderRole())) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u4e70\u5bb6\u89d2\u8272\u4ea4\u6613\u5361\u7247\uff0c\u8df3\u8fc7\u5356\u5bb6\u81ea\u52a8\u53d1\u8d27/\u514d\u62fc: orderId={}", (Object)accountId, (Object)message.getOrderId());
                return;
            }
            if (this.isBargainPendingMessage(message)) {
                this.handleBargainPending(accountId, message);
                return;
            }
            boolean bargainReady = this.isBargainReadyMessage(message);
            if (!bargainReady && !this.isPaymentMessage(message)) {
                return;
            }
            if (message.getXyGoodsId() == null || message.getSId() == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u7f3a\u5c11\u5546\u54c1ID\u6216\u4f1a\u8bddID\uff0c\u65e0\u6cd5\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27: pnmId={}", (Object)accountId, (Object)message.getPnmId());
                return;
            }
            String buyerUserName = message.getSenderUserName();
            log.info("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230{}\u6d88\u606f: xyGoodsId={}, buyerUserId={}, orderId={}", new Object[]{accountId, bargainReady ? "\u6210\u529f\u5c0f\u5200\u5f85\u53d1\u8d27" : "\u5df2\u4ed8\u6b3e\u5f85\u53d1\u8d27", message.getXyGoodsId(), message.getSenderUserId(), message.getOrderId()});
            Long xianyuGoodsId = this.resolveXianyuGoodsId(accountId, message.getXyGoodsId());
            if (xianyuGoodsId == null) {
                return;
            }
            XianyuGoodsConfig goodsConfig = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, message.getXyGoodsId());
            if (goodsConfig == null || goodsConfig.getXianyuAutoDeliveryOn() == null || goodsConfig.getXianyuAutoDeliveryOn() != 1) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u81ea\u52a8\u53d1\u8d27\uff0c\u8df3\u8fc7: xyGoodsId={}", (Object)accountId, (Object)message.getXyGoodsId());
                return;
            }
            Long l = recordId = bargainReady ? this.findOrCreateBargainReadyOrderRecord(accountId, xianyuGoodsId, message) : this.createOrderRecord(accountId, xianyuGoodsId, message, false, null);
            if (recordId == null) {
                return;
            }
            this.autoDeliveryService.executeDelivery(recordId, accountId, message.getXyGoodsId(), message.getSId(), message.getOrderId(), buyerUserName, true);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u81ea\u52a8\u53d1\u8d27\u5f02\u5e38: pnmId={}", new Object[]{accountId, message.getPnmId(), e});
        }
    }

    private void handleBargainPending(Long accountId, ChatMessageData message) {
        boolean autoBargain;
        if (message.getXyGoodsId() == null || message.getOrderId() == null || message.getOrderId().isBlank()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u62fc\u4e00\u5200\u5f85\u5200\u6210\u6d88\u606f\u7f3a\u5c11\u5546\u54c1ID\u6216\u8ba2\u5355ID\uff0c\u8df3\u8fc7: pnmId={}, xyGoodsId={}, orderId={}", new Object[]{accountId, message.getPnmId(), message.getXyGoodsId(), message.getOrderId()});
            return;
        }
        Long xianyuGoodsId = this.resolveXianyuGoodsId(accountId, message.getXyGoodsId());
        if (xianyuGoodsId == null) {
            return;
        }
        Long recordId = this.findOrCreateBargainPendingOrderRecord(accountId, xianyuGoodsId, message);
        XianyuGoodsAutoDeliveryConfig baseConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, message.getXyGoodsId());
        boolean bl = autoBargain = baseConfig != null && baseConfig.getAutoBargainFreeShipping() != null && baseConfig.getAutoBargainFreeShipping() == 1;
        if (!autoBargain) {
            log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1\u672a\u5f00\u542f\u62fc\u4e00\u5200\u81ea\u52a8\u514d\u62fc\uff0c\u4ec5\u8bb0\u5f55\u5f85\u5200\u6210\u72b6\u6001\u7b49\u5f85\u4e70\u5bb6\u5200\u6210: xyGoodsId={}, orderId={}", new Object[]{accountId, message.getXyGoodsId(), message.getOrderId()});
            return;
        }
        this.autoDeliveryService.executeBargainFreeShipping(recordId, accountId, message.getXyGoodsId(), message.getOrderId(), message.getSenderUserId());
    }

    boolean isBargainPendingMessage(ChatMessageData message) {
        if (!Boolean.TRUE.equals(message.getSystemMessage())) {
            return false;
        }
        String title = message.getCardTitle();
        return "\u6211\u5df2\u5c0f\u5200\uff0c\u5f85\u5200\u6210".equals(title) || "\u6211\u5df2\u5c0f\u5200,\u5f85\u5200\u6210".equals(title);
    }

    boolean isBargainReadyMessage(ChatMessageData message) {
        if (!Boolean.TRUE.equals(message.getSystemMessage())) {
            return false;
        }
        String title = message.getCardTitle();
        return "\u6211\u5df2\u6210\u529f\u5c0f\u5200\uff0c\u5f85\u53d1\u8d27".equals(title) || "\u6211\u5df2\u6210\u529f\u5c0f\u5200,\u5f85\u53d1\u8d27".equals(title);
    }

    boolean isPaymentMessage(ChatMessageData message) {
        if (message.getContentType() == null || message.getContentType() != 26) {
            return false;
        }
        if (message.getMsgContent() == null) {
            return false;
        }
        return message.getMsgContent().contains("[\u5df2\u4ed8\u6b3e\uff0c\u5f85\u53d1\u8d27]") || message.getMsgContent().contains("[\u6211\u5df2\u4ed8\u6b3e\uff0c\u7b49\u5f85\u4f60\u53d1\u8d27]") || message.getMsgContent().contains("[\u8bb0\u5f97\u53ca\u65f6\u53d1\u8d27]");
    }

    private Long resolveXianyuGoodsId(Long accountId, String xyGoodsId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq((Object)"xy_good_id", (Object)xyGoodsId);
        queryWrapper.eq((Object)"xianyu_account_id", (Object)accountId);
        XianyuGoodsInfo goodsInfo = (XianyuGoodsInfo)this.goodsInfoMapper.selectOne((Wrapper)queryWrapper);
        if (goodsInfo == null) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230\u5546\u54c1\u4fe1\u606f: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
            return null;
        }
        return goodsInfo.getId();
    }

    private Long findOrCreateBargainPendingOrderRecord(Long accountId, Long xianyuGoodsId, ChatMessageData message) {
        XianyuGoodsOrder existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, message.getOrderId());
        if (existing != null) {
            if (!Integer.valueOf(1).equals(existing.getIsBargain())) {
                this.orderMapper.updateBargainStage(existing.getId(), 1, existing.getBargainStage() != null ? existing.getBargainStage() : "pending", existing.getFailReason());
            }
            return existing.getId();
        }
        return this.createOrderRecord(accountId, xianyuGoodsId, message, true, "pending");
    }

    private Long findOrCreateBargainReadyOrderRecord(Long accountId, Long xianyuGoodsId, ChatMessageData message) {
        XianyuGoodsOrder existing;
        if (message.getOrderId() != null && !message.getOrderId().isBlank() && (existing = this.orderMapper.selectByAccountIdAndOrderId(accountId, message.getOrderId())) != null) {
            this.orderMapper.markBargainReady(existing.getId(), message.getSId(), message.getSenderUserId(), message.getSenderUserName(), "ready");
            return existing.getId();
        }
        return this.createOrderRecord(accountId, xianyuGoodsId, message, true, "ready");
    }

    private Long createOrderRecord(Long accountId, Long xianyuGoodsId, ChatMessageData message, boolean isBargain, String bargainStage) {
        XianyuGoodsOrder record = new XianyuGoodsOrder();
        record.setXianyuAccountId(accountId);
        record.setXianyuGoodsId(xianyuGoodsId);
        record.setXyGoodsId(message.getXyGoodsId());
        record.setPnmId(message.getPnmId());
        record.setBuyerUserId(message.getSenderUserId());
        record.setBuyerUserName(message.getSenderUserName());
        record.setSid(message.getSId());
        record.setOrderId(message.getOrderId());
        record.setContent(null);
        record.setState(0);
        record.setConfirmState(0);
        record.setIsBargain(isBargain ? 1 : 0);
        record.setBargainStage(bargainStage);
        try {
            int result = this.orderMapper.insert(record);
            if (result > 0) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u521b\u5efa\u8ba2\u5355\u8bb0\u5f55\u6210\u529f: recordId={}, orderId={}, isBargain={}, stage={}", new Object[]{accountId, record.getId(), message.getOrderId(), isBargain, bargainStage});
                return record.getId();
            }
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u521b\u5efa\u8ba2\u5355\u8bb0\u5f55\u5931\u8d25: pnmId={}, orderId={}", new Object[]{accountId, message.getPnmId(), message.getOrderId()});
            return null;
        }
        catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u5df2\u5904\u7406\u8fc7\uff0c\u8df3\u8fc7: pnmId={}, xyGoodsId={}", new Object[]{accountId, message.getPnmId(), message.getXyGoodsId()});
                return null;
            }
            throw new RuntimeException("\u521b\u5efa\u8ba2\u5355\u8bb0\u5f55\u5931\u8d25", e);
        }
    }
}

