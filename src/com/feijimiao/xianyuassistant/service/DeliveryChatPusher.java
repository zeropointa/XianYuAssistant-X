package com.feijimiao.xianyuassistant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
import com.feijimiao.xianyuassistant.entity.XianyuSysSetting;
import com.feijimiao.xianyuassistant.mapper.XianyuChatMessageMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuSysSettingMapper;
import com.feijimiao.xianyuassistant.utils.XianyuApiCallUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

/**
 * 把发货内容（卡密/发货文本/发货图片）直接推送到买家聊天框。
 * <p>
 * 闲鱼没有 HTTP 发消息接口，只能走 WebSocket；因此这里负责：定位会话ID（订单 sid → 买家历史消息
 * → 补拉订单详情取买家ID）、必要时拉起并等待 WebSocket 连接、带重试发送、落库。无法定位会话或
 * 连接失败时把内容落库暂存，买家下次发来消息时（{@link #flushPending}）自动补发，重启不丢。
 */
@Service
public class DeliveryChatPusher {
    private static final Logger log = LoggerFactory.getLogger(DeliveryChatPusher.class);

    private static final String PENDING_KEY_PREFIX = "delivery_push_pending_";
    private static final String API_ORDER_FULL_INFO = "mtop.taobao.idle.trade.merchant.full.info";
    /** 等待 WebSocket 就绪的最长时间 */
    private static final long CONNECT_WAIT_MS = 25000L;
    private static final long CONNECT_POLL_MS = 500L;
    private static final int SEND_ATTEMPTS = 3;
    private static final long SEND_RETRY_GAP_MS = 1500L;

    @Autowired
    private XianyuGoodsOrderMapper orderMapper;

    @Autowired
    private XianyuChatMessageMapper chatMessageMapper;

    @Autowired
    private XianyuSysSettingMapper sysSettingMapper;

    @Autowired
    @Lazy
    private AccountService accountService;

    @Autowired
    @Lazy
    private XianyuApiCallUtils xianyuApiCallUtils;

    @Autowired
    @Lazy
    private WebSocketService webSocketService;

    @Autowired(required = false)
    @Lazy
    private SentMessageSaveService sentMessageSaveService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** orderId -> 待补发内容 */
    private final Map<String, PendingPush> pendingPushes = new ConcurrentHashMap<String, PendingPush>();

