/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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
import com.feijimiao.xianyuassistant.controller.dto.GetSettingReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.GetSettingRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.SaveSettingReqDTO;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.SysSettingService;
import com.feijimiao.xianyuassistant.service.bo.GetSettingReqBO;
import com.feijimiao.xianyuassistant.service.bo.GetSettingRespBO;
import com.feijimiao.xianyuassistant.service.bo.SaveSettingReqBO;
import java.util.ArrayList;
import java.util.List;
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
@RequestMapping(value={"/api/setting"})
@CrossOrigin(origins={"*"})
public class SysSettingController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SysSettingController.class);
    @Autowired
    private SysSettingService sysSettingService;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;

    @PostMapping(value={"/get"})
    public ResultObject<GetSettingRespDTO> getSetting(@RequestBody GetSettingReqDTO reqDTO) {
        try {
            if (reqDTO == null || reqDTO.getSettingKey() == null || reqDTO.getSettingKey().trim().isEmpty()) {
                return ResultObject.validateFailed("\u914d\u7f6e\u952e\u4e0d\u80fd\u4e3a\u7a7a");
            }
            GetSettingReqBO reqBO = new GetSettingReqBO();
            reqBO.setSettingKey(reqDTO.getSettingKey());
            GetSettingRespBO respBO = this.sysSettingService.getSetting(reqBO);
            GetSettingRespDTO respDTO = new GetSettingRespDTO();
            if (respBO != null) {
                respDTO.setSettingKey(respBO.getSettingKey());
                respDTO.setSettingValue(respBO.getSettingValue());
                respDTO.setSettingDesc(respBO.getSettingDesc());
            } else {
                respDTO.setSettingKey(reqDTO.getSettingKey());
                respDTO.setSettingValue(null);
                respDTO.setSettingDesc(null);
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/list"})
    public ResultObject<List<GetSettingRespDTO>> getAllSettings() {
        try {
            List<GetSettingRespBO> respBOList = this.sysSettingService.getAllSettings();
            ArrayList<GetSettingRespDTO> result = new ArrayList<GetSettingRespDTO>();
            for (GetSettingRespBO respBO : respBOList) {
                GetSettingRespDTO respDTO = new GetSettingRespDTO();
                respDTO.setSettingKey(respBO.getSettingKey());
                respDTO.setSettingValue(respBO.getSettingValue());
                respDTO.setSettingDesc(respBO.getSettingDesc());
                result.add(respDTO);
            }
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u6240\u6709\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u6240\u6709\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/save"})
    public ResultObject<?> saveSetting(@RequestBody SaveSettingReqDTO reqDTO) {
        try {
            if (reqDTO == null || reqDTO.getSettingKey() == null || reqDTO.getSettingKey().trim().isEmpty()) {
                return ResultObject.validateFailed("\u914d\u7f6e\u952e\u4e0d\u80fd\u4e3a\u7a7a");
            }
            SaveSettingReqBO reqBO = new SaveSettingReqBO();
            reqBO.setSettingKey(reqDTO.getSettingKey());
            reqBO.setSettingValue(reqDTO.getSettingValue());
            reqBO.setSettingDesc(reqDTO.getSettingDesc());
            this.sysSettingService.saveSetting(reqBO);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u4fdd\u5b58\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4fdd\u5b58\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/delete"})
    public ResultObject<?> deleteSetting(@RequestBody GetSettingReqDTO reqDTO) {
        try {
            if (reqDTO == null || reqDTO.getSettingKey() == null || reqDTO.getSettingKey().trim().isEmpty()) {
                return ResultObject.validateFailed("\u914d\u7f6e\u952e\u4e0d\u80fd\u4e3a\u7a7a");
            }
            this.sysSettingService.deleteSetting(reqDTO.getSettingKey());
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/testEmail"})
    public ResultObject<?> testEmail() {
        try {
            if (this.emailNotifyService == null) {
                return ResultObject.failed("\u90ae\u4ef6\u670d\u52a1\u672a\u521d\u59cb\u5316");
            }
            if (!this.emailNotifyService.isEmailConfigured()) {
                return ResultObject.failed("\u90ae\u7bb1\u914d\u7f6e\u4e0d\u5b8c\u6574\uff0c\u8bf7\u5148\u914d\u7f6eSMTP\u4fe1\u606f");
            }
            String error = this.emailNotifyService.sendTestEmail();
            if (error == null) {
                return ResultObject.success("\u6d4b\u8bd5\u90ae\u4ef6\u53d1\u9001\u6210\u529f\uff0c\u8bf7\u68c0\u67e5\u6536\u4ef6\u7bb1");
            }
            return ResultObject.failed(error);
        }
        catch (Exception e) {
            log.error("\u6d4b\u8bd5\u90ae\u7bb1\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6d4b\u8bd5\u90ae\u7bb1\u5931\u8d25: " + e.getMessage());
        }
    }
}

