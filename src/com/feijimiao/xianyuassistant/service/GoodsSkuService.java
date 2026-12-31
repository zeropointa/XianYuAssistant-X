/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import java.util.List;

public interface GoodsSkuService {
    public List<XianyuGoodsSku> listByAccountIdAndXyGoodsId(Long var1, String var2);

    public int countByAccountIdAndXyGoodsId(Long var1, String var2);

    public void saveSkus(String var1, Long var2, List<XianyuGoodsSku> var3);

    public void deleteByAccountIdAndXyGoodsId(Long var1, String var2);
}

