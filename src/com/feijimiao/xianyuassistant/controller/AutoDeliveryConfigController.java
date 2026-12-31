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
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigQueryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigRespDTO;
import com.feijimiao.xianyuassistant.service.AutoDeliveryConfigService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/auto-delivery-config"})
@CrossOrigin(origins={"*"})
public class AutoDeliveryConfigController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoDeliveryConfigController.class);
    @Autowired
    private AutoDeliveryConfigService autoDeliveryConfigService;

    @PostMapping(value={"/save"})
    public ResultObject<AutoDeliveryConfigRespDTO> saveOrUpdateConfig(@Valid @RequestBody AutoDeliveryConfigReqDTO reqDTO) {
        try {
            log.info("\u4fdd\u5b58\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, skuId={}, deliveryMode={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getSkuId(), reqDTO.getDeliveryMode()});
            return this.autoDeliveryConfigService.saveOrUpdateConfig(reqDTO);
        }
        catch (Exception e) {
            log.error("\u4fdd\u5b58\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4fdd\u5b58\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/get"})
    public ResultObject<AutoDeliveryConfigRespDTO> getConfig(@Valid @RequestBody AutoDeliveryConfigQueryReqDTO reqDTO) {
        try {
            log.info("\u67e5\u8be2\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, skuId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getSkuId()});
            return this.autoDeliveryConfigService.getConfig(reqDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/listByGoods"})
    public ResultObject<List<AutoDeliveryConfigRespDTO>> getConfigsByGoodsId(@RequestBody AutoDeliveryConfigQueryReqDTO reqDTO) {
        try {
            log.info("\u67e5\u8be2\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getXyGoodsId());
            return this.autoDeliveryConfigService.getConfigsByGoodsId(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId());
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/list"})
    public ResultObject<List<AutoDeliveryConfigRespDTO>> getConfigsByAccountId(@RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            log.info("\u67e5\u8be2\u8d26\u53f7\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u8bf7\u6c42: xianyuAccountId={}", (Object)xianyuAccountId);
            return this.autoDeliveryConfigService.getConfigsByAccountId(xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u8d26\u53f7\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u8d26\u53f7\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/delete"})
    public ResultObject<Void> deleteConfig(@RequestParam(value="xianyuAccountId") Long xianyuAccountId, @RequestParam(value="xyGoodsId") String xyGoodsId) {
        try {
            log.info("\u5220\u9664\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}", (Object)xianyuAccountId, (Object)xyGoodsId);
            return this.autoDeliveryConfigService.deleteConfig(xianyuAccountId, xyGoodsId);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }
}

