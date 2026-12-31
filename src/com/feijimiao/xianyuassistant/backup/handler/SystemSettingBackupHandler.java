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
import com.feijimiao.xianyuassistant.entity.XianyuSysSetting;
import com.feijimiao.xianyuassistant.mapper.XianyuSysSettingMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SystemSettingBackupHandler
implements DataBackupHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SystemSettingBackupHandler.class);
    private static final Set<String> BACKUP_KEYS = Set.of("ai_api_key", "ai_base_url", "ai_model", "ai_embedding_api_key", "ai_embedding_base_url", "ai_embedding_model", "sys_prompt", "similarity_threshold", "email_smtp_host", "email_smtp_port", "email_smtp_username", "email_smtp_password", "email_smtp_from", "email_smtp_ssl", "email_notify_ws_disconnect_enabled", "email_notify_cookie_expire_enabled");
    @Autowired
    private XianyuSysSettingMapper sysSettingMapper;

    @Override
    public String getModuleKey() {
        return "systemSetting";
    }

    @Override
    public String getModuleName() {
        return "\u7cfb\u7edf\u8bbe\u7f6e";
    }

    @Override
    public Map<String, Object> exportData() {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.in(XianyuSysSetting::getSettingKey, BACKUP_KEYS);
        List settings = this.sysSettingMapper.selectList((Wrapper)wrapper);
        LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("settings", settings);
        return data;
    }

    @Override
    public void importData(Map<String, Object> data, Map<String, Object> context) {
        if (data == null) {
            return;
        }
        List settingMaps = (List)data.get("settings");
        if (settingMaps == null) {
            return;
        }
        for (Map map : settingMaps) {
            try {
                String settingKey = (String)map.get("settingKey");
                String settingValue = (String)map.get("settingValue");
                String settingDesc = (String)map.get("settingDesc");
                if (settingKey == null || !BACKUP_KEYS.contains(settingKey)) continue;
                LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                wrapper.eq(XianyuSysSetting::getSettingKey, (Object)settingKey);
                XianyuSysSetting existing = (XianyuSysSetting)this.sysSettingMapper.selectOne((Wrapper)wrapper);
                if (existing == null) {
                    XianyuSysSetting setting = new XianyuSysSetting();
                    setting.setSettingKey(settingKey);
                    setting.setSettingValue(settingValue);
                    setting.setSettingDesc(settingDesc);
                    this.sysSettingMapper.insert(setting);
                    continue;
                }
                existing.setSettingValue(settingValue);
                existing.setSettingDesc(settingDesc);
                this.sysSettingMapper.updateById(existing);
            }
            catch (Exception e) {
                log.warn("[SystemSettingBackup] \u5bfc\u5165\u5355\u6761\u7cfb\u7edf\u8bbe\u7f6e\u5931\u8d25: {}", (Object)e.getMessage());
            }
        }
    }
}

