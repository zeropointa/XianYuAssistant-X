/*
 * 评价卡片自动好评：
 * 闲鱼在「买家确认收货 / 买家完成评价」之后会给卖家推一张系统卡片
 * （标题「快给ta一个评价吧～」或「我完成了评价」），卡片里带订单号。
 * 这类订单在订单列表接口里不一定还会带「去评价」按钮，光靠定时扫描容易漏，
 * 所以这里改成「卡片一到就立刻补评」，把漏单兜住。
 */
package com.feijimiao.xianyuassistant.event.chatMessageEvent.lister;

import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.service.RemindReceiptService;
import com.feijimiao.xianyuassistant.service.TradeSyncService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageEventAutoRateListener {
    private static final Logger log = LoggerFactory.getLogger(ChatMessageEventAutoRateListener.class);

    private static final Pattern ORDER_ID_IN_URL =
            Pattern.compile("(?:orderId|tradeId|id)=([0-9]{10,})");

    private static final long CARD_DEDUP_WINDOW_MS = 600000L;
    private static final int CARD_DEDUP_MAX_SIZE = 2000;
    private final ConcurrentHashMap<String, Long> recentCards = new ConcurrentHashMap<String, Long>();

    @Autowired
    private TradeSyncService tradeSyncService;

    @Autowired
    private RemindReceiptService remindReceiptService;

    @Async
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        try {
            ChatMessageData message = event.getMessageData();
            if (message == null || !this.isRateCard(message)) {
                return;
            }
            if (!this.remindReceiptService.isAutoRateOnCardEnabled()) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u8bc4\u4ef7\u63d0\u9192\u5361\u7247\uff0c\u4f46\u81ea\u52a8\u597d\u8bc4\u5f00\u5173\u5df2\u5173\u95ed",
                        (Object)message.getXianyuAccountId());
                return;
            }
            String orderId = this.resolveOrderId(message);
            if (orderId.isEmpty()) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u8bc4\u4ef7\u63d0\u9192\u5361\u7247\u672a\u89e3\u6790\u5230\u8ba2\u5355\u53f7: cardTitle={}",
                        (Object)message.getXianyuAccountId(), (Object)message.getCardTitle());
                return;
            }
            if (!this.tryAcquireCardGuard(orderId)) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u8bc4\u4ef7\u63d0\u9192\u5361\u7247\u5df2\u5728\u77ed\u65f6\u53bb\u91cd\u7a97\u53e3\u5185\uff0c\u8df3\u8fc7: orderId={}",
                        (Object)message.getXianyuAccountId(), (Object)orderId);
                return;
            }
            if (this.remindReceiptService.isRateChecked(orderId)) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355{} \u5df2\u6709\u8bc4\u4ef7\u7559\u75d5\uff0c\u8df3\u8fc7\u5361\u7247\u81ea\u52a8\u597d\u8bc4",
                        (Object)message.getXianyuAccountId(), (Object)orderId);
                return;
            }
            Map<String, Object> result = this.tradeSyncService.rateSingleOrder(
                    message.getXianyuAccountId(), orderId, this.remindReceiptService.getRateFeedback());
            log.info("\u3010\u8d26\u53f7{}\u3011\u8bc4\u4ef7\u5361\u7247\u81ea\u52a8\u597d\u8bc4: orderId={}, success={}, message={}",
                    new Object[]{message.getXianyuAccountId(), orderId,
                            result.get("success"), result.get("message")});
        } catch (Throwable t) {
            log.warn("\u8bc4\u4ef7\u5361\u7247\u81ea\u52a8\u597d\u8bc4\u5f02\u5e38: {}", (Object)t.getMessage());
        }
    }

    private boolean tryAcquireCardGuard(String orderId) {
        long now = System.currentTimeMillis();
        if (this.recentCards.size() > CARD_DEDUP_MAX_SIZE) {
            this.recentCards.entrySet().removeIf(e -> now - e.getValue().longValue() > CARD_DEDUP_WINDOW_MS);
        }
        Long prev = this.recentCards.get(orderId);
        if (prev != null && now - prev.longValue() < CARD_DEDUP_WINDOW_MS) {
            return false;
        }
        Long raced = this.recentCards.putIfAbsent(orderId, Long.valueOf(now));
        if (raced != null && now - raced.longValue() < CARD_DEDUP_WINDOW_MS) {
            return false;
        }
        if (raced != null) {
            this.recentCards.put(orderId, Long.valueOf(now));
        }
        return true;
    }

    /** 只认闲鱼的评价类系统卡片/系统提示，普通聊天里出现同样的字眼不算。 */
    private boolean isRateCard(ChatMessageData message) {
        String title = message.getCardTitle() == null ? "" : message.getCardTitle();
        String msg = message.getMsgContent() == null ? "" : message.getMsgContent();
        String whole = message.getCompleteMsg() == null ? "" : message.getCompleteMsg();
        boolean systemLike = message.getSystemMessage() != null && message.getSystemMessage().booleanValue();
        String probe = title + "\n" + msg + "\n" + whole;
        boolean keywordHit = probe.contains("\u5feb\u7ed9ta\u4e00\u4e2a\u8bc4\u4ef7")
                || probe.contains("\u6211\u5b8c\u6210\u4e86\u8bc4\u4ef7")
                || probe.contains("\u671f\u5f85\u4f60\u7684\u8bc4\u4ef7");
        if (!keywordHit) {
            return false;
        }
        Integer ct = message.getContentType();
        boolean fromSystem = systemLike || (ct != null && ct.intValue() == 26)
                || probe.contains("dxCard") || probe.contains("taskName");
        return fromSystem;
    }

    private String resolveOrderId(ChatMessageData message) {
        String direct = message.getOrderId();
        if (direct != null && direct.trim().matches("[0-9]{10,}")) {
            return direct.trim();
        }
        StringBuilder sb = new StringBuilder();
        if (message.getCompleteMsg() != null) {
            sb.append(message.getCompleteMsg());
        }
        if (message.getReminderUrl() != null) {
            sb.append(' ').append(message.getReminderUrl());
        }
        Matcher m = ORDER_ID_IN_URL.matcher(sb.toString());
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }
}
