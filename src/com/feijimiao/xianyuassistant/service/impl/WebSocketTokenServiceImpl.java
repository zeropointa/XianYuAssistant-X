/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  okhttp3.Headers
 *  okhttp3.MediaType
 *  okhttp3.OkHttpClient
 *  okhttp3.OkHttpClient$Builder
 *  okhttp3.Request$Builder
 *  okhttp3.RequestBody
 *  okhttp3.Response
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuCookie;
import com.feijimiao.xianyuassistant.exception.CaptchaRequiredException;
import com.feijimiao.xianyuassistant.exception.CookieExpiredException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuCookieMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.CookieRefreshService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import com.feijimiao.xianyuassistant.service.WebSocketTokenService;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class WebSocketTokenServiceImpl
implements WebSocketTokenService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(WebSocketTokenServiceImpl.class);
    @Autowired
    private XianyuCookieMapper xianyuCookieMapper;
    @Autowired
    private XianyuAccountMapper xianyuAccountMapper;
    @Autowired
    private CookieRefreshService cookieRefreshService;
    @Autowired
    @Lazy
    private AccountService accountService;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private EmailNotifyService emailNotifyService;
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String TOKEN_API_URL = "https://h5api.m.goofish.com/h5/mtop.taobao.idlemessage.pc.login.token/1.0/";
    private static final long TOKEN_VALID_DURATION = 72000000L;
    private final Map<Long, String> pendingCaptchaAccounts = new ConcurrentHashMap<Long, String>();
    private final Map<Long, Long> captchaTimestamps = new ConcurrentHashMap<Long, Long>();
    private static final long CAPTCHA_TIMEOUT = 300000L;
    private static final int MAX_TOKEN_RETRY_COUNT = 2;
    private static final int MAX_COOKIE_RETRY_COUNT = 2;
    private static final long RETRY_INTERVAL_BASE = 500L;
    private static final long RETRY_INTERVAL_RANDOM = 1000L;
    private final Map<Long, Object> tokenLocks = new ConcurrentHashMap<Long, Object>();
    private final OkHttpClient httpClient = new OkHttpClient.Builder().connectTimeout(30L, TimeUnit.SECONDS).readTimeout(60L, TimeUnit.SECONDS).writeTimeout(30L, TimeUnit.SECONDS).followRedirects(true).build();

    private Object getTokenLock(Long accountId) {
        return this.tokenLocks.computeIfAbsent(accountId, k -> new Object());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public String getAccessToken(Long accountId) {
        Object object = this.getTokenLock(accountId);
        synchronized (object) {
            return this.getAccessTokenWithRetry(accountId, 0);
        }
    }

    private String getLatestCookieFromDb(Long accountId) {
        try {
            XianyuCookie cookie = (XianyuCookie)this.xianyuCookieMapper.selectOne((Wrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1"));
            if (cookie != null && cookie.getCookieText() != null) {
                return cookie.getCookieText();
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u4ece\u6570\u636e\u5e93\u83b7\u53d6\u6700\u65b0Cookie\u5931\u8d25", (Object)accountId, (Object)e);
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private String getAccessTokenWithRetry(Long accountId, int retryCount) {
        try {
            String cookiesStr;
            if (this.pendingCaptchaAccounts.containsKey(accountId)) {
                Long timestamp = this.captchaTimestamps.get(accountId);
                if (timestamp != null && System.currentTimeMillis() - timestamp < 300000L) {
                    String captchaUrl = this.pendingCaptchaAccounts.get(accountId);
                    log.debug("\u3010\u8d26\u53f7{}\u3011\u6b63\u5728\u7b49\u5f85\u6ed1\u5757\u9a8c\u8bc1\uff0c\u8df3\u8fc7\u91cd\u590d\u8bf7\u6c42", (Object)accountId);
                    throw new CaptchaRequiredException(captchaUrl);
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u9a8c\u8bc1\u8d85\u65f6\uff0c\u6e05\u9664\u7b49\u5f85\u72b6\u6001", (Object)accountId);
                this.pendingCaptchaAccounts.remove(accountId);
                this.captchaTimestamps.remove(accountId);
            }
            if ((cookiesStr = this.getLatestCookieFromDb(accountId)) == null || cookiesStr.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6Cookie\u5931\u8d25\uff0c\u65e0\u6cd5\u83b7\u53d6Token", (Object)accountId);
                return null;
            }
            XianyuCookie cookieEntity = (XianyuCookie)this.xianyuCookieMapper.selectOne((Wrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId));
            if (cookieEntity != null && cookieEntity.getWebsocketToken() != null && cookieEntity.getTokenExpireTime() != null) {
                long now = System.currentTimeMillis();
                if (cookieEntity.getTokenExpireTime() > now) {
                    long remainingHours = (cookieEntity.getTokenExpireTime() - now) / 3600000L;
                    log.info("\u3010\u8d26\u53f7{}\u3011\u4f7f\u7528\u6570\u636e\u5e93\u4e2d\u7684accessToken\uff08\u5269\u4f59\u6709\u6548\u671f: {}\u5c0f\u65f6\uff09", (Object)accountId, (Object)remainingHours);
                    this.pendingCaptchaAccounts.remove(accountId);
                    this.captchaTimestamps.remove(accountId);
                    return cookieEntity.getWebsocketToken();
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u6570\u636e\u5e93\u4e2d\u7684Token\u5df2\u8fc7\u671f\uff0c\u9700\u8981\u91cd\u65b0\u83b7\u53d6", (Object)accountId);
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u83b7\u53d6\u65b0\u7684accessToken... (\u91cd\u8bd5\u6b21\u6570: {})", (Object)accountId, (Object)retryCount);
            String timestamp = String.valueOf(System.currentTimeMillis());
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookiesStr);
            String mh5tk = cookies.get("_m_h5_tk");
            String token = "";
            if (mh5tk != null && mh5tk.contains("_")) {
                token = mh5tk.split("_")[0];
            }
            log.debug("\u3010\u8d26\u53f7{}\u3011\u7b7e\u540d\u5df2\u4f7f\u7528Cookie\u4e2d\u7684_m_h5_tk\u5b57\u6bb5", (Object)accountId);
            String deviceId = this.getDeviceId(accountId, cookies);
            String dataVal = String.format("{\"appKey\":\"444e9908a51d1cb236a27862abc769c9\",\"deviceId\":\"%s\"}", deviceId);
            String sign = XianyuSignUtils.generateSign(timestamp, token, dataVal);
            StringBuilder urlBuilder = new StringBuilder(TOKEN_API_URL);
            urlBuilder.append("?");
            this.appendUrlParam(urlBuilder, "jsv", "2.7.2");
            this.appendUrlParam(urlBuilder, "appKey", "34839810");
            this.appendUrlParam(urlBuilder, "t", timestamp);
            this.appendUrlParam(urlBuilder, "sign", sign);
            this.appendUrlParam(urlBuilder, "v", "1.0");
            this.appendUrlParam(urlBuilder, "type", "originaljson");
            this.appendUrlParam(urlBuilder, "accountSite", "xianyu");
            this.appendUrlParam(urlBuilder, "dataType", "json");
            this.appendUrlParam(urlBuilder, "timeout", "20000");
            this.appendUrlParam(urlBuilder, "api", "mtop.taobao.idlemessage.pc.login.token");
            this.appendUrlParam(urlBuilder, "sessionOption", "AutoLoginOnly");
            this.appendUrlParam(urlBuilder, "spm_cnt", "a21ybx.im.0.0");
            this.appendUrlParam(urlBuilder, "spm_pre", "a21ybx.item.want.1.14ad3da6ALVq3n");
            this.appendUrlParam(urlBuilder, "log_id", "14ad3da6ALVq3n");
            String fullUrl = urlBuilder.toString();
            if (fullUrl.endsWith("&")) {
                fullUrl = fullUrl.substring(0, fullUrl.length() - 1);
            }
            String formData = "data=" + URLEncoder.encode(dataVal, "UTF-8");
            if (!this.riskGuardService.isOperationAllowed(accountId, "TOKEN_RENEW")) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u98ce\u63a7\u6216\u4f1a\u8bdd\u51b7\u5374\u4e2d\uff0c\u8df3\u8fc7WebSocket Token\u8bf7\u6c42", (Object)accountId);
                return null;
            }
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.INTERACTIVE);
            Request.Builder requestBuilder = new Request.Builder().url(fullUrl).post(RequestBody.create((String)formData, (MediaType)MediaType.parse((String)"application/x-www-form-urlencoded"))).header("Host", "h5api.m.goofish.com").header("sec-ch-ua-platform", BrowserFingerprintProvider.secChUaPlatform()).header("user-agent", BrowserFingerprintProvider.userAgent()).header("accept", "application/json").header("sec-ch-ua", BrowserFingerprintProvider.secChUa()).header("sec-ch-ua-mobile", "?0").header("origin", "https://www.goofish.com").header("sec-fetch-site", "same-site").header("sec-fetch-mode", "cors").header("sec-fetch-dest", "empty").header("referer", "https://www.goofish.com/").header("accept-language", "en,zh-CN;q=0.9,zh;q=0.8,zh-TW;q=0.7,ja;q=0.6").header("priority", "u=1, i").header("Cookie", cookiesStr);
            log.info("\u3010\u8d26\u53f7{}\u3011============", (Object)accountId);
            log.info("\u3010\u8d26\u53f7{}\u30111\u3001\u8bf7\u6c42\u4f53: data={}", (Object)accountId, (Object)dataVal);
            log.info("\u3010\u8d26\u53f7{}\u30112\u3001\u53d1\u9001POST\u8bf7\u6c42: {}", (Object)accountId, (Object)fullUrl);
            try (Response httpResponse = this.httpClient.newCall(requestBuilder.build()).execute();){
                String updatedCookieStr;
                if (!httpResponse.isSuccessful()) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6accessToken\u5931\u8d25\uff1aHTTP {}", (Object)accountId, (Object)httpResponse.code());
                    String string = this.handleTokenFailure(accountId, retryCount, null, "HTTP " + httpResponse.code());
                    return string;
                }
                String responseBody = httpResponse.body() != null ? httpResponse.body().string() : "";
                Headers responseHeaders = httpResponse.headers();
                List setCookieHeaders = responseHeaders.values("Set-Cookie");
                if (!setCookieHeaders.isEmpty()) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u54cd\u5e94\u4e2d\u7684Set-Cookie\uff0c\u6570\u91cf: {}", (Object)accountId, (Object)setCookieHeaders.size());
                    updatedCookieStr = this.updateCookiesFromResponse(accountId, cookiesStr, setCookieHeaders);
                    if (updatedCookieStr != null && !updatedCookieStr.equals(cookiesStr)) {
                        log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u4ece\u54cd\u5e94Set-Cookie\u4e2d\u66f4\u65b0\uff0c_m_h5_tk\u53ef\u80fd\u5df2\u66f4\u65b0", (Object)accountId);
                    } else {
                        log.info("\u3010\u8d26\u53f7{}\u3011Set-Cookie\u672a\u6539\u53d8Cookie\u5185\u5bb9", (Object)accountId);
                    }
                } else {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u54cd\u5e94\u4e2d\u65e0Set-Cookie", (Object)accountId);
                }
                log.info("\u3010\u8d26\u53f7{}\u30113\u3001\u54cd\u5e94\u5df2\u6536\u5230\uff0c\u957f\u5ea6={}", (Object)accountId, (Object)responseBody.length());
                log.info("\u3010\u8d26\u53f7{}\u3011============", (Object)accountId);
                if (responseBody == null || responseBody.isEmpty()) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6accessToken\u5931\u8d25\uff1a\u54cd\u5e94\u4e3a\u7a7a", (Object)accountId);
                    updatedCookieStr = this.handleTokenFailure(accountId, retryCount, null, "\u54cd\u5e94\u4e3a\u7a7a");
                    return updatedCookieStr;
                }
                Map responseMap = (Map)this.objectMapper.readValue(responseBody, Map.class);
                Object retObj = responseMap.get("ret");
                if (retObj instanceof List) {
                    boolean needRiskControl;
                    Map dataMap;
                    List retList = (List)retObj;
                    log.info("\u3010\u8d26\u53f7{}\u3011ret\u5b57\u6bb5\u6570\u91cf: {}", (Object)accountId, (Object)retList.size());
                    boolean success = retList.stream().anyMatch(ret -> ret.contains("SUCCESS::\u8c03\u7528\u6210\u529f"));
                    if (success && (dataMap = (Map)responseMap.get("data")) != null && dataMap.containsKey("accessToken")) {
                        String accessToken = (String)dataMap.get("accessToken");
                        this.saveTokenToDatabase(accountId, accessToken);
                        this.riskGuardService.recordSuccess(accountId, "TOKEN_RENEW");
                        this.updateAccountStatusToNormal(accountId);
                        log.info("\u3010\u8d26\u53f7{}\u3011accessToken\u83b7\u53d6\u6210\u529f\u5e76\u5df2\u4fdd\u5b58\u5230\u6570\u636e\u5e93", (Object)accountId);
                        log.debug("\u3010\u8d26\u53f7{}\u3011accessToken\u5df2\u4fdd\u5b58\uff0c\u957f\u5ea6={}", (Object)accountId, (Object)accessToken.length());
                        this.operationLogService.log(accountId, "REFRESH", "TOKEN", "WebSocket Token\u83b7\u53d6\u6210\u529f", 1, "TOKEN", String.valueOf(accountId), null, null, null, null);
                        String string = accessToken;
                        return string;
                    }
                    boolean needCaptcha = retList.stream().anyMatch(ret -> ret.contains("FAIL_SYS_USER_VALIDATE"));
                    log.info("\u3010\u8d26\u53f7{}\u3011\u662f\u5426\u9700\u8981\u6ed1\u5757\u9a8c\u8bc1: {}", (Object)accountId, (Object)needCaptcha);
                    if (needCaptcha) {
                        Map dataMap2 = (Map)responseMap.get("data");
                        log.info("\u3010\u8d26\u53f7{}\u3011\u6ed1\u5757\u9a8c\u8bc1\u6570\u636e\u5b57\u6bb5: {}", (Object)accountId, dataMap2 == null ? "\u7a7a" : dataMap2.keySet());
                        if (dataMap2 != null && dataMap2.containsKey("url")) {
                            String captchaUrl = (String)dataMap2.get("url");
                            this.pendingCaptchaAccounts.put(accountId, captchaUrl);
                            this.captchaTimestamps.put(accountId, System.currentTimeMillis());
                            this.updateAccountStatusToCaptchaRequired(accountId);
                            this.riskGuardService.recordFailure(accountId, "TOKEN_RENEW", "FAIL_SYS_USER_VALIDATE", "Token\u8bf7\u6c42\u9700\u8981\u6ed1\u5757\u9a8c\u8bc1", captchaUrl);
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u6ed1\u5757\u9a8c\u8bc1\uff0c\u9a8c\u8bc1\u94fe\u63a5\u5df2\u4fdd\u5b58", (Object)accountId);
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u9700\u8981\u4eba\u5de5\u5b8c\u6210\u6ed1\u5757\u9a8c\u8bc1\uff0c\u8bf7\u8bbf\u95ee: http://localhost:8080/websocket-manual-captcha.html", (Object)accountId);
                            log.warn("\u3010\u8d26\u53f7{}\u3011\u8d26\u53f7\u72b6\u6001\u5df2\u66f4\u65b0\u4e3a-2\uff08\u9700\u8981\u9a8c\u8bc1\uff09", (Object)accountId);
                            throw new CaptchaRequiredException(captchaUrl);
                        }
                        log.error("\u3010\u8d26\u53f7{}\u3011\u9700\u8981\u6ed1\u5757\u9a8c\u8bc1\u4f46\u672a\u627e\u5230URL", (Object)accountId);
                    }
                    if (needRiskControl = retList.stream().anyMatch(ret -> ret.contains("RGV587_ERROR") || ret.contains("\u88ab\u6324\u7206\u5566"))) {
                        this.riskGuardService.recordFailure(accountId, "TOKEN_RENEW", "RGV587_ERROR", String.join((CharSequence)";", retList), null);
                        log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u89e6\u53d1\u98ce\u63a7", (Object)accountId);
                        log.error("\u3010\u8d26\u53f7{}\u3011\u7cfb\u7edf\u76ee\u524d\u65e0\u6cd5\u81ea\u52a8\u89e3\u51b3\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248-\u70b9\u51fb\u6d88\u606f-\u8fc7\u6ed1\u5757-\u590d\u5236\u6700\u65b0\u7684Cookie", (Object)accountId);
                        this.updateCookieStatus(accountId, 3);
                        throw new CookieExpiredException("\u89e6\u53d1\u98ce\u63a7\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248\u8fc7\u6ed1\u5757\u540e\u66f4\u65b0Cookie");
                    }
                }
                log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6accessToken\u5931\u8d25\uff0c\u54cd\u5e94\u957f\u5ea6={}", (Object)accountId, (Object)responseBody.length());
                String string = this.handleTokenFailure(accountId, retryCount, responseBody, "Token API\u8c03\u7528\u5931\u8d25");
                return string;
            }
        }
        catch (CaptchaRequiredException e) {
            throw e;
        }
        catch (CookieExpiredException e) {
            throw e;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6accessToken\u5f02\u5e38", (Object)accountId, (Object)e);
            return null;
        }
    }

    private void appendUrlParam(StringBuilder sb, String key, String value) {
        try {
            sb.append(key).append("=").append(URLEncoder.encode(value, "UTF-8")).append("&");
        }
        catch (Exception e) {
            log.error("URL\u7f16\u7801\u5931\u8d25: key={}", (Object)key, (Object)e);
        }
    }

    private String getDeviceId(Long accountId, Map<String, String> cookies) {
        XianyuAccount account = (XianyuAccount)this.xianyuAccountMapper.selectById(accountId);
        if (account != null && account.getDeviceId() != null) {
            return account.getDeviceId();
        }
        String unb = cookies.get("unb");
        if (unb != null) {
            return this.accountService.getOrGenerateDeviceId(accountId, unb);
        }
        return "device_" + accountId;
    }

    private String handleTokenFailure(Long accountId, int retryCount, String response, String reason) {
        boolean isSessionExpired;
        boolean isRiskControl;
        boolean bl = isRiskControl = response != null && (response.contains("RGV587_ERROR") || response.contains("\u88ab\u6324\u7206\u5566") || response.contains("FAIL_SYS_RGV587_ERROR"));
        if (isRiskControl) {
            this.riskGuardService.recordFailure(accountId, "TOKEN_RENEW", "RGV587_ERROR", response, null);
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u89e6\u53d1\u98ce\u63a7", (Object)accountId);
            log.error("\u3010\u8d26\u53f7{}\u3011\u7cfb\u7edf\u76ee\u524d\u65e0\u6cd5\u81ea\u52a8\u89e3\u51b3\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248-\u70b9\u51fb\u6d88\u606f-\u8fc7\u6ed1\u5757-\u590d\u5236\u6700\u65b0\u7684Cookie", (Object)accountId);
            this.updateCookieStatus(accountId, 3);
            this.operationLogService.log(accountId, "REFRESH", "TOKEN", "\u89e6\u53d1\u98ce\u63a7\u9a8c\u8bc1\uff0c\u9700\u8981\u4eba\u5de5\u5904\u7406\u6ed1\u5757", 0, "TOKEN", String.valueOf(accountId), null, null, "\u89e6\u53d1\u98ce\u63a7", null);
            throw new CaptchaRequiredException("\u89e6\u53d1\u98ce\u63a7\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248\u8fc7\u6ed1\u5757\u540e\u66f4\u65b0Cookie");
        }
        boolean bl2 = isSessionExpired = response != null && (response.contains("FAIL_SYS_SESSION_EXPIRED") || response.contains("FAIL_SYS_TOKEN_EXOIRED") || response.contains("FAIL_SYS_TOKEN_EXPIRED") || response.contains("\u4ee4\u724c\u8fc7\u671f"));
        if (isSessionExpired) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230Session/\u4ee4\u724c\u8fc7\u671f\uff0c\u5c1d\u8bd5\u901a\u8fc7hasLogin\u81ea\u52a8\u7eed\u671f...", (Object)accountId);
            this.operationLogService.log(accountId, "REFRESH", "TOKEN", "Session\u8fc7\u671f\uff0c\u5c1d\u8bd5\u81ea\u52a8\u7eed\u671f", 0, "TOKEN", String.valueOf(accountId), null, null, "Session\u8fc7\u671f", null);
            return this.refreshTokenViaHasLogin(accountId, 0);
        }
        if (retryCount < 2) {
            log.warn("\u3010\u8d26\u53f7{}\u3011Token\u83b7\u53d6\u5931\u8d25({})\uff0c\u51c6\u5907\u91cd\u8bd5... (\u91cd\u8bd5\u6b21\u6570: {}/{})", new Object[]{accountId, reason, retryCount + 1, 2});
            try {
                long randomInterval = 500L + new Random().nextLong(1000L);
                Thread.sleep(randomInterval);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return this.getAccessTokenWithRetry(accountId, retryCount + 1);
        }
        log.warn("\u3010\u8d26\u53f7{}\u3011Token\u83b7\u53d6\u91cd\u8bd5\u5df2\u8fbe\u4e0a\u9650\uff0c\u5c1d\u8bd5\u901a\u8fc7hasLogin\u5237\u65b0Cookie...", (Object)accountId);
        return this.refreshTokenViaHasLogin(accountId, 0);
    }

    private String refreshTokenViaHasLogin(Long accountId, int hasLoginRetryCount) {
        block9: {
            if (hasLoginRetryCount >= 2) {
                log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u5237\u65b0\u91cd\u8bd5\u6b21\u6570\u5df2\u8fbe\u4e0a\u9650\uff0cCookie\u5df2\u5f7b\u5e95\u8fc7\u671f\uff0c\u65e0\u6cd5\u81ea\u52a8\u7eed\u671f", (Object)accountId);
                this.riskGuardService.recordSessionExpired(accountId, "TOKEN_RENEW", "hasLogin\u5237\u65b0\u91cd\u8bd5\u6b21\u6570\u5df2\u8fbe\u4e0a\u9650");
                this.updateCookieStatus(accountId, 2, true);
                this.operationLogService.log(accountId, "REFRESH", "TOKEN", "WebSocket Token\u83b7\u53d6\u5931\u8d25\uff1aCookie\u8fc7\u671f\u4e14\u81ea\u52a8\u5237\u65b0\u5931\u8d25", 0, "TOKEN", String.valueOf(accountId), null, null, "Cookie\u8fc7\u671f\u4e14\u81ea\u52a8\u5237\u65b0\u5931\u8d25", null);
                throw new CookieExpiredException("Cookie\u5df2\u8fc7\u671f\u4e14\u81ea\u52a8\u5237\u65b0\u5931\u8d25\uff0c\u8bf7\u624b\u52a8\u66f4\u65b0Cookie\u540e\u91cd\u8bd5");
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u901a\u8fc7hasLogin\u5237\u65b0Cookie... (\u91cd\u8bd5\u6b21\u6570: {}/{})", new Object[]{accountId, hasLoginRetryCount, 2});
            try {
                boolean refreshSuccess = this.cookieRefreshService.refreshCookie(accountId);
                if (refreshSuccess) {
                    log.info("\u3010\u8d26\u53f7{}\u3011hasLogin\u6210\u529f\uff0c\u767b\u5f55\u6001\u6709\u6548\uff0c\u51c6\u5907\u91cd\u65b0\u83b7\u53d6Token\uff08\u91cd\u7f6e\u91cd\u8bd5\u8ba1\u6570\uff09", (Object)accountId);
                    try {
                        long randomInterval = 500L + new Random().nextLong(1000L);
                        Thread.sleep(randomInterval);
                    }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    String newCookieStr = this.getLatestCookieFromDb(accountId);
                    if (newCookieStr != null && !newCookieStr.isEmpty()) {
                        Map<String, String> newCookies = XianyuSignUtils.parseCookies(newCookieStr);
                        String newMh5tk = newCookies.get("_m_h5_tk");
                        log.info("\u3010\u8d26\u53f7{}\u3011hasLogin\u540e\u5df2\u91cd\u65b0\u8bfb\u53d6Cookie\uff0c\u957f\u5ea6: {}", (Object)accountId, (Object)newCookieStr.length());
                        return this.getAccessTokenWithRetry(accountId, 0);
                    }
                    log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u540e\u83b7\u53d6\u5237\u65b0\u540e\u7684Cookie\u5931\u8d25", (Object)accountId);
                    break block9;
                }
                log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u5931\u8d25", (Object)accountId);
            }
            catch (CaptchaRequiredException e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u540e\u91cd\u65b0\u83b7\u53d6Token\u65f6\u89e6\u53d1\u6ed1\u5757\u9a8c\u8bc1\uff0c\u505c\u6b62\u81ea\u52a8\u91cd\u8bd5\uff0c\u7b49\u5f85\u4eba\u5de5\u5904\u7406", (Object)accountId);
                throw e;
            }
            catch (CookieExpiredException e) {
                throw e;
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u5237\u65b0\u8fc7\u7a0b\u53d1\u751f\u5f02\u5e38", (Object)accountId, (Object)e);
            }
        }
        return this.refreshTokenViaHasLogin(accountId, hasLoginRetryCount + 1);
    }

    private String updateCookiesFromResponse(Long accountId, String currentCookieStr, List<String> setCookieHeaders) {
        try {
            boolean mh5tkUpdated;
            log.debug("\u3010\u8d26\u53f7{}\u3011\u5904\u7406Set-Cookie\u54cd\u5e94\uff0c\u6570\u91cf={}", (Object)accountId, (Object)setCookieHeaders.size());
            String newCookieStr = this.mergeCookies(currentCookieStr, setCookieHeaders);
            newCookieStr = this.cookieRefreshService.clearDuplicateCookies(newCookieStr);
            Map<String, String> oldCookies = XianyuSignUtils.parseCookies(currentCookieStr);
            Map<String, String> newCookies = XianyuSignUtils.parseCookies(newCookieStr);
            String oldMh5tk = oldCookies.get("_m_h5_tk");
            String newMh5tk = newCookies.get("_m_h5_tk");
            boolean bl = mh5tkUpdated = newMh5tk != null && !newMh5tk.equals(oldMh5tk);
            if (mh5tkUpdated) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 _m_h5_tk\u5df2\u4ece\u54cd\u5e94\u4e2d\u66f4\u65b0", (Object)accountId);
            } else {
                log.info("\u3010\u8d26\u53f7{}\u3011_m_h5_tk\u672a\u53d8\u5316\uff08\u53ef\u80fdSet-Cookie\u4e2d\u6ca1\u6709\u65b0\u7684_m_h5_tk\uff09", (Object)accountId);
            }
            if (!newCookieStr.equals(currentCookieStr)) {
                this.xianyuCookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getCookieText, (Object)newCookieStr)).set(XianyuCookie::getCookieStatus, (Object)1));
                if (mh5tkUpdated && newMh5tk != null) {
                    this.xianyuCookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getMH5Tk, (Object)newMh5tk));
                }
                log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u4ece\u54cd\u5e94Set-Cookie\u66f4\u65b0\u5230\u6570\u636e\u5e93", (Object)accountId);
            }
            return newCookieStr;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u54cd\u5e94Set-Cookie\u5931\u8d25", (Object)accountId, (Object)e);
            return currentCookieStr;
        }
    }

    private String mergeCookies(String oldCookieStr, List<String> newCookies) {
        LinkedHashMap<String, String> cookies = new LinkedHashMap<String, String>();
        if (oldCookieStr != null && !oldCookieStr.isEmpty()) {
            String[] parts = oldCookieStr.split(";\\s*");
            for (String part : parts) {
                int idx = part.indexOf(61);
                if (idx <= 0) continue;
                String key = part.substring(0, idx);
                String value = part.substring(idx + 1);
                cookies.put(key, value);
            }
        }
        for (String newCookie : newCookies) {
            Pattern pattern = Pattern.compile("^\\s*([^=;\\s]+)=([^;]*)");
            Matcher matcher = pattern.matcher(newCookie);
            if (!matcher.find()) continue;
            String key = matcher.group(1).trim();
            String value = matcher.group(2).trim();
            if (!value.isEmpty()) {
                cookies.put(key, value);
                continue;
            }
            cookies.remove(key);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry entry : cookies.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append((String)entry.getKey()).append("=").append((String)entry.getValue());
        }
        return sb.toString();
    }

    @Override
    public void saveToken(Long accountId, String token) {
        this.saveTokenToDatabase(accountId, token);
    }

    @Override
    public void clearToken(Long accountId) {
        try {
            log.info("\u3010\u8d26\u53f7{}\u3011\u6e05\u9664\u6570\u636e\u5e93\u4e2d\u7684Token\u7f13\u5b58", (Object)accountId);
            this.xianyuCookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getTokenExpireTime, (Object)0L));
            log.info("\u3010\u8d26\u53f7{}\u3011Token\u7f13\u5b58\u5df2\u6e05\u9664", (Object)accountId);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u6e05\u9664Token\u7f13\u5b58\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    @Override
    public void clearCaptchaWait(Long accountId) {
        log.info("\u3010\u8d26\u53f7{}\u3011\u6e05\u9664\u9a8c\u8bc1\u7b49\u5f85\u72b6\u6001", (Object)accountId);
        this.pendingCaptchaAccounts.remove(accountId);
        this.captchaTimestamps.remove(accountId);
        log.info("\u3010\u8d26\u53f7{}\u3011\u9a8c\u8bc1\u7b49\u5f85\u72b6\u6001\u5df2\u6e05\u9664", (Object)accountId);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public String refreshToken(Long accountId) {
        Object object = this.getTokenLock(accountId);
        synchronized (object) {
            try {
                log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0WebSocket token...", (Object)accountId);
                this.clearToken(accountId);
                String newToken = this.getAccessTokenWithRetry(accountId, 0);
                if (newToken != null && !newToken.isEmpty()) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 WebSocket token\u5237\u65b0\u6210\u529f", (Object)accountId);
                    return newToken;
                }
                log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f WebSocket token\u5237\u65b0\u5931\u8d25", (Object)accountId);
                return null;
            }
            catch (CaptchaRequiredException e) {
                throw e;
            }
            catch (CookieExpiredException e) {
                throw e;
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u5237\u65b0WebSocket token\u5f02\u5e38", (Object)accountId, (Object)e);
                return null;
            }
        }
    }

    private void updateAccountStatusToCaptchaRequired(Long accountId) {
        try {
            XianyuAccount account = (XianyuAccount)this.xianyuAccountMapper.selectById(accountId);
            if (account != null) {
                account.setStatus(-2);
                this.xianyuAccountMapper.updateById(account);
                log.info("\u3010\u8d26\u53f7{}\u3011\u8d26\u53f7\u72b6\u6001\u5df2\u66f4\u65b0\u4e3a-2\uff08\u9700\u8981\u9a8c\u8bc1\uff09", (Object)accountId);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u66f4\u65b0\u8d26\u53f7\u72b6\u6001\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    private void updateAccountStatusToNormal(Long accountId) {
        try {
            XianyuAccount account = (XianyuAccount)this.xianyuAccountMapper.selectById(accountId);
            if (account != null && account.getStatus() == -2) {
                account.setStatus(1);
                this.xianyuAccountMapper.updateById(account);
                log.info("\u3010\u8d26\u53f7{}\u3011\u8d26\u53f7\u72b6\u6001\u5df2\u6062\u590d\u4e3a1\uff08\u6b63\u5e38\uff09", (Object)accountId);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u66f4\u65b0\u8d26\u53f7\u72b6\u6001\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    private void updateCookieStatus(Long accountId, Integer status) {
        this.updateCookieStatus(accountId, status, false);
    }

    private void updateCookieStatus(Long accountId, Integer status, boolean sendNotify) {
        try {
            XianyuCookie currentCookie = (XianyuCookie)this.xianyuCookieMapper.selectOne((Wrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1"));
            Integer oldStatus = currentCookie != null ? currentCookie.getCookieStatus() : null;
            this.xianyuCookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getCookieStatus, (Object)status));
            String statusText = status == 2 ? "\u8fc7\u671f" : (status == 3 ? "\u5931\u6548" : "\u672a\u77e5");
            log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u72b6\u6001\u5df2\u66f4\u65b0\u4e3a{}({})", new Object[]{accountId, status, statusText});
            if (sendNotify && Objects.equals(status, 2) && !Objects.equals(oldStatus, 2)) {
                XianyuAccount account = (XianyuAccount)this.xianyuAccountMapper.selectById(accountId);
                String accountNote = account != null ? account.getAccountNote() : null;
                log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u786e\u8ba4\u65e0\u6cd5\u81ea\u52a8\u7eed\u671f\uff0c\u89e6\u53d1Cookie\u8fc7\u671f\u901a\u77e5\u6d41\u7a0b", (Object)accountId);
                this.emailNotifyService.sendCookieExpireNotifyEmail(accountId, accountNote);
            } else if (Objects.equals(status, 2) && !Objects.equals(oldStatus, 2)) {
                log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u88ab\u6807\u8bb0\u4e3a\u8fc7\u671f\uff0c\u4f46\u7cfb\u7edf\u5c06\u5c1d\u8bd5\u81ea\u52a8\u7eed\u671f\uff0c\u6682\u4e0d\u53d1\u9001\u90ae\u4ef6\u901a\u77e5", (Object)accountId);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u66f4\u65b0Cookie\u72b6\u6001\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    private void saveTokenToDatabase(Long accountId, String token) {
        try {
            long expireTime = System.currentTimeMillis() + 72000000L;
            int updated = this.xianyuCookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getWebsocketToken, (Object)token)).set(XianyuCookie::getTokenExpireTime, (Object)expireTime));
            if (updated > 0) {
                log.info("\u3010\u8d26\u53f7{}\u3011Token\u5df2\u4fdd\u5b58\u5230\u6570\u636e\u5e93\uff0c\u8fc7\u671f\u65f6\u95f4: {}", (Object)accountId, (Object)new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(expireTime)));
            } else {
                log.warn("\u3010\u8d26\u53f7{}\u3011Token\u4fdd\u5b58\u5931\u8d25\uff0c\u672a\u627e\u5230\u5bf9\u5e94\u7684Cookie\u8bb0\u5f55", (Object)accountId);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u4fdd\u5b58Token\u5230\u6570\u636e\u5e93\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }
}

