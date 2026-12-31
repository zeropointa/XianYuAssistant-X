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
package com.feijimiao.xianyuassistant.service.reply;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReplyConfigProvider {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ReplyConfigProvider.class);
    private static final int DEFAULT_DELAY_SECONDS = 15;
    private static final int DEFAULT_INTERVENTION_MINUTES = 10;
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;

    public int getDelaySeconds(Long accountId, String xyGoodsId) {
        try {
            if (accountId == null || xyGoodsId == null) {
                return 15;
            }
            XianyuGoodsAutoDeliveryConfig config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
            if (config != null && config.getRagDelaySeconds() != null && config.getRagDelaySeconds() > 0) {
                return config.getRagDelaySeconds();
            }
        }
        catch (Exception e) {
            log.warn("\u83b7\u53d6\u5ef6\u65f6\u914d\u7f6e\u5931\u8d25: {}", (Object)e.getMessage());
        }
        return 15;
    }

    public boolean isHumanInterventionEnabled(Long accountId, String xyGoodsId) {
        try {
            if (accountId == null || xyGoodsId == null) {
                return false;
            }
            XianyuGoodsConfig config = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            return config != null && config.getHumanInterventionOn() != null && config.getHumanInterventionOn() == 1;
        }
        catch (Exception e) {
            log.warn("\u68c0\u67e5\u4eba\u5de5\u5e72\u9884\u5f00\u5173\u5931\u8d25: {}", (Object)e.getMessage());
            return false;
        }
    }

    public int getInterventionMinutes(Long accountId, String xyGoodsId) {
        try {
            if (accountId == null || xyGoodsId == null) {
                return 10;
            }
            XianyuGoodsConfig config = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            if (config != null && config.getHumanInterventionMinutes() != null && config.getHumanInterventionMinutes() > 0) {
                return config.getHumanInterventionMinutes();
            }
        }
        catch (Exception e) {
            log.warn("\u83b7\u53d6\u4eba\u5de5\u5e72\u9884\u5206\u949f\u6570\u5931\u8d25: {}", (Object)e.getMessage());
        }
        return 10;
    }
}

