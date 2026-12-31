/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.backup;

import java.util.LinkedHashMap;
import java.util.Map;

public interface DataBackupHandler {
    public String getModuleKey();

    public String getModuleName();

    public Map<String, Object> exportData();

    default public void importData(Map<String, Object> data) {
        this.importData(data, new LinkedHashMap<String, Object>());
    }

    public void importData(Map<String, Object> var1, Map<String, Object> var2);
}

