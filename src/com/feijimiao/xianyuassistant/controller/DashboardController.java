/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.DashboardStatsRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import java.util.Arrays;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/dashboard"})
@CrossOrigin(origins={"*"})
public class DashboardController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsMapper;

    @PostMapping(value={"/stats"})
    public ResultObject<DashboardStatsRespDTO> getDashboardStats() {
        try {
            log.info("\u83b7\u53d6\u9996\u9875\u7edf\u8ba1\u6570\u636e");
            int accountCount = this.accountMapper.selectCount(null).intValue();
            int itemCount = this.goodsMapper.selectCount(null).intValue();
            int sellingItemCount = this.goodsMapper.selectCount(new QueryWrapper<XianyuGoodsInfo>().eq("status", 0)).intValue();
            int offShelfItemCount = this.goodsMapper.selectCount(new QueryWrapper<XianyuGoodsInfo>().in("status", Arrays.asList(1, -1))).intValue();
            int soldItemCount = this.goodsMapper.selectCount(new QueryWrapper<XianyuGoodsInfo>().eq("status", 2)).intValue();
            DashboardStatsRespDTO respDTO = new DashboardStatsRespDTO();
            respDTO.setAccountCount(accountCount);
            respDTO.setItemCount(itemCount);
            respDTO.setSellingItemCount(sellingItemCount);
            respDTO.setOffShelfItemCount(offShelfItemCount);
            respDTO.setSoldItemCount(soldItemCount);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u9996\u9875\u7edf\u8ba1\u6570\u636e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u9996\u9875\u7edf\u8ba1\u6570\u636e\u5931\u8d25: " + e.getMessage());
        }
    }
}