    /**
     * 把发货内容推送到聊天框。
     *
     * @return {success, sent, pending, conversationId, message}
     */
    public Map<String, Object> pushDelivery(Long accountId, String orderId, String xyGoodsId,
                                            String content, List<String> imageUrls) {
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("orderId", orderId);
        String text = content == null ? "" : content.trim();
        boolean hasImages = imageUrls != null && !imageUrls.isEmpty();
        if (text.isEmpty() && !hasImages) {
            result.put("success", Boolean.FALSE);
            result.put("sent", Boolean.FALSE);
            result.put("message", "发货内容为空，未推送聊天");
            return result;
        }
        XianyuGoodsOrder order = this.safeLoadOrder(accountId, orderId);
        String goodsId = xyGoodsId;
        if (this.isBlank(goodsId) && order != null) {
            goodsId = order.getXyGoodsId();
        }
        String buyerUserId = order != null ? order.getBuyerUserId() : null;
        String conversationId = this.resolveConversationId(accountId, order, orderId);
        if (this.isBlank(conversationId)) {
            this.remember(accountId, orderId, buyerUserId, goodsId, text, imageUrls);
            log.warn("【账号{}】未定位到买家会话，发货内容已暂存待买家发消息后补发: orderId={}", accountId, orderId);
            result.put("success", Boolean.FALSE);
            result.put("sent", Boolean.FALSE);
            result.put("pending", Boolean.TRUE);
            result.put("message", "未定位到买家会话，内容已暂存，买家下次发消息时自动补发");
            return result;
        }
        if (!this.ensureConnected(accountId, CONNECT_WAIT_MS)) {
            this.remember(accountId, orderId, buyerUserId, goodsId, text, imageUrls);
            log.warn("【账号{}】WebSocket 未能就绪，发货内容已暂存: orderId={}", accountId, orderId);
            result.put("success", Boolean.FALSE);
            result.put("sent", Boolean.FALSE);
            result.put("pending", Boolean.TRUE);
            result.put("conversationId", conversationId);
            result.put("message", "WebSocket 未就绪，内容已暂存");
            return result;
        }
        boolean textSent = text.isEmpty() || this.sendText(accountId, conversationId, text);
        boolean imageSent = !hasImages || this.sendImages(accountId, conversationId, goodsId, imageUrls);
        boolean success = textSent && imageSent;
        result.put("conversationId", conversationId);
        if (success) {
            this.pendingPushes.remove(orderId);
            this.clearPersisted(orderId);
            this.saveText(accountId, conversationId, goodsId, text, hasImages);
            log.info("【账号{}】✅ 发货内容已发送到聊天框: orderId={}, cid={}", new Object[]{accountId, orderId, conversationId});
            result.put("success", Boolean.TRUE);
            result.put("sent", Boolean.TRUE);
            result.put("message", "已发送到聊天框");
        } else {
            this.remember(accountId, orderId, buyerUserId, goodsId, text, imageUrls);
            log.warn("【账号{}】聊天框推送失败，内容已暂存: orderId={}, cid={}", new Object[]{accountId, orderId, conversationId});
            result.put("success", Boolean.FALSE);
            result.put("sent", Boolean.FALSE);
            result.put("pending", Boolean.TRUE);
            result.put("message", "发送失败，已暂存待补发");
        }
        return result;
    }

    /**
     * 买家发来新消息时补发暂存的发货内容。
     */
    public void flushPending(Long accountId, String orderId, String senderUserId, String sId) {
        if (this.pendingPushes.isEmpty()) {
            this.loadPersisted();
        }
        if (this.pendingPushes.isEmpty()) {
            return;
        }
        List<PendingPush> snapshot = new ArrayList<PendingPush>(this.pendingPushes.values());
        for (PendingPush pending : snapshot) {
            boolean matchOrder = !this.isBlank(orderId) && orderId.equals(pending.orderId);
            boolean matchBuyer = !this.isBlank(senderUserId) && senderUserId.equals(pending.buyerUserId);
            if (!matchOrder && !matchBuyer) {
                continue;
            }
            String conversationId = sId;
            if (this.isBlank(conversationId)) {
                conversationId = this.resolveConversationId(accountId, this.safeLoadOrder(accountId, pending.orderId), pending.orderId);
            }
            if (this.isBlank(conversationId)) {
                continue;
            }
            if (!this.ensureConnected(accountId, CONNECT_WAIT_MS)) {
                log.warn("【账号{}】补发失败，WebSocket 未就绪: orderId={}", accountId, pending.orderId);
                continue;
            }
            boolean textSent = this.isBlank(pending.content) || this.sendText(accountId, conversationId, pending.content);
            boolean imageSent = pending.imageUrls == null || pending.imageUrls.isEmpty()
                    || this.sendImages(accountId, conversationId, pending.xyGoodsId, pending.imageUrls);
            if (textSent && imageSent) {
                this.pendingPushes.remove(pending.orderId);
                this.clearPersisted(pending.orderId);
                this.saveText(accountId, conversationId, pending.xyGoodsId, pending.content,
                        pending.imageUrls != null && !pending.imageUrls.isEmpty());
                log.info("【账号{}】✅ 暂存的发货内容已补发到聊天框: orderId={}, cid={}",
                        new Object[]{accountId, pending.orderId, conversationId});
            }
        }
    }

    public boolean hasPending(String orderId) {
        return orderId != null && this.pendingPushes.containsKey(orderId);
    }

    // ------------------------------------------------------------------ 暂存

