/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.XianyuOperationLog;
import java.util.Map;

public interface OperationLogService {
    public void log(XianyuOperationLog var1);

    public void log(Long var1, String var2, String var3, Integer var4);

    public void log(Long var1, String var2, String var3, String var4, Integer var5, String var6, String var7, String var8, String var9, String var10, Integer var11);

    public Map<String, Object> queryLogs(Long var1, String var2, String var3, Integer var4, Integer var5, Integer var6);

    public int deleteOldLogs(int var1);
}

