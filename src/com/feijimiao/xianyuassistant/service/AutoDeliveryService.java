/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.TriggerAutoDeliveryReqDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;

public interface AutoDeliveryService {
    public XianyuGoodsConfig getGoodsConfig(Long var1, String var2);

    public XianyuGoodsAutoDeliveryConfig getAutoDeliveryConfig(Long var1, String var2);

    public void saveOrUpdateGoodsConfig(XianyuGoodsConfig var1);

    public void saveOrUpdateAutoDeliveryConfig(XianyuGoodsAutoDeliveryConfig var1);

    public void recordAutoDelivery(Long var1, String var2, String var3, String var4, String var5, Integer var6);

    public void handleAutoDelivery(Long var1, String var2, String var3, String var4, String var5);

    public void handleAutoReply(Long var1, String var2, String var3, String var4);

    public AutoDeliveryRecordRespDTO getAutoDeliveryRecords(AutoDeliveryRecordReqDTO var1);

    public ResultObject<String> triggerAutoDelivery(TriggerAutoDeliveryReqDTO var1);

    public void executeDelivery(Long var1, Long var2, String var3, String var4, String var5, String var6, boolean var7);

    public void updateAutoConfirmShipment(Long var1, String var2, Integer var3);

    public void updateAutoBargainFreeShipping(Long var1, String var2, Integer var3);

    public void executeBargainFreeShipping(Long var1, Long var2, String var3, String var4, String var5);

    public ResultObject<String> manualDelivery(Long var1, String var2, String var3);
}

