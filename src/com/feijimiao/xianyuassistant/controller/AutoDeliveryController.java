/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.Valid
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.ManualDeliveryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.TriggerAutoDeliveryReqDTO;
import com.feijimiao.xianyuassistant.service.AutoDeliveryService;
import jakarta.validation.Valid;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/autoDelivery"})
@CrossOrigin(origins={"*"})
public class AutoDeliveryController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoDeliveryController.class);
    @Autowired
    private AutoDeliveryService autoDeliveryService;

    @PostMapping(value={"/trigger"})
    public ResultObject<String> triggerAutoDelivery(@Valid @RequestBody TriggerAutoDeliveryReqDTO reqDTO) {
        try {
            log.info("\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, orderId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getOrderId()});
            return this.autoDeliveryService.triggerAutoDelivery(reqDTO);
        }
        catch (Exception e) {
            log.error("\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u89e6\u53d1\u81ea\u52a8\u53d1\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/manual"})
    public ResultObject<String> manualDelivery(@Valid @RequestBody ManualDeliveryReqDTO reqDTO) {
        try {
            log.info("\u81ea\u5b9a\u4e49\u53d1\u8d27\u8bf7\u6c42: xianyuAccountId={}, orderId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getOrderId());
            return this.autoDeliveryService.manualDelivery(reqDTO.getXianyuAccountId(), reqDTO.getOrderId(), reqDTO.getContent());
        }
        catch (Exception e) {
            log.error("\u81ea\u5b9a\u4e49\u53d1\u8d27\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u81ea\u5b9a\u4e49\u53d1\u8d27\u5931\u8d25: " + e.getMessage());
        }
    }
}

