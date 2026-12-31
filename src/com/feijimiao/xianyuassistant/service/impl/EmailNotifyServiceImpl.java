/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.mail.internet.MimeMessage
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.mail.javamail.JavaMailSenderImpl
 *  org.springframework.mail.javamail.MimeMessageHelper
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.SysSettingService;
import jakarta.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailNotifyServiceImpl
implements EmailNotifyService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(EmailNotifyServiceImpl.class);
    private static final String KEY_SMTP_HOST = "email_smtp_host";
    private static final String KEY_SMTP_PORT = "email_smtp_port";
    private static final String KEY_SMTP_USERNAME = "email_smtp_username";
    private static final String KEY_SMTP_PASSWORD = "email_smtp_password";
    private static final String KEY_SMTP_FROM = "email_smtp_from";
    private static final String KEY_SMTP_SSL = "email_smtp_ssl";
    private static final String KEY_WS_DISCONNECT_NOTIFY_ENABLED = "email_notify_ws_disconnect_enabled";
    private static final String KEY_COOKIE_EXPIRE_NOTIFY_ENABLED = "email_notify_cookie_expire_enabled";
    @Autowired
    private SysSettingService sysSettingService;

    @Override
    @Async
    public void sendWsDisconnectNotifyEmail(Long accountId, String accountNote) {
        if (!this.isEmailConfigured()) {
            log.warn("\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001WebSocket\u65ad\u5f00\u8fde\u63a5\u901a\u77e5\u90ae\u4ef6");
            return;
        }
        if (!this.isWsDisconnectNotifyEnabled()) {
            log.debug("WebSocket\u65ad\u5f00\u8fde\u63a5\u90ae\u4ef6\u901a\u77e5\u672a\u542f\u7528\uff0c\u8df3\u8fc7");
            return;
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String to = this.getSettingValue(KEY_SMTP_FROM);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011\u6d88\u606f\u76d1\u542c\u5df2\u6389\u7ebf - " + (String)(accountNote != null && !accountNote.isEmpty() ? accountNote : "\u8d26\u53f7" + accountId);
            String content = this.buildWsDisconnectEmailContent(accountId, accountNote, time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("WebSocket\u65ad\u5f00\u8fde\u63a5\u901a\u77e5\u90ae\u4ef6\u53d1\u9001\u6210\u529f: accountId={}, to={}", (Object)accountId, (Object)to);
        }
        catch (Exception e) {
            log.error("WebSocket\u65ad\u5f00\u8fde\u63a5\u901a\u77e5\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
        }
    }

    @Override
    public boolean isWsDisconnectNotifyEnabled() {
        String value = this.getSettingValue(KEY_WS_DISCONNECT_NOTIFY_ENABLED);
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    @Override
    @Async
    public void sendCookieExpireNotifyEmail(Long accountId, String accountNote) {
        if (!this.isEmailConfigured()) {
            log.warn("\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001Cookie\u8fc7\u671f\u901a\u77e5\u90ae\u4ef6");
            return;
        }
        if (!this.isCookieExpireNotifyEnabled()) {
            log.debug("Cookie\u8fc7\u671f\u90ae\u4ef6\u901a\u77e5\u672a\u542f\u7528\uff0c\u8df3\u8fc7");
            return;
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String to = this.getSettingValue(KEY_SMTP_FROM);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011Cookie\u5df2\u8fc7\u671f - " + (String)(accountNote != null && !accountNote.isEmpty() ? accountNote : "\u8d26\u53f7" + accountId);
            String content = this.buildCookieExpireEmailContent(accountId, accountNote, time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("Cookie\u8fc7\u671f\u901a\u77e5\u90ae\u4ef6\u53d1\u9001\u6210\u529f: accountId={}, to={}", (Object)accountId, (Object)to);
        }
        catch (Exception e) {
            log.error("Cookie\u8fc7\u671f\u901a\u77e5\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
        }
    }

    @Override
    public boolean isCookieExpireNotifyEnabled() {
        String value = this.getSettingValue(KEY_COOKIE_EXPIRE_NOTIFY_ENABLED);
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    @Override
    public boolean isEmailConfigured() {
        String host = this.getSettingValue(KEY_SMTP_HOST);
        String port = this.getSettingValue(KEY_SMTP_PORT);
        String username = this.getSettingValue(KEY_SMTP_USERNAME);
        String password = this.getSettingValue(KEY_SMTP_PASSWORD);
        String from = this.getSettingValue(KEY_SMTP_FROM);
        return this.isNotEmpty(host) && this.isNotEmpty(port) && this.isNotEmpty(username) && this.isNotEmpty(password) && this.isNotEmpty(from);
    }

    @Override
    public String sendTestEmail() {
        if (!this.isEmailConfigured()) {
            return "\u90ae\u7bb1\u914d\u7f6e\u4e0d\u5b8c\u6574\uff0c\u8bf7\u5148\u914d\u7f6eSMTP\u670d\u52a1\u5668\u3001\u7aef\u53e3\u3001\u7528\u6237\u540d\u3001\u5bc6\u7801\u548c\u53d1\u4ef6\u4eba\u90ae\u7bb1";
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String to = this.getSettingValue(KEY_SMTP_FROM);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011\u90ae\u7bb1\u914d\u7f6e\u6d4b\u8bd5";
            String content = this.buildTestEmailContent(time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("\u6d4b\u8bd5\u90ae\u4ef6\u53d1\u9001\u6210\u529f: to={}", (Object)to);
            return null;
        }
        catch (Exception e) {
            log.error("\u6d4b\u8bd5\u90ae\u4ef6\u53d1\u9001\u5931\u8d25", (Throwable)e);
            return "\u53d1\u9001\u5931\u8d25: " + e.getMessage();
        }
    }

    private String buildTestEmailContent(String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#34c759;border-bottom:2px solid #34c759;padding-bottom:10px;'>\u2705 \u95f2\u9c7c\u52a9\u624b - \u90ae\u7bb1\u914d\u7f6e\u6d4b\u8bd5</h2>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u53d1\u9001\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("<p style='margin:8px 0;color:#34c759;'>\u606d\u559c\uff01\u60a8\u7684\u90ae\u7bb1\u901a\u77e5\u914d\u7f6e\u5df2\u6b63\u5e38\u5de5\u4f5c\uff0c\u53ef\u4ee5\u6b63\u5e38\u63a5\u6536\u7cfb\u7edf\u901a\u77e5\u90ae\u4ef6\u3002</p>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }

    private JavaMailSenderImpl buildMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(this.getSettingValue(KEY_SMTP_HOST));
        sender.setPort(Integer.parseInt(this.getSettingValue(KEY_SMTP_PORT)));
        sender.setUsername(this.getSettingValue(KEY_SMTP_USERNAME));
        sender.setPassword(this.getSettingValue(KEY_SMTP_PASSWORD));
        sender.setDefaultEncoding("UTF-8");
        String ssl = this.getSettingValue(KEY_SMTP_SSL);
        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        if (!"0".equals(ssl) && !"false".equalsIgnoreCase(ssl)) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        } else {
            props.put("mail.smtp.starttls.enable", "true");
        }
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.connectiontimeout", "10000");
        return sender;
    }

    private String buildWsDisconnectEmailContent(Long accountId, String accountNote, String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#f56c6c;border-bottom:2px solid #f56c6c;padding-bottom:10px;'>\ud83d\udd34 \u95f2\u9c7c\u52a9\u624b - \u6d88\u606f\u76d1\u542c\u5df2\u6389\u7ebf</h2>");
        sb.append("<div style='background:#fef0f0;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u8d26\u53f7ID\uff1a</strong>").append(accountId).append("</p>");
        if (accountNote != null && !accountNote.isEmpty()) {
            sb.append("<p style='margin:8px 0;'><strong>\u8d26\u53f7\u5907\u6ce8\uff1a</strong>").append(accountNote).append("</p>");
        }
        sb.append("<p style='margin:8px 0;'><strong>\u89e6\u53d1\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("</div>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u95ee\u9898\u63cf\u8ff0\uff1a</strong>\u8be5\u95f2\u9c7c\u8d26\u53f7\u7684WebSocket\u6d88\u606f\u76d1\u542c\u8fde\u63a5\u5df2\u65ad\u5f00\uff0c\u7cfb\u7edf\u5c1d\u8bd5\u591a\u6b21\u91cd\u8fde\u5747\u5931\u8d25\u3002</p>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u53ef\u80fd\u539f\u56e0\uff1a</strong></p>");
        sb.append("<ul style='margin:4px 0;padding-left:20px;color:#666;'>");
        sb.append("<li>\u7f51\u7edc\u8fde\u63a5\u4e0d\u7a33\u5b9a\u6216\u65ad\u5f00</li>");
        sb.append("<li>\u95f2\u9c7c\u670d\u52a1\u5668\u7ef4\u62a4\u6216\u5f02\u5e38</li>");
        sb.append("<li>Cookie\u5df2\u8fc7\u671f\u5931\u6548</li>");
        sb.append("</ul>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u5904\u7406\u5efa\u8bae\uff1a</strong>\u8bf7\u68c0\u67e5\u7f51\u7edc\u8fde\u63a5\uff0c\u786e\u8ba4Cookie\u662f\u5426\u6709\u6548\uff0c\u5e76\u5728\u8d26\u53f7\u7ba1\u7406\u9875\u9762\u5c1d\u8bd5\u91cd\u65b0\u8fde\u63a5\u3002</p>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }

    private String buildCookieExpireEmailContent(Long accountId, String accountNote, String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#e6a23c;border-bottom:2px solid #e6a23c;padding-bottom:10px;'>\u26a0\ufe0f \u95f2\u9c7c\u52a9\u624b - Cookie\u5df2\u8fc7\u671f</h2>");
        sb.append("<div style='background:#fdf6ec;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u8d26\u53f7ID\uff1a</strong>").append(accountId).append("</p>");
        if (accountNote != null && !accountNote.isEmpty()) {
            sb.append("<p style='margin:8px 0;'><strong>\u8d26\u53f7\u5907\u6ce8\uff1a</strong>").append(accountNote).append("</p>");
        }
        sb.append("<p style='margin:8px 0;'><strong>\u89e6\u53d1\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("</div>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u95ee\u9898\u63cf\u8ff0\uff1a</strong>\u8be5\u95f2\u9c7c\u8d26\u53f7\u7684Cookie\u5df2\u8fc7\u671f\uff0c\u4e14\u7cfb\u7edf\u65e0\u6cd5\u81ea\u52a8\u7eed\u671f\u3002</p>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u5f71\u54cd\u8303\u56f4\uff1a</strong></p>");
        sb.append("<ul style='margin:4px 0;padding-left:20px;color:#666;'>");
        sb.append("<li>\u65e0\u6cd5\u63a5\u6536\u4e70\u5bb6\u6d88\u606f</li>");
        sb.append("<li>\u65e0\u6cd5\u81ea\u52a8\u56de\u590d</li>");
        sb.append("<li>\u65e0\u6cd5\u81ea\u52a8\u53d1\u8d27</li>");
        sb.append("<li>\u65e0\u6cd5\u540c\u6b65\u5546\u54c1\u6570\u636e</li>");
        sb.append("</ul>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u5904\u7406\u5efa\u8bae\uff1a</strong>\u8bf7\u767b\u5f55\u95f2\u9c7cAPP\u91cd\u65b0\u83b7\u53d6Cookie\uff0c\u5e76\u5728\u8d26\u53f7\u7ba1\u7406\u9875\u9762\u66f4\u65b0Cookie\u3002</p>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }

    private String getSettingValue(String key) {
        String value = this.sysSettingService.getSettingValue(key);
        return value != null ? value : "";
    }

    private boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }

    @Override
    @Async
    public void sendKamiAlertEmail(String toEmail, String configName, int availableCount, int totalCount) {
        if (!this.isEmailConfigured()) {
            log.warn("\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u5361\u5bc6\u9884\u8b66\u90ae\u4ef6");
            return;
        }
        String targetEmail = toEmail;
        if ((targetEmail == null || targetEmail.trim().isEmpty()) && (targetEmail = this.getSettingValue(KEY_SMTP_FROM)).isEmpty()) {
            log.warn("\u9884\u8b66\u90ae\u7bb1\u4e3a\u7a7a\u4e14\u7cfb\u7edf\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u5361\u5bc6\u9884\u8b66\u90ae\u4ef6");
            return;
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011\u5361\u5bc6\u5e93\u5b58\u9884\u8b66 - " + (configName != null ? configName : "\u5361\u5bc6\u914d\u7f6e");
            String content = this.buildKamiAlertEmailContent(configName, availableCount, totalCount, time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(targetEmail);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("\u5361\u5bc6\u9884\u8b66\u90ae\u4ef6\u53d1\u9001\u6210\u529f: configName={}, to={}, available={}/{}", new Object[]{configName, targetEmail, availableCount, totalCount});
        }
        catch (Exception e) {
            log.error("\u5361\u5bc6\u9884\u8b66\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: configName={}, to={}", new Object[]{configName, targetEmail, e});
        }
    }

    @Override
    @Async
    public void sendKamiStockOutEmail(String toEmail, String configName, String orderId) {
        if (!this.isEmailConfigured()) {
            log.warn("\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\u90ae\u4ef6");
            return;
        }
        String targetEmail = toEmail;
        if ((targetEmail == null || targetEmail.trim().isEmpty()) && (targetEmail = this.getSettingValue(KEY_SMTP_FROM)).isEmpty()) {
            log.warn("\u6536\u4ef6\u90ae\u7bb1\u4e3a\u7a7a\u4e14\u7cfb\u7edf\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\u90ae\u4ef6");
            return;
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3 - " + (configName != null ? configName : "\u5361\u5bc6\u914d\u7f6e");
            String content = this.buildKamiStockOutEmailContent(configName, orderId, time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(targetEmail);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\u90ae\u4ef6\u53d1\u9001\u6210\u529f: configName={}, orderId={}, to={}", new Object[]{configName, orderId, targetEmail});
        }
        catch (Exception e) {
            log.error("\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: configName={}, orderId={}, to={}", new Object[]{configName, orderId, targetEmail, e});
        }
    }

    private String buildKamiStockOutEmailContent(String configName, String orderId, String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#f56c6c;border-bottom:2px solid #f56c6c;padding-bottom:10px;'>\ud83d\udd34 \u95f2\u9c7c\u52a9\u624b - \u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3</h2>");
        sb.append("<div style='background:#fef0f0;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u5361\u5bc6\u914d\u7f6e\uff1a</strong>").append(configName != null ? configName : "\u672a\u547d\u540d").append("</p>");
        sb.append("<p style='margin:8px 0;'><strong>\u89e6\u53d1\u8ba2\u5355\uff1a</strong>").append(orderId != null ? orderId : "\u672a\u77e5").append("</p>");
        sb.append("<p style='margin:8px 0;'><strong>\u89e6\u53d1\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("</div>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#f56c6c;font-weight:bold;'>\u8be5\u5361\u5bc6\u4ed3\u5e93\u5df2\u65e0\u53ef\u7528\u5361\u5bc6\uff0c\u8ba2\u5355\u65e0\u6cd5\u81ea\u52a8\u53d1\u8d27\uff01</p>");
        sb.append("<p style='margin:4px 0;color:#666;'>\u8bf7\u53ca\u65f6\u8865\u5145\u5361\u5bc6\uff0c\u6216\u624b\u52a8\u5904\u7406\u8be5\u8ba2\u5355\u3002</p>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }

    @Override
    @Async
    public void sendAutoDeliveryFailEmail(String toEmail, String xyGoodsId, String orderId, String failReason) {
        if (!this.isEmailConfigured()) {
            log.warn("\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u81ea\u52a8\u53d1\u8d27\u5931\u8d25\u90ae\u4ef6");
            return;
        }
        String targetEmail = toEmail;
        if ((targetEmail == null || targetEmail.trim().isEmpty()) && (targetEmail = this.getSettingValue(KEY_SMTP_FROM)).isEmpty()) {
            log.warn("\u6536\u4ef6\u90ae\u7bb1\u4e3a\u7a7a\u4e14\u7cfb\u7edf\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u81ea\u52a8\u53d1\u8d27\u5931\u8d25\u90ae\u4ef6");
            return;
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011\u81ea\u52a8\u53d1\u8d27\u5931\u8d25 - " + (orderId != null ? orderId : "\u672a\u77e5\u8ba2\u5355");
            String content = this.buildAutoDeliveryFailEmailContent(xyGoodsId, orderId, failReason, time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(targetEmail);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("\u81ea\u52a8\u53d1\u8d27\u5931\u8d25\u90ae\u4ef6\u53d1\u9001\u6210\u529f: xyGoodsId={}, orderId={}, to={}", new Object[]{xyGoodsId, orderId, targetEmail});
        }
        catch (Exception e) {
            log.error("\u81ea\u52a8\u53d1\u8d27\u5931\u8d25\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: xyGoodsId={}, orderId={}", new Object[]{xyGoodsId, orderId, e});
        }
    }

    private String buildAutoDeliveryFailEmailContent(String xyGoodsId, String orderId, String failReason, String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#f56c6c;border-bottom:2px solid #f56c6c;padding-bottom:10px;'>\ud83d\udd34 \u95f2\u9c7c\u52a9\u624b - \u81ea\u52a8\u53d1\u8d27\u5931\u8d25</h2>");
        sb.append("<div style='background:#fef0f0;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u5546\u54c1ID\uff1a</strong>").append(xyGoodsId != null ? xyGoodsId : "\u672a\u77e5").append("</p>");
        sb.append("<p style='margin:8px 0;'><strong>\u8ba2\u5355ID\uff1a</strong>").append(orderId != null ? orderId : "\u672a\u77e5").append("</p>");
        sb.append("<p style='margin:8px 0;'><strong>\u5931\u8d25\u539f\u56e0\uff1a</strong><span style='color:#f56c6c;font-weight:bold;'>").append(failReason != null ? failReason : "\u672a\u77e5").append("</span></p>");
        sb.append("<p style='margin:8px 0;'><strong>\u5931\u8d25\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("</div>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#666;'>\u8bf7\u68c0\u67e5\u53d1\u8d27\u914d\u7f6e\u6216\u624b\u52a8\u5904\u7406\u8be5\u8ba2\u5355\u3002</p>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }

    private String buildKamiAlertEmailContent(String configName, int availableCount, int totalCount, String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#e6a23c;border-bottom:2px solid #e6a23c;padding-bottom:10px;'>\u26a0\ufe0f \u95f2\u9c7c\u52a9\u624b - \u5361\u5bc6\u5e93\u5b58\u9884\u8b66</h2>");
        sb.append("<div style='background:#fdf6ec;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u5361\u5bc6\u914d\u7f6e\uff1a</strong>").append(configName != null ? configName : "\u672a\u547d\u540d").append("</p>");
        sb.append("<p style='margin:8px 0;'><strong>\u53ef\u7528\u6570\u91cf\uff1a</strong><span style='color:#e6a23c;font-weight:bold;'>").append(availableCount).append("</span></p>");
        sb.append("<p style='margin:8px 0;'><strong>\u603b\u6570\u91cf\uff1a</strong>").append(totalCount).append("</p>");
        sb.append("<p style='margin:8px 0;'><strong>\u9884\u8b66\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("</div>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#666;'>\u8be5\u5361\u5bc6\u914d\u7f6e\u7684\u53ef\u7528\u5e93\u5b58\u5df2\u4f4e\u4e8e\u9884\u8bbe\u9608\u503c\uff0c\u8bf7\u53ca\u65f6\u8865\u5145\u5361\u5bc6\u3002</p>");
        sb.append("<p style='margin:4px 0;color:#666;'>\u5982\u9700\u5173\u95ed\u9884\u8b66\u901a\u77e5\uff0c\u8bf7\u5728\u5361\u5bc6\u914d\u7f6e\u9875\u9762\u8c03\u6574\u9884\u8b66\u8bbe\u7f6e\u3002</p>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }

    @Override
    @Async
    public void sendCaptchaRequiredEmail(Long accountId, String accountNote, String reason) {
        if (!this.isEmailConfigured()) {
            log.warn("\u90ae\u7bb1\u672a\u914d\u7f6e\uff0c\u8df3\u8fc7\u53d1\u9001\u98ce\u63a7\u9a8c\u8bc1\u901a\u77e5\u90ae\u4ef6");
            return;
        }
        if (!this.isCookieExpireNotifyEnabled()) {
            log.debug("Cookie\u8fc7\u671f\u90ae\u4ef6\u901a\u77e5\u672a\u542f\u7528\uff0c\u8df3\u8fc7\u98ce\u63a7\u9a8c\u8bc1\u901a\u77e5");
            return;
        }
        try {
            JavaMailSenderImpl mailSender = this.buildMailSender();
            String from = this.getSettingValue(KEY_SMTP_USERNAME);
            String to = this.getSettingValue(KEY_SMTP_FROM);
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
            String subject = "\u3010\u95f2\u9c7c\u52a9\u624b\u3011\u89e6\u53d1\u98ce\u63a7\u9a8c\u8bc1 - " + (String)(accountNote != null && !accountNote.isEmpty() ? accountNote : "\u8d26\u53f7" + accountId);
            String content = this.buildCaptchaRequiredEmailContent(accountId, accountNote, reason, time);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            log.info("\u98ce\u63a7\u9a8c\u8bc1\u901a\u77e5\u90ae\u4ef6\u53d1\u9001\u6210\u529f: accountId={}, to={}", (Object)accountId, (Object)to);
        }
        catch (Exception e) {
            log.error("\u98ce\u63a7\u9a8c\u8bc1\u901a\u77e5\u90ae\u4ef6\u53d1\u9001\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
        }
    }

    private String buildCaptchaRequiredEmailContent(Long accountId, String accountNote, String reason, String time) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;'>");
        sb.append("<h2 style='color:#f56c6c;border-bottom:2px solid #f56c6c;padding-bottom:10px;'>\ud83d\udd34 \u95f2\u9c7c\u52a9\u624b - \u89e6\u53d1\u98ce\u63a7\u9a8c\u8bc1</h2>");
        sb.append("<div style='background:#fef0f0;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:8px 0;'><strong>\u8d26\u53f7ID\uff1a</strong>").append(accountId).append("</p>");
        if (accountNote != null && !accountNote.isEmpty()) {
            sb.append("<p style='margin:8px 0;'><strong>\u8d26\u53f7\u5907\u6ce8\uff1a</strong>").append(accountNote).append("</p>");
        }
        sb.append("<p style='margin:8px 0;'><strong>\u89e6\u53d1\u539f\u56e0\uff1a</strong><span style='color:#f56c6c;font-weight:bold;'>").append(reason != null ? reason : "\u672a\u77e5").append("</span></p>");
        sb.append("<p style='margin:8px 0;'><strong>\u89e6\u53d1\u65f6\u95f4\uff1a</strong>").append(time).append("</p>");
        sb.append("</div>");
        sb.append("<div style='background:#fff3cd;border-left:4px solid #ffc107;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#856404;font-weight:bold;'>\u26a0\ufe0f \u7cfb\u7edf\u68c0\u6d4b\u5230\u95f2\u9c7c\u98ce\u63a7\uff0c\u9700\u8981\u4eba\u5de5\u5904\u7406\u6ed1\u5757\u9a8c\u8bc1</p>");
        sb.append("</div>");
        sb.append("<div style='background:#f0f9ff;border-radius:8px;padding:16px;margin:16px 0;'>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u5904\u7406\u6b65\u9aa4\uff1a</strong></p>");
        sb.append("<ol style='margin:8px 0;padding-left:20px;color:#666;'>");
        sb.append("<li>\u6253\u5f00\u6d4f\u89c8\u5668\uff0c\u8bbf\u95ee\u95f2\u9c7c\u7f51\u9875\u7248\uff1a<a href='https://www.goofish.com/im' target='_blank'>https://www.goofish.com/im</a></li>");
        sb.append("<li>\u767b\u5f55\u5bf9\u5e94\u7684\u95f2\u9c7c\u8d26\u53f7</li>");
        sb.append("<li>\u70b9\u51fb\u6d88\u606f\u9875\u9762\uff0c\u5b8c\u6210\u6ed1\u5757\u9a8c\u8bc1</li>");
        sb.append("<li>\u9a8c\u8bc1\u901a\u8fc7\u540e\uff0c\u6309F12\u6253\u5f00\u5f00\u53d1\u8005\u5de5\u5177</li>");
        sb.append("<li>\u5207\u6362\u5230Application/\u5e94\u7528\u7a0b\u5e8f\u6807\u7b7e\u9875</li>");
        sb.append("<li>\u5728\u5de6\u4fa7\u627e\u5230Cookies\uff0c\u70b9\u51fbhttps://www.goofish.com</li>");
        sb.append("<li>\u590d\u5236\u6240\u6709Cookie\uff08\u53ef\u4f7f\u7528EditThisCookie\u7b49\u6d4f\u89c8\u5668\u63d2\u4ef6\uff09</li>");
        sb.append("<li>\u5728\u95f2\u9c7c\u52a9\u624b\u7684\u8d26\u53f7\u7ba1\u7406\u9875\u9762\uff0c\u66f4\u65b0\u8be5\u8d26\u53f7\u7684Cookie</li>");
        sb.append("</ol>");
        sb.append("<p style='margin:4px 0;color:#666;'><strong>\u6ce8\u610f\u4e8b\u9879\uff1a</strong></p>");
        sb.append("<ul style='margin:4px 0;padding-left:20px;color:#666;'>");
        sb.append("<li>Cookie\u66f4\u65b0\u540e\uff0c\u7cfb\u7edf\u4f1a\u81ea\u52a8\u6062\u590d\u6b63\u5e38\u8fd0\u884c</li>");
        sb.append("<li>\u5982\u9891\u7e41\u89e6\u53d1\u98ce\u63a7\uff0c\u5efa\u8bae\u964d\u4f4e\u64cd\u4f5c\u9891\u7387\u6216\u66f4\u6362\u8d26\u53f7</li>");
        sb.append("<li>\u98ce\u63a7\u671f\u95f4\uff0c\u8be5\u8d26\u53f7\u7684\u6240\u6709\u81ea\u52a8\u5316\u529f\u80fd\u5c06\u6682\u505c</li>");
        sb.append("</ul>");
        sb.append("</div>");
        sb.append("<div style='color:#999;font-size:12px;margin-top:20px;border-top:1px solid #eee;padding-top:10px;'>");
        sb.append("\u6b64\u90ae\u4ef6\u7531\u95f2\u9c7c\u52a9\u624b\u81ea\u52a8\u53d1\u9001\uff0c\u8bf7\u52ff\u56de\u590d");
        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }
}

