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
import com.feijimiao.xianyuassistant.controller.dto.KamiBatchImportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiConfigRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiExportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemQueryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemRespDTO;
import com.feijimiao.xianyuassistant.service.KamiConfigService;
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
@RequestMapping(value={"/api/kami-config"})
@CrossOrigin(origins={"*"})
public class KamiConfigController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KamiConfigController.class);
    @Autowired
    private KamiConfigService kamiConfigService;

    @PostMapping(value={"/save"})
    public ResultObject<KamiConfigRespDTO> saveOrUpdateConfig(@Valid @RequestBody KamiConfigReqDTO reqDTO) {
        try {
            log.info("\u4fdd\u5b58\u5361\u5bc6\u914d\u7f6e\u8bf7\u6c42: id={}, xianyuAccountId={}", (Object)reqDTO.getId(), (Object)reqDTO.getXianyuAccountId());
            return this.kamiConfigService.createOrUpdateConfig(reqDTO);
        }
        catch (Exception e) {
            log.error("\u4fdd\u5b58\u5361\u5bc6\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4fdd\u5b58\u5361\u5bc6\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/list"})
    public ResultObject<List<KamiConfigRespDTO>> getConfigsByAccountId(@RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            return this.kamiConfigService.getConfigsByAccountId(xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/detail"})
    public ResultObject<KamiConfigRespDTO> getConfigById(@RequestParam(value="id") Long id, @RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            return this.kamiConfigService.getConfigById(id, xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u8be6\u60c5\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u8be6\u60c5\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/delete"})
    public ResultObject<Void> deleteConfig(@RequestParam(value="id") Long id, @RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            return this.kamiConfigService.deleteConfig(id, xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5361\u5bc6\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5361\u5bc6\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/add"})
    public ResultObject<KamiItemRespDTO> addKamiItem(@Valid @RequestBody KamiItemReqDTO reqDTO) {
        try {
            return this.kamiConfigService.addKamiItem(reqDTO);
        }
        catch (Exception e) {
            log.error("\u6dfb\u52a0\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6dfb\u52a0\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/batchImport"})
    public ResultObject<Integer> batchImportKamiItems(@Valid @RequestBody KamiBatchImportReqDTO reqDTO) {
        try {
            return this.kamiConfigService.batchImportKamiItems(reqDTO);
        }
        catch (Exception e) {
            log.error("\u6279\u91cf\u5bfc\u5165\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6279\u91cf\u5bfc\u5165\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/list"})
    public ResultObject<List<KamiItemRespDTO>> getKamiItemsByConfigId(@RequestParam(value="kamiConfigId") Long kamiConfigId, @RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            return this.kamiConfigService.getKamiItemsByConfigId(kamiConfigId, xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/query"})
    public ResultObject<List<KamiItemRespDTO>> queryKamiItems(@RequestBody KamiItemQueryReqDTO reqDTO) {
        try {
            return this.kamiConfigService.getKamiItemsByConfigIdWithFilter(reqDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/delete"})
    public ResultObject<Void> deleteKamiItem(@RequestParam(value="id") Long id, @RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            return this.kamiConfigService.deleteKamiItem(id, xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/reset"})
    public ResultObject<Void> resetKamiItem(@RequestParam(value="id") Long id, @RequestParam(value="xianyuAccountId") Long xianyuAccountId) {
        try {
            return this.kamiConfigService.resetKamiItem(id, xianyuAccountId);
        }
        catch (Exception e) {
            log.error("\u91cd\u7f6e\u5361\u5bc6\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u91cd\u7f6e\u5361\u5bc6\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/item/export"})
    public ResultObject<List<KamiItemRespDTO>> exportKamiItems(@RequestBody KamiExportReqDTO reqDTO) {
        try {
            return this.kamiConfigService.exportKamiItems(reqDTO);
        }
        catch (Exception e) {
            log.error("\u5bfc\u51fa\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5bfc\u51fa\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }
}

