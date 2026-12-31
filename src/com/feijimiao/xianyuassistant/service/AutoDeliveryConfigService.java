/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigQueryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigRespDTO;
import java.util.List;

public interface AutoDeliveryConfigService {
    public ResultObject<AutoDeliveryConfigRespDTO> saveOrUpdateConfig(AutoDeliveryConfigReqDTO var1);

    public ResultObject<AutoDeliveryConfigRespDTO> getConfig(AutoDeliveryConfigQueryReqDTO var1);

    public ResultObject<List<AutoDeliveryConfigRespDTO>> getConfigsByGoodsId(Long var1, String var2);

    public ResultObject<List<AutoDeliveryConfigRespDTO>> getConfigsByAccountId(Long var1);

    public ResultObject<Void> deleteConfig(Long var1, String var2);
}

