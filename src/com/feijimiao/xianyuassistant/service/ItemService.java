/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AllItemsReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteItemReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteItemRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDetailReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDetailRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListFromDbReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListFromDbRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.RagAutoReplyConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.RagAutoReplyConfigRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.RefreshItemsRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoDeliveryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoDeliveryRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoReplyReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoReplyRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateRagAutoReplyConfigReqDTO;

public interface ItemService {
    public ResultObject<RefreshItemsRespDTO> refreshItems(AllItemsReqDTO var1);

    public ResultObject<ItemListFromDbRespDTO> getItemsFromDb(ItemListFromDbReqDTO var1);

    public ResultObject<ItemDetailRespDTO> getItemDetail(ItemDetailReqDTO var1);

    public ResultObject<UpdateAutoDeliveryRespDTO> updateAutoDeliveryStatus(UpdateAutoDeliveryReqDTO var1);

    public ResultObject<UpdateAutoReplyRespDTO> updateAutoReplyStatus(UpdateAutoReplyReqDTO var1);

    public ResultObject<DeleteItemRespDTO> deleteItem(DeleteItemReqDTO var1);

    public ResultObject<RagAutoReplyConfigRespDTO> getRagAutoReplyConfig(RagAutoReplyConfigReqDTO var1);

    public ResultObject<?> updateRagAutoReplyConfig(UpdateRagAutoReplyConfigReqDTO var1);
}

