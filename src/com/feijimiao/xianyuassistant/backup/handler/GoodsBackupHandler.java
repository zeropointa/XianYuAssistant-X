/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.backup.handler;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.backup.DataBackupHandler;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class GoodsBackupHandler
implements DataBackupHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(GoodsBackupHandler.class);
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;

    @Override
    public String getModuleKey() {
        return "goods";
    }

    @Override
    public String getModuleName() {
        return "\u5546\u54c1\u7ba1\u7406";
    }

    @Override
    public Map<String, Object> exportData() {
        List goodsList = this.goodsInfoMapper.selectList(null);
        ArrayList result = new ArrayList();
        for (XianyuGoodsInfo goods : goodsList) {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(goods.getXianyuAccountId());
            if (account == null) continue;
            LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("unb", account.getUnb());
            map.put("xyGoodId", goods.getXyGoodId());
            map.put("title", goods.getTitle());
            map.put("coverPic", goods.getCoverPic());
            map.put("infoPic", goods.getInfoPic());
            map.put("detailInfo", goods.getDetailInfo());
            map.put("detailUrl", goods.getDetailUrl());
            map.put("soldPrice", goods.getSoldPrice());
            map.put("status", goods.getStatus());
            result.add(map);
        }
        LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("goodsList", result);
        return data;
    }

    @Override
    public void importData(Map<String, Object> data, Map<String, Object> context) {
        if (data == null) {
            return;
        }
        Map unbToAccountId = context.get("unbToAccountId") != null ? (Map)context.get("unbToAccountId") : Collections.emptyMap();
        List goodsMaps = (List)data.get("goodsList");
        if (goodsMaps == null) {
            return;
        }
        int skippedCount = 0;
        for (Map map : goodsMaps) {
            try {
                String unb = (String)map.get("unb");
                String xyGoodId = (String)map.get("xyGoodId");
                if (unb == null || xyGoodId == null) continue;
                Long accountId = (Long)unbToAccountId.get(unb);
                if (accountId == null) {
                    log.warn("[GoodsBackup] \u8df3\u8fc7: \u627e\u4e0d\u5230\u8d26\u53f7, unb={}, xyGoodId={}", (Object)unb, (Object)xyGoodId);
                    ++skippedCount;
                    continue;
                }
                LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                wrapper.eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodId);
                XianyuGoodsInfo existing = (XianyuGoodsInfo)this.goodsInfoMapper.selectOne((Wrapper)wrapper);
                XianyuGoodsInfo goods = new XianyuGoodsInfo();
                goods.setXianyuAccountId(accountId);
                goods.setXyGoodId(xyGoodId);
                goods.setTitle((String)map.get("title"));
                goods.setCoverPic((String)map.get("coverPic"));
                goods.setInfoPic((String)map.get("infoPic"));
                goods.setDetailInfo((String)map.get("detailInfo"));
                goods.setDetailUrl((String)map.get("detailUrl"));
                goods.setSoldPrice((String)map.get("soldPrice"));
                goods.setStatus(map.get("status") != null ? Integer.valueOf(((Number)map.get("status")).intValue()) : null);
                if (existing == null) {
                    this.goodsInfoMapper.insert(goods);
                    continue;
                }
                goods.setId(existing.getId());
                this.goodsInfoMapper.updateById(goods);
            }
            catch (Exception e) {
                log.warn("[GoodsBackup] \u5bfc\u5165\u5355\u6761\u5546\u54c1\u6570\u636e\u5931\u8d25: {}", (Object)e.getMessage());
            }
        }
        if (skippedCount > 0) {
            log.warn("[GoodsBackup] \u5171\u8df3\u8fc7 {} \u6761\u6570\u636e\uff08\u8d26\u53f7\u4e0d\u5b58\u5728\uff09", (Object)skippedCount);
        }
    }
}

