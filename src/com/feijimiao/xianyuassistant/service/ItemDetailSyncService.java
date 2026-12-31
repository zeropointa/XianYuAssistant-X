/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.controller.dto.ItemDTO;
import com.feijimiao.xianyuassistant.controller.dto.SyncProgressRespDTO;
import java.util.List;

public interface ItemDetailSyncService {
    public String startSync(Long var1, List<ItemDTO> var2);

    public SyncProgressRespDTO getProgress(String var1);

    public void cancelSync(String var1);

    public boolean isSyncing(Long var1);

    public boolean syncSingleItem(Long var1, String var2);
}

