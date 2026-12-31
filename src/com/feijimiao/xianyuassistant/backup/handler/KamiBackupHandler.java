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
import com.feijimiao.xianyuassistant.entity.XianyuKamiConfig;
import com.feijimiao.xianyuassistant.entity.XianyuKamiItem;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiItemMapper;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KamiBackupHandler
implements DataBackupHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KamiBackupHandler.class);
    @Autowired
    private XianyuKamiConfigMapper kamiConfigMapper;
    @Autowired
    private XianyuKamiItemMapper kamiItemMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;

    @Override
    public String getModuleKey() {
        return "kami";
    }

    @Override
    public String getModuleName() {
        return "\u5361\u5bc6\u4ed3\u5e93";
    }

    @Override
    public Map<String, Object> exportData() {
        List kamiConfigs = this.kamiConfigMapper.selectList(null);
        ArrayList configList = new ArrayList();
        HashMap<Long, String> configIdToUnb = new HashMap<Long, String>();
        for (Object config : kamiConfigs) {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(((XianyuKamiConfig)config).getXianyuAccountId());
            if (account == null) continue;
            LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("unb", account.getUnb());
            map.put("aliasName", ((XianyuKamiConfig)config).getAliasName());
            map.put("alertEnabled", ((XianyuKamiConfig)config).getAlertEnabled());
            map.put("alertThresholdType", ((XianyuKamiConfig)config).getAlertThresholdType());
            map.put("alertThresholdValue", ((XianyuKamiConfig)config).getAlertThresholdValue());
            map.put("alertEmail", ((XianyuKamiConfig)config).getAlertEmail());
            configList.add(map);
            configIdToUnb.put(((XianyuKamiConfig)config).getId(), account.getUnb());
        }
        ArrayList itemList = new ArrayList();
        for (XianyuKamiConfig config : kamiConfigs) {
            List<XianyuKamiItem> items = this.kamiItemMapper.findByConfigIdAndStatus(config.getId(), 0);
            String unb = (String)configIdToUnb.get(config.getId());
            if (unb == null) continue;
            for (XianyuKamiItem item : items) {
                LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
                map.put("unb", unb);
                map.put("aliasName", config.getAliasName());
                map.put("kamiContent", item.getKamiContent());
                itemList.add(map);
            }
        }
        LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("kamiConfigs", configList);
        data.put("kamiItems", itemList);
        return data;
    }

    @Override
    public void importData(Map<String, Object> data, Map<String, Object> context) {
        List itemMaps;
        if (data == null) {
            return;
        }
        Map unbToAccountId = context.get("unbToAccountId") != null ? (Map)context.get("unbToAccountId") : Collections.emptyMap();
        HashMap<CallSite, Long> configKeyToId = new HashMap<CallSite, Long>();
        List configMaps = (List)data.get("kamiConfigs");
        if (configMaps != null) {
            int skippedCount = 0;
            for (Map map : configMaps) {
                try {
                    String unb = (String)map.get("unb");
                    String aliasName = (String)map.get("aliasName");
                    if (unb == null || aliasName == null) continue;
                    Long accountId = (Long)unbToAccountId.get(unb);
                    if (accountId == null) {
                        log.warn("[KamiBackup] \u8df3\u8fc7\u914d\u7f6e: \u627e\u4e0d\u5230\u8d26\u53f7, unb={}, aliasName={}", (Object)unb, (Object)aliasName);
                        ++skippedCount;
                        continue;
                    }
                    LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                    ((LambdaQueryWrapper)wrapper.eq(XianyuKamiConfig::getXianyuAccountId, (Object)accountId)).eq(XianyuKamiConfig::getAliasName, (Object)aliasName);
                    XianyuKamiConfig existing = (XianyuKamiConfig)this.kamiConfigMapper.selectOne((Wrapper)wrapper);
                    XianyuKamiConfig config = new XianyuKamiConfig();
                    config.setXianyuAccountId(accountId);
                    config.setAliasName(aliasName);
                    config.setAlertEnabled(map.get("alertEnabled") != null ? Integer.valueOf(((Number)map.get("alertEnabled")).intValue()) : null);
                    config.setAlertThresholdType(map.get("alertThresholdType") != null ? Integer.valueOf(((Number)map.get("alertThresholdType")).intValue()) : null);
                    config.setAlertThresholdValue(map.get("alertThresholdValue") != null ? Integer.valueOf(((Number)map.get("alertThresholdValue")).intValue()) : null);
                    config.setAlertEmail((String)map.get("alertEmail"));
                    if (existing == null) {
                        config.setTotalCount(0);
                        config.setUsedCount(0);
                        this.kamiConfigMapper.insert(config);
                    } else {
                        config.setId(existing.getId());
                        config.setTotalCount(existing.getTotalCount());
                        config.setUsedCount(existing.getUsedCount());
                        this.kamiConfigMapper.updateById(config);
                    }
                    configKeyToId.put((CallSite)((Object)(unb + ":" + aliasName)), config.getId());
                }
                catch (Exception e) {
                    log.warn("[KamiBackup] \u5bfc\u5165\u5355\u6761\u5361\u5bc6\u914d\u7f6e\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
            if (skippedCount > 0) {
                log.warn("[KamiBackup] \u5171\u8df3\u8fc7 {} \u6761\u914d\u7f6e\u6570\u636e\uff08\u8d26\u53f7\u4e0d\u5b58\u5728\uff09", (Object)skippedCount);
            }
        }
        if ((itemMaps = (List)data.get("kamiItems")) != null) {
            int skippedCount = 0;
            for (Map map : itemMaps) {
                try {
                    String unb = (String)map.get("unb");
                    String aliasName = (String)map.get("aliasName");
                    String kamiContent = (String)map.get("kamiContent");
                    if (unb == null || aliasName == null || kamiContent == null) continue;
                    Long configId = (Long)configKeyToId.get(unb + ":" + aliasName);
                    if (configId == null) {
                        ++skippedCount;
                        continue;
                    }
                    LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                    ((LambdaQueryWrapper)wrapper.eq(XianyuKamiItem::getKamiConfigId, (Object)configId)).eq(XianyuKamiItem::getKamiContent, (Object)kamiContent);
                    XianyuKamiItem existing = (XianyuKamiItem)this.kamiItemMapper.selectOne((Wrapper)wrapper);
                    if (existing != null) continue;
                    XianyuKamiItem item = new XianyuKamiItem();
                    item.setKamiConfigId(configId);
                    item.setKamiContent(kamiContent);
                    item.setStatus(0);
                    item.setSortOrder(0);
                    this.kamiItemMapper.insert(item);
                }
                catch (Exception e) {
                    log.warn("[KamiBackup] \u5bfc\u5165\u5355\u6761\u5361\u5bc6\u9879\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
            if (skippedCount > 0) {
                log.warn("[KamiBackup] \u5171\u8df3\u8fc7 {} \u6761\u5361\u5bc6\u9879\u6570\u636e\uff08\u914d\u7f6e\u4e0d\u5b58\u5728\uff09", (Object)skippedCount);
            }
        }
    }
}

