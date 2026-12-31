/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.QRLoginGenerateReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.QRLoginResponse;
import com.feijimiao.xianyuassistant.controller.dto.QRStatusResponse;
import com.feijimiao.xianyuassistant.service.QRLoginService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/qrlogin"})
@CrossOrigin(origins={"*"})
public class QRLoginController {
    @Autowired
    private QRLoginService qrLoginService;

    @PostMapping(value={"/generate"})
    public ResultObject<QRLoginResponse> generateQRCode(@RequestBody(required=false) QRLoginGenerateReqDTO reqDTO) {
        Long targetAccountId = reqDTO == null ? null : reqDTO.getTargetAccountId();
        return ResultObject.success(this.qrLoginService.generateQRCode(targetAccountId));
    }

    @PostMapping(value={"/status/{sessionId}"})
    public ResultObject<QRStatusResponse> getSessionStatus(@PathVariable String sessionId) {
        return ResultObject.success(this.qrLoginService.getSessionStatus(sessionId));
    }

    @PostMapping(value={"/cookies/{sessionId}"})
    public ResultObject<Map<String, String>> getSessionCookies(@PathVariable String sessionId) {
        return ResultObject.success(this.qrLoginService.getSessionCookies(sessionId));
    }

    @PostMapping(value={"/cleanup"})
    public ResultObject<Void> cleanupExpiredSessions() {
        this.qrLoginService.cleanupExpiredSessions();
        return ResultObject.success(null, "\u6e05\u7406\u5b8c\u6210");
    }
}

