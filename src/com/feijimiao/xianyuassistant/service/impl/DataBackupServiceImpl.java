/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.type.TypeReference
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.backup.DataBackupHandler;
import com.feijimiao.xianyuassistant.service.DataBackupService;
import com.feijimiao.xianyuassistant.service.bo.BackupExportReqBO;
import com.feijimiao.xianyuassistant.service.bo.BackupExportRespBO;
import com.feijimiao.xianyuassistant.service.bo.BackupImportReqBO;
import com.feijimiao.xianyuassistant.service.bo.BackupImportRespBO;
import com.feijimiao.xianyuassistant.service.bo.BackupModuleRespBO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DataBackupServiceImpl
implements DataBackupService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DataBackupServiceImpl.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    @Autowired
    private List<DataBackupHandler> handlers;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public List<BackupModuleRespBO> getModules() {
        ArrayList<BackupModuleRespBO> result = new ArrayList<BackupModuleRespBO>();
        for (DataBackupHandler handler : this.handlers) {
            BackupModuleRespBO bo = new BackupModuleRespBO();
            bo.setModuleKey(handler.getModuleKey());
            bo.setModuleName(handler.getModuleName());
            result.add(bo);
        }
        return result;
    }

    @Override
    public BackupExportRespBO exportData(BackupExportReqBO reqBO) {
        List<String> selectedModules = reqBO.getModules();
        LinkedHashMap<String, Object> allData = new LinkedHashMap<String, Object>();
        allData.put("exportTime", LocalDateTime.now().format(FORMATTER));
        allData.put("version", "1.0");
        LinkedHashMap<String, Map<String, Object>> modulesData = new LinkedHashMap<String, Map<String, Object>>();
        for (DataBackupHandler handler : this.handlers) {
            if (selectedModules != null && !selectedModules.contains(handler.getModuleKey())) continue;
            try {
                Map<String, Object> moduleData = handler.exportData();
                modulesData.put(handler.getModuleKey(), moduleData);
                log.info("[DataBackup] \u5bfc\u51fa\u6a21\u5757 {} \u6210\u529f", (Object)handler.getModuleKey());
            }
            catch (Exception e) {
                log.error("[DataBackup] \u5bfc\u51fa\u6a21\u5757 {} \u5931\u8d25", (Object)handler.getModuleKey(), (Object)e);
                modulesData.put(handler.getModuleKey(), Map.of("_error", e.getMessage()));
            }
        }
        allData.put("modules", modulesData);
        try {
            BackupExportRespBO respBO = new BackupExportRespBO();
            respBO.setJsonData(this.objectMapper.writeValueAsString(allData));
            return respBO;
        }
        catch (Exception e) {
            throw new RuntimeException("\u5e8f\u5217\u5316\u5907\u4efd\u6570\u636e\u5931\u8d25: " + e.getMessage(), e);
        }
    }

    @Override
    public BackupImportRespBO importData(BackupImportReqBO reqBO) {
        Map allData;
        BackupImportRespBO respBO = new BackupImportRespBO();
        ArrayList<String> failedModules = new ArrayList<String>();
        int totalCount = 0;
        int successCount = 0;
        try {
            allData = (Map)this.objectMapper.readValue(reqBO.getJsonData(), (TypeReference)new TypeReference<Map<String, Object>>(this){});
        }
        catch (Exception e) {
            throw new RuntimeException("\u89e3\u6790\u5907\u4efd\u6570\u636e\u5931\u8d25: " + e.getMessage(), e);
        }
        Map modulesData = (Map)allData.get("modules");
        if (modulesData == null) {
            throw new RuntimeException("\u5907\u4efd\u6570\u636e\u683c\u5f0f\u9519\u8bef: \u7f3a\u5c11 modules \u5b57\u6bb5");
        }
        List<String> selectedModules = reqBO.getModules();
        LinkedHashMap<String, DataBackupHandler> handlerMap = new LinkedHashMap<String, DataBackupHandler>();
        for (DataBackupHandler handler : this.handlers) {
            handlerMap.put(handler.getModuleKey(), handler);
        }
        LinkedHashMap<String, Object> importContext = new LinkedHashMap<String, Object>();
        for (String moduleKey : modulesData.keySet()) {
            if (moduleKey.startsWith("_") || selectedModules != null && !selectedModules.contains(moduleKey)) continue;
            DataBackupHandler handler = (DataBackupHandler)handlerMap.get(moduleKey);
            if (handler == null) {
                log.warn("[DataBackup] \u672a\u627e\u5230\u6a21\u5757 {} \u7684\u5904\u7406\u5668\uff0c\u8df3\u8fc7", (Object)moduleKey);
                continue;
            }
            ++totalCount;
            try {
                Map moduleData = (Map)modulesData.get(moduleKey);
                handler.importData(moduleData, importContext);
                ++successCount;
                log.info("[DataBackup] \u5bfc\u5165\u6a21\u5757 {} \u6210\u529f", (Object)moduleKey);
            }
            catch (Exception e) {
                failedModules.add(moduleKey);
                log.error("[DataBackup] \u5bfc\u5165\u6a21\u5757 {} \u5931\u8d25", (Object)moduleKey, (Object)e);
            }
        }
        respBO.setTotalCount(totalCount);
        respBO.setSuccessCount(successCount);
        respBO.setFailedModules(failedModules);
        return respBO;
    }
}

