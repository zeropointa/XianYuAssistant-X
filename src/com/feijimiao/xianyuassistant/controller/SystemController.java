/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  jakarta.servlet.http.HttpServletRequest
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.ChangePasswordReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.CurrentUserRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.VersionInfoRespDTO;
import com.feijimiao.xianyuassistant.entity.SysUser;
import com.feijimiao.xianyuassistant.service.AuthService;
import com.feijimiao.xianyuassistant.service.bo.ChangePasswordReqBO;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/system"})
@CrossOrigin(origins={"*"})
public class SystemController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SystemController.class);
    @Value(value="${app.version:4.1.0}")
    private String currentVersion;
    private static final String GITHUB_RELEASE_API = "https://api.github.com/repos/zeropointa/XianYuAssistant-X/releases/latest";
    @Autowired
    private AuthService authService;

    @PostMapping(value={"/currentUser"})
    public ResultObject<CurrentUserRespDTO> getCurrentUser(HttpServletRequest request) {
        try {
            Long userId = (Long)request.getAttribute("currentUserId");
            if (userId == null) {
                return ResultObject.unauthorized(null);
            }
            SysUser user = this.authService.getCurrentUser(userId);
            if (user == null) {
                return ResultObject.failed("\u7528\u6237\u4e0d\u5b58\u5728");
            }
            CurrentUserRespDTO respDTO = new CurrentUserRespDTO();
            respDTO.setUsername(user.getUsername());
            respDTO.setLastLoginTime(user.getLastLoginTime());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5f53\u524d\u7528\u6237\u4fe1\u606f\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u5f53\u524d\u7528\u6237\u4fe1\u606f\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/changePassword"})
    public ResultObject<?> changePassword(@RequestBody ChangePasswordReqDTO reqDTO, HttpServletRequest request) {
        try {
            Long userId = (Long)request.getAttribute("currentUserId");
            if (userId == null) {
                return ResultObject.unauthorized(null);
            }
            if (reqDTO.getOldPassword() == null || reqDTO.getOldPassword().trim().isEmpty()) {
                return ResultObject.validateFailed("\u539f\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getNewPassword() == null || reqDTO.getNewPassword().trim().isEmpty()) {
                return ResultObject.validateFailed("\u65b0\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getNewPassword().length() < 6 || reqDTO.getNewPassword().length() > 50) {
                return ResultObject.validateFailed("\u65b0\u5bc6\u7801\u957f\u5ea6\u9700\u57286-50\u4e4b\u95f4");
            }
            if (!reqDTO.getNewPassword().equals(reqDTO.getConfirmPassword())) {
                return ResultObject.validateFailed("\u4e24\u6b21\u5bc6\u7801\u4e0d\u4e00\u81f4");
            }
            ChangePasswordReqBO reqBO = new ChangePasswordReqBO();
            reqBO.setUserId(userId);
            reqBO.setOldPassword(reqDTO.getOldPassword());
            reqBO.setNewPassword(reqDTO.getNewPassword());
            this.authService.changePassword(reqBO);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u4fee\u6539\u5bc6\u7801\u5931\u8d25", (Throwable)e);
            return ResultObject.failed(e.getMessage());
        }
    }

    @GetMapping(value={"/version"})
    public ResultObject<String> getVersion() {
        return ResultObject.success(this.currentVersion);
    }

    @GetMapping(value={"/checkUpdate"})
    public ResultObject<VersionInfoRespDTO> checkUpdate() {
        try {
            VersionInfoRespDTO respDTO = new VersionInfoRespDTO();
            respDTO.setCurrentVersion(this.currentVersion);
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
            HttpRequest httpRequest = HttpRequest.newBuilder().uri(URI.create(GITHUB_RELEASE_API)).timeout(Duration.ofSeconds(15L)).header("Accept", "application/vnd.github+json").header("User-Agent", "XianYuAssistant-X").GET().build();
            HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.body());
                String tagName = root.path("tag_name").asText("");
                String latestVersion = tagName.startsWith("v.") ? tagName.substring(2) : (tagName.startsWith("v") ? tagName.substring(1) : tagName);
                String body = root.path("body").asText("");
                String publishedAt = root.path("published_at").asText("");
                String htmlUrl = root.path("html_url").asText("");
                respDTO.setLatestVersion(latestVersion);
                respDTO.setHasUpdate(this.compareVersion(latestVersion, this.currentVersion) > 0);
                respDTO.setUpdateContent(body);
                respDTO.setPublishedAt(publishedAt);
                respDTO.setDownloadUrl(htmlUrl);
            } else {
                log.warn("GitHub API \u8bf7\u6c42\u5931\u8d25, statusCode: {}", (Object)response.statusCode());
                respDTO.setLatestVersion(this.currentVersion);
                respDTO.setHasUpdate(false);
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u68c0\u67e5\u66f4\u65b0\u5931\u8d25", (Throwable)e);
            VersionInfoRespDTO respDTO = new VersionInfoRespDTO();
            respDTO.setCurrentVersion(this.currentVersion);
            respDTO.setLatestVersion(this.currentVersion);
            respDTO.setHasUpdate(false);
            return ResultObject.success(respDTO);
        }
    }

    private int compareVersion(String v1, String v2) {
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");
        int maxLen = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < maxLen; ++i) {
            int num1 = i < parts1.length ? this.parseVersionPart(parts1[i]) : 0;
            int num2 = i < parts2.length ? this.parseVersionPart(parts2[i]) : 0;
            if (num1 == num2) continue;
            return Integer.compare(num1, num2);
        }
        return 0;
    }

    private int parseVersionPart(String part) {
        if (part == null) {
            return 0;
        }
        String digits = part.trim().replaceAll("[^0-9].*$", "");
        if (digits.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }
}

