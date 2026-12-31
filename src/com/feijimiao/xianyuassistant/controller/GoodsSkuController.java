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
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.service.GoodsSkuPropertyService;
import com.feijimiao.xianyuassistant.service.GoodsSkuService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/goods-sku"})
@CrossOrigin(origins={"*"})
public class GoodsSkuController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(GoodsSkuController.class);
    @Autowired
    private GoodsSkuService goodsSkuService;
    @Autowired
    private GoodsSkuPropertyService goodsSkuPropertyService;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;

    @PostMapping(value={"/list"})
    public ResultObject<List<XianyuGoodsSku>> listByGoodsId(@RequestParam(value="xianyuAccountId") Long accountId, @RequestParam(value="xyGoodsId") String xyGoodsId) {
        try {
            if (!this.ownsGoods(accountId, xyGoodsId)) {
                return ResultObject.validateFailed("\u5546\u54c1\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            List<XianyuGoodsSku> skuList = this.goodsSkuService.listByAccountIdAndXyGoodsId(accountId, xyGoodsId);
            return ResultObject.success(skuList);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5546\u54c1SKU\u5217\u8868\u5931\u8d25: accountId={}, xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return ResultObject.failed("\u67e5\u8be2\u5546\u54c1SKU\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/detail"})
    public ResultObject<Map<String, Object>> skuDetail(@RequestParam(value="xianyuAccountId") Long accountId, @RequestParam(value="xyGoodsId") String xyGoodsId) {
        try {
            if (!this.ownsGoods(accountId, xyGoodsId)) {
                return ResultObject.validateFailed("\u5546\u54c1\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            List<XianyuGoodsSku> skuList = this.goodsSkuService.listByAccountIdAndXyGoodsId(accountId, xyGoodsId);
            List<XianyuGoodsSkuProperty> propertyList = this.goodsSkuPropertyService.listByAccountIdAndXyGoodsId(accountId, xyGoodsId);
            HashMap<String, List<Object>> data = new HashMap<String, List<Object>>();
            data.put("skuList", skuList);
            data.put("propertyList", propertyList);
            return ResultObject.success(data);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5546\u54c1SKU\u8be6\u60c5\u5931\u8d25: accountId={}, xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return ResultObject.failed("\u67e5\u8be2\u5546\u54c1SKU\u8be6\u60c5\u5931\u8d25: " + e.getMessage());
        }
    }

    private boolean ownsGoods(Long accountId, String xyGoodsId) {
        if (accountId == null || accountId <= 0L || xyGoodsId == null || xyGoodsId.isBlank() || this.accountMapper.selectById(accountId) == null) {
            return false;
        }
        return this.goodsInfoMapper.selectOne((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodsId)) != null;
    }
}

