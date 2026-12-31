/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

public interface SentMessageSaveService {
    public void saveManualReply(Long var1, String var2, String var3, String var4, String var5);

    public void saveAiAssistantReply(Long var1, String var2, String var3, String var4, String var5);

    public void saveManualImageReply(Long var1, String var2, String var3, String var4, String var5);

    public void saveAiImageReply(Long var1, String var2, String var3, String var4, String var5);
}

