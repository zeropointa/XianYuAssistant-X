/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.ImageUploadService;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ImageUploadServiceImpl
implements ImageUploadService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ImageUploadServiceImpl.class);
    private static final String UPLOAD_URL = "https://stream-upload.goofish.com/api/upload.api?floderId=0&appkey=xy_chat&_input_charset=utf-8";
    private static final int MAX_WIDTH = 1920;
    private static final int MAX_HEIGHT = 1920;
    private static final int MAX_SIZE = 0x500000;
    private static final int QUALITY = 85;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private AccountService accountService;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30L)).build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ResultObject<String> uploadImage(Long accountId, byte[] imageData, String filename) {
        try {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account == null) {
                return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            String cookie = this.accountService.getCookieByAccountId(accountId);
            if (cookie == null || cookie.isEmpty()) {
                return ResultObject.failed("\u8d26\u53f7Cookie\u4e3a\u7a7a");
            }
            byte[] compressedData = this.compressImage(imageData);
            if (compressedData == null) {
                return ResultObject.failed("\u56fe\u7247\u538b\u7f29\u5931\u8d25");
            }
            String cdnUrl = this.uploadToGoofishCDN(cookie, compressedData, filename);
            if (cdnUrl == null) {
                return ResultObject.failed("\u4e0a\u4f20\u5230\u95f2\u9c7cCDN\u5931\u8d25");
            }
            if ("COOKIE_EXPIRED".equals(cdnUrl)) {
                this.accountService.updateCookieStatus(accountId, 2);
                return ResultObject.failed("Cookie\u5df2\u8fc7\u671f\uff0c\u8bf7\u5237\u65b0Cookie");
            }
            log.info("\u3010\u8d26\u53f7{}\u3011\u56fe\u7247\u4e0a\u4f20\u6210\u529f: {}", (Object)accountId, (Object)cdnUrl);
            return ResultObject.success(cdnUrl);
        }
        catch (Exception e) {
            log.error("\u4e0a\u4f20\u56fe\u7247\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return ResultObject.failed("\u4e0a\u4f20\u56fe\u7247\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<String> uploadImageFromUrl(Long accountId, String imageUrl) {
        try {
            byte[] imageData = this.downloadImage(imageUrl);
            if (imageData == null) {
                return ResultObject.failed("\u4e0b\u8f7d\u56fe\u7247\u5931\u8d25");
            }
            String filename = UUID.randomUUID().toString() + ".jpg";
            return this.uploadImage(accountId, imageData, filename);
        }
        catch (Exception e) {
            log.error("\u4eceURL\u4e0a\u4f20\u56fe\u7247\u5931\u8d25: accountId={}, url={}", new Object[]{accountId, imageUrl, e});
            return ResultObject.failed("\u4eceURL\u4e0a\u4f20\u56fe\u7247\u5931\u8d25: " + e.getMessage());
        }
    }

    private byte[] compressImage(byte[] imageData) {
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(imageData);
            BufferedImage image = ImageIO.read(bis);
            if (image == null) {
                log.error("\u65e0\u6cd5\u8bfb\u53d6\u56fe\u7247\u6570\u636e");
                return null;
            }
            int width = image.getWidth();
            int height = image.getHeight();
            if (width > 1920 || height > 1920) {
                double scale = Math.min(1920.0 / (double)width, 1920.0 / (double)height);
                int newWidth = (int)((double)width * scale);
                int newHeight = (int)((double)height * scale);
                BufferedImage resized = new BufferedImage(newWidth, newHeight, 1);
                Graphics2D g2d = resized.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(image, 0, 0, newWidth, newHeight, null);
                g2d.dispose();
                image = resized;
                log.info("\u56fe\u7247\u5c3a\u5bf8\u8c03\u6574: {}x{} -> {}x{}", new Object[]{width, height, newWidth, newHeight});
            }
            if (image.getType() != 1) {
                BufferedImage rgb = new BufferedImage(image.getWidth(), image.getHeight(), 1);
                Graphics2D g2d = rgb.createGraphics();
                g2d.drawImage((Image)image, 0, 0, null);
                g2d.dispose();
                image = rgb;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write((RenderedImage)image, "jpg", bos);
            byte[] compressed = bos.toByteArray();
            if (compressed.length > 0x500000) {
                float quality = 0.5f;
                bos = new ByteArrayOutputStream();
                ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(2);
                param.setCompressionQuality(quality);
                writer.setOutput(ImageIO.createImageOutputStream(bos));
                writer.write(null, new IIOImage(image, null, null), param);
                writer.dispose();
                compressed = bos.toByteArray();
                log.info("\u56fe\u7247\u8d28\u91cf\u8c03\u6574\uff0c\u6587\u4ef6\u5927\u5c0f: {}KB", (Object)(compressed.length / 1024));
            }
            log.info("\u56fe\u7247\u538b\u7f29\u5b8c\u6210: {}KB", (Object)(compressed.length / 1024));
            return compressed;
        }
        catch (Exception e) {
            log.error("\u538b\u7f29\u56fe\u7247\u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    private String uploadToGoofishCDN(String cookie, byte[] imageData, String filename) {
        try {
            String boundary = "----WebKitFormBoundary" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            StringBuilder bodyBuilder = new StringBuilder();
            bodyBuilder.append("--").append(boundary).append("\r\n");
            bodyBuilder.append("Content-Disposition: form-data; name=\"file\"; filename=\"").append(filename).append("\"\r\n");
            bodyBuilder.append("Content-Type: image/jpeg\r\n\r\n");
            byte[] header = bodyBuilder.toString().getBytes("UTF-8");
            byte[] footer = ("\r\n--" + boundary + "--\r\n").getBytes("UTF-8");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bos.write(header);
            bos.write(imageData);
            bos.write(footer);
            byte[] body = bos.toByteArray();
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(UPLOAD_URL)).header("Cookie", cookie).header("Referer", "https://www.goofish.com/").header("User-Agent", BrowserFingerprintProvider.userAgent()).header("Content-Type", "multipart/form-data; boundary=" + boundary).header("x-requested-with", "XMLHttpRequest").header("Accept", "application/json, text/javascript, */*; q=0.01").POST(HttpRequest.BodyPublishers.ofByteArray(body)).timeout(Duration.ofSeconds(30L)).build();
            HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String responseBody = response.body();
                log.debug("\u4e0a\u4f20\u54cd\u5e94\u5df2\u6536\u5230\uff0c\u957f\u5ea6={}", (Object)(responseBody == null ? 0 : responseBody.length()));
                return this.parseUploadResponse(responseBody);
            }
            if (response.statusCode() == 302 || response.statusCode() == 301) {
                log.error("\u4e0a\u4f20\u5931\u8d25: HTTP {}\uff0cCookie\u5df2\u8fc7\u671f\uff08\u88ab\u91cd\u5b9a\u5411\u5230\u767b\u5f55\u9875\uff09", (Object)response.statusCode());
                return "COOKIE_EXPIRED";
            }
            log.error("\u4e0a\u4f20\u5931\u8d25: HTTP {}", (Object)response.statusCode());
            return null;
        }
        catch (Exception e) {
            log.error("\u4e0a\u4f20\u5230\u95f2\u9c7cCDN\u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    private String parseUploadResponse(String responseBody) {
        try {
            if (responseBody.contains("<!DOCTYPE html>") || responseBody.contains("<html>")) {
                log.error("Cookie\u5df2\u5931\u6548\uff0c\u8fd4\u56de\u4e86\u767b\u5f55\u9875\u9762");
                return "COOKIE_EXPIRED";
            }
            JsonNode root = this.objectMapper.readTree(responseBody);
            if (root.has("data") && root.get("data").has("url")) {
                return root.get("data").get("url").asText();
            }
            if (root.has("object") && root.get("object").has("url")) {
                return root.get("object").get("url").asText();
            }
            if (root.has("url")) {
                return root.get("url").asText();
            }
            if (root.has("result") && root.get("result").has("url")) {
                return root.get("result").get("url").asText();
            }
            if (root.has("data") && root.get("data").has("fileUrl")) {
                return root.get("data").get("fileUrl").asText();
            }
            log.error("\u65e0\u6cd5\u4ece\u4e0a\u4f20\u54cd\u5e94\u4e2d\u63d0\u53d6\u56fe\u7247URL\uff0c\u54cd\u5e94\u957f\u5ea6={}", (Object)(responseBody == null ? 0 : responseBody.length()));
            return null;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790\u4e0a\u4f20\u54cd\u5e94\u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    private byte[] downloadImage(String imageUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(imageUrl)).header("User-Agent", BrowserFingerprintProvider.userAgent()).GET().timeout(Duration.ofSeconds(30L)).build();
            HttpResponse<byte[]> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() == 200) {
                return response.body();
            }
            log.error("\u4e0b\u8f7d\u56fe\u7247\u5931\u8d25: HTTP {}", (Object)response.statusCode());
            return null;
        }
        catch (Exception e) {
            log.error("\u4e0b\u8f7d\u56fe\u7247\u5931\u8d25: {}", (Object)imageUrl, (Object)e);
            return null;
        }
    }
}

