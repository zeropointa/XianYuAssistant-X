/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.service.bo.GetSettingReqBO;
import com.feijimiao.xianyuassistant.service.bo.GetSettingRespBO;
import com.feijimiao.xianyuassistant.service.bo.SaveSettingReqBO;
import java.util.List;

public interface SysSettingService {
    public String getSettingValue(String var1);

    public GetSettingRespBO getSetting(GetSettingReqBO var1);

    public List<GetSettingRespBO> getAllSettings();

    public void saveSetting(SaveSettingReqBO var1);

    public void deleteSetting(String var1);
}

