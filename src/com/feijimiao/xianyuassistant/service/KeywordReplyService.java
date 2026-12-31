/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.bo.KeywordReplyRuleBO;
import java.util.List;

public interface KeywordReplyService {
    public List<KeywordReplyRuleBO> getRules(Long var1, String var2);

    public KeywordReplyRuleBO addRule(Long var1, String var2, String var3);

    public void deleteRule(Long var1, Long var2);

    public void updateKeyword(Long var1, Long var2, String var3);

    public void updateMatchMode(Long var1, Long var2, Integer var3);

    public KeywordReplyRuleBO ensureFallbackRule(Long var1, String var2);

    public KeywordReplyRuleBO.KeywordReplyContentBO addContent(Long var1, Long var2, String var3, String var4);

    public void updateContent(Long var1, Long var2, String var3, String var4);

    public void deleteContent(Long var1, Long var2);

    public List<KeywordReplyRuleBO> matchKeyword(Long var1, String var2, String var3);

    public boolean isKeywordReplyEnabled(Long var1, String var2);
}

