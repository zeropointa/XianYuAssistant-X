/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper
 *  jakarta.annotation.PostConstruct
 *  lombok.Generated
 *  okhttp3.OkHttpClient
 *  okhttp3.Request
 *  okhttp3.Request$Builder
 *  okhttp3.Response
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.config.PlaywrightManager;
import com.feijimiao.xianyuassistant.config.WebSocketConfig;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuCookie;
import com.feijimiao.xianyuassistant.exception.CaptchaRequiredException;
import com.feijimiao.xianyuassistant.exception.CookieExpiredException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuCookieMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.CookieRefreshService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import com.feijimiao.xianyuassistant.service.TokenRefreshService;
import com.feijimiao.xianyuassistant.service.WebSocketTokenService;
import com.feijimiao.xianyuassistant.utils.SessionCookieJar;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TokenRefreshServiceImpl
implements TokenRefreshService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(TokenRefreshServiceImpl.class);
    private static final long ONE_MINUTE_MS = 60000L;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuCookieMapper cookieMapper;
    @Autowired
    private WebSocketTokenService webSocketTokenService;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private CookieRefreshService cookieRefreshService;
    @Autowired
    private WebSocketConfig webSocketConfig;
    @Autowired
    private PlaywrightManager playwrightManager;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    private volatile long nextCookieKeepAliveTime = 0L;
    private static final String API_H5_TK = "https://h5api.m.goofish.com/h5/mtop.gaia.nodejs.gaia.idle.data.gw.v2.index.get/1.0/";
    private final Map<Long, Long> lastCookieExpireNotifyTimes = new ConcurrentHashMap<Long, Long>();
    private static final long COOKIE_NOTIFY_INTERVAL_MS = 600000L;

    @PostConstruct
    public void initRefreshSchedules() {
        this.scheduleNextCookieKeepAlive();
    }

    private long randomRefreshDelayMinutes() {
        int minMinutes = Math.max(1, this.webSocketConfig.getCredentialRefreshMinMinutes());
        int maxMinutes = Math.max(minMinutes, this.webSocketConfig.getCredentialRefreshMaxMinutes());
        return ThreadLocalRandom.current().nextLong(minMinutes, (long)maxMinutes + 1L);
    }

    private void scheduleNextCookieKeepAlive() {
        long delayMinutes = this.randomRefreshDelayMinutes();
        this.nextCookieKeepAliveTime = System.currentTimeMillis() + delayMinutes * 60000L;
        log.info("\ud83d\udcc5 \u4e0b\u6b21Cookie\u4fdd\u6d3b\u68c0\u67e5\u5c06\u5728 {} \u5206\u949f\u540e\u6267\u884c", (Object)delayMinutes);
    }

    @Override
    public boolean refreshMh5tkToken(Long accountId) {
        return this.refreshMh5tkTokenWithRetry(accountId, 0, false);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private boolean refreshMh5tkTokenWithRetry(Long accountId, int retryCount, boolean hasLoginAttempted) {
        try {
            if (!this.riskGuardService.isOperationAllowed(accountId, "TOKEN_RENEW")) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u98ce\u63a7\u6216\u4f1a\u8bdd\u51b7\u5374\u4e2d\uff0c\u8df3\u8fc7_m_h5_tk\u5237\u65b0", (Object)accountId);
                return false;
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0_m_h5_tk token... (\u91cd\u8bd5\u6b21\u6570: {})", (Object)accountId, (Object)retryCount);
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1"));
            if (cookie == null || cookie.getCookieText() == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u672a\u627e\u5230Cookie\uff0c\u65e0\u6cd5\u5237\u65b0token", (Object)accountId);
                return false;
            }
            String oldCookieStr = cookie.getCookieText();
            SessionCookieJar cookieJar = new SessionCookieJar(oldCookieStr);
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.BACKGROUND);
            Request request = new Request.Builder().url(API_H5_TK).header("User-Agent", BrowserFingerprintProvider.userAgent()).header("Referer", "https://market.m.goofish.com/").get().build();
            OkHttpClient okHttpClient = cookieJar.createHttpClient();
            try (Response response = okHttpClient.newCall(request).execute();){
                String newCookieStr = cookieJar.getCookieString();
                Map<String, String> newCookies = XianyuSignUtils.parseCookies(newCookieStr);
                String newMh5tk = newCookies.get("_m_h5_tk");
                if (newMh5tk != null && !newMh5tk.isEmpty()) {
                    boolean mh5tkChanged;
                    Map<String, String> oldCookies = XianyuSignUtils.parseCookies(oldCookieStr);
                    String oldMh5tk = oldCookies.get("_m_h5_tk");
                    boolean bl = mh5tkChanged = !newMh5tk.equals(oldMh5tk);
                    if (mh5tkChanged) {
                        cookie.setCookieText(newCookieStr);
                        cookie.setMH5Tk(newMh5tk);
                        this.cookieMapper.updateById(cookie);
                        this.riskGuardService.recordSuccess(accountId, "TOKEN_RENEW");
                        log.info("\u3010\u8d26\u53f7{}\u3011\u2705 _m_h5_tk token\u5237\u65b0\u6210\u529f\uff0c\u957f\u5ea6={}", (Object)accountId, (Object)newMh5tk.length());
                        this.operationLogService.log(accountId, "REFRESH", "TOKEN", "_m_h5_tk Token\u5237\u65b0\u6210\u529f\uff08\u901a\u8fc7SessionCookieJar\u81ea\u52a8\u5438\u6536Set-Cookie\uff09", 1, "TOKEN", String.valueOf(accountId), null, null, null, null);
                        boolean bl2 = true;
                        return bl2;
                    }
                    this.riskGuardService.recordSuccess(accountId, "TOKEN_RENEW");
                    log.info("\u3010\u8d26\u53f7{}\u3011_m_h5_tk\u672a\u53d8\u5316\uff0cToken\u4ecd\u7136\u6709\u6548", (Object)accountId);
                    boolean bl3 = true;
                    return bl3;
                }
                log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f \u54cd\u5e94\u4e2d\u672a\u5305\u542b\u65b0\u7684_m_h5_tk", (Object)accountId);
                boolean bl = this.handleMh5tkRefreshFailure(accountId, retryCount, hasLoginAttempted, "\u54cd\u5e94\u4e2d\u672a\u5305\u542b\u65b0Token");
                return bl;
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5237\u65b0_m_h5_tk token\u5931\u8d25", (Object)accountId, (Object)e);
            this.riskGuardService.recordFailure(accountId, "TOKEN_RENEW", "TOKEN_REFRESH_FAILURE", "_m_h5_tk\u5237\u65b0\u8bf7\u6c42\u5f02\u5e38", null);
            return this.handleMh5tkRefreshFailure(accountId, retryCount, hasLoginAttempted, "\u5f02\u5e38: " + e.getMessage());
        }
    }

    private boolean handleMh5tkRefreshFailure(Long accountId, int retryCount, boolean hasLoginAttempted, String reason) {
        if (retryCount < 2) {
            log.warn("\u3010\u8d26\u53f7{}\u3011_m_h5_tk\u5237\u65b0\u5931\u8d25({})\uff0c\u51c6\u5907\u91cd\u8bd5... (\u91cd\u8bd5\u6b21\u6570: {}/2)", new Object[]{accountId, reason, retryCount + 1});
            try {
                long randomInterval = 500L + new Random().nextLong(1001L);
                Thread.sleep(randomInterval);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return this.refreshMh5tkTokenWithRetry(accountId, retryCount + 1, hasLoginAttempted);
        }
        if (hasLoginAttempted) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5df2\u5c1d\u8bd5\u8fc7hasLogin\u5237\u65b0\u4f46\u4ecd\u5931\u8d25\uff0cCookie\u53ef\u80fd\u5df2\u5f7b\u5e95\u8fc7\u671f", (Object)accountId);
            this.cookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getCookieStatus, (Object)2));
            this.operationLogService.log(accountId, "REFRESH", "TOKEN", "_m_h5_tk Token\u5237\u65b0\u5931\u8d25\uff1ahasLogin\u540e\u4ecd\u65e0\u6cd5\u83b7\u53d6", 0, "TOKEN", String.valueOf(accountId), null, null, "hasLogin\u540e\u4ecd\u65e0\u6cd5\u83b7\u53d6Token", null);
            return false;
        }
        log.warn("\u3010\u8d26\u53f7{}\u3011_m_h5_tk\u5237\u65b0\u91cd\u8bd5\u5df2\u8fbe\u4e0a\u9650\uff0c\u5c1d\u8bd5\u901a\u8fc7hasLogin\u5237\u65b0Cookie...", (Object)accountId);
        return this.refreshMh5tkViaHasLogin(accountId, 0);
    }

    private boolean refreshMh5tkViaHasLogin(Long accountId, int hasLoginRetryCount) {
        if (hasLoginRetryCount >= 2) {
            log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u5237\u65b0\u91cd\u8bd5\u6b21\u6570\u5df2\u8fbe\u4e0a\u9650\uff0cCookie\u5df2\u5f7b\u5e95\u8fc7\u671f", (Object)accountId);
            this.riskGuardService.recordSessionExpired(accountId, "TOKEN_RENEW", "hasLogin\u5237\u65b0\u91cd\u8bd5\u6b21\u6570\u5df2\u8fbe\u4e0a\u9650");
            this.cookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).set(XianyuCookie::getCookieStatus, (Object)2));
            this.operationLogService.log(accountId, "REFRESH", "TOKEN", "_m_h5_tk Token\u5237\u65b0\u5931\u8d25\uff1aCookie\u8fc7\u671f\u4e14\u81ea\u52a8\u5237\u65b0\u5931\u8d25", 0, "TOKEN", String.valueOf(accountId), null, null, "Cookie\u8fc7\u671f\u4e14\u81ea\u52a8\u5237\u65b0\u5931\u8d25", null);
            return false;
        }
        log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u901a\u8fc7hasLogin\u5237\u65b0Cookie... (\u91cd\u8bd5\u6b21\u6570: {}/2)", (Object)accountId, (Object)hasLoginRetryCount);
        try {
            boolean refreshSuccess = this.cookieRefreshService.checkLoginStatus(accountId);
            if (refreshSuccess) {
                log.info("\u3010\u8d26\u53f7{}\u3011hasLogin\u6210\u529f\uff0c\u767b\u5f55\u6001\u6709\u6548\uff0c\u51c6\u5907\u91cd\u65b0\u83b7\u53d6_m_h5_tk\uff08\u91cd\u7f6e\u91cd\u8bd5\u8ba1\u6570\uff09", (Object)accountId);
                try {
                    long randomInterval = 500L + new Random().nextLong(1001L);
                    Thread.sleep(randomInterval);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return this.refreshMh5tkTokenWithRetry(accountId, 0, true);
            }
            log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u5931\u8d25", (Object)accountId);
        }
        catch (CaptchaRequiredException e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u540e\u7ee7\u7eed\u5237\u65b0Token\u65f6\u89e6\u53d1\u6ed1\u5757\u9a8c\u8bc1\uff0c\u505c\u6b62\u81ea\u52a8\u91cd\u8bd5\uff0c\u7b49\u5f85\u4eba\u5de5\u5904\u7406", (Object)accountId);
            throw e;
        }
        catch (CookieExpiredException e) {
            throw e;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u5237\u65b0\u8fc7\u7a0b\u53d1\u751f\u5f02\u5e38", (Object)accountId, (Object)e);
        }
        return this.refreshMh5tkViaHasLogin(accountId, hasLoginRetryCount + 1);
    }

    @Override
    public boolean refreshWebSocketToken(Long accountId) {
        try {
            log.info("\u3010\u8d26\u53f7{}\u3011\u5f00\u59cb\u5237\u65b0WebSocket token...", (Object)accountId);
            String newToken = this.webSocketTokenService.refreshToken(accountId);
            if (newToken != null && !newToken.isEmpty()) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 WebSocket token\u5237\u65b0\u6210\u529f", (Object)accountId);
                return true;
            }
            log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f WebSocket token\u5237\u65b0\u5931\u8d25", (Object)accountId);
            return false;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5237\u65b0WebSocket token\u5931\u8d25", (Object)accountId, (Object)e);
            return false;
        }
    }

    @Override
    public boolean needsRefresh(Long accountId) {
        try {
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1"));
            if (cookie == null) {
                return false;
            }
            if (cookie.getTokenExpireTime() != null) {
                long oneHour;
                long currentTime = System.currentTimeMillis();
                long expireTime = cookie.getTokenExpireTime();
                if (expireTime - currentTime < (oneHour = 3600000L)) {
                    log.info("\u3010\u8d26\u53f7{}\u3011WebSocket token\u5373\u5c06\u8fc7\u671f\uff0c\u9700\u8981\u5237\u65b0", (Object)accountId);
                    return true;
                }
            }
            return false;
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u68c0\u67e5token\u72b6\u6001\u5931\u8d25", (Object)accountId, (Object)e);
            return false;
        }
    }

    @Scheduled(fixedDelay=60000L, initialDelay=60000L)
    public void scheduledCookieKeepAlive() {
        if (System.currentTimeMillis() < this.nextCookieKeepAliveTime) {
            return;
        }
        this.scheduleNextCookieKeepAlive();
        try {
            log.info("\ud83d\udd04 \u5f00\u59cb\u5b9a\u671fCookie\u4fdd\u6d3b + Token\u5237\u65b0\u68c0\u67e5...");
            List accounts = this.accountMapper.selectList(null);
            int keepAliveSuccessCount = 0;
            int tokenRefreshSuccessCount = 0;
            int failCount = 0;
            for (int index = 0; index < accounts.size(); ++index) {
                XianyuAccount account = (XianyuAccount)accounts.get(index);
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                try {
                    if (Integer.valueOf(1).equals(account.getStatus()) && this.riskGuardService.isOperationAllowed(account.getId(), "SESSION_RENEWAL")) {
                        boolean loginOk = this.cookieRefreshService.checkLoginStatus(account.getId());
                        if (loginOk) {
                            ++keepAliveSuccessCount;
                            log.debug("\u3010\u8d26\u53f7{}\u3011hasLogin\u4fdd\u6d3b\u6210\u529f", (Object)account.getId());
                            boolean tokenOk = this.refreshMh5tkToken(account.getId());
                            if (tokenOk) {
                                ++tokenRefreshSuccessCount;
                                log.info("\u3010\u8d26\u53f7{}\u3011\u2705 Cookie\u4fdd\u6d3b + Token\u5237\u65b0\u6210\u529f", (Object)account.getId());
                            } else {
                                log.warn("\u3010\u8d26\u53f7{}\u3011\u26a0\ufe0f Cookie\u4fdd\u6d3b\u6210\u529f\u4f46Token\u5237\u65b0\u5931\u8d25", (Object)account.getId());
                            }
                        } else {
                            log.warn("\u3010\u8d26\u53f7{}\u3011hasLogin\u4fdd\u6d3b\u5931\u8d25\uff0c\u5f00\u59cb\u89e6\u53d1\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie...", (Object)account.getId());
                            boolean browserRefreshOk = this.cookieRefreshService.refreshCookie(account.getId());
                            if (browserRefreshOk) {
                                ++keepAliveSuccessCount;
                                boolean tokenOk = this.refreshMh5tkToken(account.getId());
                                if (tokenOk) {
                                    ++tokenRefreshSuccessCount;
                                }
                                log.info("\u3010\u8d26\u53f7{}\u3011\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0Cookie\u6210\u529f", (Object)account.getId());
                            } else {
                                ++failCount;
                                log.error("\u3010\u8d26\u53f7{}\u3011hasLogin\u548c\u6d4f\u89c8\u5668\u515c\u5e95\u5237\u65b0\u5747\u5931\u8d25\uff0cCookie\u5df2\u8fc7\u671f\uff0c\u9700\u624b\u52a8\u66f4\u65b0", (Object)account.getId());
                                this.triggerCookieExpireNotify(account.getId());
                            }
                        }
                    }
                }
                catch (Throwable e) {
                    ++failCount;
                    log.warn("\u3010\u8d26\u53f7{}\u3011Cookie\u4fdd\u6d3b\u5f02\u5e38\uff0c\u7ee7\u7eed\u5904\u7406\u5176\u4ed6\u8d26\u53f7", (Object)account.getId(), (Object)e);
                }
                if (index >= accounts.size() - 1) continue;
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextLong(5000L, 15001L));
                    continue;
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            log.info("\u2705 Cookie\u4fdd\u6d3b + Token\u5237\u65b0\u5b8c\u6210: \u4fdd\u6d3b\u6210\u529f{}\u4e2a, Token\u5237\u65b0\u6210\u529f{}\u4e2a, \u5931\u8d25{}\u4e2a", new Object[]{keepAliveSuccessCount, tokenRefreshSuccessCount, failCount});
        }
        catch (Exception e) {
            log.error("\u5b9a\u671fCookie\u4fdd\u6d3b\u68c0\u67e5\u5931\u8d25", (Throwable)e);
        }
    }

    @Scheduled(fixedDelay=60000L, initialDelay=60000L)
    public void scheduledRefreshWebSocketToken() {
        try {
            log.debug("\ud83d\udd04 \u68c0\u67e5WebSocket token\u662f\u5426\u9700\u8981\u5237\u65b0...");
            List accounts = this.accountMapper.selectList(null);
            for (int index = 0; index < accounts.size(); ++index) {
                XianyuAccount account = (XianyuAccount)accounts.get(index);
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                try {
                    if (Integer.valueOf(1).equals(account.getStatus()) && this.riskGuardService.isOperationAllowed(account.getId(), "TOKEN_RENEW") && this.needsRefresh(account.getId())) {
                        log.info("\ud83d\udd04 \u8d26\u53f7{}\u7684WebSocket token\u5373\u5c06\u8fc7\u671f\uff0c\u5f00\u59cb\u5237\u65b0...", (Object)account.getId());
                        boolean success = this.refreshWebSocketToken(account.getId());
                        if (success) {
                            log.info("\u2705 \u8d26\u53f7{}\u7684WebSocket token\u5237\u65b0\u6210\u529f", (Object)account.getId());
                        } else {
                            log.warn("\u26a0\ufe0f \u8d26\u53f7{}\u7684WebSocket token\u5237\u65b0\u5931\u8d25\uff0c\u5c06\u5728\u4e0b\u6b21\u68c0\u67e5\u65f6\u91cd\u8bd5", (Object)account.getId());
                        }
                    }
                }
                catch (CaptchaRequiredException e) {
                    log.warn("\u8d26\u53f7{}\u5237\u65b0 WebSocket Token \u9700\u8981\u6ed1\u5757\u9a8c\u8bc1\uff0c\u7ee7\u7eed\u5904\u7406\u5176\u4ed6\u8d26\u53f7", (Object)account.getId());
                }
                catch (CookieExpiredException e) {
                    log.warn("\u8d26\u53f7{} Cookie \u5df2\u8fc7\u671f\uff0c\u8df3\u8fc7\u672c\u6b21 Token \u5237\u65b0", (Object)account.getId());
                }
                catch (Exception e) {
                    log.warn("\u8d26\u53f7{}\u5237\u65b0 WebSocket Token \u5f02\u5e38\uff0c\u7ee7\u7eed\u5904\u7406\u5176\u4ed6\u8d26\u53f7", (Object)account.getId(), (Object)e);
                }
                if (index >= accounts.size() - 1) continue;
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextLong(3000L, 8001L));
                    continue;
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        catch (Exception e) {
            log.error("\u5b9a\u65f6\u68c0\u67e5WebSocket token\u5931\u8d25", (Throwable)e);
        }
    }

    @Override
    public void refreshAllAccountsTokens() {
        try {
            List accounts = this.accountMapper.selectList(null);
            int successCount = 0;
            int failCount = 0;
            for (XianyuAccount account : accounts) {
                if (account.getStatus() != 1 || !this.riskGuardService.isOperationAllowed(account.getId(), "TOKEN_RENEW")) continue;
                boolean success = this.refreshMh5tkToken(account.getId());
                if (success) {
                    ++successCount;
                } else {
                    ++failCount;
                }
                int randomInterval = 5000 + new Random().nextInt(5001);
                Thread.sleep(randomInterval);
            }
            log.info("\u2705 _m_h5_tk token\u5237\u65b0\u5b8c\u6210: \u6210\u529f{}\u4e2a, \u5931\u8d25{}\u4e2a", (Object)successCount, (Object)failCount);
        }
        catch (Exception e) {
            log.error("\u5237\u65b0\u6240\u6709\u8d26\u53f7token\u5931\u8d25", (Throwable)e);
        }
    }

    private void triggerCookieExpireNotify(Long accountId) {
        try {
            if (this.emailNotifyService == null || !this.emailNotifyService.isCookieExpireNotifyEnabled()) {
                return;
            }
            long now = System.currentTimeMillis();
            Long lastTime = this.lastCookieExpireNotifyTimes.get(accountId);
            if (lastTime != null && now - lastTime < 600000L) {
                log.debug("\u3010\u8d26\u53f7{}\u3011Cookie\u8fc7\u671f\u90ae\u4ef6\u901a\u77e5\u9632\u6296\u4e2d\uff0c\u8df3\u8fc7", (Object)accountId);
                return;
            }
            this.lastCookieExpireNotifyTimes.put(accountId, now);
            String accountNote = "";
            try {
                XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
                if (account != null) {
                    accountNote = account.getAccountNote() != null ? account.getAccountNote() : "";
                }
            }
            catch (Exception e) {
                log.debug("\u83b7\u53d6\u8d26\u53f7\u5907\u6ce8\u5931\u8d25: {}", (Object)e.getMessage());
            }
            this.emailNotifyService.sendCookieExpireNotifyEmail(accountId, accountNote);
        }
        catch (Exception e) {
            log.warn("\u89e6\u53d1Cookie\u8fc7\u671f\u90ae\u4ef6\u901a\u77e5\u5f02\u5e38: {}", (Object)e.getMessage());
        }
    }

    @Scheduled(fixedDelay=3600000L, initialDelay=300000L)
    public void scheduledCleanPlaywrightTempFiles() {
        try {
            this.playwrightManager.cleanTempFiles();
        }
        catch (Exception e) {
            log.warn("\u6e05\u7406Playwright\u4e34\u65f6\u6587\u4ef6\u5f02\u5e38: {}", (Object)e.getMessage());
        }
    }
}

