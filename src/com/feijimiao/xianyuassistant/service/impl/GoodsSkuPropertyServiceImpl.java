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
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsSkuPropertyMapper;
import com.feijimiao.xianyuassistant.service.GoodsSkuPropertyService;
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
public class GoodsSkuPropertyServiceImpl
implements GoodsSkuPropertyService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(GoodsSkuPropertyServiceImpl.class);
    @Autowired
    private XianyuGoodsSkuPropertyMapper mapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<XianyuGoodsSkuProperty> listByAccountIdAndXyGoodsId(Long accountId, String xyGoodsId) {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        ((LambdaQueryWrapper)wrapper.eq(XianyuGoodsSkuProperty::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsSkuProperty::getXyGoodsId, (Object)xyGoodsId);
        wrapper.orderByAsc(XianyuGoodsSkuProperty::getPropertySortOrder);
        wrapper.orderByAsc(XianyuGoodsSkuProperty::getValueSortOrder);
        return this.mapper.selectList((Wrapper)wrapper);
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public void saveProperties(String xyGoodsId, Long xianyuAccountId, List<XianyuGoodsSkuProperty> propertyList) {
        this.deleteByAccountIdAndXyGoodsId(xianyuAccountId, xyGoodsId);
        String now = LocalDateTime.now().format(FORMATTER);
        for (XianyuGoodsSkuProperty prop : propertyList) {
            prop.setXyGoodsId(xyGoodsId);
            prop.setXianyuAccountId(xianyuAccountId);
            prop.setCreatedTime(now);
            prop.setUpdatedTime(now);
            this.mapper.insert(prop);
        }
        log.info("\u4fdd\u5b58\u5546\u54c1SKU\u5c5e\u6027\u7ef4\u5ea6: xyGoodsId={}, count={}", (Object)xyGoodsId, (Object)propertyList.size());
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public void deleteByAccountIdAndXyGoodsId(Long accountId, String xyGoodsId) {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        ((LambdaQueryWrapper)wrapper.eq(XianyuGoodsSkuProperty::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsSkuProperty::getXyGoodsId, (Object)xyGoodsId);
        this.mapper.delete((Wrapper)wrapper);
    }
}

