/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.controller.dto.ItemDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import java.util.List;
import java.util.Set;

public interface GoodsInfoService {
    public boolean saveOrUpdateGoodsInfo(ItemDTO var1, Long var2);

    public int batchSaveOrUpdateGoodsInfo(List<ItemDTO> var1, Long var2);

    public XianyuGoodsInfo getByAccountIdAndXyGoodId(Long var1, String var2);

    public List<XianyuGoodsInfo> listByStatus(Integer var1);

    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer var1, Long var2);

    public List<XianyuGoodsInfo> listByStatus(Integer var1, int var2, int var3);

    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer var1, Long var2, int var3, int var4);

    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer var1, Long var2, String var3, int var4, int var5);

    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer var1, Long var2, String var3, String var4, int var5, int var6);

    public List<XianyuGoodsInfo> listByAccountId(Long var1, int var2, int var3);

    public List<XianyuGoodsInfo> listByAccountId(Long var1, String var2, int var3, int var4);

    public List<XianyuGoodsInfo> listByAccountId(Long var1, String var2, String var3, int var4, int var5);

    public int countByStatusAndAccountId(Integer var1, Long var2);

    public int countByStatusAndAccountId(Integer var1, Long var2, String var3);

    public int countByStatusAndAccountId(Integer var1, Long var2, String var3, String var4);

    public int countByAccountId(Long var1);

    public int countByAccountId(Long var1, String var2);

    public int countByAccountId(Long var1, String var2, String var3);

    public boolean updateDetailInfo(Long var1, String var2, String var3);

    public String getDetailInfoByGoodsId(Long var1, String var2);

    public boolean deleteGoodsInfo(Long var1, String var2);

    public boolean updateSkuCount(Long var1, String var2, int var3);

    public void markOfflineIfNotInRemote(Long var1, Set<String> var2);
}

