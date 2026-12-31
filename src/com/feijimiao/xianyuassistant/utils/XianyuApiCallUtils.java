/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.service.AccountMtopPacer;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.CookieRefreshService;
import com.feijimiao.xianyuassistant.utils.XianyuApiUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class XianyuApiCallUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(XianyuApiCallUtils.class);
    @Autowired
    private CookieRefreshService cookieRefreshService;
    @Autowired
    private AccountService accountService;
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private AccountMtopPacer accountMtopPacer;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ConcurrentHashMap<Long, ReentrantLock> cookieUpdateLocks = new ConcurrentHashMap();
    private static final int MAX_RETRY_COUNT = 2;
    private static final long RETRY_INTERVAL = 500L;

    public ApiCallResult callApiWithRetry(Long accountId, String apiName, Map<String, Object> dataMap, String cookiesStr) {
        return this.callApiWithRetry(accountId, apiName, dataMap, cookiesStr, null, null, 0);
    }

    public ApiCallResult callApiWithRetry(Long accountId, String apiName, Map<String, Object> dataMap, String cookiesStr, Map<String, String> extraHeaders) {
        return this.callApiWithRetry(accountId, apiName, dataMap, cookiesStr, extraHeaders, null, 0);
    }

    public ApiCallResult callApiWithRetry(Long accountId, String apiName, Map<String, Object> dataMap, String cookiesStr, Map<String, String> extraHeaders, Map<String, String> extraQueryParams) {
        return this.callApiWithRetry(accountId, apiName, dataMap, cookiesStr, extraHeaders, extraQueryParams, 0);
    }

    private ApiCallResult callApiWithRetry(Long accountId, String apiName, Map<String, Object> dataMap, String cookiesStr, int retryCount) {
        return this.callApiWithRetry(accountId, apiName, dataMap, cookiesStr, null, null, retryCount);
    }

    private ApiCallResult callApiWithRetry(Long accountId, String apiName, Map<String, Object> dataMap, String cookiesStr, Map<String, String> extraHeaders, int retryCount) {
        return this.callApiWithRetry(accountId, apiName, dataMap, cookiesStr, extraHeaders, null, retryCount);
    }

    private ApiCallResult callApiWithRetry(Long accountId, String apiName, Map<String, Object> dataMap, String cookiesStr, Map<String, String> extraHeaders, Map<String, String> extraQueryParams, int retryCount) {
        try {
            Map responseMap;
            List ret;
            if (this.riskGuardService != null && !this.riskGuardService.isOperationAllowed(accountId, "INTERACTIVE")) {
                return new ApiCallResult(false, null, "\u8d26\u53f7\u5f53\u524d\u5904\u4e8e\u98ce\u63a7\u51b7\u5374\u6216\u4eba\u5de5\u5904\u7406\u72b6\u6001", false);
            }
            this.accountMtopPacer.acquireSlotAndWait(String.valueOf(accountId), AccountMtopPacer.PacingTier.INTERACTIVE);
            XianyuApiUtils.ApiCallResultWithHeaders result = XianyuApiUtils.callApiWithHeaders(apiName, dataMap, cookiesStr, null, null, extraHeaders, extraQueryParams);
            String response = result.getBody();
            if (response == null || response.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011API\u8c03\u7528\u5931\u8d25\uff1a\u54cd\u5e94\u4e3a\u7a7a, apiName={}", (Object)accountId, (Object)apiName);
                return new ApiCallResult(false, null, "\u54cd\u5e94\u4e3a\u7a7a", false);
            }
            List<String> setCookieHeaders = result.getSetCookieHeaders();
            if (!setCookieHeaders.isEmpty()) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u54cd\u5e94\u4e2d\u7684Set-Cookie\uff0c\u6570\u91cf: {}", (Object)accountId, (Object)setCookieHeaders.size());
                this.updateCookiesFromResponse(accountId, cookiesStr, setCookieHeaders);
            }
            if ((ret = (List)(responseMap = (Map)this.objectMapper.readValue(response, Map.class)).get("ret")) == null || ret.isEmpty()) {
                log.error("\u3010\u8d26\u53f7{}\u3011API\u54cd\u5e94\u683c\u5f0f\u9519\u8bef\uff1a\u7f3a\u5c11ret\u5b57\u6bb5, apiName={}", (Object)accountId, (Object)apiName);
                return new ApiCallResult(false, response, "\u54cd\u5e94\u683c\u5f0f\u9519\u8bef", false);
            }
            String retCode = (String)ret.get(0);
            if (retCode.contains("SUCCESS")) {
                if (this.riskGuardService != null) {
                    this.riskGuardService.recordSuccess(accountId, "INTERACTIVE");
                }
                log.info("\u3010\u8d26\u53f7{}\u3011API\u8c03\u7528\u6210\u529f: {}", (Object)accountId, (Object)apiName);
                return new ApiCallResult(true, response, null, false);
            }
            if (this.isTokenExpired(retCode)) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u68c0\u6d4b\u5230\u4ee4\u724c\u8fc7\u671f\uff0c\u5c1d\u8bd5\u81ea\u52a8\u5237\u65b0... (\u91cd\u8bd5\u6b21\u6570: {}/{})", new Object[]{accountId, retryCount, 2});
                if (retryCount >= 2) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u4ee4\u724c\u5237\u65b0\u91cd\u8bd5\u6b21\u6570\u5df2\u8fbe\u4e0a\u9650\uff0c\u505c\u6b62\u91cd\u8bd5", (Object)accountId);
                    return new ApiCallResult(false, response, "\u4ee4\u724c\u8fc7\u671f\u4e14\u81ea\u52a8\u5237\u65b0\u5931\u8d25", true);
                }
                boolean refreshSuccess = this.cookieRefreshService.refreshCookie(accountId);
                if (refreshSuccess) {
                    log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5237\u65b0\u6210\u529f\uff0c\u51c6\u5907\u91cd\u8bd5API\u8c03\u7528...", (Object)accountId);
                    Thread.sleep(500L);
                    String newCookieStr = this.accountService.getCookieByAccountId(accountId);
                    if (newCookieStr != null && !newCookieStr.isEmpty()) {
                        return this.callApiWithRetry(accountId, apiName, dataMap, newCookieStr, extraHeaders, extraQueryParams, retryCount + 1);
                    }
                    log.error("\u3010\u8d26\u53f7{}\u3011\u83b7\u53d6\u65b0Cookie\u5931\u8d25", (Object)accountId);
                } else {
                    log.warn("\u3010\u8d26\u53f7{}\u3011Cookie\u81ea\u52a8\u5237\u65b0\u5931\u8d25", (Object)accountId);
                }
                return new ApiCallResult(false, response, "\u4ee4\u724c\u8fc7\u671f\uff0c\u81ea\u52a8\u5237\u65b0\u5931\u8d25", true);
            }
            if (this.isRiskControl(retCode)) {
                if (this.riskGuardService != null) {
                    this.riskGuardService.recordFailure(accountId, "INTERACTIVE", retCode, retCode, null);
                }
                log.error("\u3010\u8d26\u53f7{}\u3011\u89e6\u53d1\u98ce\u63a7: {}", (Object)accountId, (Object)retCode);
                return new ApiCallResult(false, response, "\u89e6\u53d1\u98ce\u63a7\uff0c\u9700\u8981\u4eba\u5de5\u5904\u7406", false);
            }
            log.error("\u3010\u8d26\u53f7{}\u3011API\u8c03\u7528\u5931\u8d25: {}", (Object)accountId, (Object)retCode);
            return new ApiCallResult(false, response, retCode, false);
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011API\u8c03\u7528\u5f02\u5e38: apiName={}", new Object[]{accountId, apiName, e});
            return new ApiCallResult(false, null, "\u8c03\u7528\u5f02\u5e38: " + e.getMessage(), false);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void updateCookiesFromResponse(Long accountId, String currentCookieStr, List<String> setCookieHeaders) {
        ReentrantLock accountLock = this.cookieUpdateLocks.computeIfAbsent(accountId, ignored -> new ReentrantLock());
        accountLock.lock();
        try {
            String latestCookie = this.accountService.getCookieByAccountId(accountId);
            if (latestCookie == null || latestCookie.isEmpty()) {
                latestCookie = currentCookieStr;
            }
            String newCookieStr = this.mergeCookies(latestCookie, setCookieHeaders);
            if (!(newCookieStr = this.cookieRefreshService.clearDuplicateCookies(newCookieStr)).equals(latestCookie)) {
                this.accountService.updateCookie(accountId, newCookieStr);
                log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u4ece\u54cd\u5e94Set-Cookie\u66f4\u65b0\u5230\u6570\u636e\u5e93", (Object)accountId);
            }
        }
        catch (Exception e) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u5904\u7406\u54cd\u5e94Set-Cookie\u5931\u8d25", (Object)accountId, (Object)e);
        }
        finally {
            accountLock.unlock();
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

    private boolean isTokenExpired(String retCode) {
        return retCode.contains("FAIL_SYS_TOKEN_EXOIRED") || retCode.contains("FAIL_SYS_TOKEN_EXPIRED") || retCode.contains("FAIL_SYS_SESSION_EXPIRED") || retCode.contains("\u4ee4\u724c\u8fc7\u671f");
    }

    private boolean isRiskControl(String retCode) {
        return retCode.contains("RGV587_ERROR") || retCode.contains("\u88ab\u6324\u7206\u5566") || retCode.contains("FAIL_SYS_USER_VALIDATE");
    }

    public static class ApiCallResult {
        private final boolean success;
        private final String response;
        private final String errorMessage;
        private final boolean tokenExpired;

        public ApiCallResult(boolean success, String response, String errorMessage, boolean tokenExpired) {
            this.success = success;
            this.response = response;
            this.errorMessage = errorMessage;
            this.tokenExpired = tokenExpired;
        }

        public boolean isSuccess() {
            return this.success;
        }

        public String getResponse() {
            return this.response;
        }

        public String getErrorMessage() {
            return this.errorMessage;
        }

        public boolean isTokenExpired() {
            return this.tokenExpired;
        }

        public Map<String, Object> extractData() {
            if (this.response == null || this.response.isEmpty()) {
                return null;
            }
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map responseMap = (Map)mapper.readValue(this.response, Map.class);
                return (Map)responseMap.get("data");
            }
            catch (Exception e) {
                log.error("\u63d0\u53d6data\u5b57\u6bb5\u5931\u8d25", (Throwable)e);
                return null;
            }
        }
    }
}

