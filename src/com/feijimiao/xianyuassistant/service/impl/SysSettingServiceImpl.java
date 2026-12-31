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
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.config.rag.DynamicAIChatClientManager;
import com.feijimiao.xianyuassistant.entity.XianyuSysSetting;
import com.feijimiao.xianyuassistant.mapper.XianyuSysSettingMapper;
import com.feijimiao.xianyuassistant.service.SysSettingService;
import com.feijimiao.xianyuassistant.service.bo.GetSettingReqBO;
import com.feijimiao.xianyuassistant.service.bo.GetSettingRespBO;
import com.feijimiao.xianyuassistant.service.bo.SaveSettingReqBO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class SysSettingServiceImpl
implements SysSettingService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SysSettingServiceImpl.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final Set<String> AI_RELATED_KEYS = Set.of("ai_api_key", "ai_base_url", "ai_model");
    @Autowired
    private XianyuSysSettingMapper sysSettingMapper;
    @Autowired
    @Lazy
    private DynamicAIChatClientManager dynamicAIChatClientManager;

    @Override
    public String getSettingValue(String settingKey) {
        if (settingKey == null || settingKey.trim().isEmpty()) {
            return null;
        }
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(XianyuSysSetting::getSettingKey, (Object)settingKey.trim());
        XianyuSysSetting setting = (XianyuSysSetting)this.sysSettingMapper.selectOne((Wrapper)wrapper);
        return setting != null ? setting.getSettingValue() : null;
    }

    @Override
    public GetSettingRespBO getSetting(GetSettingReqBO reqBO) {
        if (reqBO == null || reqBO.getSettingKey() == null || reqBO.getSettingKey().trim().isEmpty()) {
            return null;
        }
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(XianyuSysSetting::getSettingKey, (Object)reqBO.getSettingKey().trim());
        XianyuSysSetting setting = (XianyuSysSetting)this.sysSettingMapper.selectOne((Wrapper)wrapper);
        if (setting == null) {
            return null;
        }
        GetSettingRespBO respBO = new GetSettingRespBO();
        respBO.setSettingKey(setting.getSettingKey());
        respBO.setSettingValue(setting.getSettingValue());
        respBO.setSettingDesc(setting.getSettingDesc());
        return respBO;
    }

    @Override
    public List<GetSettingRespBO> getAllSettings() {
        List settings = this.sysSettingMapper.selectList(null);
        ArrayList<GetSettingRespBO> result = new ArrayList<GetSettingRespBO>();
        for (XianyuSysSetting setting : settings) {
            GetSettingRespBO respBO = new GetSettingRespBO();
            respBO.setSettingKey(setting.getSettingKey());
            respBO.setSettingValue(setting.getSettingValue());
            respBO.setSettingDesc(setting.getSettingDesc());
            result.add(respBO);
        }
        return result;
    }

    @Override
    public void saveSetting(SaveSettingReqBO reqBO) {
        if (reqBO == null || reqBO.getSettingKey() == null || reqBO.getSettingKey().trim().isEmpty()) {
            throw new RuntimeException("\u914d\u7f6e\u952e\u4e0d\u80fd\u4e3a\u7a7a");
        }
        String now = LocalDateTime.now().format(FORMATTER);
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(XianyuSysSetting::getSettingKey, (Object)reqBO.getSettingKey().trim());
        XianyuSysSetting existing = (XianyuSysSetting)this.sysSettingMapper.selectOne((Wrapper)wrapper);
        if (existing != null) {
            existing.setSettingValue(reqBO.getSettingValue());
            existing.setSettingDesc(reqBO.getSettingDesc());
            existing.setUpdatedTime(now);
            this.sysSettingMapper.updateById(existing);
            log.info("[SysSetting] \u66f4\u65b0\u914d\u7f6e\u6210\u529f: key={}", (Object)reqBO.getSettingKey());
        } else {
            XianyuSysSetting setting = new XianyuSysSetting();
            setting.setSettingKey(reqBO.getSettingKey().trim());
            setting.setSettingValue(reqBO.getSettingValue());
            setting.setSettingDesc(reqBO.getSettingDesc());
            setting.setCreatedTime(now);
            setting.setUpdatedTime(now);
            this.sysSettingMapper.insert(setting);
            log.info("[SysSetting] \u65b0\u589e\u914d\u7f6e\u6210\u529f: key={}", (Object)reqBO.getSettingKey());
        }
        if (AI_RELATED_KEYS.contains(reqBO.getSettingKey().trim())) {
            log.info("[SysSetting] AI\u914d\u7f6e\u53d8\u66f4\uff0c\u89e6\u53d1ChatClient\u91cd\u5efa: key={}", (Object)reqBO.getSettingKey());
            this.dynamicAIChatClientManager.forceRebuild();
        }
    }

    @Override
    public void deleteSetting(String settingKey) {
        if (settingKey == null || settingKey.trim().isEmpty()) {
            throw new RuntimeException("\u914d\u7f6e\u952e\u4e0d\u80fd\u4e3a\u7a7a");
        }
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(XianyuSysSetting::getSettingKey, (Object)settingKey.trim());
        this.sysSettingMapper.delete((Wrapper)wrapper);
        log.info("[SysSetting] \u5220\u9664\u914d\u7f6e\u6210\u529f: key={}", (Object)settingKey);
        if (AI_RELATED_KEYS.contains(settingKey.trim())) {
            log.info("[SysSetting] AI\u914d\u7f6e\u5220\u9664\uff0c\u89e6\u53d1ChatClient\u91cd\u5efa: key={}", (Object)settingKey);
            this.dynamicAIChatClientManager.forceRebuild();
        }
    }
}

