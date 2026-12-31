/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.BeanUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.ApplicationEvent
 *  org.springframework.context.ApplicationEventPublisher
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.websocket.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.WebSocketConfig;
import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageData;
import com.feijimiao.xianyuassistant.event.chatMessageEvent.ChatMessageReceivedEvent;
import com.feijimiao.xianyuassistant.service.GoodsInfoService;
import com.feijimiao.xianyuassistant.utils.MessageDecryptUtils;
import com.feijimiao.xianyuassistant.websocket.handler.AbstractLwpHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SyncMessageHandler
extends AbstractLwpHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SyncMessageHandler.class);
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private GoodsInfoService goodsInfoService;
    @Autowired
    private WebSocketConfig webSocketConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getLwpPath() {
        return "/s/para";
    }

    @Override
    protected Object parseParams(String accountId, Map<String, Object> messageData) {
        try {
            SyncMessageParams params = new SyncMessageParams();
            Map<String, Object> body = this.getMap(messageData, "body");
            if (body == null) {
                return null;
            }
            Map<String, Object> syncPushPackage = this.getMap(body, "syncPushPackage");
            if (syncPushPackage == null) {
                return null;
            }
            List<Object> dataList = this.getList(syncPushPackage, "data");
            if (dataList == null || dataList.isEmpty()) {
                return null;
            }
            params.setDataList(dataList);
            params.setMessageCount(dataList.size());
            return params;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790\u540c\u6b65\u5305\u53c2\u6570\u5931\u8d25", (Object)accountId, (Object)e);
            return null;
        }
    }

    @Override
    protected Object doHandle(String accountId, Object params, Map<String, Object> messageData) {
        SyncMessageParams syncParams = (SyncMessageParams)params;
        ArrayList<String> decryptedMessages = new ArrayList<String>();
        String lwp = this.getString(messageData, "lwp");
        log.info("\u3010\u8d26\u53f7{}\u3011\u6536\u5230\u95f2\u9c7c\u539f\u59cb\u6d88\u606f: lwp={}, messageCount={}", new Object[]{accountId, lwp, syncParams.getMessageCount()});
        for (int i = 0; i < syncParams.getDataList().size(); ++i) {
            Map syncData;
            String encryptedData;
            Object item = syncParams.getDataList().get(i);
            if (!(item instanceof Map) || (encryptedData = this.getString(syncData = (Map)item, "data")) == null) continue;
            log.info("\u3010\u8d26\u53f7{}\u3011\u52a0\u5bc6\u6d88\u606f[{}]: {}", new Object[]{accountId, i, encryptedData});
            String decryptedData = MessageDecryptUtils.decrypt(encryptedData);
            if (decryptedData != null) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u89e3\u5bc6\u6d88\u606f[{}]: {}", new Object[]{accountId, i, decryptedData});
                decryptedMessages.add(decryptedData);
                if (this.webSocketConfig.isPrintRawMessage()) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\ud83d\udcdd \u89e3\u5bc6\u540e\u7684\u539f\u59cb\u6d88\u606f[{}]:\n{}", new Object[]{accountId, i, this.formatJson(decryptedData)});
                }
                this.parseAndPublishEvent(accountId, decryptedData, lwp);
                continue;
            }
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6d88\u606f\u89e3\u5bc6\u5931\u8d25[{}]", (Object)accountId, (Object)i);
        }
        return decryptedMessages;
    }

    @Override
    protected void postHandle(String accountId, Object result, Map<String, Object> messageData) {
    }

    private void parseAndPublishEvent(String accountId, String decryptedData, String lwp) {
        try {
            Map data = (Map)this.objectMapper.readValue(decryptedData, Map.class);
            Object typeObj = data.get("2");
            if (typeObj != null && "2".equals(typeObj.toString())) {
                return;
            }
            Object field1 = data.get("1");
            if (!(field1 instanceof Map)) {
                return;
            }
            Map messageInfo = (Map)field1;
            XianyuChatMessage message = new XianyuChatMessage();
            Long accountIdLong = Long.parseLong(accountId);
            message.setXianyuAccountId(accountIdLong);
            message.setLwp(lwp);
            String pnmId = this.extractString(messageInfo, "3");
            if (pnmId == null || pnmId.isEmpty()) {
                return;
            }
            message.setPnmId(pnmId);
            message.setSId(this.extractString(messageInfo, "2"));
            message.setMessageTime(this.extractLong(messageInfo, "5"));
            Object field6 = messageInfo.get("6");
            if (field6 instanceof Map) {
                Map field6Map = (Map)field6;
                Object field63 = field6Map.get("3");
                if (field63 instanceof Map) {
                    Map field63Map = (Map)field63;
                    String field635 = this.extractString(field63Map, "5");
                    if (field635 != null) {
                        try {
                            Map contentMap = (Map)this.objectMapper.readValue(field635, Map.class);
                            Integer contentType = this.extractInteger(contentMap, "contentType");
                            message.setContentType(contentType);
                            log.info("\u3010\u8d26\u53f7{}\u3011\u63d0\u53d6contentType: contentType={}, field635={}", new Object[]{accountId, contentType, field635.length() > 200 ? field635.substring(0, 200) + "..." : field635});
                        }
                        catch (Exception e) {
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790contentType\u5931\u8d25: field635={}, error={}", new Object[]{accountId, field635.length() > 100 ? field635.substring(0, 100) + "..." : field635, e.getMessage()});
                        }
                    } else {
                        log.debug("\u3010\u8d26\u53f7{}\u3011\u5b57\u6bb51.6.3.5\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u63d0\u53d6contentType", (Object)accountId);
                    }
                } else {
                    log.debug("\u3010\u8d26\u53f7{}\u3011\u5b57\u6bb51.6.3\u4e0d\u5b58\u5728\u6216\u4e0d\u662fMap\u7c7b\u578b", (Object)accountId);
                }
            } else {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u5b57\u6bb51.6\u4e0d\u5b58\u5728\u6216\u4e0d\u662fMap\u7c7b\u578b", (Object)accountId);
            }
            Object field10 = messageInfo.get("10");
            if (field10 instanceof Map) {
                Map field10Map = (Map)field10;
                message.setMsgContent(this.extractString(field10Map, "reminderContent"));
                String reminderTitle = this.extractString(field10Map, "reminderTitle");
                String reminderContent = this.extractString(field10Map, "reminderContent");
                String senderUserName = reminderTitle;
                if (reminderContent != null && !reminderContent.isEmpty()) {
                    int nameEnd = reminderContent.indexOf(" \u5411\u4f60\u53d1\u9001\u4e86\u4e00\u6761\u65b0\u6d88\u606f");
                    if (nameEnd > 0) {
                        senderUserName = reminderContent.substring(0, nameEnd);
                    } else {
                        nameEnd = reminderContent.indexOf(" \uff1a");
                        if (nameEnd > 0 && nameEnd < 20) {
                            senderUserName = reminderContent.substring(0, nameEnd);
                        }
                    }
                }
                message.setSenderUserName(senderUserName);
                message.setSenderUserId(this.extractString(field10Map, "senderUserId"));
                String reminderUrl = this.extractString(field10Map, "reminderUrl");
                message.setReminderUrl(reminderUrl);
                if (reminderUrl != null) {
                    String goodsId = this.extractItemIdFromUrl(reminderUrl);
                    message.setXyGoodsId(goodsId);
                }
                message.setSenderAppV(this.extractString(field10Map, "_appVersion"));
                message.setSenderOsType(this.extractString(field10Map, "_platform"));
            }
            message.setCompleteMsg(decryptedData);
            this.publishChatMessageReceivedEvent(message);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790\u6d88\u606f\u5f02\u5e38: lwp={}, error={}", new Object[]{accountId, lwp, e.getMessage(), e});
        }
    }

    private void publishChatMessageReceivedEvent(XianyuChatMessage message) {
        try {
            ChatMessageData messageData = new ChatMessageData();
            BeanUtils.copyProperties((Object)message, (Object)messageData);
            this.populateTradeSignals(messageData, message.getCompleteMsg());
            String orderId = messageData.getOrderId();
            log.info("\u3010\u8d26\u53f7{}\u3011\u51c6\u5907\u53d1\u5e03ChatMessageReceivedEvent\u4e8b\u4ef6\uff0c\u5b8c\u6574\u6d88\u606f\u5bf9\u8c61: \n  pnmId={}\n  sId={}\n  lwp={}\n  contentType={}\n  msgContent={}\n  cardTitle={}\n  systemMessage={}\n  orderRole={}\n  xyGoodsId={}\n  reminderUrl={}\n  senderUserId={}\n  senderUserName={}\n  senderAppV={}\n  senderOsType={}\n  messageTime={}\n  orderId={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), message.getSId(), message.getLwp(), message.getContentType(), message.getMsgContent(), messageData.getCardTitle(), messageData.getSystemMessage(), messageData.getOrderRole(), message.getXyGoodsId(), message.getReminderUrl(), message.getSenderUserId(), message.getSenderUserName(), message.getSenderAppV(), message.getSenderOsType(), message.getMessageTime(), orderId});
            ChatMessageReceivedEvent event = new ChatMessageReceivedEvent(this, messageData);
            this.eventPublisher.publishEvent((ApplicationEvent)event);
            log.info("\u3010\u8d26\u53f7{}\u3011ChatMessageReceivedEvent\u4e8b\u4ef6\u5df2\u53d1\u5e03: pnmId={}, orderId={}, cardTitle={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), orderId, messageData.getCardTitle()});
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u53d1\u5e03\u6d88\u606f\u63a5\u6536\u4e8b\u4ef6\u5931\u8d25: pnmId={}", new Object[]{message.getXianyuAccountId(), message.getPnmId(), e});
        }
    }

    void populateTradeSignals(ChatMessageData messageData, String completeMsg) {
        String orderId = this.extractOrderIdFromMessage(completeMsg);
        messageData.setOrderId(orderId);
        if (completeMsg == null || completeMsg.isEmpty()) {
            return;
        }
        try {
            boolean isSystem;
            String jsonStr;
            Map level3;
            Object level5Obj;
            Map level6;
            Object level3Obj;
            Object level6Obj;
            Map data = (Map)this.objectMapper.readValue(completeMsg, Map.class);
            Object level1Obj = data.get("1");
            if (!(level1Obj instanceof Map)) {
                return;
            }
            Map level1 = (Map)level1Obj;
            String direction = this.extractStringObj(level1.get("7"));
            boolean hasSystemBizTag = false;
            String orderRole = null;
            Object level10Obj = level1.get("10");
            if (level10Obj instanceof Map) {
                String peerUserId;
                String reminderUrl;
                String orderIdFromReminder;
                String extJson;
                String orderIdFromExt;
                Map level10 = (Map)level10Obj;
                String bizTag = this.extractStringObj(level10.get("bizTag"));
                if (bizTag != null && !bizTag.isBlank()) {
                    String roleFromBiz;
                    if (bizTag.contains("SECURITY") || bizTag.contains("taskName") || bizTag.contains("taskId")) {
                        hasSystemBizTag = true;
                    }
                    if ((roleFromBiz = this.detectOrderRole(bizTag)) != null) {
                        orderRole = roleFromBiz;
                    }
                }
                if (messageData.getOrderId() == null && (orderIdFromExt = this.extractOrderIdFromExtJson(extJson = this.extractStringObj(level10.get("extJson")))) != null) {
                    messageData.setOrderId(orderIdFromExt);
                }
                if (messageData.getOrderId() == null && (orderIdFromReminder = this.extractOrderIdFromUrl(reminderUrl = this.extractStringObj(level10.get("reminderUrl")))) != null) {
                    messageData.setOrderId(orderIdFromReminder);
                }
                if ((messageData.getSenderUserId() == null || messageData.getSenderUserId().isBlank()) && (peerUserId = this.extractQueryParam(reminderUrl = this.extractStringObj(level10.get("reminderUrl")), "peerUserId")) != null && !peerUserId.isBlank()) {
                    messageData.setSenderUserId(peerUserId);
                }
            }
            if ((level6Obj = level1.get("6")) instanceof Map && (level3Obj = (level6 = (Map)level6Obj).get("3")) instanceof Map && (level5Obj = (level3 = (Map)level3Obj).get("5")) instanceof String && !(jsonStr = (String)level5Obj).isBlank()) {
                try {
                    String roleFromContent;
                    Map contentMap = (Map)this.objectMapper.readValue(jsonStr, Map.class);
                    String cardTitle = this.extractCardTitle(contentMap);
                    if (cardTitle != null && !cardTitle.isBlank()) {
                        messageData.setCardTitle(cardTitle.trim());
                    }
                    if ((roleFromContent = this.extractOrderRoleFromCard(contentMap)) != null) {
                        orderRole = roleFromContent;
                    }
                }
                catch (Exception e) {
                    log.debug("\u89e3\u67901.6.3.5\u5361\u7247\u4fe1\u53f7\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
            boolean bl = isSystem = "1".equals(direction) || hasSystemBizTag || Integer.valueOf(26).equals(messageData.getContentType()) || Integer.valueOf(32).equals(messageData.getContentType()) || Integer.valueOf(6).equals(messageData.getContentType());
            if ("2".equals(direction) && !hasSystemBizTag) {
                isSystem = false;
            }
            messageData.setSystemMessage(isSystem);
            messageData.setOrderRole(orderRole);
        }
        catch (Exception e) {
            log.debug("\u63d0\u53d6\u4ea4\u6613\u4fe1\u53f7\u5931\u8d25: {}", (Object)e.getMessage());
        }
    }

    private String extractOrderIdFromMessage(String completeMsg) {
        try {
            if (completeMsg == null || completeMsg.isEmpty()) {
                log.debug("\ud83d\udccb \u63d0\u53d6\u8ba2\u5355ID: \u6d88\u606f\u4e3a\u7a7a");
                return null;
            }
            Map data = (Map)this.objectMapper.readValue(completeMsg, Map.class);
            Object level1 = data.get("1");
            if (level1 instanceof Map) {
                Object level6 = ((Map)level1).get("6");
                if (level6 instanceof Map) {
                    Object level3 = ((Map)level6).get("3");
                    if (level3 instanceof Map) {
                        Object level5 = ((Map)level3).get("5");
                        if (level5 instanceof String) {
                            String jsonStr = (String)level5;
                            log.debug("\ud83d\udccb \u63d0\u53d6\u8ba2\u5355ID: \u627e\u5230\u5b57\u6bb51.6.3.5={}", jsonStr.length() > 200 ? jsonStr.substring(0, 200) + "..." : jsonStr);
                            try {
                                Map contentMap = (Map)this.objectMapper.readValue(jsonStr, Map.class);
                                String orderId = this.extractOrderIdFromDxCard(contentMap);
                                if (orderId != null) {
                                    return orderId;
                                }
                                orderId = this.extractOrderIdFromDynamicOperation(contentMap);
                                if (orderId != null) {
                                    return orderId;
                                }
                            }
                            catch (Exception e) {
                                log.warn("\u26a0\ufe0f \u89e3\u6790\u5b57\u6bb51.6.3.5\u7684JSON\u5931\u8d25", (Throwable)e);
                            }
                        } else {
                            log.debug("\u26a0\ufe0f \u5b57\u6bb51.6.3.5\u4e0d\u662f\u5b57\u7b26\u4e32\u7c7b\u578b");
                        }
                    } else {
                        log.debug("\u26a0\ufe0f \u5b57\u6bb51.6.3\u4e0d\u5b58\u5728\u6216\u4e0d\u662fMap\u7c7b\u578b");
                    }
                } else {
                    log.debug("\u26a0\ufe0f \u5b57\u6bb51.6\u4e0d\u5b58\u5728\u6216\u4e0d\u662fMap\u7c7b\u578b");
                }
            } else {
                log.debug("\u26a0\ufe0f \u5b57\u6bb51\u4e0d\u5b58\u5728\u6216\u4e0d\u662fMap\u7c7b\u578b");
            }
            return null;
        }
        catch (Exception e) {
            log.error("\u274c \u63d0\u53d6\u8ba2\u5355ID\u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    private String extractOrderIdFromDxCard(Map<String, Object> contentMap) {
        return this.extractOrderIdFromDxCardNode(contentMap.get("dxCard"));
    }

    private String extractOrderIdFromDynamicOperation(Map<String, Object> contentMap) {
        try {
            Map dynamicMap;
            Object changeContent;
            Object dynamicOp = contentMap.get("dynamicOperation");
            if (dynamicOp instanceof Map && (changeContent = (dynamicMap = (Map)dynamicOp).get("changeContent")) instanceof Map) {
                Map changeMap = (Map)changeContent;
                return this.extractOrderIdFromDxCardNode(changeMap.get("dxCard"));
            }
        }
        catch (Exception e) {
            log.debug("\u4ecedynamicOperation\u63d0\u53d6\u8ba2\u5355ID\u5931\u8d25: {}", (Object)e.getMessage());
        }
        return null;
    }

    private String extractOrderIdFromDxCardNode(Object dxCard) {
        try {
            String orderId;
            Map buttonMap;
            String targetUrl;
            Map exContentMap;
            Object button;
            if (!(dxCard instanceof Map)) {
                return null;
            }
            Map dxCardMap = (Map)dxCard;
            Object item = dxCardMap.get("item");
            if (!(item instanceof Map)) {
                return null;
            }
            Map itemMap = (Map)item;
            Object main = itemMap.get("main");
            if (!(main instanceof Map)) {
                return null;
            }
            Map mainMap = (Map)main;
            Object exContent = mainMap.get("exContent");
            if (exContent instanceof Map && (button = (exContentMap = (Map)exContent).get("button")) instanceof Map && (targetUrl = this.extractStringObj((buttonMap = (Map)button).get("targetUrl"))) != null && (orderId = this.extractOrderIdFromUrl(targetUrl)) != null) {
                return orderId;
            }
            String mainTargetUrl = this.extractStringObj(mainMap.get("targetUrl"));
            if (mainTargetUrl != null) {
                return this.extractOrderIdFromUrl(mainTargetUrl);
            }
        }
        catch (Exception e) {
            log.debug("\u4ecedxCard\u8282\u70b9\u63d0\u53d6\u8ba2\u5355ID\u5931\u8d25: {}", (Object)e.getMessage());
        }
        return null;
    }

    private String extractCardTitle(Map<String, Object> contentMap) {
        Map dynamicMap;
        Object changeContent;
        String title = this.extractTitleFromDxCardNode(contentMap.get("dxCard"));
        if (title != null && !title.isBlank()) {
            return title;
        }
        Object dynamicOp = contentMap.get("dynamicOperation");
        if (dynamicOp instanceof Map && (changeContent = (dynamicMap = (Map)dynamicOp).get("changeContent")) instanceof Map) {
            Map changeMap = (Map)changeContent;
            return this.extractTitleFromDxCardNode(changeMap.get("dxCard"));
        }
        return null;
    }

    private String extractTitleFromDxCardNode(Object dxCard) {
        if (!(dxCard instanceof Map)) {
            return null;
        }
        Map dxCardMap = (Map)dxCard;
        Object item = dxCardMap.get("item");
        if (!(item instanceof Map)) {
            return null;
        }
        Map itemMap = (Map)item;
        Object main = itemMap.get("main");
        if (!(main instanceof Map)) {
            return null;
        }
        Map mainMap = (Map)main;
        Object exContent = mainMap.get("exContent");
        if (!(exContent instanceof Map)) {
            return null;
        }
        Map exContentMap = (Map)exContent;
        return this.extractStringObj(exContentMap.get("title"));
    }

    private String extractOrderRoleFromCard(Map<String, Object> contentMap) {
        Map dynamicMap;
        Object changeContent;
        String role = this.extractRoleFromDxCardNode(contentMap.get("dxCard"));
        if (role != null) {
            return role;
        }
        Object dynamicOp = contentMap.get("dynamicOperation");
        if (dynamicOp instanceof Map && (changeContent = (dynamicMap = (Map)dynamicOp).get("changeContent")) instanceof Map) {
            Map changeMap = (Map)changeContent;
            return this.extractRoleFromDxCardNode(changeMap.get("dxCard"));
        }
        return null;
    }

    private String extractRoleFromDxCardNode(Object dxCard) {
        Map exContentMap;
        Object button;
        if (!(dxCard instanceof Map)) {
            return null;
        }
        Map dxCardMap = (Map)dxCard;
        Object item = dxCardMap.get("item");
        if (!(item instanceof Map)) {
            return null;
        }
        Map itemMap = (Map)item;
        Object main = itemMap.get("main");
        if (!(main instanceof Map)) {
            return null;
        }
        Map mainMap = (Map)main;
        String mainTargetUrl = this.extractStringObj(mainMap.get("targetUrl"));
        String role = this.detectOrderRole(mainTargetUrl);
        if (role != null) {
            return role;
        }
        Object exContent = mainMap.get("exContent");
        if (exContent instanceof Map && (button = (exContentMap = (Map)exContent).get("button")) instanceof Map) {
            Map buttonMap = (Map)button;
            String buttonUrl = this.extractStringObj(buttonMap.get("targetUrl"));
            return this.detectOrderRole(buttonUrl);
        }
        return null;
    }

    private String detectOrderRole(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String lower = raw.toLowerCase();
        if (lower.contains("role=buyer") || lower.contains("orderrole=buyer") || lower.contains("buyer_order") || lower.contains("\"role\":\"buyer\"")) {
            return "buyer";
        }
        if (lower.contains("role=seller") || lower.contains("orderrole=seller") || lower.contains("seller_order") || lower.contains("\"role\":\"seller\"")) {
            return "seller";
        }
        return null;
    }

    private String extractOrderIdFromExtJson(String extJson) {
        if (extJson == null || extJson.isBlank()) {
            return null;
        }
        try {
            String[] parts;
            Map extMap = (Map)this.objectMapper.readValue(extJson, Map.class);
            String updateKey = this.extractStringObj(extMap.get("updateKey"));
            if (updateKey != null && !updateKey.isBlank() && (parts = updateKey.split(":")).length >= 2) {
                if (parts[1].matches("\\d{10,}")) {
                    return parts[1];
                }
                if (parts[0].matches("\\d{10,}")) {
                    return parts[0];
                }
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return null;
    }

    private String extractQueryParam(String url, String key) {
        if (url == null || url.isEmpty() || key == null) {
            return null;
        }
        String token = key + "=";
        int idx = url.indexOf(token);
        if (idx == -1) {
            return null;
        }
        int start = idx + token.length();
        int end = url.indexOf(38, start);
        return end == -1 ? url.substring(start) : url.substring(start, end);
    }

    private String extractStringObj(Object value) {
        return value != null ? value.toString() : null;
    }

    private String extractOrderIdFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        try {
            int orderIdIndex = url.indexOf("orderId=");
            if (orderIdIndex != -1) {
                int startIndex = orderIdIndex + 8;
                int endIndex = url.indexOf("&", startIndex);
                String orderId = endIndex == -1 ? url.substring(startIndex) : url.substring(startIndex, endIndex);
                log.info("\u2705 \u6210\u529f\u63d0\u53d6\u8ba2\u5355ID: orderId={}", (Object)orderId);
                return orderId;
            }
            int idIndex = url.indexOf("id=");
            if (idIndex != -1) {
                int startIndex = idIndex + 3;
                int endIndex = url.indexOf("&", startIndex);
                String orderId = endIndex == -1 ? url.substring(startIndex) : url.substring(startIndex, endIndex);
                log.info("\u2705 \u6210\u529f\u63d0\u53d6\u8ba2\u5355ID: id={}", (Object)orderId);
                return orderId;
            }
            log.warn("\u26a0\ufe0f URL\u4e2d\u672a\u627e\u5230orderId\u6216id\u53c2\u6570: {}", (Object)url);
            return null;
        }
        catch (Exception e) {
            log.error("\u274c \u4eceURL\u63d0\u53d6\u8ba2\u5355ID\u5931\u8d25: {}", (Object)url, (Object)e);
            return null;
        }
    }

    private String formatJson(String json) {
        try {
            Object obj = this.objectMapper.readValue(json, Object.class);
            return this.objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        }
        catch (Exception e) {
            return json;
        }
    }

    private String extractItemIdFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        try {
            int itemIdIndex = url.indexOf("itemId=");
            if (itemIdIndex == -1) {
                return null;
            }
            int startIndex = itemIdIndex + 7;
            int endIndex = url.indexOf("&", startIndex);
            if (endIndex == -1) {
                return url.substring(startIndex);
            }
            return url.substring(startIndex, endIndex);
        }
        catch (Exception e) {
            return null;
        }
    }

    private String extractString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    private Integer extractInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number)value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        }
        catch (Exception e) {
            return null;
        }
    }

    private Long extractLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number)value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        }
        catch (Exception e) {
            return null;
        }
    }

    public static class SyncMessageParams {
        private List<Object> dataList;
        private int messageCount;

        @Generated
        public SyncMessageParams() {
        }

        @Generated
        public List<Object> getDataList() {
            return this.dataList;
        }

        @Generated
        public int getMessageCount() {
            return this.messageCount;
        }

        @Generated
        public void setDataList(List<Object> dataList) {
            this.dataList = dataList;
        }

        @Generated
        public void setMessageCount(int messageCount) {
            this.messageCount = messageCount;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof SyncMessageParams)) {
                return false;
            }
            SyncMessageParams other = (SyncMessageParams)o;
            if (!other.canEqual(this)) {
                return false;
            }
            if (this.getMessageCount() != other.getMessageCount()) {
                return false;
            }
            List<Object> this$dataList = this.getDataList();
            List<Object> other$dataList = other.getDataList();
            return !(this$dataList == null ? other$dataList != null : !((Object)this$dataList).equals(other$dataList));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof SyncMessageParams;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            result = result * 59 + this.getMessageCount();
            List<Object> $dataList = this.getDataList();
            result = result * 59 + ($dataList == null ? 43 : ((Object)$dataList).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "SyncMessageHandler.SyncMessageParams(dataList=" + String.valueOf(this.getDataList()) + ", messageCount=" + this.getMessageCount() + ")";
        }
    }
}