    private void remember(Long accountId, String orderId, String buyerUserId, String xyGoodsId,
                          String content, List<String> imageUrls) {
        if (this.isBlank(orderId)) {
            return;
        }
        PendingPush pending = new PendingPush(orderId, buyerUserId, xyGoodsId, content, imageUrls);
        this.pendingPushes.put(orderId, pending);
        this.persist(orderId, pending);
    }

    private void persist(String orderId, PendingPush pending) {
        try {
            LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
            payload.put("buyerUserId", pending.buyerUserId);
            payload.put("xyGoodsId", pending.xyGoodsId);
            payload.put("content", pending.content);
            payload.put("imageUrls", pending.imageUrls);
            String value = this.objectMapper.writeValueAsString(payload);
            String key = PENDING_KEY_PREFIX + orderId;
            XianyuSysSetting existing = this.findSetting(key);
            if (existing == null) {
                XianyuSysSetting setting = new XianyuSysSetting();
                setting.setSettingKey(key);
                setting.setSettingValue(value);
                setting.setSettingDesc("待补发的发货聊天消息");
                setting.setCreatedTime(String.valueOf(System.currentTimeMillis()));
                setting.setUpdatedTime(String.valueOf(System.currentTimeMillis()));
                this.sysSettingMapper.insert(setting);
            } else {
                existing.setSettingValue(value);
                existing.setUpdatedTime(String.valueOf(System.currentTimeMillis()));
                this.sysSettingMapper.updateById(existing);
            }
        } catch (Throwable t) {
            log.warn("暂存发货消息失败: orderId={}, {}", orderId, t.getMessage());
        }
    }

    private void clearPersisted(String orderId) {
        if (this.isBlank(orderId)) {
            return;
        }
        try {
            String key = PENDING_KEY_PREFIX + orderId;
            QueryWrapper<XianyuSysSetting> wrapper = new QueryWrapper<XianyuSysSetting>();
            wrapper.eq("setting_key", key);
            this.sysSettingMapper.delete(wrapper);
        } catch (Throwable t) {
            log.warn("清理暂存发货消息失败: orderId={}, {}", orderId, t.getMessage());
        }
    }

    private XianyuSysSetting findSetting(String key) {
        try {
            QueryWrapper<XianyuSysSetting> wrapper = new QueryWrapper<XianyuSysSetting>();
            wrapper.eq("setting_key", key);
            wrapper.last("LIMIT 1");
            List<XianyuSysSetting> rows = this.sysSettingMapper.selectList(wrapper);
            if (rows != null && !rows.isEmpty()) {
                return rows.get(0);
            }
        } catch (Throwable t) {
            log.warn("查询设置失败: key={}, {}", key, t.getMessage());
        }
        return null;
    }

    private void loadPersisted() {
        try {
            QueryWrapper<XianyuSysSetting> wrapper = new QueryWrapper<XianyuSysSetting>();
            wrapper.likeRight("setting_key", PENDING_KEY_PREFIX);
            List<XianyuSysSetting> rows = this.sysSettingMapper.selectList(wrapper);
            if (rows == null || rows.isEmpty()) {
                return;
            }
            for (XianyuSysSetting row : rows) {
                if (row == null || this.isBlank(row.getSettingKey())) {
                    continue;
                }
                String orderId = row.getSettingKey().substring(PENDING_KEY_PREFIX.length());
                if (this.pendingPushes.containsKey(orderId)) {
                    continue;
                }
                Map<?, ?> payload = this.objectMapper.readValue(row.getSettingValue(), Map.class);
                String content = payload.get("content") == null ? "" : String.valueOf(payload.get("content"));
                String buyerUserId = payload.get("buyerUserId") == null ? null : String.valueOf(payload.get("buyerUserId"));
                String xyGoodsId = payload.get("xyGoodsId") == null ? null : String.valueOf(payload.get("xyGoodsId"));
                ArrayList<String> images = new ArrayList<String>();
                Object rawImages = payload.get("imageUrls");
                if (rawImages instanceof List) {
                    for (Object rawImage : (List<?>) rawImages) {
                        if (rawImage != null) {
                            images.add(String.valueOf(rawImage));
                        }
                    }
                }
                this.pendingPushes.put(orderId, new PendingPush(orderId, buyerUserId, xyGoodsId, content, images));
            }
        } catch (Throwable t) {
            log.warn("加载暂存发货消息失败: {}", t.getMessage());
        }
    }

