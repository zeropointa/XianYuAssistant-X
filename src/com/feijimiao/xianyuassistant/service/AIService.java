/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  reactor.core.publisher.Flux
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.service.bo.RAGDataRespBO;
import com.feijimiao.xianyuassistant.service.bo.RAGReplyResult;
import java.util.List;
import reactor.core.publisher.Flux;

public interface AIService {
    public Flux<String> chatByRAG(String var1, String var2);

    public RAGReplyResult chatByRAGWithDetails(String var1, String var2);

    public RAGReplyResult chatByRAGWithDetails(String var1, String var2, String var3);

    public RAGReplyResult chatByRAGWithFixedMaterial(String var1, String var2, String var3, String var4);

    public Flux<String> chatByRAGWithFixedMaterialStream(String var1, String var2, String var3, String var4);

    public RAGReplyResult chatByRAGWithFixedMaterial(String var1, String var2, String var3, String var4, String var5);

    public void putDataToRAG(String var1, String var2);

    public List<RAGDataRespBO> queryRAGDataBygoodsId(String var1);

    public void deleteRAGDataByDocumentId(String var1);

    public String simpleChat(String var1);
}

