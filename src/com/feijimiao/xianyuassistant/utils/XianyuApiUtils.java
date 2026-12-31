/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.utils.HttpClientUtils;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XianyuApiUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(XianyuApiUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "https://h5api.m.goofish.com/h5/";
    private static final String APP_KEY = "34839810";

    public static Map<String, String> buildStandardHeaders(String cookiesStr) {
        HashMap<String, String> headers = new HashMap<String, String>();
        headers.put("Cookie", cookiesStr);
        headers.put("User-Agent", BrowserFingerprintProvider.userAgent());
        headers.put("Accept", "application/json");
        headers.put("Accept-Language", "zh-CN,zh;q=0.9");
        headers.put("Cache-Control", "no-cache");
        headers.put("Pragma", "no-cache");
        headers.put("Origin", "https://www.goofish.com");
        headers.put("Referer", "https://www.goofish.com/");
        headers.put("Sec-Fetch-Dest", "empty");
        headers.put("Sec-Fetch-Mode", "cors");
        headers.put("Sec-Fetch-Site", "same-site");
        headers.put("Sec-Ch-Ua", BrowserFingerprintProvider.secChUa());
        headers.put("Sec-Ch-Ua-Mobile", "?0");
        headers.put("Sec-Ch-Ua-Platform", BrowserFingerprintProvider.secChUaPlatform());
        return headers;
    }

    public static Map<String, String> buildStandardParams(String apiName, String timestamp, String sign) {
        HashMap<String, String> params = new HashMap<String, String>();
        params.put("jsv", "2.7.2");
        params.put("appKey", APP_KEY);
        params.put("t", timestamp);
        params.put("sign", sign);
        params.put("v", XianyuApiUtils.splitApiVersion(apiName));
        params.put("type", "originaljson");
        params.put("accountSite", "xianyu");
        params.put("dataType", "json");
        params.put("timeout", "20000");
        params.put("api", XianyuApiUtils.splitApiName(apiName));
        params.put("sessionOption", "AutoLoginOnly");
        return params;
    }

    /**
     * 支持 "mtop.xxx.yyy#4.0" 这种「接口名#版本」写法：
     * 少数接口（如 mtop.taobao.idle.rate.create）只认 /4.0/ 路径，1.0 会返回请求API不存在。
     */
    public static String splitApiName(String apiName) {
        if (apiName == null) {
            return "";
        }
        int idx = apiName.lastIndexOf('#');
        return idx > 0 ? apiName.substring(0, idx) : apiName;
    }

    public static String splitApiVersion(String apiName) {
        if (apiName == null) {
            return "1.0";
        }
        int idx = apiName.lastIndexOf('#');
        if (idx > 0 && idx < apiName.length() - 1) {
            String v = apiName.substring(idx + 1).trim();
            if (!v.isEmpty()) {
                return v;
            }
        }
        return "1.0";
    }

    public static void addSpmParams(Map<String, String> params, String spmCnt, String spmPre) {
        if (spmCnt != null && !spmCnt.isEmpty()) {
            params.put("spm_cnt", spmCnt);
        }
        if (spmPre != null && !spmPre.isEmpty()) {
            params.put("spm_pre", spmPre);
        }
    }

    public static String callApi(String apiName, Map<String, Object> dataMap, String cookiesStr, String spmCnt, String spmPre) {
        try {
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookiesStr);
            String token = XianyuSignUtils.extractToken(cookies);
            if (token == null || token.isEmpty()) {
                log.error("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6token");
                return null;
            }
            String timestamp = String.valueOf(System.currentTimeMillis());
            String dataJson = objectMapper.writeValueAsString(dataMap);
            String sign = XianyuSignUtils.generateSign(timestamp, token, dataJson);
            Map<String, String> params = XianyuApiUtils.buildStandardParams(apiName, timestamp, sign);
            if (spmCnt != null || spmPre != null) {
                XianyuApiUtils.addSpmParams(params, spmCnt, spmPre);
            }
            String url = XianyuApiUtils.buildUrl(apiName, params);
            Map<String, String> headers = XianyuApiUtils.buildStandardHeaders(cookiesStr);
            HashMap<String, String> body = new HashMap<String, String>();
            body.put("data", dataJson);
            log.info("\u8c03\u7528\u95f2\u9c7cAPI: {}", (Object)apiName);
            return HttpClientUtils.post(url, headers, body);
        }
        catch (Exception e) {
            log.error("\u8c03\u7528\u95f2\u9c7cAPI\u5931\u8d25: apiName={}", (Object)apiName, (Object)e);
            return null;
        }
    }

    public static ApiCallResultWithHeaders callApiWithHeaders(String apiName, Map<String, Object> dataMap, String cookiesStr, String spmCnt, String spmPre) {
        return XianyuApiUtils.callApiWithHeaders(apiName, dataMap, cookiesStr, spmCnt, spmPre, null);
    }

    public static ApiCallResultWithHeaders callApiWithHeaders(String apiName, Map<String, Object> dataMap, String cookiesStr, String spmCnt, String spmPre, Map<String, String> extraHeaders) {
        return XianyuApiUtils.callApiWithHeaders(apiName, dataMap, cookiesStr, spmCnt, spmPre, extraHeaders, null);
    }

    public static ApiCallResultWithHeaders callApiWithHeaders(String apiName, Map<String, Object> dataMap, String cookiesStr, String spmCnt, String spmPre, Map<String, String> extraHeaders, Map<String, String> extraQueryParams) {
        try {
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookiesStr);
            String token = XianyuSignUtils.extractToken(cookies);
            if (token == null || token.isEmpty()) {
                log.error("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6token");
                return new ApiCallResultWithHeaders(null, null);
            }
            String timestamp = String.valueOf(System.currentTimeMillis());
            String dataJson = objectMapper.writeValueAsString(dataMap);
            String sign = XianyuSignUtils.generateSign(timestamp, token, dataJson);
            Map<String, String> params = XianyuApiUtils.buildStandardParams(apiName, timestamp, sign);
            if (spmCnt != null || spmPre != null) {
                XianyuApiUtils.addSpmParams(params, spmCnt, spmPre);
            }
            if (extraQueryParams != null && !extraQueryParams.isEmpty()) {
                params.putAll(extraQueryParams);
            }
            String url = XianyuApiUtils.buildUrl(apiName, params);
            Map<String, String> headers = XianyuApiUtils.buildStandardHeaders(cookiesStr);
            if (extraHeaders != null && !extraHeaders.isEmpty()) {
                headers.putAll(extraHeaders);
            }
            HashMap<String, String> body = new HashMap<String, String>();
            body.put("data", dataJson);
            log.info("\u8c03\u7528\u95f2\u9c7cAPI(\u5e26\u54cd\u5e94\u5934): {}", (Object)apiName);
            HttpClientUtils.HttpResponseResult result = HttpClientUtils.postWithHeaders(url, headers, body);
            return new ApiCallResultWithHeaders(result != null ? result.getBody() : null, (Map<String, List<String>>)(result != null ? result.getHeaders() : null));
        }
        catch (Exception e) {
            log.error("\u8c03\u7528\u95f2\u9c7cAPI\u5931\u8d25: apiName={}", (Object)apiName, (Object)e);
            return new ApiCallResultWithHeaders(null, null);
        }
    }

    public static String callApi(String apiName, Map<String, Object> dataMap, String cookiesStr) {
        return XianyuApiUtils.callApi(apiName, dataMap, cookiesStr, null, null);
    }

    private static String buildUrl(String apiName, Map<String, String> params) {
        StringBuilder url = new StringBuilder(BASE_URL);
        url.append(XianyuApiUtils.splitApiName(apiName)).append("/")
           .append(XianyuApiUtils.splitApiVersion(apiName)).append("/");
        if (params != null && !params.isEmpty()) {
            url.append("?");
            boolean first = true;
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!first) {
                    url.append("&");
                }
                url.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                   .append("=")
                   .append(URLEncoder.encode(entry.getValue() == null ? "" : entry.getValue(), StandardCharsets.UTF_8));
                first = false;
            }
        }
        return url.toString();
    }

    public static boolean isSuccess(String response) {
        if (response == null || response.isEmpty()) {
            return false;
        }
        try {
            Map responseMap = (Map)objectMapper.readValue(response, Map.class);
            List ret = (List)responseMap.get("ret");
            return ret != null && !ret.isEmpty() && ((String)ret.get(0)).contains("SUCCESS");
        }
        catch (Exception e) {
            log.error("\u89e3\u6790API\u54cd\u5e94\u5931\u8d25", (Throwable)e);
            return false;
        }
    }

    public static Map<String, Object> extractData(String response) {
        if (response == null || response.isEmpty()) {
            return null;
        }
        try {
            Map responseMap = (Map)objectMapper.readValue(response, Map.class);
            return (Map)responseMap.get("data");
        }
        catch (Exception e) {
            log.error("\u63d0\u53d6data\u5b57\u6bb5\u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    public static String extractError(String response) {
        if (response == null || response.isEmpty()) {
            return "\u54cd\u5e94\u4e3a\u7a7a";
        }
        try {
            Map responseMap = (Map)objectMapper.readValue(response, Map.class);
            List ret = (List)responseMap.get("ret");
            if (ret != null && !ret.isEmpty()) {
                return (String)ret.get(0);
            }
            return "\u672a\u77e5\u9519\u8bef";
        }
        catch (Exception e) {
            log.error("\u63d0\u53d6\u9519\u8bef\u4fe1\u606f\u5931\u8d25", (Throwable)e);
            return "\u89e3\u6790\u54cd\u5e94\u5931\u8d25: " + e.getMessage();
        }
    }

    public static class ApiCallResultWithHeaders {
        private final String body;
        private final Map<String, List<String>> headers;

        public ApiCallResultWithHeaders(String body, Map<String, List<String>> headers) {
            this.body = body;
            this.headers = headers;
        }

        public String getBody() {
            return this.body;
        }

        public Map<String, List<String>> getHeaders() {
            return this.headers;
        }

        public List<String> getSetCookieHeaders() {
            if (this.headers == null) {
                return Collections.emptyList();
            }
            List<String> setCookies = this.headers.get("Set-Cookie");
            return setCookies != null ? setCookies : Collections.emptyList();
        }
    }
}

