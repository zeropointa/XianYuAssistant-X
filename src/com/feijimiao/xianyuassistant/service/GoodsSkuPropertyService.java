/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import java.util.List;

public interface GoodsSkuPropertyService {
    public List<XianyuGoodsSkuProperty> listByAccountIdAndXyGoodsId(Long var1, String var2);

    public void saveProperties(String var1, Long var2, List<XianyuGoodsSkuProperty> var3);

    public void deleteByAccountIdAndXyGoodsId(Long var1, String var2);
}

