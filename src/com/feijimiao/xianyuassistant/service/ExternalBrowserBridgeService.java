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
package com.feijimiao.xianyuassistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.config.PlaywrightManager;
import com.feijimiao.xianyuassistant.service.SysSettingService;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExternalBrowserBridgeService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ExternalBrowserBridgeService.class);
    private static final long MAX_TIMEOUT_SECONDS = 45L;
    private static final Pattern EXECUTABLE_NAME = Pattern.compile("[A-Za-z0-9._+-]+");
    private static final Pattern SAFE_ABSOLUTE_PATH = Pattern.compile("[A-Za-z0-9_./+-]+");
    @Autowired
    private SysSettingService sysSettingService;
    @Autowired
    private PlaywrightManager playwrightManager;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private ProcessFactory processFactory = command -> new ProcessBuilder(command).start();

    public boolean isEnabled() {
        try {
            return "1".equals(this.sysSettingService.getSettingValue("external_browser_bridge_enabled"));
        }
        catch (Exception e) {
            log.warn("\u8bfb\u53d6\u5916\u7f6e\u6d4f\u89c8\u5668\u6865\u63a5\u5f00\u5173\u5931\u8d25\uff0c\u7ee7\u7eed\u4f7f\u7528 Java \u6d4f\u89c8\u5668", (Throwable)e);
            return false;
        }
    }

    public BridgeCookieResult refreshCookieViaPatchright(Long accountId, String currentCookie, Path profileDir, long timeoutSeconds) {
        Path safeProfile;
        if (!this.isEnabled()) {
            return BridgeCookieResult.failure("DISABLED", "\u5916\u7f6e\u6d4f\u89c8\u5668\u6865\u63a5\u672a\u542f\u7528");
        }
        if (accountId == null || accountId <= 0L || currentCookie == null || currentCookie.isBlank()) {
            return BridgeCookieResult.failure("INVALID_INPUT", "\u8d26\u53f7\u6216 Cookie \u8f93\u5165\u65e0\u6548");
        }
        try {
            safeProfile = this.validateProfilePath(accountId, profileDir);
        }
        catch (Exception e) {
            return BridgeCookieResult.failure("INVALID_PROFILE", "\u8d26\u53f7\u6d4f\u89c8\u5668\u76ee\u5f55\u65e0\u6548");
        }
        long timeout = timeoutSeconds <= 0L ? 45L : Math.min(timeoutSeconds, 45L);
        return this.playwrightManager.withAccountProfileLock(accountId, () -> this.runBridge(accountId, currentCookie, safeProfile, timeout));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private BridgeCookieResult runBridge(Long accountId, String currentCookie, Path profileDir, long timeoutSeconds) {
        Process process = null;
        ExecutorService streamExecutor = Executors.newFixedThreadPool(2, runnable -> {
            Thread thread = new Thread(runnable, "patchright-bridge-stream");
            thread.setDaemon(true);
            return thread;
        });
        try {
            Path scriptPath = this.resolveScriptPath();
            String pythonBin = this.validatedPythonBinary();
            Process runningProcess = process = this.processFactory.start(List.of(pythonBin, scriptPath.toString()));
            Future<String> stdout = streamExecutor.submit(() -> new String(runningProcess.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            streamExecutor.submit(() -> runningProcess.getErrorStream().transferTo(OutputStream.nullOutputStream()));
            LinkedHashMap<String, Object> request = new LinkedHashMap<String, Object>();
            request.put("action", "refresh_cookie");
            request.put("account_id", accountId);
            request.put("profile_dir", profileDir.toString());
            request.put("cookie_text", currentCookie);
            request.put("user_agent", BrowserFingerprintProvider.userAgent());
            try (Object stdin = process.getOutputStream();){
                this.objectMapper.writeValue((OutputStream)stdin, request);
            }
            if (!process.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
                this.destroyTree(process);
                stdin = BridgeCookieResult.failure("TIMEOUT", "\u5916\u7f6e\u6d4f\u89c8\u5668\u5237\u65b0\u8d85\u8fc7\u8d85\u65f6\u9650\u5236");
                return stdin;
            }
            String responseText = stdout.get(5L, TimeUnit.SECONDS);
            if (process.exitValue() != 0) {
                BridgeCookieResult bridgeCookieResult = BridgeCookieResult.failure("PROCESS_FAILED", "\u5916\u7f6e\u6d4f\u89c8\u5668\u8fdb\u7a0b\u6267\u884c\u5931\u8d25");
                return bridgeCookieResult;
            }
            JsonNode response = this.objectMapper.readTree(responseText);
            if (!response.path("success").asBoolean(false)) {
                String errorCode = this.safeResponseField(response, "error_code");
                String message = this.safeResponseField(response, "message");
                BridgeCookieResult bridgeCookieResult = BridgeCookieResult.failure(errorCode == null ? "BRIDGE_FAILED" : errorCode, message == null ? "\u5916\u7f6e\u6d4f\u89c8\u5668\u5237\u65b0\u5931\u8d25" : message);
                return bridgeCookieResult;
            }
            String refreshedCookie = this.safeResponseField(response, "cookie_text");
            if (refreshedCookie == null || refreshedCookie.isBlank()) {
                BridgeCookieResult bridgeCookieResult = BridgeCookieResult.failure("EMPTY_COOKIE", "\u5916\u7f6e\u6d4f\u89c8\u5668\u672a\u8fd4\u56de Cookie");
                return bridgeCookieResult;
            }
            BridgeCookieResult bridgeCookieResult = BridgeCookieResult.success(refreshedCookie);
            return bridgeCookieResult;
        }
        catch (Exception e) {
            if (process != null && process.isAlive()) {
                this.destroyTree(process);
            }
            log.warn("\u3010\u8d26\u53f7{}\u3011\u5916\u7f6e\u6d4f\u89c8\u5668\u6865\u63a5\u5931\u8d25\uff0c\u56de\u9000 Java Playwright", (Object)accountId, (Object)e);
            BridgeCookieResult bridgeCookieResult = BridgeCookieResult.failure("BRIDGE_ERROR", "\u5916\u7f6e\u6d4f\u89c8\u5668\u6865\u63a5\u8c03\u7528\u5931\u8d25");
            return bridgeCookieResult;
        }
        finally {
            streamExecutor.shutdownNow();
        }
    }

    private Path resolveScriptPath() throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), new String[0]).toAbsolutePath().normalize();
        Path script = root.resolve("scripts/patchright_solver.py").normalize();
        if (!script.startsWith(root) || !Files.isRegularFile(script, new LinkOption[0])) {
            throw new IOException("Patchright \u811a\u672c\u4e0d\u5b58\u5728\u6216\u8def\u5f84\u65e0\u6548");
        }
        return script;
    }

    private String validatedPythonBinary() {
        String configured = this.sysSettingService.getSettingValue("external_browser_python_bin");
        String binary = configured == null || configured.isBlank() ? "python3" : configured.trim();
        Path path = Path.of(binary, new String[0]);
        if (path.isAbsolute()) {
            if (!SAFE_ABSOLUTE_PATH.matcher(binary).matches() || binary.contains("..")) {
                throw new IllegalArgumentException("Python \u53ef\u6267\u884c\u6587\u4ef6\u8def\u5f84\u4e0d\u7b26\u5408\u767d\u540d\u5355");
            }
            return path.normalize().toString();
        }
        if (binary.contains("/") || !EXECUTABLE_NAME.matcher(binary).matches()) {
            throw new IllegalArgumentException("Python \u53ef\u6267\u884c\u6587\u4ef6\u540d\u4e0d\u7b26\u5408\u767d\u540d\u5355");
        }
        return binary;
    }

    private Path validateProfilePath(Long accountId, Path profileDir) {
        Path supplied;
        if (profileDir == null || !profileDir.isAbsolute()) {
            throw new IllegalArgumentException("Profile \u5fc5\u987b\u4f7f\u7528\u7edd\u5bf9\u8def\u5f84");
        }
        Path expected = this.playwrightManager.getAccountProfileDirectory(accountId).toAbsolutePath().normalize();
        if (!expected.equals(supplied = profileDir.toAbsolutePath().normalize()) || !supplied.startsWith(expected.getParent())) {
            throw new SecurityException("Profile \u8def\u5f84\u4e0d\u5339\u914d\u8d26\u53f7\u76ee\u5f55");
        }
        return expected;
    }

    private String safeResponseField(JsonNode response, String field) {
        JsonNode value = response.get(field);
        if (value == null || value.isNull() || !value.isTextual()) {
            return null;
        }
        String text = value.asText();
        return text.length() <= 1000 ? text : text.substring(0, 1000);
    }

    private void destroyTree(Process process) {
        try {
            process.toHandle().descendants().forEach(ProcessHandle::destroyForcibly);
        }
        catch (Exception exception) {
            // empty catch block
        }
        process.destroyForcibly();
        try {
            process.waitFor(2L, TimeUnit.SECONDS);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @FunctionalInterface
    static interface ProcessFactory {
        public Process start(List<String> var1) throws IOException;
    }

    public static final class BridgeCookieResult {
        private final boolean success;
        private final String cookieText;
        private final String errorCode;
        private final String message;

        private BridgeCookieResult(boolean success, String cookieText, String errorCode, String message) {
            this.success = success;
            this.cookieText = cookieText;
            this.errorCode = errorCode;
            this.message = message;
        }

        public static BridgeCookieResult success(String cookieText) {
            return new BridgeCookieResult(true, cookieText, null, null);
        }

        public static BridgeCookieResult failure(String errorCode, String message) {
            return new BridgeCookieResult(false, null, errorCode, message);
        }

        public boolean isSuccess() {
            return this.success;
        }

        public String getCookieText() {
            return this.cookieText;
        }

        public String getErrorCode() {
            return this.errorCode;
        }

        public String getMessage() {
            return this.message;
        }
    }
}

