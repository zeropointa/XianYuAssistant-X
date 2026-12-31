/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.zxing.BarcodeFormat
 *  com.google.zxing.EncodeHintType
 *  com.google.zxing.WriterException
 *  com.google.zxing.client.j2se.MatrixToImageWriter
 *  com.google.zxing.common.BitMatrix
 *  com.google.zxing.qrcode.QRCodeWriter
 *  lombok.Generated
 *  okhttp3.FormBody$Builder
 *  okhttp3.Headers
 *  okhttp3.Headers$Builder
 *  okhttp3.HttpUrl
 *  okhttp3.HttpUrl$Builder
 *  okhttp3.OkHttpClient
 *  okhttp3.OkHttpClient$Builder
 *  okhttp3.Request
 *  okhttp3.Request$Builder
 *  okhttp3.RequestBody
 *  okhttp3.Response
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.controller.dto.QRLoginResponse;
import com.feijimiao.xianyuassistant.controller.dto.QRLoginSession;
import com.feijimiao.xianyuassistant.controller.dto.QRStatusResponse;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.QRLoginService;
import com.feijimiao.xianyuassistant.utils.CookieUtils;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import lombok.Generated;
import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class QRLoginServiceImpl
implements QRLoginService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(QRLoginServiceImpl.class);
    private final Map<String, QRLoginSession> sessions = new ConcurrentHashMap<String, QRLoginSession>();
    private final OkHttpClient httpClient;
    private final Gson gson = new Gson();
    @Autowired
    private AccountService accountService;
    @Autowired
    private XianyuAccountMapper accountMapper;
    private static final String HOST = "https://passport.goofish.com";
    private static final String API_MINI_LOGIN = "https://passport.goofish.com/mini_login.htm";
    private static final String API_GENERATE_QR = "https://passport.goofish.com/newlogin/qrcode/generate.do";
    private static final String API_SCAN_STATUS = "https://passport.goofish.com/newlogin/qrcode/query.do";
    private static final String API_H5_TK = "https://h5api.m.goofish.com/h5/mtop.gaia.nodejs.gaia.idle.data.gw.v2.index.get/1.0/";

    public QRLoginServiceImpl() {
        this.httpClient = new OkHttpClient.Builder().connectTimeout(30L, TimeUnit.SECONDS).readTimeout(60L, TimeUnit.SECONDS).writeTimeout(30L, TimeUnit.SECONDS).followRedirects(true).build();
    }

    private Headers generateHeaders() {
        return new Headers.Builder().add("User-Agent", BrowserFingerprintProvider.userAgent()).add("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8").add("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8").add("Upgrade-Insecure-Requests", "1").build();
    }

    private Headers generateApiHeaders() {
        return new Headers.Builder().add("User-Agent", BrowserFingerprintProvider.userAgent()).add("Accept", "application/json, text/plain, */*").add("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8").add("Referer", "https://passport.goofish.com/").add("Origin", HOST).build();
    }

    private void getMh5tk(QRLoginSession session) throws IOException {
        block19: {
            log.info("\u5f00\u59cb\u83b7\u53d6_m_h5_tk token...");
            HashMap<String, String> data = new HashMap<String, String>();
            data.put("bizScene", "home");
            String dataStr = this.gson.toJson(data);
            long t = System.currentTimeMillis();
            String appKey = "34839810";
            Request request = new Request.Builder().url(API_H5_TK).headers(this.generateApiHeaders()).get().build();
            try (Response response = this.httpClient.newCall(request).execute();){
                if (response.isSuccessful()) {
                    List cookieHeaders = response.headers("Set-Cookie");
                    for (String cookie : cookieHeaders) {
                        String[] parts = cookie.split(";")[0].split("=", 2);
                        if (parts.length != 2) continue;
                        session.getCookies().put(parts[0], parts[1]);
                        log.debug("\u63d0\u53d6\u5230Cookie\u5b57\u6bb5: {}", (Object)parts[0]);
                    }
                    String mh5tk = session.getCookies().get("_m_h5_tk");
                    String token = "";
                    if (mh5tk != null && mh5tk.contains("_")) {
                        token = mh5tk.split("_")[0];
                        log.info("\u5df2\u63d0\u53d6_m_h5_tk token\uff0c\u957f\u5ea6={}", (Object)token.length());
                    } else {
                        log.warn("\u672a\u627e\u5230_m_h5_tk\uff0c\u5f53\u524dcookies: {}", session.getCookies().keySet());
                    }
                    String signInput = token + "&" + t + "&" + appKey + "&" + dataStr;
                    String sign = this.md5(signInput);
                    HttpUrl url = HttpUrl.parse((String)API_H5_TK).newBuilder().addQueryParameter("jsv", "2.7.2").addQueryParameter("appKey", appKey).addQueryParameter("t", String.valueOf(t)).addQueryParameter("sign", sign).addQueryParameter("v", "1.0").addQueryParameter("type", "originaljson").addQueryParameter("dataType", "json").addQueryParameter("timeout", "20000").addQueryParameter("api", "mtop.gaia.nodejs.gaia.idle.data.gw.v2.index.get").addQueryParameter("data", dataStr).build();
                    Request request2 = new Request.Builder().url(url).headers(this.generateApiHeaders()).header("Cookie", CookieUtils.formatCookies(session.getCookies())).post(RequestBody.create((byte[])new byte[0])).build();
                    try (Response response2 = this.httpClient.newCall(request2).execute();){
                        if (response2.isSuccessful()) {
                            List cookieHeaders2 = response2.headers("Set-Cookie");
                            for (String cookie : cookieHeaders2) {
                                String[] parts = cookie.split(";")[0].split("=", 2);
                                if (parts.length != 2) continue;
                                session.getCookies().put(parts[0], parts[1]);
                            }
                            log.info("_m_h5_tk\u83b7\u53d6\u6210\u529f: sessionId={}, cookies\u5305\u542b: {}", (Object)session.getSessionId(), session.getCookies().keySet());
                        } else {
                            log.warn("\u7b2c\u4e8c\u6b21\u8bf7\u6c42\u5931\u8d25\uff0c\u72b6\u6001\u7801: {}", (Object)response2.code());
                        }
                        break block19;
                    }
                }
                log.error("\u83b7\u53d6_m_h5_tk\u5931\u8d25\uff0c\u72b6\u6001\u7801: {}", (Object)response.code());
            }
        }
    }

    private Map<String, String> getLoginParams(QRLoginSession session) throws IOException {
        HttpUrl url = HttpUrl.parse((String)API_MINI_LOGIN).newBuilder().addQueryParameter("lang", "zh_cn").addQueryParameter("appName", "xianyu").addQueryParameter("appEntrance", "web").addQueryParameter("styleType", "vertical").addQueryParameter("bizParams", "").addQueryParameter("notLoadSsoView", "false").addQueryParameter("notKeepLogin", "false").addQueryParameter("isMobile", "false").addQueryParameter("qrCodeFirst", "false").addQueryParameter("stie", "77").addQueryParameter("rnd", String.valueOf(Math.random())).build();
        Request request = new Request.Builder().url(url).headers(this.generateHeaders()).header("Cookie", CookieUtils.formatCookies(session.getCookies())).get().build();
        try (Response response = this.httpClient.newCall(request).execute();){
            if (response.isSuccessful()) {
                String html = response.body().string();
                log.debug("\u83b7\u53d6\u767b\u5f55\u9875\u9762HTML\u957f\u5ea6: {}", (Object)html.length());
                Pattern pattern = Pattern.compile("window\\.viewData\\s*=\\s*(\\{.*?\\});", 32);
                Matcher matcher = pattern.matcher(html);
                if (matcher.find()) {
                    String jsonString = matcher.group(1);
                    log.debug("\u63d0\u53d6\u5230viewData\uff0c\u957f\u5ea6={}", (Object)jsonString.length());
                    JsonObject viewData = (JsonObject)this.gson.fromJson(jsonString, JsonObject.class);
                    JsonObject loginFormData = viewData.getAsJsonObject("loginFormData");
                    if (loginFormData != null) {
                        HashMap<String, String> params = new HashMap<String, String>();
                        loginFormData.entrySet().forEach(entry -> {
                            if (((JsonElement)entry.getValue()).isJsonPrimitive()) {
                                params.put((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
                            } else {
                                params.put((String)entry.getKey(), ((JsonElement)entry.getValue()).toString());
                            }
                        });
                        params.put("umidTag", "SERVER");
                        session.getParams().putAll(params);
                        log.info("\u83b7\u53d6\u767b\u5f55\u53c2\u6570\u6210\u529f: {}, \u53c2\u6570\u6570\u91cf: {}", (Object)session.getSessionId(), (Object)params.size());
                        HashMap<String, String> hashMap = params;
                        return hashMap;
                    }
                    log.error("viewData\u4e2d\u6ca1\u6709loginFormData\u5b57\u6bb5\uff0cviewData keys: {}", (Object)viewData.keySet());
                } else {
                    log.error("\u672a\u5339\u914d\u5230window.viewData\uff0c\u5c1d\u8bd5\u67e5\u627e\u5176\u4ed6\u6a21\u5f0f");
                    Pattern pattern2 = Pattern.compile("var\\s+viewData\\s*=\\s*(\\{.*?\\});", 32);
                    Matcher matcher2 = pattern2.matcher(html);
                    if (matcher2.find()) {
                        String jsonString = matcher2.group(1);
                        log.debug("\u4f7f\u7528\u5907\u7528\u6a21\u5f0f\u63d0\u53d6\u5230viewData");
                        JsonObject viewData = (JsonObject)this.gson.fromJson(jsonString, JsonObject.class);
                        JsonObject loginFormData = viewData.getAsJsonObject("loginFormData");
                        if (loginFormData != null) {
                            HashMap<String, String> params = new HashMap<String, String>();
                            loginFormData.entrySet().forEach(entry -> {
                                if (((JsonElement)entry.getValue()).isJsonPrimitive()) {
                                    params.put((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
                                } else {
                                    params.put((String)entry.getKey(), ((JsonElement)entry.getValue()).toString());
                                }
                            });
                            params.put("umidTag", "SERVER");
                            session.getParams().putAll(params);
                            log.info("\u83b7\u53d6\u767b\u5f55\u53c2\u6570\u6210\u529f(\u5907\u7528\u6a21\u5f0f): {}", (Object)session.getSessionId());
                            HashMap<String, String> hashMap = params;
                            return hashMap;
                        }
                    }
                }
                log.error("\u65e0\u6cd5\u63d0\u53d6\u767b\u5f55\u53c2\u6570\uff0c\u9875\u9762HTML\u957f\u5ea6={}", (Object)html.length());
                Map<String, String> params = this.extractParamsFromHtml(html);
                if (!params.isEmpty()) {
                    params.put("umidTag", "SERVER");
                    session.getParams().putAll(params);
                    log.info("\u4f7f\u7528\u5907\u7528\u65b9\u6cd5\u63d0\u53d6\u5230\u53c2\u6570: {}", params.keySet());
                    Map<String, String> map = params;
                    return map;
                }
                throw new RuntimeException("\u672a\u627e\u5230loginFormData");
            }
            throw new RuntimeException("\u83b7\u53d6\u767b\u5f55\u53c2\u6570\u5931\u8d25\uff0cHTTP\u72b6\u6001\u7801: " + response.code());
        }
    }

    @Override
    public QRLoginResponse generateQRCode() {
        return this.generateQRCode(null);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public QRLoginResponse generateQRCode(Long targetAccountId) {
        try {
            if (targetAccountId != null) {
                if (targetAccountId <= 0L) throw new IllegalArgumentException("\u76ee\u6807\u8d26\u53f7\u4e0d\u5b58\u5728");
                if (this.accountMapper.selectById(targetAccountId) == null) {
                    throw new IllegalArgumentException("\u76ee\u6807\u8d26\u53f7\u4e0d\u5b58\u5728");
                }
            }
            String sessionId = UUID.randomUUID().toString();
            QRLoginSession session = new QRLoginSession(sessionId);
            session.setTargetAccountId(targetAccountId);
            this.getMh5tk(session);
            Map<String, String> loginParams = this.getLoginParams(session);
            HttpUrl.Builder urlBuilder = HttpUrl.parse((String)API_GENERATE_QR).newBuilder();
            loginParams.forEach((arg_0, arg_1) -> ((HttpUrl.Builder)urlBuilder).addQueryParameter(arg_0, arg_1));
            Request request = new Request.Builder().url(urlBuilder.build()).headers(this.generateApiHeaders()).get().build();
            try (Response response = this.httpClient.newCall(request).execute();){
                if (!response.isSuccessful()) return new QRLoginResponse(false, "\u751f\u6210\u4e8c\u7ef4\u7801\u5931\u8d25");
                String responseBody = response.body().string();
                log.debug("\u83b7\u53d6\u4e8c\u7ef4\u7801\u63a5\u53e3\u54cd\u5e94\u5df2\u6536\u5230\uff0c\u957f\u5ea6={}", (Object)(responseBody == null ? 0 : responseBody.length()));
                JsonObject results = (JsonObject)this.gson.fromJson(responseBody, JsonObject.class);
                JsonObject content = results.getAsJsonObject("content");
                if (content != null && content.get("success").getAsBoolean()) {
                    JsonObject data = content.getAsJsonObject("data");
                    session.getParams().put("t", data.get("t").getAsString());
                    session.getParams().put("ck", data.get("ck").getAsString());
                    String qrContent = data.get("codeContent").getAsString();
                    session.setQrContent(qrContent);
                    String qrDataUrl = this.generateQRCodeImage(qrContent);
                    session.setQrCodeUrl(qrDataUrl);
                    session.setStatus("waiting");
                    this.sessions.put(sessionId, session);
                    new Thread(() -> this.monitorQRStatus(sessionId)).start();
                    log.info("\u4e8c\u7ef4\u7801\u751f\u6210\u6210\u529f: {}", (Object)sessionId);
                    QRLoginResponse qRLoginResponse = new QRLoginResponse(true, sessionId, qrDataUrl, null);
                    return qRLoginResponse;
                }
                QRLoginResponse qRLoginResponse = new QRLoginResponse(false, "\u83b7\u53d6\u767b\u5f55\u4e8c\u7ef4\u7801\u5931\u8d25");
                return qRLoginResponse;
            }
        }
        catch (Exception e) {
            log.error("\u4e8c\u7ef4\u7801\u751f\u6210\u8fc7\u7a0b\u4e2d\u53d1\u751f\u5f02\u5e38", (Throwable)e);
            return new QRLoginResponse(false, "\u751f\u6210\u4e8c\u7ef4\u7801\u5931\u8d25: " + e.getMessage());
        }
    }

    private Map<String, String> extractParamsFromHtml(String html) {
        String[] paramNames;
        HashMap<String, String> params = new HashMap<String, String>();
        for (String paramName : paramNames = new String[]{"appName", "appEntrance", "hsiz", "rnd", "bizParams", "isMobile", "lang", "returnUrl", "fromSite", "umidToken"}) {
            Pattern pattern = Pattern.compile("\"" + paramName + "\"\\s*:\\s*\"([^\"]+)\"");
            Matcher matcher = pattern.matcher(html);
            if (!matcher.find()) continue;
            params.put(paramName, matcher.group(1));
            log.debug("\u63d0\u53d6\u5230\u53c2\u6570 {}\uff0c\u503c\u957f\u5ea6={}", (Object)paramName, (Object)matcher.group(1).length());
        }
        return params;
    }

    private String generateQRCodeImage(String content) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        HashMap<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, 300, 300, hints);
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage((BitMatrix)bitMatrix);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write((RenderedImage)qrImage, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();
        String base64 = Base64.getEncoder().encodeToString(imageBytes);
        return "data:image/png;base64," + base64;
    }

    private void monitorQRStatus(String sessionId) {
        block14: {
            try {
                QRLoginSession session = this.sessions.get(sessionId);
                if (session == null) {
                    return;
                }
                log.info("\u5f00\u59cb\u76d1\u63a7\u4e8c\u7ef4\u7801\u72b6\u6001: {}", (Object)sessionId);
                long maxWaitTime = 300000L;
                long startTime = System.currentTimeMillis();
                while (System.currentTimeMillis() - startTime < maxWaitTime) {
                    try {
                        if (!this.sessions.containsKey(sessionId)) break;
                        String qrCodeStatus = this.pollQRCodeStatus(session);
                        if ("CONFIRMED".equals(qrCodeStatus)) {
                            if ("success".equals(session.getStatus())) {
                                log.info("\u626b\u7801\u767b\u5f55\u6210\u529f: sessionId={}", (Object)sessionId);
                                break;
                            }
                            log.warn("\u626b\u7801\u767b\u5f55\u672a\u5b8c\u6210: sessionId={}, status={}", (Object)sessionId, (Object)session.getStatus());
                            break;
                        }
                        if (!"NEW".equals(qrCodeStatus)) {
                            if ("EXPIRED".equals(qrCodeStatus)) {
                                session.setStatus("expired");
                                log.info("\u4e8c\u7ef4\u7801\u5df2\u8fc7\u671f: {}", (Object)sessionId);
                                break;
                            }
                            if ("SCANED".equals(qrCodeStatus)) {
                                if ("waiting".equals(session.getStatus())) {
                                    session.setStatus("scanned");
                                    log.info("\u4e8c\u7ef4\u7801\u5df2\u626b\u63cf\uff0c\u7b49\u5f85\u786e\u8ba4: {}", (Object)sessionId);
                                }
                            } else {
                                session.setStatus("cancelled");
                                log.info("\u7528\u6237\u53d6\u6d88\u767b\u5f55: {}", (Object)sessionId);
                                break;
                            }
                        }
                        Thread.sleep(800L);
                    }
                    catch (Exception e) {
                        log.error("\u76d1\u63a7\u4e8c\u7ef4\u7801\u72b6\u6001\u5f02\u5e38", (Throwable)e);
                        Thread.sleep(2000L);
                    }
                }
                if (session != null && !Arrays.asList("success", "expired", "cancelled", "verification_required", "unb_mismatch", "error").contains(session.getStatus())) {
                    session.setStatus("expired");
                    log.info("\u4e8c\u7ef4\u7801\u76d1\u63a7\u8d85\u65f6\uff0c\u6807\u8bb0\u4e3a\u8fc7\u671f: {}", (Object)sessionId);
                }
            }
            catch (Exception e) {
                log.error("\u76d1\u63a7\u4e8c\u7ef4\u7801\u72b6\u6001\u5931\u8d25", (Throwable)e);
                QRLoginSession session = this.sessions.get(sessionId);
                if (session == null) break block14;
                session.setStatus("expired");
            }
        }
    }

    private String pollQRCodeStatus(QRLoginSession session) throws IOException {
        FormBody.Builder formBuilder = new FormBody.Builder();
        session.getParams().forEach((arg_0, arg_1) -> ((FormBody.Builder)formBuilder).add(arg_0, arg_1));
        Request request = new Request.Builder().url(API_SCAN_STATUS).headers(this.generateApiHeaders()).header("Cookie", CookieUtils.formatCookies(session.getCookies())).post((RequestBody)formBuilder.build()).build();
        try (Response response = this.httpClient.newCall(request).execute();){
            JsonObject data;
            String responseBody;
            JsonObject results;
            JsonObject content;
            if (response.isSuccessful() && (content = (results = (JsonObject)this.gson.fromJson(responseBody = response.body().string(), JsonObject.class)).getAsJsonObject("content")) != null && (data = content.getAsJsonObject("data")) != null) {
                String qrCodeStatus = data.get("qrCodeStatus").getAsString();
                if ("CONFIRMED".equals(qrCodeStatus)) {
                    if (data.has("iframeRedirect") && data.get("iframeRedirect").getAsBoolean()) {
                        session.setStatus("verification_required");
                        String iframeUrl = data.get("iframeRedirectUrl").getAsString();
                        session.setVerificationUrl(iframeUrl);
                        log.warn("\u26a0\ufe0f \u8d26\u53f7\u88ab\u98ce\u63a7\uff0c\u9700\u8981\u624b\u673a\u9a8c\u8bc1");
                        log.warn("   - \u4f1a\u8bddID: {}", (Object)session.getSessionId());
                        log.warn("   - \u9a8c\u8bc1URL: {}", (Object)iframeUrl);
                    } else {
                        log.info("\ud83c\udf89 \u626b\u7801\u786e\u8ba4\u6210\u529f\uff01\u5f00\u59cb\u4fdd\u5b58\u8d26\u53f7\u4fe1\u606f...");
                        session.setStatus("processing");
                        String existingMh5tk = session.getCookies().get("_m_h5_tk");
                        String existingMh5tkEnc = session.getCookies().get("_m_h5_tk_enc");
                        List cookieHeaders = response.headers("Set-Cookie");
                        for (String cookie : cookieHeaders) {
                            String[] parts = cookie.split(";")[0].split("=", 2);
                            if (parts.length != 2) continue;
                            session.getCookies().put(parts[0], parts[1]);
                            if (!"unb".equals(parts[0])) continue;
                            session.setUnb(parts[1]);
                            log.info("\u2705 \u83b7\u53d6\u5230UNB\uff0c\u957f\u5ea6={}", (Object)parts[1].length());
                        }
                        if (existingMh5tk != null && !session.getCookies().containsKey("_m_h5_tk")) {
                            session.getCookies().put("_m_h5_tk", existingMh5tk);
                            log.info("\u2705 \u5df2\u6062\u590d\u4e4b\u524d\u83b7\u53d6\u7684_m_h5_tk\uff0c\u957f\u5ea6={}", (Object)existingMh5tk.length());
                        }
                        if (existingMh5tkEnc != null && !session.getCookies().containsKey("_m_h5_tk_enc")) {
                            session.getCookies().put("_m_h5_tk_enc", existingMh5tkEnc);
                        }
                        if (session.getTargetAccountId() != null) {
                            XianyuAccount target = (XianyuAccount)this.accountMapper.selectById(session.getTargetAccountId());
                            if (target == null) {
                                session.setStatus("error");
                                session.setErrorMessage("\u76ee\u6807\u8d26\u53f7\u4e0d\u5b58\u5728");
                            } else if (target.getUnb() != null && !target.getUnb().isBlank() && !target.getUnb().equals(session.getUnb())) {
                                session.setStatus("unb_mismatch");
                                session.setErrorMessage("\u626b\u7801\u8d26\u53f7\u4e0e\u5f53\u524d\u9009\u4e2d\u8d26\u53f7\u4e0d\u4e00\u81f4\uff08UNB \u4e0d\u5339\u914d\uff09\uff0c\u8bf7\u91cd\u65b0\u626b\u7801");
                            } else {
                                this.saveCookieToDatabase(session);
                            }
                        } else {
                            this.saveCookieToDatabase(session);
                        }
                    }
                }
                String string = qrCodeStatus;
                return string;
            }
        }
        return "NEW";
    }

    @Override
    public QRStatusResponse getSessionStatus(String sessionId) {
        QRStatusResponse response = new QRStatusResponse();
        QRLoginSession session = this.sessions.get(sessionId);
        if (session == null) {
            response.setStatus("not_found");
            response.setMessage("\u4f1a\u8bdd\u4e0d\u5b58\u5728\u6216\u5df2\u8fc7\u671f");
            return response;
        }
        if (session.isExpired() && !"success".equals(session.getStatus())) {
            session.setStatus("expired");
        }
        String frontendStatus = this.convertToFrontendStatus(session.getStatus());
        response.setStatus(frontendStatus);
        response.setSessionId(sessionId);
        response.setAccountId(session.getAccountId());
        switch (session.getStatus()) {
            case "waiting": {
                response.setMessage("\u7b49\u5f85\u626b\u7801...");
                break;
            }
            case "scanned": {
                response.setMessage("\u5df2\u626b\u7801\uff0c\u7b49\u5f85\u786e\u8ba4...");
                break;
            }
            case "processing": {
                response.setMessage("\u767b\u5f55\u786e\u8ba4\u6210\u529f\uff0c\u6b63\u5728\u5b89\u5168\u4fdd\u5b58\u8d26\u53f7\u4fe1\u606f...");
                break;
            }
            case "success": {
                response.setMessage(session.getTargetAccountId() == null ? "\u767b\u5f55\u6210\u529f\uff01\u8d26\u53f7\u5df2\u6dfb\u52a0" : "Cookie\u66f4\u65b0\u6210\u529f");
                if (session.getCookies().isEmpty() || session.getUnb() == null) break;
                response.setCookies(CookieUtils.formatCookies(session.getCookies()));
                response.setUnb(session.getUnb());
                break;
            }
            case "unb_mismatch": {
                response.setMessage(session.getErrorMessage() == null ? "\u626b\u7801\u8d26\u53f7\u4e0e\u5f53\u524d\u9009\u4e2d\u8d26\u53f7\u4e0d\u4e00\u81f4\uff08UNB \u4e0d\u5339\u914d\uff09\uff0c\u8bf7\u91cd\u65b0\u626b\u7801" : session.getErrorMessage());
                break;
            }
            case "error": {
                response.setMessage(session.getErrorMessage() == null ? "\u626b\u7801\u767b\u5f55\u4fdd\u5b58\u5931\u8d25" : session.getErrorMessage());
                break;
            }
            case "expired": {
                response.setMessage("\u4e8c\u7ef4\u7801\u5df2\u8fc7\u671f\uff0c\u8bf7\u91cd\u65b0\u751f\u6210");
                break;
            }
            case "cancelled": {
                response.setMessage("\u7528\u6237\u53d6\u6d88\u767b\u5f55");
                break;
            }
            case "verification_required": {
                response.setMessage("\u8d26\u53f7\u88ab\u98ce\u63a7\uff0c\u9700\u8981\u624b\u673a\u9a8c\u8bc1");
                if (session.getVerificationUrl() == null) break;
                response.setVerificationUrl(session.getVerificationUrl());
                break;
            }
            default: {
                response.setMessage("\u672a\u77e5\u72b6\u6001");
            }
        }
        return response;
    }

    private String convertToFrontendStatus(String backendStatus) {
        switch (backendStatus) {
            case "waiting": {
                return "pending";
            }
            case "success": {
                return "confirmed";
            }
            case "scanned": 
            case "expired": 
            case "cancelled": 
            case "verification_required": 
            case "unb_mismatch": 
            case "error": {
                return backendStatus;
            }
        }
        return "pending";
    }

    @Override
    public Map<String, String> getSessionCookies(String sessionId) {
        QRLoginSession session = this.sessions.get(sessionId);
        if (session != null && "success".equals(session.getStatus())) {
            HashMap<String, String> result = new HashMap<String, String>();
            result.put("cookies", CookieUtils.formatCookies(session.getCookies()));
            result.put("unb", session.getUnb());
            return result;
        }
        return null;
    }

    @Override
    public void cleanupExpiredSessions() {
        ArrayList expiredSessions = new ArrayList();
        this.sessions.forEach((sessionId, session) -> {
            if (session.isExpired()) {
                expiredSessions.add(sessionId);
            }
        });
        expiredSessions.forEach(sessionId -> {
            this.sessions.remove(sessionId);
            log.info("\u6e05\u7406\u8fc7\u671f\u4f1a\u8bdd: {}", sessionId);
        });
    }

    private void saveCookieToDatabase(QRLoginSession session) {
        try {
            Long accountId;
            String unb = session.getUnb();
            if (unb == null || unb.isEmpty()) {
                log.error("\u274c UNB\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u4fdd\u5b58Cookie: sessionId={}", (Object)session.getSessionId());
                session.setStatus("error");
                return;
            }
            Map<String, String> cookies = session.getCookies();
            log.info("\ud83d\udcdd \u51c6\u5907\u4fdd\u5b58Cookie\u5230\u6570\u636e\u5e93\uff0c\u5f53\u524dCookie\u5305\u542b\u5b57\u6bb5: {}", cookies.keySet());
            String mH5Tk = cookies.get("_m_h5_tk");
            if (mH5Tk == null || mH5Tk.isEmpty()) {
                log.warn("\u26a0\ufe0f Cookie\u4e2d\u7f3a\u5c11_m_h5_tk\u5b57\u6bb5\uff01\u8fd9\u53ef\u80fd\u5bfc\u81f4\u540e\u7eedAPI\u8c03\u7528\u5931\u8d25");
            } else {
                log.info("\u2705 _m_h5_tk\u5df2\u5305\u542b\uff0c\u957f\u5ea6={}", (Object)mH5Tk.length());
            }
            String cookieText = CookieUtils.formatCookies(cookies);
            log.info("\ud83d\udce6 \u683c\u5f0f\u5316\u540e\u7684Cookie\u957f\u5ea6: {}", (Object)cookieText.length());
            String accountNote = "\u8d26\u53f7_" + unb.substring(0, Math.min(8, unb.length()));
            if (session.getTargetAccountId() != null) {
                accountId = session.getTargetAccountId();
                this.accountService.updateAccountCookie(accountId, unb, cookieText);
            } else {
                accountId = this.accountService.saveAccountAndCookie(accountNote, unb, cookieText, mH5Tk);
            }
            if (accountId != null && accountId > 0L) {
                session.setAccountId(accountId);
                session.setStatus("success");
                log.info("\u2705 \u626b\u7801\u767b\u5f55\u6210\u529f\uff01Cookie\u5df2\u4fdd\u5b58\u5230\u6570\u636e\u5e93");
                log.info("   - \u4f1a\u8bddID: {}", (Object)session.getSessionId());
                log.info("   - \u8d26\u53f7ID: {}", (Object)accountId);
                log.info("   - UNB: {}", (Object)unb);
                log.info("   - Cookie\u5b57\u6bb5\u6570: {}", (Object)cookies.size());
                log.info("   - m_h5_tk: {}", (Object)(mH5Tk != null ? "\u5df2\u4fdd\u5b58" : "\u672a\u63d0\u4f9b"));
                log.info("   - \u8d26\u53f7\u5907\u6ce8: {}", (Object)accountNote);
            } else {
                log.error("\u274c \u4fdd\u5b58Cookie\u5931\u8d25\uff1aaccountId\u4e3a\u7a7a");
                session.setStatus("error");
            }
        }
        catch (Exception e) {
            log.error("\u274c \u4fdd\u5b58Cookie\u5230\u6570\u636e\u5e93\u5931\u8d25: sessionId={}", (Object)session.getSessionId(), (Object)e);
            session.setErrorMessage(e.getMessage());
            session.setStatus("error");
        }
    }

    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xFF & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        }
        catch (Exception e) {
            log.error("MD5\u52a0\u5bc6\u5931\u8d25", (Throwable)e);
            return "";
        }
    }
}

