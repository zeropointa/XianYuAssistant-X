/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.BeanUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigQueryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryConfigRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiConfigMapper;
import com.feijimiao.xianyuassistant.service.AutoDeliveryConfigService;
import com.feijimiao.xianyuassistant.service.impl.KamiConfigOwnershipValidator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AutoDeliveryConfigServiceImpl
implements AutoDeliveryConfigService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AutoDeliveryConfigServiceImpl.class);
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private XianyuKamiConfigMapper kamiConfigMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;

    @Override
    public ResultObject<AutoDeliveryConfigRespDTO> saveOrUpdateConfig(AutoDeliveryConfigReqDTO reqDTO) {
        try {
            XianyuGoodsAutoDeliveryConfig config;
            if (reqDTO.getXianyuAccountId() == null || reqDTO.getXianyuAccountId() <= 0L || this.accountMapper.selectById(reqDTO.getXianyuAccountId()) == null) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            KamiConfigOwnershipValidator.validate(reqDTO.getXianyuAccountId(), reqDTO.getDeliveryMode(), reqDTO.getKamiConfigIds(), this.kamiConfigMapper);
            String skuId = reqDTO.getSkuId();
            XianyuGoodsAutoDeliveryConfig existingConfig = null;
            if (skuId != null && !skuId.isEmpty()) {
                existingConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdAndSkuId(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), skuId);
            }
            if (existingConfig == null && (existingConfig = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId())) != null && skuId != null && !skuId.isEmpty()) {
                existingConfig = null;
            }
            if (existingConfig != null) {
                config = existingConfig;
                config.setDeliveryMode(reqDTO.getDeliveryMode());
                config.setSkuId(reqDTO.getSkuId());
                config.setSkuName(reqDTO.getSkuName());
                config.setAutoDeliveryContent(reqDTO.getAutoDeliveryContent());
                config.setKamiConfigIds(reqDTO.getKamiConfigIds());
                config.setKamiDeliveryTemplate(reqDTO.getKamiDeliveryTemplate());
                config.setAutoDeliveryImageUrl(reqDTO.getAutoDeliveryImageUrl());
                config.setXianyuGoodsId(reqDTO.getXianyuGoodsId());
                if (reqDTO.getAutoConfirmShipment() != null) {
                    config.setAutoConfirmShipment(reqDTO.getAutoConfirmShipment());
                }
                if (reqDTO.getAutoBargainFreeShipping() != null) {
                    config.setAutoBargainFreeShipping(reqDTO.getAutoBargainFreeShipping());
                }
                this.autoDeliveryConfigMapper.updateById(config);
                log.info("\u66f4\u65b0\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u6210\u529f\uff0cID: {}", (Object)config.getId());
            } else {
                config = new XianyuGoodsAutoDeliveryConfig();
                BeanUtils.copyProperties((Object)reqDTO, (Object)config);
                if (config.getSkuId() == null) {
                    config.setSkuId(null);
                }
                this.autoDeliveryConfigMapper.insert(config);
                log.info("\u521b\u5efa\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u6210\u529f\uff0cID: {}", (Object)config.getId());
            }
            AutoDeliveryConfigRespDTO respDTO = new AutoDeliveryConfigRespDTO();
            BeanUtils.copyProperties((Object)config, (Object)respDTO);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u4fdd\u5b58\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4fdd\u5b58\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<AutoDeliveryConfigRespDTO> getConfig(AutoDeliveryConfigQueryReqDTO reqDTO) {
        try {
            log.info("\u5f00\u59cb\u67e5\u8be2\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e: xianyuAccountId={}, xyGoodsId={}, skuId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getSkuId()});
            XianyuGoodsAutoDeliveryConfig config = null;
            if (reqDTO.getXyGoodsId() != null && !reqDTO.getXyGoodsId().trim().isEmpty()) {
                String skuId = reqDTO.getSkuId();
                if (skuId != null && !skuId.isEmpty()) {
                    config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdAndSkuId(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), skuId);
                }
                if (config == null) {
                    config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId());
                }
            } else {
                List<XianyuGoodsAutoDeliveryConfig> configs = this.autoDeliveryConfigMapper.findByAccountId(reqDTO.getXianyuAccountId());
                XianyuGoodsAutoDeliveryConfig xianyuGoodsAutoDeliveryConfig = config = configs.isEmpty() ? null : configs.get(0);
            }
            if (config == null) {
                return ResultObject.success(null);
            }
            AutoDeliveryConfigRespDTO respDTO = new AutoDeliveryConfigRespDTO();
            BeanUtils.copyProperties((Object)config, (Object)respDTO);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<List<AutoDeliveryConfigRespDTO>> getConfigsByGoodsId(Long xianyuAccountId, String xyGoodsId) {
        try {
            List<XianyuGoodsAutoDeliveryConfig> configs = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsId(xianyuAccountId, xyGoodsId);
            List respDTOs = configs.stream().map(config -> {
                AutoDeliveryConfigRespDTO respDTO = new AutoDeliveryConfigRespDTO();
                BeanUtils.copyProperties((Object)config, (Object)respDTO);
                return respDTO;
            }).collect(Collectors.toList());
            return ResultObject.success(respDTOs);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<List<AutoDeliveryConfigRespDTO>> getConfigsByAccountId(Long xianyuAccountId) {
        try {
            List<XianyuGoodsAutoDeliveryConfig> configs = this.autoDeliveryConfigMapper.findByAccountId(xianyuAccountId);
            List respDTOs = configs.stream().map(config -> {
                AutoDeliveryConfigRespDTO respDTO = new AutoDeliveryConfigRespDTO();
                BeanUtils.copyProperties((Object)config, (Object)respDTO);
                return respDTO;
            }).collect(Collectors.toList());
            return ResultObject.success(respDTOs);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u8d26\u53f7\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u8d26\u53f7\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<Void> deleteConfig(Long xianyuAccountId, String xyGoodsId) {
        try {
            LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)wrapper.eq(XianyuGoodsAutoDeliveryConfig::getXianyuAccountId, (Object)xianyuAccountId)).eq(XianyuGoodsAutoDeliveryConfig::getXyGoodsId, (Object)xyGoodsId);
            int deletedCount = this.autoDeliveryConfigMapper.delete((Wrapper)wrapper);
            if (deletedCount > 0) {
                log.info("\u5220\u9664\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u6210\u529f\uff0c\u8d26\u53f7ID: {}, \u5546\u54c1ID: {}", (Object)xianyuAccountId, (Object)xyGoodsId);
                return ResultObject.success(null);
            }
            return ResultObject.failed("\u672a\u627e\u5230\u5bf9\u5e94\u7684\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e");
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }
}

