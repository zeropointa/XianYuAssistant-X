/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.backup.handler;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.backup.DataBackupHandler;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AutoDeliveryBackupHandler
implements DataBackupHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoDeliveryBackupHandler.class);
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;

    @Override
    public String getModuleKey() {
        return "autoDelivery";
    }

    @Override
    public String getModuleName() {
        return "\u81ea\u52a8\u53d1\u8d27";
    }

    @Override
    public Map<String, Object> exportData() {
        List configs = this.autoDeliveryConfigMapper.selectList(null);
        ArrayList result = new ArrayList();
        for (XianyuGoodsAutoDeliveryConfig config : configs) {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(config.getXianyuAccountId());
            if (account == null) continue;
            LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("unb", account.getUnb());
            map.put("xyGoodsId", config.getXyGoodsId());
            map.put("skuId", config.getSkuId());
            map.put("skuName", config.getSkuName());
            map.put("deliveryMode", config.getDeliveryMode());
            map.put("autoDeliveryContent", config.getAutoDeliveryContent());
            map.put("kamiConfigIds", config.getKamiConfigIds());
            map.put("kamiDeliveryTemplate", config.getKamiDeliveryTemplate());
            map.put("autoDeliveryImageUrl", config.getAutoDeliveryImageUrl());
            map.put("autoConfirmShipment", config.getAutoConfirmShipment());
            result.add(map);
        }
        LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("autoDeliveryConfigs", result);
        return data;
    }

    @Override
    public void importData(Map<String, Object> data, Map<String, Object> context) {
        if (data == null) {
            return;
        }
        Map unbToAccountId = context.get("unbToAccountId") != null ? (Map)context.get("unbToAccountId") : Collections.emptyMap();
        List configMaps = (List)data.get("autoDeliveryConfigs");
        if (configMaps == null) {
            return;
        }
        int skippedCount = 0;
        for (Map map : configMaps) {
            try {
                String unb = (String)map.get("unb");
                String xyGoodsId = (String)map.get("xyGoodsId");
                if (unb == null || xyGoodsId == null) continue;
                Long accountId = (Long)unbToAccountId.get(unb);
                if (accountId == null) {
                    log.warn("[AutoDeliveryBackup] \u8df3\u8fc7: \u627e\u4e0d\u5230\u8d26\u53f7, unb={}, xyGoodsId={}", (Object)unb, (Object)xyGoodsId);
                    ++skippedCount;
                    continue;
                }
                String skuId = (String)map.get("skuId");
                LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                ((LambdaQueryWrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)wrapper.eq(XianyuGoodsAutoDeliveryConfig::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsAutoDeliveryConfig::getXyGoodsId, (Object)xyGoodsId)).eq(skuId == null, XianyuGoodsAutoDeliveryConfig::getSkuId, null)).eq(skuId != null, XianyuGoodsAutoDeliveryConfig::getSkuId, (Object)skuId);
                XianyuGoodsAutoDeliveryConfig existing = (XianyuGoodsAutoDeliveryConfig)this.autoDeliveryConfigMapper.selectOne((Wrapper)wrapper);
                XianyuGoodsAutoDeliveryConfig config = new XianyuGoodsAutoDeliveryConfig();
                config.setXianyuAccountId(accountId);
                config.setXyGoodsId(xyGoodsId);
                config.setSkuId(skuId);
                config.setSkuName((String)map.get("skuName"));
                config.setDeliveryMode(map.get("deliveryMode") != null ? Integer.valueOf(((Number)map.get("deliveryMode")).intValue()) : null);
                config.setAutoDeliveryContent((String)map.get("autoDeliveryContent"));
                config.setKamiConfigIds((String)map.get("kamiConfigIds"));
                config.setKamiDeliveryTemplate((String)map.get("kamiDeliveryTemplate"));
                config.setAutoDeliveryImageUrl((String)map.get("autoDeliveryImageUrl"));
                config.setAutoConfirmShipment(map.get("autoConfirmShipment") != null ? Integer.valueOf(((Number)map.get("autoConfirmShipment")).intValue()) : null);
                if (existing == null) {
                    this.autoDeliveryConfigMapper.insert(config);
                    continue;
                }
                config.setId(existing.getId());
                this.autoDeliveryConfigMapper.updateById(config);
            }
            catch (Exception e) {
                log.warn("[AutoDeliveryBackup] \u5bfc\u5165\u5355\u6761\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: {}", (Object)e.getMessage());
            }
        }
        if (skippedCount > 0) {
            log.warn("[AutoDeliveryBackup] \u5171\u8df3\u8fc7 {} \u6761\u6570\u636e\uff08\u8d26\u53f7\u4e0d\u5b58\u5728\uff09", (Object)skippedCount);
        }
    }
}

