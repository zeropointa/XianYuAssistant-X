/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.http.HttpServletRequest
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

import com.feijimiao.xianyuassistant.annotation.NoAuth;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.CheckUserExistsRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.LoginReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.LoginRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.RegisterReqDTO;
import com.feijimiao.xianyuassistant.service.AuthService;
import com.feijimiao.xianyuassistant.service.bo.CheckUserExistsRespBO;
import com.feijimiao.xianyuassistant.service.bo.LoginReqBO;
import com.feijimiao.xianyuassistant.service.bo.LoginRespBO;
import com.feijimiao.xianyuassistant.service.bo.RegisterReqBO;
import jakarta.servlet.http.HttpServletRequest;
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
@RequestMapping(value={"/api/login"})
@CrossOrigin(origins={"*"})
@NoAuth
public class LoginController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);
    @Autowired
    private AuthService authService;

    @PostMapping(value={"/checkUserExists"})
    public ResultObject<CheckUserExistsRespDTO> checkUserExists() {
        try {
            CheckUserExistsRespBO respBO = this.authService.checkUserExists();
            CheckUserExistsRespDTO respDTO = new CheckUserExistsRespDTO();
            respDTO.setExists(respBO.getExists());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u68c0\u67e5\u7528\u6237\u5b58\u5728\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u68c0\u67e5\u7528\u6237\u5b58\u5728\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/register"})
    public ResultObject<LoginRespDTO> register(@RequestBody RegisterReqDTO reqDTO, HttpServletRequest request) {
        try {
            if (reqDTO.getUsername() == null || reqDTO.getUsername().trim().isEmpty()) {
                return ResultObject.validateFailed("\u7528\u6237\u540d\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getPassword() == null || reqDTO.getPassword().trim().isEmpty()) {
                return ResultObject.validateFailed("\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getConfirmPassword() == null || !reqDTO.getPassword().equals(reqDTO.getConfirmPassword())) {
                return ResultObject.validateFailed("\u4e24\u6b21\u5bc6\u7801\u4e0d\u4e00\u81f4");
            }
            if (reqDTO.getUsername().length() < 3 || reqDTO.getUsername().length() > 20) {
                return ResultObject.validateFailed("\u7528\u6237\u540d\u957f\u5ea6\u9700\u57283-20\u4e4b\u95f4");
            }
            if (reqDTO.getPassword().length() < 6 || reqDTO.getPassword().length() > 50) {
                return ResultObject.validateFailed("\u5bc6\u7801\u957f\u5ea6\u9700\u57286-50\u4e4b\u95f4");
            }
            RegisterReqBO reqBO = new RegisterReqBO();
            reqBO.setUsername(reqDTO.getUsername().trim());
            reqBO.setPassword(reqDTO.getPassword());
            LoginRespBO respBO = this.authService.register(reqBO);
            LoginRespDTO respDTO = new LoginRespDTO();
            respDTO.setToken(respBO.getToken());
            respDTO.setUsername(respBO.getUsername());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u6ce8\u518c\u5931\u8d25", (Throwable)e);
            return ResultObject.failed(e.getMessage());
        }
    }

    @PostMapping(value={"/login"})
    public ResultObject<LoginRespDTO> login(@RequestBody LoginReqDTO reqDTO, HttpServletRequest request) {
        try {
            String ip = this.getClientIp(request);
            if (!this.authService.checkLoginAttempt(ip)) {
                return ResultObject.failed("\u767b\u5f55\u9519\u8bef\u6b21\u6570\u8fc7\u591a\uff0c\u8bf710\u5206\u949f\u540e\u518d\u8bd5");
            }
            if (reqDTO.getUsername() == null || reqDTO.getUsername().trim().isEmpty()) {
                return ResultObject.validateFailed("\u7528\u6237\u540d\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getPassword() == null || reqDTO.getPassword().trim().isEmpty()) {
                return ResultObject.validateFailed("\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a");
            }
            String deviceId = request.getHeader("User-Agent");
            if (deviceId != null && deviceId.length() > 100) {
                deviceId = deviceId.substring(0, 100);
            }
            LoginReqBO reqBO = new LoginReqBO();
            reqBO.setUsername(reqDTO.getUsername().trim());
            reqBO.setPassword(reqDTO.getPassword());
            reqBO.setIp(ip);
            reqBO.setDeviceId(deviceId);
            LoginRespBO respBO = this.authService.login(reqBO);
            this.authService.clearLoginFailure(ip);
            LoginRespDTO respDTO = new LoginRespDTO();
            respDTO.setToken(respBO.getToken());
            respDTO.setUsername(respBO.getUsername());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u767b\u5f55\u5931\u8d25", (Throwable)e);
            String ip = this.getClientIp(request);
            this.authService.recordLoginFailure(ip);
            return ResultObject.failed(e.getMessage());
        }
    }

    @PostMapping(value={"/logout"})
    public ResultObject<?> logout(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            this.authService.logout(token);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u9000\u51fa\u767b\u5f55\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u9000\u51fa\u767b\u5f55\u5931\u8d25: " + e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}