    // ------------------------------------------------------------------ 发送

    private void saveText(Long accountId, String conversationId, String xyGoodsId, String text, boolean hasImages) {
        if (this.isBlank(text) || this.sentMessageSaveService == null) {
            return;
        }
        try {
            String cleanCid = this.strip(conversationId);
            this.sentMessageSaveService.saveAiAssistantReply(accountId, cleanCid, cleanCid, text, xyGoodsId);
        } catch (Throwable t) {
            log.warn("【账号{}】发货消息落库失败: {}", accountId, t.getMessage());
        }
    }

    private XianyuGoodsOrder safeLoadOrder(Long accountId, String orderId) {
        if (this.isBlank(orderId)) {
            return null;
        }
        try {
            return this.orderMapper.selectByAccountIdAndOrderId(accountId, orderId);
        } catch (Throwable t) {
            log.warn("【账号{}】查询订单失败: orderId={}, {}", new Object[]{accountId, orderId, t.getMessage()});
            return null;
        }
    }

    /**
     * 定位买家会话ID：订单 sid → 按买家ID查历史会话 → 补拉订单详情取买家ID后再查。
     */
    private String resolveConversationId(Long accountId, XianyuGoodsOrder order, String orderId) {
        if (order != null && !this.isBlank(order.getSid())) {
            return order.getSid();
        }
        String buyerUserId = order != null ? order.getBuyerUserId() : null;
        String byBuyer = this.findSessionByBuyer(buyerUserId);
        if (!this.isBlank(byBuyer)) {
            return byBuyer;
        }
        String apiBuyerId = this.fetchBuyerIdFromApi(accountId, orderId);
        if (!this.isBlank(apiBuyerId)) {
            String byApi = this.findSessionByBuyer(apiBuyerId);
            if (!this.isBlank(byApi)) {
                if (order != null) {
                    order.setBuyerUserId(apiBuyerId);
                }
                return byApi;
            }
        }
        return null;
    }

    private String findSessionByBuyer(String buyerUserId) {
        if (this.isBlank(buyerUserId)) {
            return null;
        }
        try {
            List<XianyuChatMessage> messages = this.chatMessageMapper.findBySenderUserId(buyerUserId);
            if (messages != null) {
                for (XianyuChatMessage message : messages) {
                    if (message != null && !this.isBlank(message.getSId())) {
                        return message.getSId();
                    }
                }
            }
        } catch (Throwable t) {
            log.warn("按买家查找会话失败: buyerUserId={}, {}", buyerUserId, t.getMessage());
        }
        return null;
    }

    private String fetchBuyerIdFromApi(Long accountId, String orderId) {
        if (this.isBlank(orderId)) {
            return null;
        }
        try {
            String cookieStr = this.accountService.getCookieByAccountId(accountId);
            if (this.isBlank(cookieStr)) {
                return null;
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("tid", orderId);
            XianyuApiCallUtils.ApiCallResult callResult = this.xianyuApiCallUtils
                    .callApiWithRetry(accountId, API_ORDER_FULL_INFO, dataMap, cookieStr);
            if (callResult == null || !callResult.isSuccess()) {
                return null;
            }
            Object module = this.getNested(callResult.extractData(), "module");
            Object buyer = this.getNested(module, "merchantBuyerVO");
            Object buyerId = this.getNested(buyer, "buyerId");
            if (buyerId == null) {
                Object peerUserId = this.getNested(buyer, "peerUserId");
                if (peerUserId != null) {
                    return String.valueOf(peerUserId).trim();
                }
                return null;
            }
            String value = String.valueOf(buyerId).trim();
            return value.isEmpty() || "null".equals(value) ? null : value;
        } catch (Throwable t) {
            log.warn("补拉订单买家ID失败: orderId={}, {}", orderId, t.getMessage());
            return null;
        }
    }

    private Object getNested(Object root, Object... path) {
        Object current = root;
        for (Object key : path) {
            if (current == null) {
                return null;
            }
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(key);
            } else {
                return null;
            }
        }
        return current;
    }

