/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.KamiBatchImportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiConfigRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiExportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemQueryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuKamiConfig;
import com.feijimiao.xianyuassistant.entity.XianyuKamiItem;
import java.util.List;

public interface KamiConfigService {
    public ResultObject<KamiConfigRespDTO> createOrUpdateConfig(KamiConfigReqDTO var1);

    public ResultObject<List<KamiConfigRespDTO>> getConfigsByAccountId(Long var1);

    public ResultObject<KamiConfigRespDTO> getConfigById(Long var1, Long var2);

    public ResultObject<Void> deleteConfig(Long var1, Long var2);

    public ResultObject<KamiItemRespDTO> addKamiItem(KamiItemReqDTO var1);

    public ResultObject<Integer> batchImportKamiItems(KamiBatchImportReqDTO var1);

    public ResultObject<List<KamiItemRespDTO>> getKamiItemsByConfigId(Long var1, Long var2);

    public ResultObject<List<KamiItemRespDTO>> getKamiItemsByConfigIdWithFilter(KamiItemQueryReqDTO var1);

    public ResultObject<Void> deleteKamiItem(Long var1, Long var2);

    public ResultObject<Void> resetKamiItem(Long var1, Long var2);

    public XianyuKamiItem acquireKami(Long var1, String var2);

    public XianyuKamiConfig getConfig(Long var1);

    public ResultObject<List<KamiItemRespDTO>> exportKamiItems(KamiExportReqDTO var1);
}

