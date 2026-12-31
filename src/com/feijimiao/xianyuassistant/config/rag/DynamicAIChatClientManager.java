/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.ai.chat.client.ChatClient
 *  org.springframework.ai.chat.model.ChatModel
 *  org.springframework.ai.model.ApiKey
 *  org.springframework.ai.model.SimpleApiKey
 *  org.springframework.ai.openai.OpenAiChatModel
 *  org.springframework.ai.openai.OpenAiChatOptions
 *  org.springframework.ai.openai.api.OpenAiApi
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.config.rag;

import com.feijimiao.xianyuassistant.service.SysSettingService;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.ApiKey;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class DynamicAIChatClientManager {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DynamicAIChatClientManager.class);
    private static final String AI_API_KEY_SETTING = "ai_api_key";
    private static final String AI_BASE_URL_SETTING = "ai_base_url";
    private static final String AI_MODEL_SETTING = "ai_model";
    private static final String DEFAULT_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode";
    private static final String DEFAULT_MODEL = "deepseek-v3";
    @Autowired
    @Lazy
    private SysSettingService sysSettingService;
    @Value(value="${ai.enabled:false}")
    private boolean aiEnabled;
    private volatile String cachedApiKey;
    private volatile String cachedBaseUrl;
    private volatile String cachedModel;
    private volatile ChatClient chatClient;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ChatClient getChatClient() {
        boolean needRebuild;
        if (!this.aiEnabled) {
            log.debug("[DynamicAI] AI\u529f\u80fd\u672a\u542f\u7528(ai.enabled=false)");
            return null;
        }
        String currentApiKey = this.getSettingValue(AI_API_KEY_SETTING);
        String currentBaseUrl = this.getSettingValue(AI_BASE_URL_SETTING);
        String currentModel = this.getSettingValue(AI_MODEL_SETTING);
        if (currentApiKey == null || currentApiKey.trim().isEmpty()) {
            log.debug("[DynamicAI] API Key\u672a\u914d\u7f6e\uff0cAI\u529f\u80fd\u4e0d\u53ef\u7528");
            return null;
        }
        boolean bl = needRebuild = this.chatClient == null || !currentApiKey.equals(this.cachedApiKey) || !DynamicAIChatClientManager.safeEquals(currentBaseUrl, this.cachedBaseUrl) || !DynamicAIChatClientManager.safeEquals(currentModel, this.cachedModel);
        if (needRebuild) {
            this.lock.writeLock().lock();
            try {
                boolean stillNeedRebuild;
                boolean bl2 = stillNeedRebuild = this.chatClient == null || !currentApiKey.equals(this.cachedApiKey) || !DynamicAIChatClientManager.safeEquals(currentBaseUrl, this.cachedBaseUrl) || !DynamicAIChatClientManager.safeEquals(currentModel, this.cachedModel);
                if (stillNeedRebuild) {
                    log.info("[DynamicAI] \u68c0\u6d4b\u5230AI\u914d\u7f6e\u53d8\u5316\uff0c\u91cd\u5efaChatClient: baseUrl={}, model={}, apiKey={}***{}", new Object[]{currentBaseUrl, currentModel, currentApiKey.substring(0, Math.min(4, currentApiKey.length())), currentApiKey.length() > 8 ? currentApiKey.substring(currentApiKey.length() - 4) : "****"});
                    this.chatClient = this.buildChatClient(currentApiKey, currentBaseUrl, currentModel);
                    this.cachedApiKey = currentApiKey;
                    this.cachedBaseUrl = currentBaseUrl;
                    this.cachedModel = currentModel;
                    log.info("[DynamicAI] ChatClient\u91cd\u5efa\u5b8c\u6210");
                }
            }
            catch (Exception e) {
                log.error("[DynamicAI] ChatClient\u91cd\u5efa\u5931\u8d25", (Throwable)e);
                this.chatClient = null;
                this.cachedApiKey = null;
            }
            finally {
                this.lock.writeLock().unlock();
            }
        }
        this.lock.readLock().lock();
        try {
            ChatClient chatClient = this.chatClient;
            return chatClient;
        }
        finally {
            this.lock.readLock().unlock();
        }
    }

    public boolean isAvailable() {
        if (!this.aiEnabled) {
            return false;
        }
        String apiKey = this.getSettingValue(AI_API_KEY_SETTING);
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    public AIStatusInfo getStatusInfo() {
        AIStatusInfo info = new AIStatusInfo();
        info.setEnabled(this.aiEnabled);
        if (!this.aiEnabled) {
            info.setAvailable(false);
            info.setMessage("AI\u529f\u80fd\u672a\u542f\u7528(ai.enabled=false)");
            return info;
        }
        String apiKey = this.getSettingValue(AI_API_KEY_SETTING);
        String baseUrl = this.getSettingValue(AI_BASE_URL_SETTING);
        String model = this.getSettingValue(AI_MODEL_SETTING);
        info.setBaseUrl(baseUrl != null ? baseUrl : DEFAULT_BASE_URL);
        info.setModel(model != null ? model : DEFAULT_MODEL);
        if (apiKey == null || apiKey.trim().isEmpty()) {
            info.setAvailable(false);
            info.setMessage("API Key\u672a\u914d\u7f6e\uff0c\u8bf7\u5728\u7cfb\u7edf\u8bbe\u7f6e\u4e2d\u914d\u7f6eAI API Key");
        } else {
            info.setAvailable(true);
            info.setApiKeyConfigured(true);
            info.setMessage("AI\u670d\u52a1\u53ef\u7528");
        }
        return info;
    }

    public void forceRebuild() {
        log.info("[DynamicAI] \u6536\u5230\u5f3a\u5236\u91cd\u5efa\u4fe1\u53f7\uff0c\u6e05\u9664\u7f13\u5b58");
        this.lock.writeLock().lock();
        try {
            this.cachedApiKey = null;
            this.cachedBaseUrl = null;
            this.cachedModel = null;
            this.chatClient = null;
        }
        finally {
            this.lock.writeLock().unlock();
        }
    }

    private ChatClient buildChatClient(String apiKey, String baseUrl, String model) {
        String effectiveBaseUrl = baseUrl != null && !baseUrl.trim().isEmpty() ? baseUrl.trim() : DEFAULT_BASE_URL;
        String effectiveModel = model != null && !model.trim().isEmpty() ? model.trim() : DEFAULT_MODEL;
        OpenAiApi openAiApi = OpenAiApi.builder().apiKey((ApiKey)new SimpleApiKey(apiKey.trim())).baseUrl(effectiveBaseUrl).build();
        OpenAiChatOptions chatOptions = OpenAiChatOptions.builder().model(effectiveModel).temperature(Double.valueOf(0.7)).build();
        OpenAiChatModel chatModel = OpenAiChatModel.builder().openAiApi(openAiApi).defaultOptions(chatOptions).build();
        return ChatClient.builder((ChatModel)chatModel).defaultSystem("\u4f60\u662f\u4e00\u4e2a\u95f2\u9c7c\u667a\u80fd\u5ba2\u670d\u52a9\u624b").build();
    }

    private String getSettingValue(String key) {
        try {
            return this.sysSettingService.getSettingValue(key);
        }
        catch (Exception e) {
            log.warn("[DynamicAI] \u8bfb\u53d6\u914d\u7f6e\u5931\u8d25: key={}", (Object)key, (Object)e);
            return null;
        }
    }

    private static boolean safeEquals(String a, String b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    public static class AIStatusInfo {
        private boolean enabled;
        private boolean available;
        private boolean apiKeyConfigured;
        private String message;
        private String baseUrl;
        private String model;

        public boolean isEnabled() {
            return this.enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isAvailable() {
            return this.available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public boolean isApiKeyConfigured() {
            return this.apiKeyConfigured;
        }

        public void setApiKeyConfigured(boolean apiKeyConfigured) {
            this.apiKeyConfigured = apiKeyConfigured;
        }

        public String getMessage() {
            return this.message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getBaseUrl() {
            return this.baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModel() {
            return this.model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }
}

