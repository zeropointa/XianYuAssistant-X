/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.microsoft.playwright.BrowserContext
 *  com.microsoft.playwright.Page
 *  com.microsoft.playwright.Page$NavigateOptions
 *  com.microsoft.playwright.Page$ReloadOptions
 *  com.microsoft.playwright.options.Cookie
 *  com.microsoft.playwright.options.WaitUntilState
 *  lombok.Generated
 *  okhttp3.FormBody$Builder
 *  okhttp3.OkHttpClient
 *  okhttp3.Request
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
import com.feijimiao.xianyuassistant.config.PlaywrightManager;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuCookie;
import com.feijimiao.xianyuassistant.exception.CaptchaRequiredException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuCookieMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.CookieRefreshService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.ExternalBrowserBridgeService;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import com.feijimiao.xianyuassistant.utils.SessionCookieJar;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.WaitUntilState;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.Generated;
import okhttp3.FormBody;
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
public class CookieRefreshServiceImpl
implements CookieRefreshService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(CookieRefreshServiceImpl.class);
    private static final String HAS_LOGIN_URL = "https://passport.goofish.com/newlogin/hasLogin.do";
    private static final String GOOFISH_IM_URL = "https://www.goofish.com/im";
    private static final String GOOFISH_COOKIE_DOMAIN = ".goofish.com";
    private static final String TAOBAO_COOKIE_DOMAIN = ".taobao.com";
    @Autowired
    private XianyuCookieMapper cookieMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private PlaywrightManager playwrightManager;
    @Autowired
    private ExternalBrowserBridgeService externalBrowserBridgeService;
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    private static final long NETWORK_ERR_COOLDOWN_MS = 15000L;
    private final ConcurrentHashMap<Long, Long> lastNetworkErrorAt = new ConcurrentHashMap<Long, Long>();

    private boolean isNetworkError(Throwable e) {
        Throwable cur = e;
        while (cur != null) {
            if (cur instanceof java.net.UnknownHostException
                    || cur instanceof java.net.SocketTimeoutException
                    || cur instanceof java.net.ConnectException
                    || cur instanceof java.net.NoRouteToHostException
                    || cur instanceof java.io.InterruptedIOException) {
                return true;
            }
            String msg = cur.getMessage();
            if (msg != null) {
                String lower = msg.toLowerCase(java.util.Locale.ROOT);
                if (lower.contains("unknownhost") || lower.contains("timed out") || lower.contains("connection refused")
                        || lower.contains("connection reset") || lower.contains("network is unreachable")
                        || msg.contains("不知道这样的主机")) {
                    return true;
                }
            }
            cur = cur.getCause();
        }
        return false;
    }

    private boolean isRecentNetworkError(Long accountId) {
        Long ts = accountId == null ? null : this.lastNetworkErrorAt.get(accountId);
        return ts != null && System.currentTimeMillis() - ts.longValue() < NETWORK_ERR_COOLDOWN_MS;
    }
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<Long, Object> refreshLocks = new ConcurrentHashMap<Long, Object>();
    private static final long BROWSER_REFRESH_COOLDOWN_MS = 1800000L;
    private final Map<Long, Long> lastBrowserRefreshTime = new ConcurrentHashMap<Long, Long>();

    private Object getRefreshLock(Long accountId) {
        return this.refreshLocks.computeIfAbsent(accountId, k -> new Object());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean checkLoginStatus(Long accountId) {
        Object object = this.getRefreshLock(accountId);
        synchronized (object) {
            return this.doCheckLoginStatus(accountId, true);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean checkLoginStatusQuietly(Long accountId) {
        Object object = this.getRefreshLock(accountId);
        synchronized (object) {
            return this.doCheckLoginStatus(accountId, false);
        }
    }

    private boolean doCheckLoginStatus(Long accountId, boolean logOperation) {
        return this.doCheckLoginStatusWithRetry(accountId, 0, logOperation);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private boolean doCheckLoginStatusWithRetry(Long accountId, int retryCount, boolean logOperation) {
        if (retryCount >= 2) {
            log.error("\u3010\u8d26\u53f7{}\u3011Login\u68c0\u67e5\u5931\u8d25\uff0c\u91cd\u8bd5\u6b21\u6570\u8fc7\u591a", (Object)accountId);
            this.riskGuardService.recordSessionExpired(accountId, "SESSION_RENEWAL", "\u767b\u5f55\u72b6\u6001\u8fde\u7eed\u68c0\u67e5\u5931\u8d25");
            return false;
        }
        try {
            if (!this.riskGuardService.isOperationAllowed(accountId, "SESSION_RENEWAL")) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u5f53\u524d\u98ce\u63a7\u6216\u4f1a\u8bdd\u51b7\u5374\u963b\u6b62Cookie\u7eed\u671f", (Object)accountId);
                return false;
            }
            String logPrefix = logOperation ? "\u4e3b\u52a8\u4fdd\u6d3b" : "\u88ab\u52a8\u68c0\u67e5";
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb{}\u767b\u5f55\u72b6\u6001... (\u91cd\u8bd5\u6b21\u6570: {}/2)", new Object[]{accountId, logPrefix, retryCount});
            XianyuCookie cookie = this.cookieMapper.selectOne(new LambdaQueryWrapper<XianyuCookie>()
                    .eq(XianyuCookie::getXianyuAccountId, accountId)
                    .orderByDesc(XianyuCookie::getCreatedTime)
                    .last("LIMIT 1"));
            if (cookie == null || cookie.getCookieText() == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie", (Object)accountId);
                return false;
            }
            String oldCookieStr = cookie.getCookieText();
            Map<String, String> cookies = XianyuSignUtils.parseCookies(oldCookieStr);
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.BACKGROUND);
            SessionCookieJar cookieJar = new SessionCookieJar(oldCookieStr);
            FormBody.Builder formBuilder = new FormBody.Builder();
            formBuilder.add("appName", "xianyu");
            formBuilder.add("fromSite", "77");
            formBuilder.add("hid", cookies.getOrDefault("unb", ""));
            formBuilder.add("ltl", "true");
            formBuilder.add("appEntrance", "web");
            formBuilder.add("_csrf_token", cookies.getOrDefault("XSRF-TOKEN", ""));
            formBuilder.add("umidToken", "");
            formBuilder.add("hsiz", cookies.getOrDefault("cookie2", ""));
            formBuilder.add("bizParams", "taobaoBizLoginFrom=web");
            formBuilder.add("mainPage", "false");
            formBuilder.add("isMobile", "false");
            formBuilder.add("lang", "zh_CN");
            formBuilder.add("returnUrl", "");
            formBuilder.add("isIframe", "true");
            formBuilder.add("documentReferer", "https://www.goofish.com/");
            formBuilder.add("defaultView", "hasLogin");
            formBuilder.add("umidTag", "SERVER");
            formBuilder.add("deviceId", cookies.getOrDefault("cna", ""));
            Request request = new Request.Builder().url(HAS_LOGIN_URL).header("User-Agent", BrowserFingerprintProvider.userAgent()).header("Accept", "application/json, text/plain, */*").header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8").header("Referer", "https://passport.goofish.com/").header("Origin", "https://passport.goofish.com").post((RequestBody)formBuilder.build()).build();
            OkHttpClient httpClient = cookieJar.createHttpClient();
            try (Response response = httpClient.newCall(request).execute();){
                boolean isRiskControl;
                if (!response.isSuccessful()) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u5931\u8d25: HTTP {}, \u51c6\u5907\u91cd\u8bd5... (\u91cd\u8bd5\u6b21\u6570: {}/2)", new Object[]{accountId, response.code(), retryCount + 1});
                    Thread.sleep(500L);
                    boolean bl = this.doCheckLoginStatusWithRetry(accountId, retryCount + 1, logOperation);
                    return bl;
                }
                String responseBody = response.body().string();
                log.debug("\u3010\u8d26\u53f7{}\u3011hasLogin\u54cd\u5e94\u5df2\u6536\u5230\uff0c\u957f\u5ea6={}", (Object)accountId, (Object)(responseBody == null ? 0 : responseBody.length()));
                boolean bl = isRiskControl = responseBody != null && (responseBody.contains("RGV587_ERROR") || responseBody.contains("\u88ab\u6324\u7206\u5566") || responseBody.contains("FAIL_SYS_RGV587_ERROR"));
                if (isRiskControl) {
                    this.riskGuardService.recordFailure(accountId, "SESSION_RENEWAL", "RGV587_ERROR", "hasLogin\u89e6\u53d1\u98ce\u63a7\u9a8c\u8bc1", null);
                    log.error("\u3010\u8d26\u53f7{}\u3011\u274c hasLogin\u89e6\u53d1\u98ce\u63a7", (Object)accountId);
                    log.error("\u3010\u8d26\u53f7{}\u3011\u7cfb\u7edf\u76ee\u524d\u65e0\u6cd5\u81ea\u52a8\u89e3\u51b3\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248-\u70b9\u51fb\u6d88\u606f-\u8fc7\u6ed1\u5757-\u590d\u5236\u6700\u65b0\u7684Cookie", (Object)accountId);
                    this.cookieMapper.update(null, new LambdaUpdateWrapper<XianyuCookie>().eq(XianyuCookie::getXianyuAccountId, accountId).set(XianyuCookie::getCookieStatus, 3));
                    this.operationLogService.log(accountId, "VERIFY", "COOKIE", "hasLogin\u89e6\u53d1\u98ce\u63a7\u9a8c\u8bc1\uff0c\u9700\u8981\u4eba\u5de5\u5904\u7406\u6ed1\u5757", 0, "COOKIE", String.valueOf(accountId), null, null, "\u89e6\u53d1\u98ce\u63a7", null);
                    throw new CaptchaRequiredException("\u89e6\u53d1\u98ce\u63a7\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248\u8fc7\u6ed1\u5757\u540e\u66f4\u65b0Cookie");
                }
                Map responseMap = (Map)this.objectMapper.readValue(responseBody, Map.class);
                Map content = (Map)responseMap.get("content");
                if (content != null && Boolean.TRUE.equals(content.get("success"))) {
                    boolean cookieChanged;
                    this.riskGuardService.recordSuccess(accountId, "SESSION_RENEWAL");
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 \u767b\u5f55\u72b6\u6001\u6709\u6548", (Object)accountId);
                    String newCookieStr = cookieJar.getCookieString();
                    boolean bl2 = cookieChanged = !newCookieStr.equals(oldCookieStr);
                    if (cookieChanged) {
                        Map<String, String> oldCookieMap = XianyuSignUtils.parseCookies(oldCookieStr);
                        Map<String, String> newCookieMap = XianyuSignUtils.parseCookies(newCookieStr);
                        String oldMh5tk = oldCookieMap.get("_m_h5_tk");
                        String newMh5tk = newCookieMap.get("_m_h5_tk");
                        boolean mh5tkUpdated = newMh5tk != null && !newMh5tk.equals(oldMh5tk);
                        String updatedTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
                        this.cookieMapper.update(null, new LambdaUpdateWrapper<XianyuCookie>()
                                .eq(XianyuCookie::getXianyuAccountId, accountId)
                                .set(XianyuCookie::getCookieText, newCookieStr)
                                .set(XianyuCookie::getCookieStatus, 1)
                                .set(XianyuCookie::getUpdatedTime, updatedTime)
                                .set(mh5tkUpdated && newMh5tk != null, XianyuCookie::getMH5Tk, newMh5tk));
                        if (mh5tkUpdated) {
                            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 _m_h5_tk\u5df2\u4ecehasLogin\u54cd\u5e94\u4e2d\u66f4\u65b0", (Object)accountId);
                        }
                        log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Cookie\u5df2\u901a\u8fc7SessionCookieJar\u81ea\u52a8\u66f4\u65b0\u5230\u6570\u636e\u5e93", (Object)accountId);
                    } else {
                        if (cookie.getCookieStatus() == null || cookie.getCookieStatus() != 1) {
                            String updatedTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
                            this.cookieMapper.update(null, new LambdaUpdateWrapper<XianyuCookie>()
                                    .eq(XianyuCookie::getXianyuAccountId, accountId)
                                    .set(XianyuCookie::getCookieStatus, 1)
                                    .set(XianyuCookie::getUpdatedTime, updatedTime));
                            log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Cookie\u72b6\u6001\u5df2\u66f4\u65b0\u4e3a\u6709\u6548", (Object)accountId);
                        }
                        log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u65e0\u53d8\u5316\uff0c\u767b\u5f55\u6001\u4ecd\u7136\u6709\u6548", (Object)accountId);
                    }
                    if (logOperation) {
                        this.operationLogService.log(accountId, "UPDATE", "COOKIE", cookieChanged ? "Cookie\u81ea\u52a8\u5237\u65b0\u6210\u529f" : "Cookie\u4fdd\u6d3b\u68c0\u67e5\u6709\u6548", 1, "COOKIE", String.valueOf(accountId), null, null, null, null);
                    }
                    boolean bl3 = true;
                    return bl3;
                }
                log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f \u767b\u5f55\u72b6\u6001\u65e0\u6548\uff0c\u51c6\u5907\u91cd\u8bd5... (\u91cd\u8bd5\u6b21\u6570: {}/2)", (Object)accountId, (Object)(retryCount + 1));
                if (logOperation) {
                    this.operationLogService.log(accountId, "VERIFY", "COOKIE", "\u767b\u5f55\u72b6\u6001\u68c0\u67e5\u5931\u8d25\uff0c\u51c6\u5907\u91cd\u8bd5", 0, "COOKIE", String.valueOf(accountId), null, null, "\u767b\u5f55\u72b6\u6001\u65e0\u6548", null);
                }
                Thread.sleep(500L);
                boolean bl4 = this.doCheckLoginStatusWithRetry(accountId, retryCount + 1, logOperation);
                return bl4;
            }
        }
        catch (Exception e) {
            if (this.isNetworkError(e)) {
                this.lastNetworkErrorAt.put(accountId, Long.valueOf(System.currentTimeMillis()));
                log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u9047\u5230\u7f51\u7edc/DNS\u5f02\u5e38\uff0c\u6682\u4e0d\u5224\u5b9a\u4e3a\u767b\u5f55\u8fc7\u671f: {}", (Object)accountId, (Object)e.getMessage());
                return false;
            }
            log.error("\u3010\u8d26\u53f7{}\u3011\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u5f02\u5e38\uff0c\u51c6\u5907\u91cd\u8bd5... (\u91cd\u8bd5\u6b21\u6570: {}/2)", new Object[]{accountId, retryCount + 1, e});
            if (logOperation) {
                this.operationLogService.log(accountId, "VERIFY", "COOKIE", "\u68c0\u67e5\u767b\u5f55\u72b6\u6001\u5f02\u5e38\uff0c\u51c6\u5907\u91cd\u8bd5: " + e.getMessage(), 0, "COOKIE", String.valueOf(accountId), null, null, e.getMessage(), null);
            }
            try {
                Thread.sleep(500L);
                return this.doCheckLoginStatusWithRetry(accountId, retryCount + 1, logOperation);
            }
            catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            return this.doCheckLoginStatusWithRetry(accountId, retryCount + 1, logOperation);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean refreshCookie(Long accountId) {
        Object object = this.getRefreshLock(accountId);
        synchronized (object) {
            try {
                if (this.isRecentNetworkError(accountId)) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011\u521a\u53d1\u751f\u7f51\u7edc/DNS\u5f02\u5e38\uff0c\u8df3\u8fc7\u672c\u6b21Cookie\u5237\u65b0\u53ca\u6d4f\u89c8\u5668\u515c\u5e95", (Object)accountId);
                    return false;
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0Cookie...", (Object)accountId);
                boolean success = this.doCheckLoginStatus(accountId, true);
                if (!success && this.isRecentNetworkError(accountId)) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u56e0\u7f51\u7edc/DNS\u5f02\u5e38\u5931\u8d25\uff0c\u8df3\u8fc7\u6d4f\u89c8\u5668\u515c\u5e95\u53ca\u5f02\u5e38\u6807\u8bb0", (Object)accountId);
                    return false;
                }
                if (!success) {
                    log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u5237\u65b0\u5931\u8d25\uff0c\u5f00\u59cb\u89e6\u53d1\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie", (Object)accountId);
                    if (!this.riskGuardService.isOperationAllowed(accountId, "SESSION_RENEWAL")) {
                        return false;
                    }
                    this.operationLogService.log(accountId, "REFRESH", "COOKIE", "hasLogin\u5237\u65b0\u5931\u8d25\uff0c\u5f00\u59cb\u89e6\u53d1\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie", 2, "COOKIE", String.valueOf(accountId), null, null, null, null);
                    success = this.refreshCookieWithBrowser(accountId);
                }
                if (success) {
                    log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Cookie\u5237\u65b0\u6210\u529f", (Object)accountId);
                    this.updateAccountStatusToNormal(accountId, "Cookie\u5237\u65b0\u6210\u529f\uff0c\u8d26\u53f7\u72b6\u6001\u6062\u590d\u6b63\u5e38");
                    this.operationLogService.log(accountId, "REFRESH", "COOKIE", "Cookie\u5237\u65b0\u6210\u529f", 1, "COOKIE", String.valueOf(accountId), null, null, null, null);
                } else {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u274c Cookie\u5237\u65b0\u5931\u8d25\uff0c\u9700\u8981\u624b\u52a8\u66f4\u65b0", (Object)accountId);
                    this.markAccountAsCookieRefreshAbnormal(accountId, "hasLogin\u548c\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5747\u5931\u8d25\uff0c\u9700\u8981\u624b\u52a8\u5904\u7406Cookie");
                    this.operationLogService.log(accountId, "REFRESH", "COOKIE", "Cookie\u5237\u65b0\u5931\u8d25\uff0c\u9700\u8981\u624b\u52a8\u66f4\u65b0\uff0c\u8d26\u53f7\u5df2\u6807\u8bb0\u4e3a\u5f02\u5e38\u5f85\u5904\u7406", 0, "COOKIE", String.valueOf(accountId), null, null, "hasLogin\u548c\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5747\u5931\u8d25", null);
                }
                return success;
            }
            catch (Exception e) {
                log.error("\u3010\u8d26\u53f7{}\u3011\u5237\u65b0Cookie\u5931\u8d25", (Object)accountId, (Object)e);
                this.markAccountAsCookieRefreshAbnormal(accountId, "\u5237\u65b0Cookie\u5f02\u5e38: " + e.getMessage());
                this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u5237\u65b0Cookie\u5f02\u5e38: " + e.getMessage(), 0, "COOKIE", String.valueOf(accountId), null, null, e.getMessage(), null);
                return false;
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private boolean refreshCookieWithBrowser(Long accountId) {
        Long lastTime = this.lastBrowserRefreshTime.get(accountId);
        if (lastTime != null && System.currentTimeMillis() - lastTime < 1800000L) {
            long remainingMinutes = (1800000L - (System.currentTimeMillis() - lastTime)) / 60000L;
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u51b7\u5374\u4e2d\uff0c\u5269\u4f59{}\u5206\u949f\uff0c\u8df3\u8fc7\u672c\u6b21", (Object)accountId, (Object)remainingMinutes);
            return false;
        }
        XianyuCookie cookie = this.cookieMapper.selectOne(new LambdaQueryWrapper<XianyuCookie>()
                .eq(XianyuCookie::getXianyuAccountId, accountId)
                .orderByDesc(XianyuCookie::getCreatedTime)
                .last("LIMIT 1"));
        if (cookie == null || cookie.getCookieText() == null || cookie.getCookieText().isBlank()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5931\u8d25\uff0c\u672a\u627e\u5230\u53ef\u7528Cookie", (Object)accountId);
            this.markAccountAsCookieRefreshAbnormal(accountId, "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5931\u8d25\uff1a\u672a\u627e\u5230\u53ef\u7528Cookie");
            this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5931\u8d25\uff0c\u8d26\u53f7\u5df2\u6807\u8bb0\u4e3a\u5f02\u5e38\u5f85\u5904\u7406", 0, "COOKIE", String.valueOf(accountId), null, null, "\u672a\u627e\u5230\u53ef\u7528Cookie", null);
            return false;
        }
        Map<String, String> existingCookies = XianyuSignUtils.parseCookies(cookie.getCookieText());
        if (existingCookies.isEmpty()) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5931\u8d25\uff0cCookie\u5185\u5bb9\u4e3a\u7a7a", (Object)accountId);
            this.markAccountAsCookieRefreshAbnormal(accountId, "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5931\u8d25\uff1aCookie\u5185\u5bb9\u4e3a\u7a7a");
            this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5931\u8d25\uff0c\u8d26\u53f7\u5df2\u6807\u8bb0\u4e3a\u5f02\u5e38\u5f85\u5904\u7406", 0, "COOKIE", String.valueOf(accountId), null, null, "Cookie\u5185\u5bb9\u4e3a\u7a7a", null);
            return false;
        }
        this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u5f00\u59cb\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie", 1, "COOKIE", String.valueOf(accountId), null, null, null, null);
        this.lastBrowserRefreshTime.put(accountId, System.currentTimeMillis());
        if (this.externalBrowserBridgeService.isEnabled()) {
            try {
                ExternalBrowserBridgeService.BridgeCookieResult bridgeResult = this.externalBrowserBridgeService.refreshCookieViaPatchright(accountId, cookie.getCookieText(), this.playwrightManager.getAccountProfileDirectory(accountId), 45L);
                if (bridgeResult.isSuccess()) {
                    LinkedHashMap<String, String> mergedCookies = new LinkedHashMap<String, String>(existingCookies);
                    mergedCookies.putAll(XianyuSignUtils.parseCookies(bridgeResult.getCookieText()));
                    String bridgedCookieText = mergedCookies.entrySet().stream().map(entry -> (String)entry.getKey() + "=" + (String)entry.getValue()).collect(Collectors.joining("; "));
                    String bridgedMh5Tk = (String)mergedCookies.get("_m_h5_tk");
                    if (mergedCookies.containsKey("unb") && bridgedMh5Tk != null && !bridgedMh5Tk.isBlank()) {
                        this.cookieMapper.update(null, new LambdaUpdateWrapper<XianyuCookie>()
                    .eq(XianyuCookie::getXianyuAccountId, accountId)
                    .set(XianyuCookie::getCookieText, bridgedCookieText)
                    .set(XianyuCookie::getCookieStatus, 1)
                    .set(XianyuCookie::getMH5Tk, bridgedMh5Tk));
                        this.operationLogService.log(accountId, "REFRESH", "COOKIE", "Patchright \u5916\u7f6e\u6d4f\u89c8\u5668\u5237\u65b0Cookie\u6210\u529f", 1, "COOKIE", String.valueOf(accountId), null, null, null, null);
                        return true;
                    }
                    log.warn("\u3010\u8d26\u53f7{}\u3011Patchright \u672a\u8fd4\u56de\u5b8c\u6574\u4f1a\u8bddCookie\uff0c\u56de\u9000 Java Playwright", (Object)accountId);
                } else {
                    log.warn("\u3010\u8d26\u53f7{}\u3011Patchright \u5237\u65b0\u5931\u8d25(code={})\uff0c\u56de\u9000 Java Playwright", (Object)accountId, (Object)bridgeResult.getErrorCode());
                }
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011Patchright \u6865\u63a5\u5f02\u5e38\uff0c\u56de\u9000 Java Playwright", (Object)accountId, (Object)e);
            }
        }
        try (PlaywrightManager.ManagedPersistentContext managed = this.playwrightManager.openPersistentContextForAccount(accountId);){
            BrowserContext context = managed.context();
            List<Cookie> browserCookies = this.buildBrowserCookies(existingCookies);
            context.addCookies(browserCookies);
            Page page = context.newPage();
            log.info("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\uff0c\u5f00\u59cb\u8bbf\u95ee {}", (Object)accountId, (Object)GOOFISH_IM_URL);
            page.navigate(GOOFISH_IM_URL, new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            page.reload(new Page.ReloadOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            List refreshedCookies = context.cookies(List.of(GOOFISH_IM_URL, "https://passport.goofish.com", "https://h5api.m.goofish.com", "https://www.taobao.com"));
            String refreshedCookieText = this.buildCookieText(refreshedCookies);
            if (refreshedCookieText.isBlank()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u672a\u83b7\u53d6\u5230\u65b0\u7684Cookie", (Object)accountId);
                this.markAccountAsCookieRefreshAbnormal(accountId, "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5931\u8d25\uff1a\u6d4f\u89c8\u5668\u672a\u8fd4\u56deCookie");
                this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5931\u8d25\uff0c\u8d26\u53f7\u5df2\u6807\u8bb0\u4e3a\u5f02\u5e38\u5f85\u5904\u7406", 0, "COOKIE", String.valueOf(accountId), null, null, "\u6d4f\u89c8\u5668\u672a\u8fd4\u56deCookie", null);
                boolean bl = false;
                return bl;
            }
            Map<String, String> refreshedCookieMap = XianyuSignUtils.parseCookies(refreshedCookieText);
            String newMh5Tk = refreshedCookieMap.get("_m_h5_tk");
            this.cookieMapper.update(null, new LambdaUpdateWrapper<XianyuCookie>()
                    .eq(XianyuCookie::getXianyuAccountId, accountId)
                    .set(XianyuCookie::getCookieText, refreshedCookieText)
                    .set(XianyuCookie::getCookieStatus, 1)
                    .set(newMh5Tk != null && !newMh5Tk.isBlank(), XianyuCookie::getMH5Tk, newMh5Tk));
            log.info("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u6210\u529f\uff0cCookie\u957f\u5ea6: {}", (Object)accountId, (Object)refreshedCookieText.length());
            this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u6210\u529f", 1, "COOKIE", String.valueOf(accountId), null, null, null, null);
            boolean bl = true;
            return bl;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5931\u8d25", (Object)accountId, (Object)e);
            this.markAccountAsCookieRefreshAbnormal(accountId, "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5f02\u5e38: " + e.getMessage());
            this.operationLogService.log(accountId, "REFRESH", "COOKIE", "\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u5931\u8d25\uff0c\u8d26\u53f7\u5df2\u6807\u8bb0\u4e3a\u5f02\u5e38\u5f85\u5904\u7406", 0, "COOKIE", String.valueOf(accountId), null, null, e.getMessage(), null);
            return false;
        }
    }

    private void markAccountAsCookieRefreshAbnormal(Long accountId, String reason) {
        try {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account == null) {
                this.operationLogService.log(accountId, "UPDATE", "ACCOUNT", "Cookie\u5237\u65b0\u5931\u8d25\u540e\u66f4\u65b0\u8d26\u53f7\u72b6\u6001\u5931\u8d25", 0, "ACCOUNT", String.valueOf(accountId), null, null, "\u8d26\u53f7\u4e0d\u5b58\u5728\uff0c\u539f\u56e0: " + reason, null);
                return;
            }
            if (Objects.equals(account.getStatus(), -2)) {
                this.operationLogService.log(accountId, "UPDATE", "ACCOUNT", "Cookie\u5237\u65b0\u5931\u8d25\uff0c\u8d26\u53f7\u5df2\u5904\u4e8e\u5f02\u5e38\u5f85\u5904\u7406\u72b6\u6001", 2, "ACCOUNT", String.valueOf(accountId), null, null, reason, null);
                return;
            }
            account.setStatus(-2);
            this.accountMapper.updateById(account);
            log.warn("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5931\u8d25\u540e\uff0c\u8d26\u53f7\u72b6\u6001\u5df2\u66f4\u65b0\u4e3a-2\uff08\u5f02\u5e38\u5f85\u5904\u7406\uff09", (Object)accountId);
            this.operationLogService.log(accountId, "UPDATE", "ACCOUNT", "Cookie\u5237\u65b0\u5931\u8d25\uff0c\u8d26\u53f7\u72b6\u6001\u5df2\u6807\u8bb0\u4e3a\u5f02\u5e38\u5f85\u5904\u7406(-2)", 1, "ACCOUNT", String.valueOf(accountId), null, null, reason, null);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011Cookie\u5237\u65b0\u5931\u8d25\u540e\u66f4\u65b0\u8d26\u53f7\u72b6\u6001\u5f02\u5e38", (Object)accountId, (Object)e);
            this.operationLogService.log(accountId, "UPDATE", "ACCOUNT", "Cookie\u5237\u65b0\u5931\u8d25\u540e\u66f4\u65b0\u8d26\u53f7\u72b6\u6001\u5f02\u5e38", 0, "ACCOUNT", String.valueOf(accountId), null, null, e.getMessage(), null);
        }
    }

    private void updateAccountStatusToNormal(Long accountId, String reason) {
        try {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account != null && Objects.equals(account.getStatus(), -2)) {
                account.setStatus(1);
                this.accountMapper.updateById(account);
                log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5237\u65b0\u6210\u529f\u540e\uff0c\u8d26\u53f7\u72b6\u6001\u5df2\u6062\u590d\u4e3a1\uff08\u6b63\u5e38\uff09", (Object)accountId);
                this.operationLogService.log(accountId, "UPDATE", "ACCOUNT", "Cookie\u5237\u65b0\u6210\u529f\uff0c\u8d26\u53f7\u72b6\u6001\u5df2\u6062\u590d\u6b63\u5e38", 1, "ACCOUNT", String.valueOf(accountId), null, null, reason, null);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011Cookie\u5237\u65b0\u6210\u529f\u540e\u6062\u590d\u8d26\u53f7\u72b6\u6001\u5931\u8d25", (Object)accountId, (Object)e);
            this.operationLogService.log(accountId, "UPDATE", "ACCOUNT", "Cookie\u5237\u65b0\u6210\u529f\u540e\u6062\u590d\u8d26\u53f7\u72b6\u6001\u5931\u8d25", 0, "ACCOUNT", String.valueOf(accountId), null, null, e.getMessage(), null);
        }
    }

    private List<Cookie> buildBrowserCookies(Map<String, String> cookieMap) {
        ArrayList<Cookie> browserCookies = new ArrayList<Cookie>();
        for (Map.Entry<String, String> entry : cookieMap.entrySet()) {
            String name = entry.getKey();
            String value = entry.getValue();
            if (name == null || name.isBlank() || value == null || value.isBlank()) continue;
            browserCookies.add(new Cookie(name, value).setDomain(GOOFISH_COOKIE_DOMAIN).setPath("/"));
            browserCookies.add(new Cookie(name, value).setDomain(TAOBAO_COOKIE_DOMAIN).setPath("/"));
        }
        return browserCookies;
    }

    private String buildCookieText(List<Cookie> cookies) {
        LinkedHashMap<String, String> cookieMap = new LinkedHashMap<String, String>();
        for (Cookie cookie : cookies) {
            if (cookie.name == null || cookie.name.isBlank() || cookie.value == null || cookie.value.isBlank()) continue;
            cookieMap.put(cookie.name, cookie.value);
        }
        return this.clearDuplicateCookies(XianyuSignUtils.formatCookies(cookieMap));
    }

    @Override
    public String clearDuplicateCookies(String cookieStr) {
        if (cookieStr == null || cookieStr.isEmpty()) {
            return cookieStr;
        }
        LinkedHashMap<String, String> cookies = new LinkedHashMap<String, String>();
        String[] parts = cookieStr.split(";\\s*");
        for (int i = parts.length - 1; i >= 0; --i) {
            String part = parts[i];
            int idx = part.indexOf(61);
            if (idx <= 0) continue;
            String key = part.substring(0, idx);
            String value = part.substring(idx + 1);
            cookies.putIfAbsent(key, value);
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
}

