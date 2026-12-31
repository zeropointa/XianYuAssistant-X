/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.ai.document.MetadataMode
 *  org.springframework.ai.embedding.EmbeddingModel
 *  org.springframework.ai.model.ApiKey
 *  org.springframework.ai.model.SimpleApiKey
 *  org.springframework.ai.openai.OpenAiEmbeddingModel
 *  org.springframework.ai.openai.OpenAiEmbeddingOptions
 *  org.springframework.ai.openai.api.OpenAiApi
 *  org.springframework.ai.vectorstore.SimpleVectorStore
 *  org.springframework.ai.vectorstore.VectorStore
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.config.rag;

import com.feijimiao.xianyuassistant.service.SysSettingService;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.model.ApiKey;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DynamicVectorStoreManager {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DynamicVectorStoreManager.class);
    private static final String AI_API_KEY_SETTING = "ai_api_key";
    private static final String AI_BASE_URL_SETTING = "ai_base_url";
    private static final String EMBEDDING_API_KEY_SETTING = "ai_embedding_api_key";
    private static final String EMBEDDING_BASE_URL_SETTING = "ai_embedding_base_url";
    private static final String EMBEDDING_MODEL_SETTING = "ai_embedding_model";
    private static final String DEFAULT_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode";
    private static final String DEFAULT_EMBEDDING_MODEL = "text-embedding-v3";
    @Value(value="${ai.vectorstore.simple.file-path:dbdata/vectorstore.json}")
    private String vectorStoreFilePath;
    @Autowired
    private SysSettingService sysSettingService;
    private volatile VectorStore vectorStore;
    private volatile String cachedApiKey;
    private volatile String cachedBaseUrl;
    private volatile String cachedModel;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public VectorStore getVectorStore() {
        boolean needRebuild;
        String embeddingApiKey = this.getSettingValue(EMBEDDING_API_KEY_SETTING);
        String embeddingBaseUrl = this.getSettingValue(EMBEDDING_BASE_URL_SETTING);
        String embeddingModel = this.getSettingValue(EMBEDDING_MODEL_SETTING);
        if (embeddingApiKey == null || embeddingApiKey.trim().isEmpty()) {
            embeddingApiKey = this.getSettingValue(AI_API_KEY_SETTING);
        }
        if (embeddingBaseUrl == null || embeddingBaseUrl.trim().isEmpty()) {
            embeddingBaseUrl = this.getSettingValue(AI_BASE_URL_SETTING);
        }
        if (embeddingApiKey == null || embeddingApiKey.trim().isEmpty()) {
            if (this.vectorStore == null) {
                log.debug("[VectorStore] API Key \u672a\u914d\u7f6e\uff0cVectorStore \u4e0d\u53ef\u7528");
            }
            return null;
        }
        String effectiveBaseUrl = embeddingBaseUrl != null && !embeddingBaseUrl.trim().isEmpty() ? embeddingBaseUrl.trim() : DEFAULT_BASE_URL;
        String effectiveModel = embeddingModel != null && !embeddingModel.trim().isEmpty() ? embeddingModel.trim() : DEFAULT_EMBEDDING_MODEL;
        boolean bl = needRebuild = this.vectorStore == null || !embeddingApiKey.equals(this.cachedApiKey) || !DynamicVectorStoreManager.safeEquals(effectiveBaseUrl, this.cachedBaseUrl) || !DynamicVectorStoreManager.safeEquals(effectiveModel, this.cachedModel);
        if (needRebuild) {
            this.lock.writeLock().lock();
            try {
                boolean stillNeedRebuild;
                boolean bl2 = stillNeedRebuild = this.vectorStore == null || !embeddingApiKey.equals(this.cachedApiKey) || !DynamicVectorStoreManager.safeEquals(effectiveBaseUrl, this.cachedBaseUrl) || !DynamicVectorStoreManager.safeEquals(effectiveModel, this.cachedModel);
                if (stillNeedRebuild) {
                    log.info("[VectorStore] \u68c0\u6d4b\u5230\u914d\u7f6e\u53d8\u5316\uff0c\u91cd\u5efa VectorStore: baseUrl={}, model={}", (Object)effectiveBaseUrl, (Object)effectiveModel);
                    this.vectorStore = this.buildVectorStore(embeddingApiKey, effectiveBaseUrl, effectiveModel);
                    this.cachedApiKey = embeddingApiKey;
                    this.cachedBaseUrl = effectiveBaseUrl;
                    this.cachedModel = effectiveModel;
                    if (this.vectorStore != null) {
                        log.info("[VectorStore] VectorStore \u91cd\u5efa\u6210\u529f");
                    }
                }
            }
            catch (Exception e) {
                log.error("[VectorStore] VectorStore \u91cd\u5efa\u5931\u8d25", (Throwable)e);
                this.vectorStore = null;
                this.cachedApiKey = null;
            }
            finally {
                this.lock.writeLock().unlock();
            }
        }
        this.lock.readLock().lock();
        try {
            VectorStore vectorStore = this.vectorStore;
            return vectorStore;
        }
        finally {
            this.lock.readLock().unlock();
        }
    }

    public void forceRebuild() {
        log.info("[VectorStore] \u6536\u5230\u5f3a\u5236\u91cd\u5efa\u4fe1\u53f7\uff0c\u6e05\u9664\u7f13\u5b58");
        this.lock.writeLock().lock();
        try {
            this.cachedApiKey = null;
            this.cachedBaseUrl = null;
            this.cachedModel = null;
            this.vectorStore = null;
        }
        finally {
            this.lock.writeLock().unlock();
        }
    }

    public void saveToFile() {
        if (this.vectorStore instanceof SimpleVectorStore) {
            try {
                ((SimpleVectorStore)this.vectorStore).save(new File(this.vectorStoreFilePath));
                log.debug("[VectorStore] \u5411\u91cf\u6570\u636e\u5df2\u4fdd\u5b58\u5230: {}", (Object)this.vectorStoreFilePath);
            }
            catch (Exception e) {
                log.warn("[VectorStore] \u4fdd\u5b58\u5411\u91cf\u6570\u636e\u5931\u8d25: {}", (Object)e.getMessage());
            }
        }
    }

    private VectorStore buildVectorStore(String apiKey, String baseUrl, String model) {
        try {
            OpenAiApi openAiApi = OpenAiApi.builder().apiKey((ApiKey)new SimpleApiKey(apiKey.trim())).baseUrl(baseUrl).build();
            OpenAiEmbeddingOptions embeddingOptions = OpenAiEmbeddingOptions.builder().model(model).build();
            OpenAiEmbeddingModel embeddingModel = new OpenAiEmbeddingModel(openAiApi, MetadataMode.EMBED, embeddingOptions);
            SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder((EmbeddingModel)embeddingModel).build();
            Path path = Paths.get(this.vectorStoreFilePath, new String[0]);
            if (Files.exists(path, new LinkOption[0])) {
                try {
                    simpleVectorStore.load(new File(this.vectorStoreFilePath));
                    log.info("[VectorStore] \u6210\u529f\u4ece\u6587\u4ef6\u52a0\u8f7d\u5411\u91cf\u6570\u636e: {}", (Object)this.vectorStoreFilePath);
                }
                catch (Exception e) {
                    log.warn("[VectorStore] \u52a0\u8f7d\u5411\u91cf\u6570\u636e\u5931\u8d25\uff0c\u5c06\u521b\u5efa\u65b0\u7684\u5411\u91cf\u5b58\u50a8: {}", (Object)e.getMessage());
                }
            } else {
                try {
                    Files.createDirectories(path.getParent(), new FileAttribute[0]);
                    log.info("[VectorStore] \u521b\u5efa\u5411\u91cf\u5b58\u50a8\u76ee\u5f55: {}", (Object)path.getParent());
                }
                catch (Exception e) {
                    log.warn("[VectorStore] \u521b\u5efa\u76ee\u5f55\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
            return simpleVectorStore;
        }
        catch (Exception e) {
            log.error("[VectorStore] \u521b\u5efa VectorStore \u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    private String getSettingValue(String key) {
        try {
            return this.sysSettingService.getSettingValue(key);
        }
        catch (Exception e) {
            log.warn("[VectorStore] \u8bfb\u53d6\u914d\u7f6e\u5931\u8d25: key={}", (Object)key, (Object)e);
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
}

