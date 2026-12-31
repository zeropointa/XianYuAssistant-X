/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.jdbc.core.JdbcTemplate
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.backup.handler;

import com.feijimiao.xianyuassistant.backup.DataBackupHandler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AutoReplyBackupHandler
implements DataBackupHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoReplyBackupHandler.class);
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public String getModuleKey() {
        return "autoReply";
    }

    @Override
    public String getModuleName() {
        return "\u81ea\u52a8\u56de\u590d";
    }

    @Override
    public Map<String, Object> exportData() {
        List configs = this.jdbcTemplate.queryForList("SELECT c.xy_goods_id, c.xianyu_auto_reply_on, c.xianyu_auto_reply_context_on, c.fixed_material, a.unb FROM xianyu_goods_config c LEFT JOIN xianyu_account a ON c.xianyu_account_id = a.id WHERE c.xianyu_auto_reply_on IS NOT NULL");
        ArrayList result = new ArrayList();
        for (Map config : configs) {
            if (config.get("unb") == null) continue;
            LinkedHashMap map = new LinkedHashMap();
            map.put("unb", config.get("unb"));
            map.put("xyGoodsId", config.get("xy_goods_id"));
            map.put("autoReplyOn", config.get("xianyu_auto_reply_on"));
            map.put("autoReplyContextOn", config.get("xianyu_auto_reply_context_on"));
            map.put("fixedMaterial", config.get("fixed_material"));
            result.add(map);
        }
        LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("autoReplyConfigs", result);
        return data;
    }

    @Override
    public void importData(Map<String, Object> data, Map<String, Object> context) {
        if (data == null) {
            return;
        }
        Map unbToAccountId = context.get("unbToAccountId") != null ? (Map)context.get("unbToAccountId") : Collections.emptyMap();
        List configMaps = (List)data.get("autoReplyConfigs");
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
                    log.warn("[AutoReplyBackup] \u8df3\u8fc7: \u627e\u4e0d\u5230\u8d26\u53f7, unb={}, xyGoodsId={}", (Object)unb, (Object)xyGoodsId);
                    ++skippedCount;
                    continue;
                }
                Integer autoReplyOn = map.get("autoReplyOn") != null ? Integer.valueOf(((Number)map.get("autoReplyOn")).intValue()) : null;
                Integer autoReplyContextOn = map.get("autoReplyContextOn") != null ? Integer.valueOf(((Number)map.get("autoReplyContextOn")).intValue()) : null;
                String fixedMaterial = (String)map.get("fixedMaterial");
                List existing = this.jdbcTemplate.queryForList("SELECT * FROM xianyu_goods_config WHERE xianyu_account_id = ? AND xy_goods_id = ?", new Object[]{accountId, xyGoodsId});
                if (existing.isEmpty()) {
                    this.jdbcTemplate.update("INSERT INTO xianyu_goods_config (xianyu_account_id, xy_goods_id, xianyu_auto_reply_on, xianyu_auto_reply_context_on, fixed_material) VALUES (?, ?, ?, ?, ?)", new Object[]{accountId, xyGoodsId, autoReplyOn, autoReplyContextOn, fixedMaterial});
                    continue;
                }
                this.jdbcTemplate.update("UPDATE xianyu_goods_config SET xianyu_auto_reply_on = ?, xianyu_auto_reply_context_on = ?, fixed_material = ? WHERE xianyu_account_id = ? AND xy_goods_id = ?", new Object[]{autoReplyOn, autoReplyContextOn, fixedMaterial, accountId, xyGoodsId});
            }
            catch (Exception e) {
                log.warn("[AutoReplyBackup] \u5bfc\u5165\u5355\u6761\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25: {}", (Object)e.getMessage());
            }
        }
        if (skippedCount > 0) {
            log.warn("[AutoReplyBackup] \u5171\u8df3\u8fc7 {} \u6761\u6570\u636e\uff08\u8d26\u53f7\u4e0d\u5b58\u5728\uff09", (Object)skippedCount);
        }
    }
}