    private boolean ensureConnected(Long accountId, long waitMillis) {
        if (this.checkConnected(accountId)) {
            return true;
        }
        try {
            log.info("【账号{}】WebSocket 未连接，尝试建立连接以便推送发货信息", accountId);
            this.webSocketService.startWebSocket(accountId);
        } catch (Throwable t) {
            log.warn("【账号{}】启动 WebSocket 失败: {}", accountId, t.getMessage());
            return false;
        }
        long deadline = System.currentTimeMillis() + waitMillis;
        while (System.currentTimeMillis() < deadline) {
            if (this.checkConnected(accountId)) {
                log.info("【账号{}】WebSocket 已连接，继续推送发货信息", accountId);
                return true;
            }
            try {
                Thread.sleep(CONNECT_POLL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private boolean checkConnected(Long accountId) {
        try {
            return this.webSocketService.isConnected(accountId);
        } catch (Throwable t) {
            return false;
        }
    }

    private boolean sendText(Long accountId, String conversationId, String text) {
        String cleanCid = this.strip(conversationId);
        for (int attempt = 1; attempt <= SEND_ATTEMPTS; ++attempt) {
            try {
                if (this.webSocketService.sendMessage(accountId, cleanCid, cleanCid, text)) {
                    return true;
                }
                log.warn("【账号{}】聊天消息第{}次发送未成功: cid={}", new Object[]{accountId, attempt, cleanCid});
            } catch (Throwable t) {
                log.warn("【账号{}】聊天消息第{}次发送异常: cid={}, {}", new Object[]{accountId, attempt, cleanCid, t.getMessage()});
            }
            if (attempt < SEND_ATTEMPTS) {
                try {
                    Thread.sleep(SEND_RETRY_GAP_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        return false;
    }

    private boolean sendImages(Long accountId, String conversationId, String xyGoodsId, List<String> imageUrls) {
        String cleanCid = this.strip(conversationId);
        boolean allSent = true;
        int index = 0;
        for (String rawUrl : imageUrls) {
            if (rawUrl == null || rawUrl.trim().isEmpty()) {
                continue;
            }
            String url = rawUrl.trim();
            ++index;
            boolean sent = false;
            try {
                sent = this.webSocketService.sendImageMessage(accountId, cleanCid, cleanCid, url, 800, 800);
            } catch (Throwable t) {
                log.warn("【账号{}】发货图片发送异常: url={}, {}", new Object[]{accountId, url, t.getMessage()});
            }
            if (sent) {
                if (this.sentMessageSaveService != null) {
                    try {
                        this.sentMessageSaveService.saveAiImageReply(accountId, cleanCid, cleanCid, url, xyGoodsId);
                    } catch (Throwable t) {
                        log.warn("【账号{}】发货图片落库失败: {}", accountId, t.getMessage());
                    }
                }
            } else {
                allSent = false;
                log.warn("【账号{}】发货图片[{}]发送失败: url={}", new Object[]{accountId, index, url});
            }
        }
        return allSent;
    }

    private String strip(String conversationId) {
        return conversationId == null ? "" : conversationId.replace("@goofish", "");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static class PendingPush {
        private final String orderId;
        private final String buyerUserId;
        private final String xyGoodsId;
        private final String content;
        private final List<String> imageUrls;

        PendingPush(String orderId, String buyerUserId, String xyGoodsId, String content, List<String> imageUrls) {
            this.orderId = orderId;
            this.buyerUserId = buyerUserId;
            this.xyGoodsId = xyGoodsId;
            this.content = content;
            this.imageUrls = imageUrls;
        }
    }
}
