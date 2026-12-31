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

import com.feijimiao.xianyuassistant.entity.XianyuKamiItem;
import com.feijimiao.xianyuassistant.entity.XianyuKamiUsageRecord;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiUsageRecordMapper;
import com.feijimiao.xianyuassistant.service.KamiConfigService;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryContentStrategy;
import com.feijimiao.xianyuassistant.service.delivery.DeliveryContext;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KamiDeliveryStrategy
implements DeliveryContentStrategy {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KamiDeliveryStrategy.class);
    @Autowired
    private KamiConfigService kamiConfigService;
    @Autowired
    private XianyuKamiUsageRecordMapper kamiUsageRecordMapper;

    @Override
    public boolean supports(int deliveryMode) {
        return deliveryMode == 2;
    }

    @Override
    public String resolve(DeliveryContext context) {
        String content = this.acquireKamiContent(context.getDeliveryConfig().getKamiConfigIds(), context.getDeliveryConfig().getKamiDeliveryTemplate(), context.getOrderId(), context.getAccountId(), context.getXyGoodsId(), context.getSId(), context.getBuyerUserName());
        if (content == null) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u5361\u5bc6\u53d1\u8d27\u6a21\u5f0f\u4e0b\u65e0\u53ef\u7528\u5361\u5bc6: xyGoodsId={}, kamiConfigIds={}", new Object[]{context.getAccountId(), context.getXyGoodsId(), context.getDeliveryConfig().getKamiConfigIds()});
            return null;
        }
        log.info("\u3010\u8d26\u53f7{}\u3011\u5361\u5bc6\u53d1\u8d27\u6a21\u5f0f: content\u957f\u5ea6={}", (Object)context.getAccountId(), (Object)content.length());
        return content;
    }

    private String acquireKamiContent(String kamiConfigIds, String kamiDeliveryTemplate, String orderId, Long accountId, String xyGoodsId, String sId, String buyerUserName) {
        String[] configIdArr;
        if (kamiConfigIds == null || kamiConfigIds.trim().isEmpty()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u5361\u5bc6\u53d1\u8d27\u672a\u7ed1\u5b9a\u5361\u5bc6\u914d\u7f6e: xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
            return null;
        }
        String cid = sId != null ? sId.replace("@goofish", "") : null;
        for (String configIdStr : configIdArr = kamiConfigIds.split(",")) {
            try {
                Long configId = Long.parseLong(configIdStr.trim());
                XianyuKamiItem kamiItem = this.kamiConfigService.acquireKami(configId, orderId);
                if (kamiItem == null) continue;
                try {
                    XianyuKamiUsageRecord usageRecord = new XianyuKamiUsageRecord();
                    usageRecord.setKamiConfigId(configId);
                    usageRecord.setKamiItemId(kamiItem.getId());
                    usageRecord.setXianyuAccountId(accountId);
                    usageRecord.setXyGoodsId(xyGoodsId);
                    usageRecord.setOrderId(orderId);
                    usageRecord.setKamiContent(kamiItem.getKamiContent());
                    usageRecord.setBuyerUserId(cid);
                    usageRecord.setBuyerUserName(buyerUserName);
                    this.kamiUsageRecordMapper.insert(usageRecord);
                    log.info("\u3010\u8d26\u53f7{}\u3011\u5361\u5bc6\u6263\u51cf\u6210\u529f: configId={}, itemId={}, orderId={}", new Object[]{accountId, configId, kamiItem.getId(), orderId});
                }
                catch (Exception e) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u5361\u5bc6\u4f7f\u7528\u8bb0\u5f55\u5199\u5165\u5931\u8d25(\u4e0d\u5f71\u54cd\u53d1\u8d27): configId={}, itemId={}, orderId={}", new Object[]{accountId, configId, kamiItem.getId(), orderId, e});
                }
                String kamiContent = kamiItem.getKamiContent();
                if (kamiDeliveryTemplate != null && !kamiDeliveryTemplate.trim().isEmpty()) {
                    kamiContent = kamiDeliveryTemplate.replace("{kmKey}", kamiContent);
                }
                return kamiContent;
            }
            catch (NumberFormatException e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u5361\u5bc6\u914d\u7f6eID\u683c\u5f0f\u9519\u8bef: {}", (Object)accountId, (Object)configIdStr);
            }
        }
        return null;
    }
}

