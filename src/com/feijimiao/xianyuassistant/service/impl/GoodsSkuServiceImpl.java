/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.baomidou.mybatisplus.core.toolkit.support.SFunction
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsSkuMapper;
import com.feijimiao.xianyuassistant.service.GoodsSkuService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoodsSkuServiceImpl
implements GoodsSkuService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(GoodsSkuServiceImpl.class);
    @Autowired
    private XianyuGoodsSkuMapper goodsSkuMapper;
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String getCurrentTimeString() {
        return LocalDateTime.now().format(DATETIME_FORMATTER);
    }

    @Override
    public List<XianyuGoodsSku> listByAccountIdAndXyGoodsId(Long accountId, String xyGoodsId) {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        ((LambdaQueryWrapper)wrapper.eq(XianyuGoodsSku::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsSku::getXyGoodsId, (Object)xyGoodsId);
        wrapper.orderByAsc(XianyuGoodsSku::getPropertySortOrder, new SFunction[]{XianyuGoodsSku::getValueSortOrder});
        return this.goodsSkuMapper.selectList((Wrapper)wrapper);
    }

    @Override
    public int countByAccountIdAndXyGoodsId(Long accountId, String xyGoodsId) {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        ((LambdaQueryWrapper)wrapper.eq(XianyuGoodsSku::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsSku::getXyGoodsId, (Object)xyGoodsId);
        return Math.toIntExact(this.goodsSkuMapper.selectCount((Wrapper)wrapper));
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public void saveSkus(String xyGoodsId, Long xianyuAccountId, List<XianyuGoodsSku> skuList) {
        this.deleteByAccountIdAndXyGoodsId(xianyuAccountId, xyGoodsId);
        String now = this.getCurrentTimeString();
        for (XianyuGoodsSku sku : skuList) {
            sku.setXyGoodsId(xyGoodsId);
            sku.setXianyuAccountId(xianyuAccountId);
            sku.setCreatedTime(now);
            sku.setUpdatedTime(now);
            this.goodsSkuMapper.insert(sku);
        }
        log.info("\u4fdd\u5b58\u5546\u54c1SKU: xyGoodsId={}, count={}", (Object)xyGoodsId, (Object)skuList.size());
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public void deleteByAccountIdAndXyGoodsId(Long accountId, String xyGoodsId) {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        ((LambdaQueryWrapper)wrapper.eq(XianyuGoodsSku::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsSku::getXyGoodsId, (Object)xyGoodsId);
        this.goodsSkuMapper.delete((Wrapper)wrapper);
    }
}

