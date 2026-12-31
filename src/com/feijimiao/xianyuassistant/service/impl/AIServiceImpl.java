/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.ai.chat.client.ChatClient
 *  org.springframework.ai.document.Document
 *  org.springframework.ai.transformer.splitter.TokenTextSplitter
 *  org.springframework.ai.vectorstore.SearchRequest
 *  org.springframework.ai.vectorstore.VectorStore
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  reactor.core.publisher.Flux
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.rag.DynamicAIChatClientManager;
import com.feijimiao.xianyuassistant.config.rag.DynamicVectorStoreManager;
import com.feijimiao.xianyuassistant.service.AIService;
import com.feijimiao.xianyuassistant.service.SysSettingService;
import com.feijimiao.xianyuassistant.service.bo.RAGDataRespBO;
import com.feijimiao.xianyuassistant.service.bo.RAGReplyResult;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AIServiceImpl
implements AIService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AIServiceImpl.class);
    private static final String SYS_PROMPT_KEY = "sys_prompt";
    private static final String SIMILARITY_THRESHOLD_KEY = "similarity_threshold";
    private static final String DEFAULT_SYS_PROMPT = "\u4f60\u662f\u4e00\u4e2a\u95f2\u9c7c\u5356\u5bb6\uff0c\u4f60\u53eb\u80a5\u6781\u55b5\uff0c\u4e0d\u8981\u56de\u590d\u7684\u50cfAI\uff0c\u7b80\u77ed\u56de\u7b54\n\u53c2\u8003\u76f8\u5173\u4fe1\u606f\u56de\u7b54,\u4e0d\u8981\u4e71\u56de\u7b54,\u4e0d\u77e5\u9053\u5c31\u6362\u4e0d\u540c\u8bed\u6c14\u56de\u590d\u63d0\u793a\u7528\u6237\u8be6\u7ec6\u70b9\u8be2\u95ee";
    private static final double DEFAULT_SIMILARITY_THRESHOLD = 0.1;
    private static final String AI_NOT_AVAILABLE_MSG = "AI\u670d\u52a1\u6682\u672a\u914d\u7f6e\uff0c\u8bf7\u5728\u7cfb\u7edf\u8bbe\u7f6e\u4e2d\u914d\u7f6eAPI Key\u540e\u518d\u8bd5";
    @Autowired
    private DynamicAIChatClientManager dynamicAIChatClientManager;
    @Autowired
    private DynamicVectorStoreManager dynamicVectorStoreManager;
    @Autowired
    private SysSettingService sysSettingService;

    private String extractAiErrorMessage(Throwable e) {
        String msg = e.getMessage();
        if (msg == null) {
            return "\u672a\u77e5\u9519\u8bef";
        }
        try {
            String json;
            ObjectMapper mapper;
            JsonNode root;
            JsonNode messageNode;
            int jsonStart = msg.indexOf("{");
            if (jsonStart >= 0 && !(messageNode = (root = (mapper = new ObjectMapper()).readTree(json = msg.substring(jsonStart))).at("/error/message")).isMissingNode() && !messageNode.isNull()) {
                return messageNode.asText();
            }
        }
        catch (Exception parseEx) {
            log.debug("\u89e3\u6790AI\u9519\u8befJSON\u5931\u8d25: {}", (Object)parseEx.getMessage());
        }
        if (msg.length() > 200) {
            return msg.substring(0, 200);
        }
        return msg;
    }

    @Override
    public Flux<String> chatByRAG(String prompt, String goodsId) {
        List documents;
        long startTime = System.currentTimeMillis();
        log.info("[AI Chat] \u6536\u5230\u8bf7\u6c42, prompt={}, goodsId={}", (Object)prompt, (Object)goodsId);
        ChatClient chatClient = this.dynamicAIChatClientManager.getChatClient();
        if (chatClient == null) {
            log.warn("[AI Chat] AI\u670d\u52a1\u4e0d\u53ef\u7528\uff0c\u8fd4\u56de\u964d\u7ea7\u63d0\u793a");
            return Flux.just((Object)AI_NOT_AVAILABLE_MSG);
        }
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        if (vectorStore == null) {
            log.warn("[AI Chat] \u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u4f7f\u7528\u65e0\u4e0a\u4e0b\u6587\u6a21\u5f0f");
            return this.chatWithoutContext(chatClient, prompt, startTime);
        }
        long searchStart = System.currentTimeMillis();
        try {
            double similarityThreshold = this.getSimilarityThreshold();
            documents = vectorStore.similaritySearch(SearchRequest.builder().query(prompt).topK(5).similarityThreshold(similarityThreshold).filterExpression(String.format("goodsId == '%s'", goodsId)).build());
        }
        catch (Exception e2) {
            log.warn("[AI Chat] \u5411\u91cf\u641c\u7d22\u5931\u8d25\uff0c\u4f7f\u7528\u65e0\u4e0a\u4e0b\u6587\u6a21\u5f0f: {}", (Object)e2.getMessage());
            return this.chatWithoutContext(chatClient, prompt, startTime);
        }
        long searchCost = System.currentTimeMillis() - searchStart;
        log.info("[AI Chat] \u5411\u91cf\u641c\u7d22\u8017\u65f6: {}ms, \u547d\u4e2d\u6587\u6863\u6570: {}", (Object)searchCost, (Object)documents.size());
        String context = documents.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
        String sysPrompt = this.sysSettingService.getSettingValue(SYS_PROMPT_KEY);
        if (sysPrompt == null || sysPrompt.trim().isEmpty()) {
            sysPrompt = DEFAULT_SYS_PROMPT;
            log.info("[AI Chat] \u4f7f\u7528\u9ed8\u8ba4\u7cfb\u7edf\u63d0\u793a\u8bcd");
        } else {
            log.info("[AI Chat] \u4f7f\u7528\u81ea\u5b9a\u4e49\u7cfb\u7edf\u63d0\u793a\u8bcd");
        }
        String userMessage = String.format("\u53c2\u8003\u8d44\u6599\uff1a\n%s\n\n\u7528\u6237\u95ee\u9898\uff1a%s\n", context, prompt);
        long llmStart = System.currentTimeMillis();
        log.info("[AI Chat] \u51c6\u5907\u8c03\u7528LLM, \u603b\u9884\u5904\u7406\u8017\u65f6: {}ms", (Object)(llmStart - startTime));
        AtomicBoolean firstTokenLogged = new AtomicBoolean(false);
        return chatClient.prompt().system(sysPrompt).user(userMessage).stream().content().doOnNext(token -> {
            if (firstTokenLogged.compareAndSet(false, true)) {
                long firstTokenCost = System.currentTimeMillis() - llmStart;
                log.info("[AI Chat] \u9996 token \u8017\u65f6: {}ms (\u4ece\u8bf7\u6c42\u5230LLM\u5f00\u59cb\u8f93\u51fa)", (Object)firstTokenCost);
            }
        }).onErrorResume(e -> {
            log.error("[AI Chat] LLM\u8c03\u7528\u5931\u8d25: {}", (Object)e.getMessage());
            String errorMsg = this.extractAiErrorMessage((Throwable)e);
            return Flux.just((Object)("\u3010AI\u670d\u52a1\u9519\u8bef\u3011" + errorMsg));
        });
    }

    @Override
    public RAGReplyResult chatByRAGWithDetails(String msg, String goodsId) {
        String sysPrompt;
        RAGReplyResult result = new RAGReplyResult();
        ChatClient chatClient = this.dynamicAIChatClientManager.getChatClient();
        if (chatClient == null) {
            result.setReplyContent(AI_NOT_AVAILABLE_MSG);
            return result;
        }
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        ArrayList<RAGReplyResult.RAGHitDetail> hitDetails = new ArrayList<RAGReplyResult.RAGHitDetail>();
        String context = "";
        if (vectorStore != null) {
            try {
                double similarityThreshold = this.getSimilarityThreshold();
                List documents = vectorStore.similaritySearch(SearchRequest.builder().query(msg).topK(5).similarityThreshold(similarityThreshold).filterExpression(String.format("goodsId == '%s'", goodsId)).build());
                for (Document doc : documents) {
                    RAGReplyResult.RAGHitDetail detail = new RAGReplyResult.RAGHitDetail();
                    detail.setDocumentId(doc.getId());
                    detail.setContent(doc.getText());
                    Object score = doc.getMetadata().get("distance");
                    if (score instanceof Number) {
                        detail.setScore(((Number)score).doubleValue());
                    }
                    hitDetails.add(detail);
                }
                context = documents.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
                log.info("[AI Chat WithDetails] \u5411\u91cf\u641c\u7d22\u547d\u4e2d\u6587\u6863\u6570: {}", (Object)documents.size());
            }
            catch (Exception e) {
                log.warn("[AI Chat WithDetails] \u5411\u91cf\u641c\u7d22\u5931\u8d25\uff0c\u4f7f\u7528\u65e0\u4e0a\u4e0b\u6587\u6a21\u5f0f: {}", (Object)e.getMessage());
            }
        }
        if ((sysPrompt = this.sysSettingService.getSettingValue(SYS_PROMPT_KEY)) == null || sysPrompt.trim().isEmpty()) {
            sysPrompt = DEFAULT_SYS_PROMPT;
        }
        String userMessage = !context.isEmpty() ? String.format("\u53c2\u8003\u8d44\u6599\uff1a\n%s\n\n\u7528\u6237\u95ee\u9898\uff1a%s\n", context, msg) : msg;
        try {
            String replyContent = chatClient.prompt().system(sysPrompt).user(userMessage).call().content();
            result.setReplyContent(replyContent);
        }
        catch (Exception e) {
            log.error("[AI Chat WithDetails] \u8c03\u7528LLM\u5931\u8d25: {}", (Object)e.getMessage());
            result.setReplyContent("AI\u56de\u590d\u751f\u6210\u5931\u8d25\uff1a" + e.getMessage());
        }
        result.setHitDetails(hitDetails);
        return result;
    }

    @Override
    public RAGReplyResult chatByRAGWithDetails(String msg, String goodsId, String contextMessages) {
        String sysPrompt;
        RAGReplyResult result = new RAGReplyResult();
        ChatClient chatClient = this.dynamicAIChatClientManager.getChatClient();
        if (chatClient == null) {
            result.setReplyContent(AI_NOT_AVAILABLE_MSG);
            return result;
        }
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        ArrayList<RAGReplyResult.RAGHitDetail> hitDetails = new ArrayList<RAGReplyResult.RAGHitDetail>();
        String context = "";
        if (vectorStore != null) {
            try {
                double similarityThreshold = this.getSimilarityThreshold();
                List documents = vectorStore.similaritySearch(SearchRequest.builder().query(msg).topK(5).similarityThreshold(similarityThreshold).filterExpression(String.format("goodsId == '%s'", goodsId)).build());
                for (Document doc : documents) {
                    RAGReplyResult.RAGHitDetail detail = new RAGReplyResult.RAGHitDetail();
                    detail.setDocumentId(doc.getId());
                    detail.setContent(doc.getText());
                    Object score = doc.getMetadata().get("distance");
                    if (score instanceof Number) {
                        detail.setScore(((Number)score).doubleValue());
                    }
                    hitDetails.add(detail);
                }
                context = documents.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
                log.info("[AI Chat WithDetails+Context] \u5411\u91cf\u641c\u7d22\u547d\u4e2d\u6587\u6863\u6570: {}", (Object)documents.size());
            }
            catch (Exception e) {
                log.warn("[AI Chat WithDetails+Context] \u5411\u91cf\u641c\u7d22\u5931\u8d25\uff0c\u4f7f\u7528\u65e0\u4e0a\u4e0b\u6587\u6a21\u5f0f: {}", (Object)e.getMessage());
            }
        }
        if ((sysPrompt = this.sysSettingService.getSettingValue(SYS_PROMPT_KEY)) == null || sysPrompt.trim().isEmpty()) {
            sysPrompt = DEFAULT_SYS_PROMPT;
        }
        StringBuilder userMsgBuilder = new StringBuilder();
        if (!context.isEmpty()) {
            userMsgBuilder.append("\u53c2\u8003\u8d44\u6599\uff1a\n").append(context).append("\n\n");
        }
        if (contextMessages != null && !contextMessages.isEmpty()) {
            userMsgBuilder.append("\u5386\u53f2\u5bf9\u8bdd\uff1a\n").append(contextMessages).append("\n\n");
        }
        userMsgBuilder.append("\u7528\u6237\u95ee\u9898\uff1a").append(msg);
        String userMessage = userMsgBuilder.toString();
        try {
            String replyContent = chatClient.prompt().system(sysPrompt).user(userMessage).call().content();
            result.setReplyContent(replyContent);
        }
        catch (Exception e) {
            log.error("[AI Chat WithDetails+Context] \u8c03\u7528LLM\u5931\u8d25: {}", (Object)e.getMessage());
            result.setReplyContent("AI\u56de\u590d\u751f\u6210\u5931\u8d25\uff1a" + e.getMessage());
        }
        result.setHitDetails(hitDetails);
        return result;
    }

    @Override
    public Flux<String> chatByRAGWithFixedMaterialStream(String msg, String goodsId, String fixedMaterial, String goodsDetail) {
        String sysPrompt;
        long startTime = System.currentTimeMillis();
        log.info("[AI Chat Test Stream] \u5f00\u59cb\u6d41\u5f0f\u5bf9\u8bdd: goodsId={}, msg={}, fixedMaterial={}, goodsDetail={}", new Object[]{goodsId, msg, fixedMaterial != null, goodsDetail != null});
        ChatClient chatClient = this.dynamicAIChatClientManager.getChatClient();
        if (chatClient == null) {
            return Flux.just((Object)AI_NOT_AVAILABLE_MSG);
        }
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        String context = "";
        if (vectorStore != null) {
            try {
                double similarityThreshold = this.getSimilarityThreshold();
                List documents = vectorStore.similaritySearch(SearchRequest.builder().query(msg).topK(5).similarityThreshold(similarityThreshold).filterExpression(String.format("goodsId == '%s'", goodsId)).build());
                context = documents.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
                log.info("[AI Chat Test Stream] \u5411\u91cf\u641c\u7d22\u547d\u4e2d\u6587\u6863\u6570: {}", (Object)documents.size());
            }
            catch (Exception e2) {
                log.warn("[AI Chat Test Stream] \u5411\u91cf\u641c\u7d22\u5931\u8d25: {}", (Object)e2.getMessage());
            }
        }
        if ((sysPrompt = this.sysSettingService.getSettingValue(SYS_PROMPT_KEY)) == null || sysPrompt.trim().isEmpty()) {
            sysPrompt = DEFAULT_SYS_PROMPT;
        }
        StringBuilder systemMsgBuilder = new StringBuilder();
        systemMsgBuilder.append(sysPrompt);
        if (fixedMaterial != null && !fixedMaterial.isEmpty()) {
            systemMsgBuilder.append("\n\n\u56fa\u5b9a\u8d44\u6599\uff1a\n").append(fixedMaterial);
        }
        String finalSystemPrompt = systemMsgBuilder.toString();
        StringBuilder userMsgBuilder = new StringBuilder();
        if (!context.isEmpty()) {
            userMsgBuilder.append("\u53c2\u8003\u8d44\u6599\uff1a\n").append(context).append("\n\n");
        }
        if (goodsDetail != null && !goodsDetail.isEmpty()) {
            userMsgBuilder.append("\u5546\u54c1\u8be6\u60c5\uff1a\n").append(goodsDetail).append("\n\n");
        }
        userMsgBuilder.append("\u7528\u6237\u95ee\u9898\uff1a").append(msg);
        String userMessage = userMsgBuilder.toString();
        return chatClient.prompt().system(finalSystemPrompt).user(userMessage).stream().content().onErrorResume(e -> {
            log.error("[AI Chat Test Stream] LLM\u8c03\u7528\u5931\u8d25: {}", (Object)e.getMessage());
            return Flux.just((Object)("\u3010AI\u670d\u52a1\u9519\u8bef\u3011" + this.extractAiErrorMessage((Throwable)e)));
        });
    }

    @Override
    public RAGReplyResult chatByRAGWithFixedMaterial(String msg, String goodsId, String fixedMaterial, String goodsDetail) {
        return this.chatByRAGWithFixedMaterial(msg, goodsId, null, fixedMaterial, goodsDetail);
    }

    @Override
    public RAGReplyResult chatByRAGWithFixedMaterial(String msg, String goodsId, String contextMessages, String fixedMaterial, String goodsDetail) {
        String sysPrompt;
        RAGReplyResult result = new RAGReplyResult();
        ChatClient chatClient = this.dynamicAIChatClientManager.getChatClient();
        if (chatClient == null) {
            result.setReplyContent(AI_NOT_AVAILABLE_MSG);
            return result;
        }
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        ArrayList<RAGReplyResult.RAGHitDetail> hitDetails = new ArrayList<RAGReplyResult.RAGHitDetail>();
        String context = "";
        if (vectorStore != null) {
            try {
                double similarityThreshold = this.getSimilarityThreshold();
                List documents = vectorStore.similaritySearch(SearchRequest.builder().query(msg).topK(5).similarityThreshold(similarityThreshold).filterExpression(String.format("goodsId == '%s'", goodsId)).build());
                for (Document doc : documents) {
                    RAGReplyResult.RAGHitDetail detail = new RAGReplyResult.RAGHitDetail();
                    detail.setDocumentId(doc.getId());
                    detail.setContent(doc.getText());
                    Object score = doc.getMetadata().get("distance");
                    if (score instanceof Number) {
                        detail.setScore(((Number)score).doubleValue());
                    }
                    hitDetails.add(detail);
                }
                context = documents.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
                log.info("[AI Chat FixedMaterial] \u5411\u91cf\u641c\u7d22\u547d\u4e2d\u6587\u6863\u6570: {}", (Object)documents.size());
            }
            catch (Exception e) {
                log.warn("[AI Chat FixedMaterial] \u5411\u91cf\u641c\u7d22\u5931\u8d25\uff0c\u4f7f\u7528\u65e0\u4e0a\u4e0b\u6587\u6a21\u5f0f: {}", (Object)e.getMessage());
            }
        }
        if ((sysPrompt = this.sysSettingService.getSettingValue(SYS_PROMPT_KEY)) == null || sysPrompt.trim().isEmpty()) {
            sysPrompt = DEFAULT_SYS_PROMPT;
        }
        StringBuilder systemMsgBuilder = new StringBuilder();
        systemMsgBuilder.append(sysPrompt);
        if (fixedMaterial != null && !fixedMaterial.isEmpty()) {
            systemMsgBuilder.append("\n\n\u56fa\u5b9a\u8d44\u6599\uff1a\n").append(fixedMaterial);
        }
        String finalSystemPrompt = systemMsgBuilder.toString();
        StringBuilder userMsgBuilder = new StringBuilder();
        if (!context.isEmpty()) {
            userMsgBuilder.append("\u53c2\u8003\u8d44\u6599\uff1a\n").append(context).append("\n\n");
        }
        if (goodsDetail != null && !goodsDetail.isEmpty()) {
            userMsgBuilder.append("\u5546\u54c1\u8be6\u60c5\uff1a\n").append(goodsDetail).append("\n\n");
        }
        userMsgBuilder.append("\u7528\u6237\u95ee\u9898\uff1a").append(msg);
        String userMessage = userMsgBuilder.toString();
        try {
            String replyContent;
            if (contextMessages != null && !contextMessages.isEmpty()) {
                String[] lines = contextMessages.split("\n");
                StringBuilder historyPrompt = new StringBuilder();
                historyPrompt.append("\u5386\u53f2\u5bf9\u8bdd\uff1a\n");
                for (String line : lines) {
                    if (line.startsWith("user: ")) {
                        historyPrompt.append("\u7528\u6237\uff1a").append(line.substring(6)).append("\n");
                        continue;
                    }
                    if (!line.startsWith("assistant: ")) continue;
                    historyPrompt.append("\u52a9\u624b\uff1a").append(line.substring(11)).append("\n");
                }
                historyPrompt.append("\n").append(userMessage);
                replyContent = chatClient.prompt().system(finalSystemPrompt).user(historyPrompt.toString()).call().content();
            } else {
                replyContent = chatClient.prompt().system(finalSystemPrompt).user(userMessage).call().content();
            }
            result.setReplyContent(replyContent);
        }
        catch (Exception e) {
            log.error("[AI Chat FixedMaterial] \u8c03\u7528LLM\u5931\u8d25: {}", (Object)e.getMessage());
            result.setReplyContent("AI\u56de\u590d\u751f\u6210\u5931\u8d25\uff1a" + e.getMessage());
        }
        result.setHitDetails(hitDetails);
        return result;
    }

    private Flux<String> chatWithoutContext(ChatClient chatClient, String prompt, long startTime) {
        String sysPrompt = this.sysSettingService.getSettingValue(SYS_PROMPT_KEY);
        if (sysPrompt == null || sysPrompt.trim().isEmpty()) {
            sysPrompt = DEFAULT_SYS_PROMPT;
        }
        long llmStart = System.currentTimeMillis();
        log.info("[AI Chat] \u4f7f\u7528\u65e0\u4e0a\u4e0b\u6587\u6a21\u5f0f, \u9884\u5904\u7406\u8017\u65f6: {}ms", (Object)(llmStart - startTime));
        AtomicBoolean firstTokenLogged = new AtomicBoolean(false);
        return chatClient.prompt().system(sysPrompt).user(prompt).stream().content().doOnNext(token -> {
            if (firstTokenLogged.compareAndSet(false, true)) {
                long firstTokenCost = System.currentTimeMillis() - llmStart;
                log.info("[AI Chat] \u9996 token \u8017\u65f6: {}ms", (Object)firstTokenCost);
            }
        }).onErrorResume(e -> {
            log.error("[AI Chat] LLM\u8c03\u7528\u5931\u8d25: {}", (Object)e.getMessage());
            return Flux.just((Object)("\u3010AI\u670d\u52a1\u9519\u8bef\u3011" + this.extractAiErrorMessage((Throwable)e)));
        });
    }

    @Override
    public void putDataToRAG(String content, String goodsId) {
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        if (vectorStore == null) {
            log.warn("[AI RAG] \u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u65e0\u6cd5\u5199\u5165\u6570\u636e");
            throw new RuntimeException("\u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u8bf7\u68c0\u67e5AI\u914d\u7f6e\u662f\u5426\u6b63\u786e");
        }
        log.info("[AI RAG] \u5199\u5165SimpleVectorStore, goodsId={}, \u5185\u5bb9\u957f\u5ea6={}\u5b57\u7b26", (Object)goodsId, (Object)content.length());
        HashMap<String, Object> metadata = new HashMap<String, Object>();
        metadata.put("goodsId", goodsId);
        metadata.put("createTime", new Date());
        Document document = new Document(content, metadata);
        TokenTextSplitter splitter = new TokenTextSplitter();
        List chunks = splitter.apply(List.of(document));
        log.info("[AI RAG] \u5207\u7247\u5b8c\u6210, \u5207\u7247\u6570={}, \u5199\u5165SimpleVectorStore...", (Object)chunks.size());
        vectorStore.add(chunks);
        this.dynamicVectorStoreManager.saveToFile();
        log.info("[AI RAG] \u5199\u5165SimpleVectorStore\u5b8c\u6210");
    }

    @Override
    public List<RAGDataRespBO> queryRAGDataBygoodsId(String goodsId) {
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        if (vectorStore == null) {
            log.warn("[AI RAG] \u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u65e0\u6cd5\u67e5\u8be2\u6570\u636e");
            throw new RuntimeException("\u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u8bf7\u68c0\u67e5AI\u914d\u7f6e\u662f\u5426\u6b63\u786e");
        }
        log.info("[AI RAG] \u67e5\u8be2SimpleVectorStore\u6570\u636e, goodsId={}", (Object)goodsId);
        List documents = vectorStore.similaritySearch(SearchRequest.builder().query("").topK(100).similarityThreshold(0.0).filterExpression(String.format("goodsId == '%s'", goodsId)).build());
        List<RAGDataRespBO> result = documents.stream().map(doc -> {
            RAGDataRespBO bo = new RAGDataRespBO();
            bo.setDocumentId(doc.getId());
            bo.setGoodsID(goodsId);
            bo.setContent(doc.getText());
            Object createTime = doc.getMetadata().get("createTime");
            bo.setCreateTime(createTime != null ? createTime.toString() : null);
            return bo;
        }).collect(Collectors.toList());
        log.info("[AI RAG] \u67e5\u8be2SimpleVectorStore\u6570\u636e\u5b8c\u6210, goodsId={}, \u7ed3\u679c\u6570={}", (Object)goodsId, (Object)result.size());
        return result;
    }

    @Override
    public void deleteRAGDataByDocumentId(String documentId) {
        VectorStore vectorStore = this.dynamicVectorStoreManager.getVectorStore();
        if (vectorStore == null) {
            log.warn("[AI RAG] \u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u65e0\u6cd5\u5220\u9664\u6570\u636e");
            throw new RuntimeException("\u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316\uff0c\u8bf7\u68c0\u67e5AI\u914d\u7f6e\u662f\u5426\u6b63\u786e");
        }
        log.info("[AI RAG] \u5220\u9664SimpleVectorStore\u6570\u636e, documentId={}", (Object)documentId);
        vectorStore.delete(List.of(documentId));
        this.dynamicVectorStoreManager.saveToFile();
        log.info("[AI RAG] \u5220\u9664SimpleVectorStore\u6570\u636e\u5b8c\u6210, documentId={}", (Object)documentId);
    }

    private double getSimilarityThreshold() {
        try {
            String thresholdStr = this.sysSettingService.getSettingValue(SIMILARITY_THRESHOLD_KEY);
            if (thresholdStr != null && !thresholdStr.isEmpty()) {
                double threshold = Double.parseDouble(thresholdStr);
                log.debug("[AI Chat] \u4f7f\u7528\u914d\u7f6e\u7684\u76f8\u4f3c\u5ea6\u9608\u503c: {}", (Object)threshold);
                return threshold;
            }
        }
        catch (NumberFormatException e) {
            log.warn("[AI Chat] \u76f8\u4f3c\u5ea6\u9608\u503c\u914d\u7f6e\u683c\u5f0f\u9519\u8bef\uff0c\u4f7f\u7528\u9ed8\u8ba4\u503c: {}", (Object)0.1);
        }
        log.debug("[AI Chat] \u4f7f\u7528\u9ed8\u8ba4\u76f8\u4f3c\u5ea6\u9608\u503c: {}", (Object)0.1);
        return 0.1;
    }

    @Override
    public String simpleChat(String message) {
        ChatClient chatClient = this.dynamicAIChatClientManager.getChatClient();
        if (chatClient == null) {
            return null;
        }
        try {
            return chatClient.prompt().user(message).call().content();
        }
        catch (Exception e) {
            log.error("[AI simpleChat] \u8c03\u7528\u5931\u8d25: {}", (Object)e.getMessage());
            return null;
        }
    }
}

