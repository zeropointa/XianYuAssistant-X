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
 *  org.springframework.context.ApplicationContext
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.BatchWebSocketStatusDTO;
import com.feijimiao.xianyuassistant.controller.dto.StartupStatusDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateCookieReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateCookieRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuCookie;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.exception.CaptchaRequiredException;
import com.feijimiao.xianyuassistant.exception.CookieExpiredException;
import com.feijimiao.xianyuassistant.exception.CookieNotFoundException;
import com.feijimiao.xianyuassistant.exception.TokenInvalidException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuCookieMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.AccountStartupCoordinator;
import com.feijimiao.xianyuassistant.service.AutoReplyDelayService;
import com.feijimiao.xianyuassistant.service.CookieRefreshService;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import com.feijimiao.xianyuassistant.service.SentMessageSaveService;
import com.feijimiao.xianyuassistant.service.TokenRefreshService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.service.WebSocketTokenService;
import com.feijimiao.xianyuassistant.utils.SensitiveMaskUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/websocket"})
@CrossOrigin(origins={"*"})
public class WebSocketController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(WebSocketController.class);
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private AccountStartupCoordinator accountStartupCoordinator;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuCookieMapper batchCookieMapper;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private TokenRefreshService tokenRefreshService;
    @Autowired
    private CookieRefreshService cookieRefreshService;
    @Autowired
    private SentMessageSaveService sentMessageSaveService;
    @Autowired
    private AutoReplyDelayService autoReplyDelayService;
    @Autowired
    private OperationLogService operationLogService;

    @GetMapping(value={"/startupStatus"})
    public ResultObject<StartupStatusDTO> getStartupStatus() {
        return ResultObject.success(this.accountStartupCoordinator.getStartupStatus());
    }

    @PostMapping(value={"/startAll"})
    public ResultObject<StartupStatusDTO> startAllEnabledAccounts() {
        try {
            return ResultObject.success(this.accountStartupCoordinator.triggerStartAllEnabledAccounts(), "\u5df2\u63d0\u4ea4\u8d26\u53f7\u9519\u5cf0\u542f\u52a8\u4efb\u52a1");
        }
        catch (Exception e) {
            log.error("\u63d0\u4ea4\u5168\u90e8\u8d26\u53f7\u9519\u5cf0\u542f\u52a8\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u63d0\u4ea4\u5168\u90e8\u8d26\u53f7\u9519\u5cf0\u542f\u52a8\u5931\u8d25");
        }
    }

    @PostMapping(value={"/stopAll"})
    public ResultObject<Integer> stopAllAccounts() {
        try {
            return ResultObject.success(this.accountStartupCoordinator.stopAllAccounts(), "\u5df2\u505c\u6b62\u5168\u90e8\u5728\u7ebf\u8d26\u53f7");
        }
        catch (Exception e) {
            log.error("\u505c\u6b62\u5168\u90e8\u8d26\u53f7\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u505c\u6b62\u5168\u90e8\u8d26\u53f7\u5931\u8d25");
        }
    }

    @GetMapping(value={"/status/batch"})
    public ResultObject<List<BatchWebSocketStatusDTO>> getBatchWebSocketStatus() {
        try {
            List accounts = this.accountMapper.selectList((Wrapper)new LambdaQueryWrapper().orderByAsc(XianyuAccount::getId));
            ArrayList<BatchWebSocketStatusDTO> items = new ArrayList<BatchWebSocketStatusDTO>(accounts.size());
            Map<Long, Boolean> connectionStates = this.webSocketService.getAllConnectionStates();
            for (XianyuAccount account : accounts) {
                BatchWebSocketStatusDTO item = new BatchWebSocketStatusDTO();
                Long accountId = account.getId();
                item.setXianyuAccountId(accountId);
                item.setAccountNote(account.getAccountNote());
                item.setUnb(account.getUnb());
                item.setAccountStatus(account.getStatus());
                item.setAutoConnect(account.getAutoConnect() == null ? 1 : account.getAutoConnect());
                item.setConnected(Boolean.TRUE.equals(connectionStates.get(accountId)) || this.webSocketService.isConnected(accountId));
                XianyuCookie cookie = (XianyuCookie)this.batchCookieMapper.selectOne((Wrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1"));
                item.setCookieStatus(cookie == null ? null : cookie.getCookieStatus());
                item.setHasWebsocketToken(cookie != null && cookie.getWebsocketToken() != null && !cookie.getWebsocketToken().isBlank());
                item.setTokenExpireTime(cookie == null || cookie.getTokenExpireTime() == null ? 0L : cookie.getTokenExpireTime());
                try {
                    Map<String, Object> risk = this.riskGuardService.getRiskStatus(accountId);
                    Object level = risk.get("riskLevel");
                    Object reason = risk.get("riskReason");
                    item.setRiskLevel(level == null ? "NORMAL" : String.valueOf(level));
                    item.setRiskReason(SensitiveMaskUtils.maskText(reason == null ? null : String.valueOf(reason)));
                }
                catch (Exception e) {
                    log.warn("\u8bfb\u53d6\u8d26\u53f7\u98ce\u63a7\u72b6\u6001\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
                    item.setRiskLevel("NORMAL");
                    item.setRiskReason(null);
                }
                List<XianyuGoodsConfig> configs = this.goodsConfigMapper.selectByAccountId(accountId);
                item.setAutoDeliveryOn(configs != null && configs.stream().anyMatch(config -> config.getXianyuAutoDeliveryOn() != null && config.getXianyuAutoDeliveryOn() == 1));
                item.setAutoReplyOn(configs != null && configs.stream().anyMatch(config -> config.getXianyuAutoReplyOn() != null && config.getXianyuAutoReplyOn() == 1));
                items.add(item);
            }
            return ResultObject.success(items);
        }
        catch (Exception e) {
            log.error("\u6279\u91cf\u67e5\u8be2WebSocket\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6279\u91cf\u67e5\u8be2WebSocket\u72b6\u6001\u5931\u8d25");
        }
    }

    @PostMapping(value={"/start"})
    public ResultObject<CaptchaInfoDTO> startWebSocket(@RequestBody StartWebSocketReqDTO reqDTO) {
        try {
            log.info("\u542f\u52a8WebSocket\u8bf7\u6c42: xianyuAccountId={}, \u624b\u52a8Token={}", (Object)reqDTO.getXianyuAccountId(), (Object)(reqDTO.getAccessToken() != null ? "\u5df2\u63d0\u4f9b" : "\u672a\u63d0\u4f9b"));
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean success = reqDTO.getAccessToken() != null && !reqDTO.getAccessToken().isEmpty() ? this.webSocketService.startWebSocketWithToken(reqDTO.getXianyuAccountId(), reqDTO.getAccessToken()) : this.webSocketService.startWebSocket(reqDTO.getXianyuAccountId());
            if (success) {
                return ResultObject.success(null, "WebSocket\u8fde\u63a5\u5df2\u542f\u52a8");
            }
            String errorMessage = this.getDetailedErrorMessage(reqDTO.getXianyuAccountId());
            return ResultObject.failed(errorMessage);
        }
        catch (CaptchaRequiredException e) {
            log.warn("\u26a0\ufe0f \u9700\u8981\u6ed1\u5757\u9a8c\u8bc1: accountId={}, url={}", (Object)reqDTO.getXianyuAccountId(), (Object)e.getCaptchaUrl());
            CaptchaInfoDTO captchaInfo = new CaptchaInfoDTO();
            captchaInfo.setNeedCaptcha(true);
            captchaInfo.setCaptchaUrl(e.getCaptchaUrl());
            captchaInfo.setMessage("\u68c0\u6d4b\u5230\u8d26\u53f7\u9700\u8981\u5b8c\u6210\u6ed1\u5757\u9a8c\u8bc1\u3002\u8bf7\u5b8c\u6210\u9a8c\u8bc1\u540e\u66f4\u65b0Cookie\uff0c\u70b9\u51fb\u542f\u52a8\u8fde\u63a5\u4f1a\u81ea\u52a8\u66f4\u65b0Token\uff0c\u6ed1\u5757\u6821\u9a8c\u751f\u6548\u4f1a\u5ef6\u8fdf\uff0c\u7a0d\u7b49\u7247\u523b\u4f1a\u81ea\u52a8\u8fde\u63a5\u3002");
            log.info("\ud83d\udccb \u6ed1\u5757\u9a8c\u8bc1\u4fe1\u606f:");
            log.info("   - \u8d26\u53f7ID: {}", (Object)reqDTO.getXianyuAccountId());
            log.info("   - \u9a8c\u8bc1URL: {}", (Object)e.getCaptchaUrl());
            log.info("   - \u63d0\u793a: \u8bf7\u8bbf\u95ee https://www.goofish.com/im \u5b8c\u6210\u9a8c\u8bc1\u540e\u624b\u52a8\u66f4\u65b0Cookie\u548cToken");
            ResultObject<CaptchaInfoDTO> result = new ResultObject<CaptchaInfoDTO>(1001, "\u9700\u8981\u6ed1\u5757\u9a8c\u8bc1", captchaInfo);
            return result;
        }
        catch (CookieNotFoundException e) {
            log.error("Cookie\u672a\u627e\u5230: accountId={}", (Object)reqDTO.getXianyuAccountId());
            return ResultObject.failed("WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1a" + e.getMessage());
        }
        catch (CookieExpiredException e) {
            log.error("Cookie\u5df2\u8fc7\u671f: accountId={}", (Object)reqDTO.getXianyuAccountId());
            return ResultObject.failed("WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1a" + e.getMessage());
        }
        catch (TokenInvalidException e) {
            log.error("Token\u65e0\u6548: accountId={}", (Object)reqDTO.getXianyuAccountId());
            return ResultObject.failed("WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1a" + e.getMessage());
        }
        catch (Exception e) {
            log.error("\u542f\u52a8WebSocket\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u542f\u52a8WebSocket\u5931\u8d25: " + e.getMessage());
        }
    }

    private String getDetailedErrorMessage(Long xianyuAccountId) {
        try {
            XianyuCookieMapper cookieMapper = (XianyuCookieMapper)this.applicationContext.getBean(XianyuCookieMapper.class);
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)xianyuAccountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie == null) {
                return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1a\u672a\u627e\u5230\u8d26\u53f7Cookie\uff0c\u8bf7\u5148\u914d\u7f6eCookie";
            }
            if (cookie.getCookieStatus() != null && cookie.getCookieStatus() == 2) {
                return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1aCookie\u5df2\u8fc7\u671f\uff0c\u8bf7\u66f4\u65b0Cookie\u540e\u91cd\u8bd5";
            }
            if (cookie.getCookieStatus() != null && cookie.getCookieStatus() == 3) {
                return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1aCookie\u5df2\u5931\u6548\uff0c\u8bf7\u91cd\u65b0\u83b7\u53d6Cookie";
            }
            if (cookie.getCookieText() == null || cookie.getCookieText().trim().isEmpty()) {
                return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1aCookie\u5185\u5bb9\u4e3a\u7a7a\uff0c\u8bf7\u91cd\u65b0\u914d\u7f6eCookie";
            }
            if (cookie.getWebsocketToken() != null && !cookie.getWebsocketToken().isEmpty()) {
                if (cookie.getTokenExpireTime() != null) {
                    long now = System.currentTimeMillis();
                    if (cookie.getTokenExpireTime() <= now) {
                        return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1aWebSocket Token\u5df2\u8fc7\u671f\uff0c\u7cfb\u7edf\u5c06\u81ea\u52a8\u5237\u65b0Token\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5";
                    }
                }
                return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1aWebSocket Token\u65e0\u6548\u6216\u8fde\u63a5\u88ab\u62d2\u7edd\uff0c\u8bf7\u5c1d\u8bd5\u66f4\u65b0Cookie\u6216\u7a0d\u540e\u91cd\u8bd5";
            }
            return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1a\u65e0\u6cd5\u83b7\u53d6WebSocket Token\uff0c\u8bf7\u68c0\u67e5Cookie\u662f\u5426\u6709\u6548\u6216\u7a0d\u540e\u91cd\u8bd5";
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8be6\u7ec6\u9519\u8bef\u4fe1\u606f\u5931\u8d25", (Throwable)e);
            return "WebSocket\u8fde\u63a5\u542f\u52a8\u5931\u8d25\uff1a\u7cfb\u7edf\u9519\u8bef\uff0c\u8bf7\u67e5\u770b\u65e5\u5fd7\u83b7\u53d6\u8be6\u7ec6\u4fe1\u606f";
        }
    }

    @PostMapping(value={"/stop"})
    public ResultObject<String> stopWebSocket(@RequestBody StopWebSocketReqDTO reqDTO) {
        try {
            log.info("\u505c\u6b62WebSocket\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean success = this.webSocketService.stopWebSocket(reqDTO.getXianyuAccountId());
            if (success) {
                return ResultObject.success("WebSocket\u8fde\u63a5\u5df2\u505c\u6b62");
            }
            return ResultObject.failed("WebSocket\u8fde\u63a5\u505c\u6b62\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u505c\u6b62WebSocket\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u505c\u6b62WebSocket\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/sendMessage"})
    public ResultObject<String> sendMessage(@RequestBody SendMessageReqDTO reqDTO) {
        try {
            log.info("\u53d1\u9001\u6d88\u606f\u8bf7\u6c42: xianyuAccountId={}, cid={}, toId={}, textLength={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getCid(), reqDTO.getToId(), reqDTO.getText() == null ? 0 : reqDTO.getText().length()});
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getCid() == null || reqDTO.getCid().isEmpty()) {
                return ResultObject.failed("\u4f1a\u8bddID(cid)\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getToId() == null || reqDTO.getToId().isEmpty()) {
                return ResultObject.failed("\u63a5\u6536\u65b9ID(toId)\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getText() == null || reqDTO.getText().isEmpty()) {
                return ResultObject.failed("\u6d88\u606f\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (!this.webSocketService.isConnected(reqDTO.getXianyuAccountId())) {
                return ResultObject.failed("WebSocket\u672a\u8fde\u63a5\uff0c\u8bf7\u5148\u542f\u52a8\u8fde\u63a5");
            }
            boolean success = this.webSocketService.sendMessage(reqDTO.getXianyuAccountId(), reqDTO.getCid(), reqDTO.getToId(), reqDTO.getText());
            if (success) {
                this.sentMessageSaveService.saveManualReply(reqDTO.getXianyuAccountId(), reqDTO.getCid(), reqDTO.getToId(), reqDTO.getText(), reqDTO.getXyGoodsId());
                String sId = reqDTO.getToId() + "@goofish";
                this.autoReplyDelayService.recordSellerManualReply(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), sId);
                return ResultObject.success("\u6d88\u606f\u53d1\u9001\u6210\u529f");
            }
            return ResultObject.failed("\u6d88\u606f\u53d1\u9001\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u6d88\u606f\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u53d1\u9001\u6d88\u606f\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/sendImageMessage"})
    public ResultObject<String> sendImageMessage(@RequestBody SendImageMessageReqDTO reqDTO) {
        try {
            log.info("\u53d1\u9001\u56fe\u7247\u6d88\u606f\u8bf7\u6c42: xianyuAccountId={}, cid={}, toId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getCid(), reqDTO.getToId()});
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getCid() == null || reqDTO.getCid().isEmpty()) {
                return ResultObject.failed("\u4f1a\u8bddID(cid)\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getToId() == null || reqDTO.getToId().isEmpty()) {
                return ResultObject.failed("\u63a5\u6536\u65b9ID(toId)\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getImageUrl() == null || reqDTO.getImageUrl().isEmpty()) {
                return ResultObject.failed("\u56fe\u7247URL\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (!this.webSocketService.isConnected(reqDTO.getXianyuAccountId())) {
                return ResultObject.failed("WebSocket\u672a\u8fde\u63a5\uff0c\u8bf7\u5148\u542f\u52a8\u8fde\u63a5");
            }
            int width = reqDTO.getWidth() != null && reqDTO.getWidth() > 0 ? reqDTO.getWidth() : 800;
            int height = reqDTO.getHeight() != null && reqDTO.getHeight() > 0 ? reqDTO.getHeight() : 600;
            boolean success = this.webSocketService.sendImageMessage(reqDTO.getXianyuAccountId(), reqDTO.getCid(), reqDTO.getToId(), reqDTO.getImageUrl(), width, height);
            if (success) {
                this.sentMessageSaveService.saveManualImageReply(reqDTO.getXianyuAccountId(), reqDTO.getCid(), reqDTO.getToId(), reqDTO.getImageUrl(), reqDTO.getXyGoodsId());
                String sId = reqDTO.getToId() + "@goofish";
                this.autoReplyDelayService.recordSellerManualReply(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), sId);
                return ResultObject.success("\u56fe\u7247\u6d88\u606f\u53d1\u9001\u6210\u529f");
            }
            return ResultObject.failed("\u56fe\u7247\u6d88\u606f\u53d1\u9001\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u53d1\u9001\u56fe\u7247\u6d88\u606f\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u53d1\u9001\u56fe\u7247\u6d88\u606f\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/status"})
    public ResultObject<WebSocketStatusRespDTO> getWebSocketStatus(@RequestBody GetWebSocketStatusReqDTO reqDTO) {
        try {
            log.debug("\u67e5\u8be2WebSocket\u72b6\u6001: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean connected = this.webSocketService.isConnected(reqDTO.getXianyuAccountId());
            WebSocketStatusRespDTO respDTO = new WebSocketStatusRespDTO();
            respDTO.setXianyuAccountId(reqDTO.getXianyuAccountId());
            respDTO.setConnected(connected);
            respDTO.setStatus(connected ? "\u5df2\u8fde\u63a5" : "\u672a\u8fde\u63a5");
            AccountService accountService = (AccountService)this.applicationContext.getBean(AccountService.class);
            XianyuCookieMapper cookieMapper = (XianyuCookieMapper)this.applicationContext.getBean(XianyuCookieMapper.class);
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)reqDTO.getXianyuAccountId())).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie != null) {
                respDTO.setCookieStatus(cookie.getCookieStatus());
                respDTO.setCookieText(cookie.getCookieText());
                respDTO.setMH5Tk(cookie.getMH5Tk());
                respDTO.setWebsocketToken(cookie.getWebsocketToken());
                respDTO.setTokenExpireTime(cookie.getTokenExpireTime());
                StringBuilder statusInfo = new StringBuilder();
                statusInfo.append("\u8d26\u53f7ID=").append(reqDTO.getXianyuAccountId());
                statusInfo.append(", \u8fde\u63a5=").append(connected ? "\u2705" : "\u274c");
                statusInfo.append(", Cookie=").append(this.getCookieStatusText(cookie.getCookieStatus()));
                statusInfo.append(", Token=").append(cookie.getWebsocketToken() != null ? "\u2705" : "\u274c");
                if (cookie.getTokenExpireTime() != null) {
                    long now = System.currentTimeMillis();
                    long remaining = cookie.getTokenExpireTime() - now;
                    if (remaining > 0L) {
                        statusInfo.append(", \u5269\u4f59").append(remaining / 1000L).append("\u79d2");
                    } else {
                        statusInfo.append(", Token\u5df2\u8fc7\u671f");
                    }
                }
                log.debug("\u2705 WebSocket\u72b6\u6001: {}", (Object)statusInfo);
            } else {
                respDTO.setCookieStatus(null);
                respDTO.setCookieText(null);
                respDTO.setWebsocketToken(null);
                respDTO.setTokenExpireTime(null);
                log.warn("\u26a0\ufe0f WebSocket\u72b6\u6001: \u8d26\u53f7ID={}, \u8fde\u63a5={}, Cookie=\u672a\u627e\u5230", (Object)reqDTO.getXianyuAccountId(), (Object)(connected ? "\u2705" : "\u274c"));
            }
            XianyuGoodsConfigMapper goodsConfigMapper = (XianyuGoodsConfigMapper)this.applicationContext.getBean(XianyuGoodsConfigMapper.class);
            try {
                List<XianyuGoodsConfig> configs = goodsConfigMapper.selectByAccountId(reqDTO.getXianyuAccountId());
                boolean hasAutoDelivery = configs != null && configs.stream().anyMatch(c -> c.getXianyuAutoDeliveryOn() != null && c.getXianyuAutoDeliveryOn() == 1);
                boolean hasAutoReply = configs != null && configs.stream().anyMatch(c -> c.getXianyuAutoReplyOn() != null && c.getXianyuAutoReplyOn() == 1);
                respDTO.setAutoDeliveryOn(hasAutoDelivery);
                respDTO.setAutoReplyOn(hasAutoReply);
            }
            catch (Exception e) {
                respDTO.setAutoDeliveryOn(null);
                respDTO.setAutoReplyOn(null);
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2WebSocket\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2WebSocket\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    private String getCookieStatusText(Integer cookieStatus) {
        if (cookieStatus == null) {
            return "\u672a\u77e5";
        }
        switch (cookieStatus) {
            case 1: {
                return "\u2705 \u6709\u6548";
            }
            case 2: {
                return "\u26a0\ufe0f \u5df2\u8fc7\u671f";
            }
            case 3: {
                return "\u274c \u5df2\u5931\u6548";
            }
        }
        return "\u672a\u77e5\u72b6\u6001(" + cookieStatus + ")";
    }

    @PostMapping(value={"/clearCaptchaWait"})
    public ResultObject<String> clearCaptchaWait(@RequestBody ClearCaptchaWaitReqDTO reqDTO) {
        try {
            log.info("\u6e05\u9664\u9a8c\u8bc1\u7b49\u5f85\u72b6\u6001: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            WebSocketTokenService tokenService = (WebSocketTokenService)this.applicationContext.getBean(WebSocketTokenService.class);
            tokenService.clearCaptchaWait(reqDTO.getXianyuAccountId());
            return ResultObject.success("\u9a8c\u8bc1\u7b49\u5f85\u72b6\u6001\u5df2\u6e05\u9664\uff0c\u53ef\u4ee5\u91cd\u65b0\u8bf7\u6c42");
        }
        catch (Exception e) {
            log.error("\u6e05\u9664\u9a8c\u8bc1\u7b49\u5f85\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6e05\u9664\u9a8c\u8bc1\u7b49\u5f85\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateCookie"})
    public ResultObject<UpdateCookieRespDTO> updateCookie(@RequestBody UpdateCookieReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0Cookie\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getCookieText() == null || reqDTO.getCookieText().trim().isEmpty()) {
                return ResultObject.failed("Cookie\u4e0d\u80fd\u4e3a\u7a7a");
            }
            XianyuAccountMapper accountMapper = (XianyuAccountMapper)this.applicationContext.getBean(XianyuAccountMapper.class);
            XianyuAccount account = (XianyuAccount)accountMapper.selectById(reqDTO.getXianyuAccountId());
            if (account == null) {
                return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            String unb = this.extractUnbFromCookie(reqDTO.getCookieText());
            if (unb == null || unb.isEmpty()) {
                return ResultObject.failed("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6UNB\u4fe1\u606f\uff0c\u8bf7\u786e\u4fddCookie\u5305\u542bunb\u5b57\u6bb5");
            }
            AccountService accountService = (AccountService)this.applicationContext.getBean(AccountService.class);
            accountService.updateAccountCookie(reqDTO.getXianyuAccountId(), unb, reqDTO.getCookieText());
            this.operationLogService.log(reqDTO.getXianyuAccountId(), "UPDATE", "COOKIE", "Cookie\u624b\u52a8\u66f4\u65b0\u6210\u529f", 1, "COOKIE", String.valueOf(reqDTO.getXianyuAccountId()), null, null, null, null);
            UpdateCookieRespDTO respDTO = new UpdateCookieRespDTO();
            respDTO.setMessage("Cookie\u66f4\u65b0\u6210\u529f");
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0Cookie\u5931\u8d25", (Throwable)e);
            this.operationLogService.log(reqDTO.getXianyuAccountId(), "UPDATE", "COOKIE", "Cookie\u624b\u52a8\u66f4\u65b0\u5931\u8d25", 0, "COOKIE", String.valueOf(reqDTO.getXianyuAccountId()), null, null, e.getMessage(), null);
            return ResultObject.failed("\u66f4\u65b0Cookie\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/refreshToken"})
    public ResultObject<RefreshTokenRespDTO> refreshToken(@RequestBody RefreshTokenReqDTO reqDTO) {
        try {
            log.info("\u624b\u52a8\u5237\u65b0Token\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            RefreshTokenRespDTO respDTO = new RefreshTokenRespDTO();
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0_m_h5_tk token...", (Object)reqDTO.getXianyuAccountId());
            boolean mh5tkSuccess = this.tokenRefreshService.refreshMh5tkToken(reqDTO.getXianyuAccountId());
            respDTO.setMh5tkRefreshed(mh5tkSuccess);
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0WebSocket token...", (Object)reqDTO.getXianyuAccountId());
            boolean wsTokenSuccess = this.tokenRefreshService.refreshWebSocketToken(reqDTO.getXianyuAccountId());
            respDTO.setWsTokenRefreshed(wsTokenSuccess);
            if (mh5tkSuccess && wsTokenSuccess) {
                respDTO.setMessage("\u2705 \u6240\u6709Token\u5237\u65b0\u6210\u529f");
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u6240\u6709Token\u5237\u65b0\u6210\u529f", (Object)reqDTO.getXianyuAccountId());
                this.operationLogService.log(reqDTO.getXianyuAccountId(), "REFRESH", "TOKEN", "Token\u624b\u52a8\u5237\u65b0\u6210\u529f", 1, "TOKEN", String.valueOf(reqDTO.getXianyuAccountId()), null, null, null, null);
                return ResultObject.success(respDTO);
            }
            if (mh5tkSuccess || wsTokenSuccess) {
                respDTO.setMessage("\u26a0\ufe0f \u90e8\u5206Token\u5237\u65b0\u6210\u529f");
                log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f \u90e8\u5206Token\u5237\u65b0\u6210\u529f", (Object)reqDTO.getXianyuAccountId());
                this.operationLogService.log(reqDTO.getXianyuAccountId(), "REFRESH", "TOKEN", "Token\u90e8\u5206\u5237\u65b0\u6210\u529f", 2, "TOKEN", String.valueOf(reqDTO.getXianyuAccountId()), null, null, "_m_h5_tk=" + mh5tkSuccess + ", ws=" + wsTokenSuccess, null);
                return ResultObject.success(respDTO);
            }
            respDTO.setMessage("\u274c Token\u5237\u65b0\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5Cookie\u662f\u5426\u6709\u6548");
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c Token\u5237\u65b0\u5931\u8d25", (Object)reqDTO.getXianyuAccountId());
            this.operationLogService.log(reqDTO.getXianyuAccountId(), "REFRESH", "TOKEN", "Token\u624b\u52a8\u5237\u65b0\u5931\u8d25", 0, "TOKEN", String.valueOf(reqDTO.getXianyuAccountId()), null, null, "Cookie\u53ef\u80fd\u65e0\u6548", null);
            return ResultObject.failed("Token\u5237\u65b0\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5Cookie\u662f\u5426\u6709\u6548");
        }
        catch (Exception e) {
            log.error("\u624b\u52a8\u5237\u65b0Token\u5f02\u5e38: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId(), (Object)e);
            this.operationLogService.log(reqDTO.getXianyuAccountId(), "REFRESH", "TOKEN", "Token\u624b\u52a8\u5237\u65b0\u5f02\u5e38", 0, "TOKEN", String.valueOf(reqDTO.getXianyuAccountId()), null, null, e.getMessage(), null);
            return ResultObject.failed("\u5237\u65b0Token\u5f02\u5e38: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateToken"})
    public ResultObject<String> updateToken(@RequestBody UpdateTokenReqDTO reqDTO) {
        try {
            log.info("\u624b\u52a8\u66f4\u65b0Token\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getWebsocketToken() == null || reqDTO.getWebsocketToken().trim().isEmpty()) {
                return ResultObject.failed("WebSocket Token\u4e0d\u80fd\u4e3a\u7a7a");
            }
            WebSocketTokenService tokenService = (WebSocketTokenService)this.applicationContext.getBean(WebSocketTokenService.class);
            tokenService.saveToken(reqDTO.getXianyuAccountId(), reqDTO.getWebsocketToken().trim());
            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 WebSocket Token\u624b\u52a8\u66f4\u65b0\u6210\u529f", (Object)reqDTO.getXianyuAccountId());
            this.operationLogService.log(reqDTO.getXianyuAccountId(), "UPDATE", "TOKEN", "WebSocket Token\u624b\u52a8\u66f4\u65b0\u6210\u529f", 1, "TOKEN", String.valueOf(reqDTO.getXianyuAccountId()), null, null, null, null);
            return ResultObject.success("Token\u66f4\u65b0\u6210\u529f");
        }
        catch (Exception e) {
            log.error("\u624b\u52a8\u66f4\u65b0Token\u5f02\u5e38: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId(), (Object)e);
            this.operationLogService.log(reqDTO.getXianyuAccountId(), "UPDATE", "TOKEN", "WebSocket Token\u624b\u52a8\u66f4\u65b0\u5931\u8d25", 0, "TOKEN", String.valueOf(reqDTO.getXianyuAccountId()), null, null, e.getMessage(), null);
            return ResultObject.failed("\u66f4\u65b0Token\u5f02\u5e38: " + e.getMessage());
        }
    }

    @PostMapping(value={"/refreshCookie"})
    public ResultObject<String> refreshCookie(@RequestBody RefreshCookieReqDTO reqDTO) {
        try {
            log.info("\u624b\u52a8\u5237\u65b0Cookie\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean success = this.cookieRefreshService.refreshCookie(reqDTO.getXianyuAccountId());
            if (success) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Cookie\u5237\u65b0\u6210\u529f", (Object)reqDTO.getXianyuAccountId());
                return ResultObject.success("Cookie\u5237\u65b0\u6210\u529f");
            }
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c Cookie\u5237\u65b0\u5931\u8d25\uff0c\u8bf7\u624b\u52a8\u66f4\u65b0Cookie", (Object)reqDTO.getXianyuAccountId());
            return ResultObject.failed("Cookie\u5237\u65b0\u5931\u8d25\uff0c\u8bf7\u624b\u52a8\u66f4\u65b0Cookie");
        }
        catch (Exception e) {
            log.error("\u624b\u52a8\u5237\u65b0Cookie\u5f02\u5e38: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId(), (Object)e);
            return ResultObject.failed("\u5237\u65b0Cookie\u5f02\u5e38: " + e.getMessage());
        }
    }

    @PostMapping(value={"/checkLogin"})
    public ResultObject<String> checkLogin(@RequestBody CheckLoginReqDTO reqDTO) {
        try {
            log.info("\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean valid = this.cookieRefreshService.checkLoginStatus(reqDTO.getXianyuAccountId());
            if (valid) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u767b\u5f55\u72b6\u6001\u6709\u6548", (Object)reqDTO.getXianyuAccountId());
                return ResultObject.success("\u767b\u5f55\u72b6\u6001\u6709\u6548");
            }
            log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f \u767b\u5f55\u72b6\u6001\u65e0\u6548\uff0c\u8bf7\u66f4\u65b0Cookie", (Object)reqDTO.getXianyuAccountId());
            return ResultObject.failed("\u767b\u5f55\u72b6\u6001\u65e0\u6548\uff0c\u8bf7\u66f4\u65b0Cookie");
        }
        catch (Exception e) {
            log.error("\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u5f02\u5e38: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId(), (Object)e);
            return ResultObject.failed("\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u5f02\u5e38: " + e.getMessage());
        }
    }

    private String extractUnbFromCookie(String cookie) {
        String[] cookieParts;
        if (cookie == null || cookie.isEmpty()) {
            return null;
        }
        for (String part : cookieParts = cookie.split(";\\s*")) {
            if (!part.startsWith("unb=")) continue;
            return part.substring(4);
        }
        return null;
    }

    public static class StartWebSocketReqDTO {
        private Long xianyuAccountId;
        private String accessToken;

        @Generated
        public StartWebSocketReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public String getAccessToken() {
            return this.accessToken;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof StartWebSocketReqDTO)) {
                return false;
            }
            StartWebSocketReqDTO other = (StartWebSocketReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            String this$accessToken = this.getAccessToken();
            String other$accessToken = other.getAccessToken();
            return !(this$accessToken == null ? other$accessToken != null : !this$accessToken.equals(other$accessToken));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof StartWebSocketReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            String $accessToken = this.getAccessToken();
            result = result * 59 + ($accessToken == null ? 43 : $accessToken.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.StartWebSocketReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", accessToken=" + this.getAccessToken() + ")";
        }
    }

    public static class CaptchaInfoDTO {
        private Boolean needCaptcha;
        private String captchaUrl;
        private String message;

        @Generated
        public CaptchaInfoDTO() {
        }

        @Generated
        public Boolean getNeedCaptcha() {
            return this.needCaptcha;
        }

        @Generated
        public String getCaptchaUrl() {
            return this.captchaUrl;
        }

        @Generated
        public String getMessage() {
            return this.message;
        }

        @Generated
        public void setNeedCaptcha(Boolean needCaptcha) {
            this.needCaptcha = needCaptcha;
        }

        @Generated
        public void setCaptchaUrl(String captchaUrl) {
            this.captchaUrl = captchaUrl;
        }

        @Generated
        public void setMessage(String message) {
            this.message = message;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof CaptchaInfoDTO)) {
                return false;
            }
            CaptchaInfoDTO other = (CaptchaInfoDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Boolean this$needCaptcha = this.getNeedCaptcha();
            Boolean other$needCaptcha = other.getNeedCaptcha();
            if (this$needCaptcha == null ? other$needCaptcha != null : !((Object)this$needCaptcha).equals(other$needCaptcha)) {
                return false;
            }
            String this$captchaUrl = this.getCaptchaUrl();
            String other$captchaUrl = other.getCaptchaUrl();
            if (this$captchaUrl == null ? other$captchaUrl != null : !this$captchaUrl.equals(other$captchaUrl)) {
                return false;
            }
            String this$message = this.getMessage();
            String other$message = other.getMessage();
            return !(this$message == null ? other$message != null : !this$message.equals(other$message));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof CaptchaInfoDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Boolean $needCaptcha = this.getNeedCaptcha();
            result = result * 59 + ($needCaptcha == null ? 43 : ((Object)$needCaptcha).hashCode());
            String $captchaUrl = this.getCaptchaUrl();
            result = result * 59 + ($captchaUrl == null ? 43 : $captchaUrl.hashCode());
            String $message = this.getMessage();
            result = result * 59 + ($message == null ? 43 : $message.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.CaptchaInfoDTO(needCaptcha=" + this.getNeedCaptcha() + ", captchaUrl=" + this.getCaptchaUrl() + ", message=" + this.getMessage() + ")";
        }
    }

    public static class StopWebSocketReqDTO {
        private Long xianyuAccountId;

        @Generated
        public StopWebSocketReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof StopWebSocketReqDTO)) {
                return false;
            }
            StopWebSocketReqDTO other = (StopWebSocketReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof StopWebSocketReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.StopWebSocketReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class SendMessageReqDTO {
        private Long xianyuAccountId;
        private String cid;
        private String toId;
        private String text;
        private String xyGoodsId;

        @Generated
        public SendMessageReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public String getCid() {
            return this.cid;
        }

        @Generated
        public String getToId() {
            return this.toId;
        }

        @Generated
        public String getText() {
            return this.text;
        }

        @Generated
        public String getXyGoodsId() {
            return this.xyGoodsId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public void setCid(String cid) {
            this.cid = cid;
        }

        @Generated
        public void setToId(String toId) {
            this.toId = toId;
        }

        @Generated
        public void setText(String text) {
            this.text = text;
        }

        @Generated
        public void setXyGoodsId(String xyGoodsId) {
            this.xyGoodsId = xyGoodsId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof SendMessageReqDTO)) {
                return false;
            }
            SendMessageReqDTO other = (SendMessageReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            String this$cid = this.getCid();
            String other$cid = other.getCid();
            if (this$cid == null ? other$cid != null : !this$cid.equals(other$cid)) {
                return false;
            }
            String this$toId = this.getToId();
            String other$toId = other.getToId();
            if (this$toId == null ? other$toId != null : !this$toId.equals(other$toId)) {
                return false;
            }
            String this$text = this.getText();
            String other$text = other.getText();
            if (this$text == null ? other$text != null : !this$text.equals(other$text)) {
                return false;
            }
            String this$xyGoodsId = this.getXyGoodsId();
            String other$xyGoodsId = other.getXyGoodsId();
            return !(this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof SendMessageReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            String $cid = this.getCid();
            result = result * 59 + ($cid == null ? 43 : $cid.hashCode());
            String $toId = this.getToId();
            result = result * 59 + ($toId == null ? 43 : $toId.hashCode());
            String $text = this.getText();
            result = result * 59 + ($text == null ? 43 : $text.hashCode());
            String $xyGoodsId = this.getXyGoodsId();
            result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.SendMessageReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", cid=" + this.getCid() + ", toId=" + this.getToId() + ", text=" + this.getText() + ", xyGoodsId=" + this.getXyGoodsId() + ")";
        }
    }

    public static class SendImageMessageReqDTO {
        private Long xianyuAccountId;
        private String cid;
        private String toId;
        private String imageUrl;
        private Integer width;
        private Integer height;
        private String xyGoodsId;

        @Generated
        public SendImageMessageReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public String getCid() {
            return this.cid;
        }

        @Generated
        public String getToId() {
            return this.toId;
        }

        @Generated
        public String getImageUrl() {
            return this.imageUrl;
        }

        @Generated
        public Integer getWidth() {
            return this.width;
        }

        @Generated
        public Integer getHeight() {
            return this.height;
        }

        @Generated
        public String getXyGoodsId() {
            return this.xyGoodsId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public void setCid(String cid) {
            this.cid = cid;
        }

        @Generated
        public void setToId(String toId) {
            this.toId = toId;
        }

        @Generated
        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        @Generated
        public void setWidth(Integer width) {
            this.width = width;
        }

        @Generated
        public void setHeight(Integer height) {
            this.height = height;
        }

        @Generated
        public void setXyGoodsId(String xyGoodsId) {
            this.xyGoodsId = xyGoodsId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof SendImageMessageReqDTO)) {
                return false;
            }
            SendImageMessageReqDTO other = (SendImageMessageReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            Integer this$width = this.getWidth();
            Integer other$width = other.getWidth();
            if (this$width == null ? other$width != null : !((Object)this$width).equals(other$width)) {
                return false;
            }
            Integer this$height = this.getHeight();
            Integer other$height = other.getHeight();
            if (this$height == null ? other$height != null : !((Object)this$height).equals(other$height)) {
                return false;
            }
            String this$cid = this.getCid();
            String other$cid = other.getCid();
            if (this$cid == null ? other$cid != null : !this$cid.equals(other$cid)) {
                return false;
            }
            String this$toId = this.getToId();
            String other$toId = other.getToId();
            if (this$toId == null ? other$toId != null : !this$toId.equals(other$toId)) {
                return false;
            }
            String this$imageUrl = this.getImageUrl();
            String other$imageUrl = other.getImageUrl();
            if (this$imageUrl == null ? other$imageUrl != null : !this$imageUrl.equals(other$imageUrl)) {
                return false;
            }
            String this$xyGoodsId = this.getXyGoodsId();
            String other$xyGoodsId = other.getXyGoodsId();
            return !(this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof SendImageMessageReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            Integer $width = this.getWidth();
            result = result * 59 + ($width == null ? 43 : ((Object)$width).hashCode());
            Integer $height = this.getHeight();
            result = result * 59 + ($height == null ? 43 : ((Object)$height).hashCode());
            String $cid = this.getCid();
            result = result * 59 + ($cid == null ? 43 : $cid.hashCode());
            String $toId = this.getToId();
            result = result * 59 + ($toId == null ? 43 : $toId.hashCode());
            String $imageUrl = this.getImageUrl();
            result = result * 59 + ($imageUrl == null ? 43 : $imageUrl.hashCode());
            String $xyGoodsId = this.getXyGoodsId();
            result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.SendImageMessageReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", cid=" + this.getCid() + ", toId=" + this.getToId() + ", imageUrl=" + this.getImageUrl() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", xyGoodsId=" + this.getXyGoodsId() + ")";
        }
    }

    public static class GetWebSocketStatusReqDTO {
        private Long xianyuAccountId;

        @Generated
        public GetWebSocketStatusReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof GetWebSocketStatusReqDTO)) {
                return false;
            }
            GetWebSocketStatusReqDTO other = (GetWebSocketStatusReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof GetWebSocketStatusReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.GetWebSocketStatusReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class WebSocketStatusRespDTO {
        private Long xianyuAccountId;
        private Boolean connected;
        private String status;
        private Integer cookieStatus;
        private String cookieText;
        private String mH5Tk;
        private String websocketToken;
        private Long tokenExpireTime;
        private Boolean autoDeliveryOn;
        private Boolean autoReplyOn;

        @Generated
        public WebSocketStatusRespDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public Boolean getConnected() {
            return this.connected;
        }

        @Generated
        public String getStatus() {
            return this.status;
        }

        @Generated
        public Integer getCookieStatus() {
            return this.cookieStatus;
        }

        @Generated
        public String getCookieText() {
            return this.cookieText;
        }

        @Generated
        public String getMH5Tk() {
            return this.mH5Tk;
        }

        @Generated
        public String getWebsocketToken() {
            return this.websocketToken;
        }

        @Generated
        public Long getTokenExpireTime() {
            return this.tokenExpireTime;
        }

        @Generated
        public Boolean getAutoDeliveryOn() {
            return this.autoDeliveryOn;
        }

        @Generated
        public Boolean getAutoReplyOn() {
            return this.autoReplyOn;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public void setConnected(Boolean connected) {
            this.connected = connected;
        }

        @Generated
        public void setStatus(String status) {
            this.status = status;
        }

        @Generated
        public void setCookieStatus(Integer cookieStatus) {
            this.cookieStatus = cookieStatus;
        }

        @Generated
        public void setCookieText(String cookieText) {
            this.cookieText = cookieText;
        }

        @Generated
        public void setMH5Tk(String mH5Tk) {
            this.mH5Tk = mH5Tk;
        }

        @Generated
        public void setWebsocketToken(String websocketToken) {
            this.websocketToken = websocketToken;
        }

        @Generated
        public void setTokenExpireTime(Long tokenExpireTime) {
            this.tokenExpireTime = tokenExpireTime;
        }

        @Generated
        public void setAutoDeliveryOn(Boolean autoDeliveryOn) {
            this.autoDeliveryOn = autoDeliveryOn;
        }

        @Generated
        public void setAutoReplyOn(Boolean autoReplyOn) {
            this.autoReplyOn = autoReplyOn;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof WebSocketStatusRespDTO)) {
                return false;
            }
            WebSocketStatusRespDTO other = (WebSocketStatusRespDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            Boolean this$connected = this.getConnected();
            Boolean other$connected = other.getConnected();
            if (this$connected == null ? other$connected != null : !((Object)this$connected).equals(other$connected)) {
                return false;
            }
            Integer this$cookieStatus = this.getCookieStatus();
            Integer other$cookieStatus = other.getCookieStatus();
            if (this$cookieStatus == null ? other$cookieStatus != null : !((Object)this$cookieStatus).equals(other$cookieStatus)) {
                return false;
            }
            Long this$tokenExpireTime = this.getTokenExpireTime();
            Long other$tokenExpireTime = other.getTokenExpireTime();
            if (this$tokenExpireTime == null ? other$tokenExpireTime != null : !((Object)this$tokenExpireTime).equals(other$tokenExpireTime)) {
                return false;
            }
            Boolean this$autoDeliveryOn = this.getAutoDeliveryOn();
            Boolean other$autoDeliveryOn = other.getAutoDeliveryOn();
            if (this$autoDeliveryOn == null ? other$autoDeliveryOn != null : !((Object)this$autoDeliveryOn).equals(other$autoDeliveryOn)) {
                return false;
            }
            Boolean this$autoReplyOn = this.getAutoReplyOn();
            Boolean other$autoReplyOn = other.getAutoReplyOn();
            if (this$autoReplyOn == null ? other$autoReplyOn != null : !((Object)this$autoReplyOn).equals(other$autoReplyOn)) {
                return false;
            }
            String this$status = this.getStatus();
            String other$status = other.getStatus();
            if (this$status == null ? other$status != null : !this$status.equals(other$status)) {
                return false;
            }
            String this$cookieText = this.getCookieText();
            String other$cookieText = other.getCookieText();
            if (this$cookieText == null ? other$cookieText != null : !this$cookieText.equals(other$cookieText)) {
                return false;
            }
            String this$mH5Tk = this.getMH5Tk();
            String other$mH5Tk = other.getMH5Tk();
            if (this$mH5Tk == null ? other$mH5Tk != null : !this$mH5Tk.equals(other$mH5Tk)) {
                return false;
            }
            String this$websocketToken = this.getWebsocketToken();
            String other$websocketToken = other.getWebsocketToken();
            return !(this$websocketToken == null ? other$websocketToken != null : !this$websocketToken.equals(other$websocketToken));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof WebSocketStatusRespDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            Boolean $connected = this.getConnected();
            result = result * 59 + ($connected == null ? 43 : ((Object)$connected).hashCode());
            Integer $cookieStatus = this.getCookieStatus();
            result = result * 59 + ($cookieStatus == null ? 43 : ((Object)$cookieStatus).hashCode());
            Long $tokenExpireTime = this.getTokenExpireTime();
            result = result * 59 + ($tokenExpireTime == null ? 43 : ((Object)$tokenExpireTime).hashCode());
            Boolean $autoDeliveryOn = this.getAutoDeliveryOn();
            result = result * 59 + ($autoDeliveryOn == null ? 43 : ((Object)$autoDeliveryOn).hashCode());
            Boolean $autoReplyOn = this.getAutoReplyOn();
            result = result * 59 + ($autoReplyOn == null ? 43 : ((Object)$autoReplyOn).hashCode());
            String $status = this.getStatus();
            result = result * 59 + ($status == null ? 43 : $status.hashCode());
            String $cookieText = this.getCookieText();
            result = result * 59 + ($cookieText == null ? 43 : $cookieText.hashCode());
            String $mH5Tk = this.getMH5Tk();
            result = result * 59 + ($mH5Tk == null ? 43 : $mH5Tk.hashCode());
            String $websocketToken = this.getWebsocketToken();
            result = result * 59 + ($websocketToken == null ? 43 : $websocketToken.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.WebSocketStatusRespDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", connected=" + this.getConnected() + ", status=" + this.getStatus() + ", cookieStatus=" + this.getCookieStatus() + ", cookieText=" + this.getCookieText() + ", mH5Tk=" + this.getMH5Tk() + ", websocketToken=" + this.getWebsocketToken() + ", tokenExpireTime=" + this.getTokenExpireTime() + ", autoDeliveryOn=" + this.getAutoDeliveryOn() + ", autoReplyOn=" + this.getAutoReplyOn() + ")";
        }
    }

    public static class ClearCaptchaWaitReqDTO {
        private Long xianyuAccountId;

        @Generated
        public ClearCaptchaWaitReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof ClearCaptchaWaitReqDTO)) {
                return false;
            }
            ClearCaptchaWaitReqDTO other = (ClearCaptchaWaitReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof ClearCaptchaWaitReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.ClearCaptchaWaitReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class RefreshTokenReqDTO {
        private Long xianyuAccountId;

        @Generated
        public RefreshTokenReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof RefreshTokenReqDTO)) {
                return false;
            }
            RefreshTokenReqDTO other = (RefreshTokenReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof RefreshTokenReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.RefreshTokenReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class RefreshTokenRespDTO {
        private Boolean mh5tkRefreshed;
        private Boolean wsTokenRefreshed;
        private String message;

        @Generated
        public RefreshTokenRespDTO() {
        }

        @Generated
        public Boolean getMh5tkRefreshed() {
            return this.mh5tkRefreshed;
        }

        @Generated
        public Boolean getWsTokenRefreshed() {
            return this.wsTokenRefreshed;
        }

        @Generated
        public String getMessage() {
            return this.message;
        }

        @Generated
        public void setMh5tkRefreshed(Boolean mh5tkRefreshed) {
            this.mh5tkRefreshed = mh5tkRefreshed;
        }

        @Generated
        public void setWsTokenRefreshed(Boolean wsTokenRefreshed) {
            this.wsTokenRefreshed = wsTokenRefreshed;
        }

        @Generated
        public void setMessage(String message) {
            this.message = message;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof RefreshTokenRespDTO)) {
                return false;
            }
            RefreshTokenRespDTO other = (RefreshTokenRespDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Boolean this$mh5tkRefreshed = this.getMh5tkRefreshed();
            Boolean other$mh5tkRefreshed = other.getMh5tkRefreshed();
            if (this$mh5tkRefreshed == null ? other$mh5tkRefreshed != null : !((Object)this$mh5tkRefreshed).equals(other$mh5tkRefreshed)) {
                return false;
            }
            Boolean this$wsTokenRefreshed = this.getWsTokenRefreshed();
            Boolean other$wsTokenRefreshed = other.getWsTokenRefreshed();
            if (this$wsTokenRefreshed == null ? other$wsTokenRefreshed != null : !((Object)this$wsTokenRefreshed).equals(other$wsTokenRefreshed)) {
                return false;
            }
            String this$message = this.getMessage();
            String other$message = other.getMessage();
            return !(this$message == null ? other$message != null : !this$message.equals(other$message));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof RefreshTokenRespDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Boolean $mh5tkRefreshed = this.getMh5tkRefreshed();
            result = result * 59 + ($mh5tkRefreshed == null ? 43 : ((Object)$mh5tkRefreshed).hashCode());
            Boolean $wsTokenRefreshed = this.getWsTokenRefreshed();
            result = result * 59 + ($wsTokenRefreshed == null ? 43 : ((Object)$wsTokenRefreshed).hashCode());
            String $message = this.getMessage();
            result = result * 59 + ($message == null ? 43 : $message.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.RefreshTokenRespDTO(mh5tkRefreshed=" + this.getMh5tkRefreshed() + ", wsTokenRefreshed=" + this.getWsTokenRefreshed() + ", message=" + this.getMessage() + ")";
        }
    }

    public static class UpdateTokenReqDTO {
        private Long xianyuAccountId;
        private String websocketToken;

        @Generated
        public UpdateTokenReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public String getWebsocketToken() {
            return this.websocketToken;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public void setWebsocketToken(String websocketToken) {
            this.websocketToken = websocketToken;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof UpdateTokenReqDTO)) {
                return false;
            }
            UpdateTokenReqDTO other = (UpdateTokenReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            String this$websocketToken = this.getWebsocketToken();
            String other$websocketToken = other.getWebsocketToken();
            return !(this$websocketToken == null ? other$websocketToken != null : !this$websocketToken.equals(other$websocketToken));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof UpdateTokenReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            String $websocketToken = this.getWebsocketToken();
            result = result * 59 + ($websocketToken == null ? 43 : $websocketToken.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.UpdateTokenReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", websocketToken=" + this.getWebsocketToken() + ")";
        }
    }

    public static class RefreshCookieReqDTO {
        private Long xianyuAccountId;

        @Generated
        public RefreshCookieReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof RefreshCookieReqDTO)) {
                return false;
            }
            RefreshCookieReqDTO other = (RefreshCookieReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof RefreshCookieReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.RefreshCookieReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class CheckLoginReqDTO {
        private Long xianyuAccountId;

        @Generated
        public CheckLoginReqDTO() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof CheckLoginReqDTO)) {
                return false;
            }
            CheckLoginReqDTO other = (CheckLoginReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof CheckLoginReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "WebSocketController.CheckLoginReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }
}

