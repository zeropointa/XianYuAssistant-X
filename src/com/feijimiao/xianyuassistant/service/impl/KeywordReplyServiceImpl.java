/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.XianyuKeywordReplyContent;
import com.feijimiao.xianyuassistant.entity.XianyuKeywordReplyRule;
import com.feijimiao.xianyuassistant.entity.bo.KeywordReplyRuleBO;
import com.feijimiao.xianyuassistant.exception.BusinessException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKeywordReplyContentMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKeywordReplyRuleMapper;
import com.feijimiao.xianyuassistant.service.KeywordReplyService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class KeywordReplyServiceImpl
implements KeywordReplyService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KeywordReplyServiceImpl.class);
    @Autowired
    private XianyuKeywordReplyRuleMapper ruleMapper;
    @Autowired
    private XianyuKeywordReplyContentMapper contentMapper;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;

    @Override
    public List<KeywordReplyRuleBO> getRules(Long accountId, String xyGoodsId) {
        if (!this.ownsGoods(accountId, xyGoodsId)) {
            return Collections.emptyList();
        }
        List<XianyuKeywordReplyRule> rules = this.ruleMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
        if (rules == null || rules.isEmpty()) {
            return Collections.emptyList();
        }
        List ruleIds = rules.stream().map(XianyuKeywordReplyRule::getId).collect(Collectors.toList());
        ArrayList<XianyuKeywordReplyContent> allContents = new ArrayList<XianyuKeywordReplyContent>();
        for (Long ruleId : ruleIds) {
            List<XianyuKeywordReplyContent> contents = this.contentMapper.selectByRuleId(ruleId);
            if (contents == null) continue;
            allContents.addAll(contents);
        }
        Map<Long, List<XianyuKeywordReplyContent>> contentMap = allContents.stream().collect(Collectors.groupingBy(XianyuKeywordReplyContent::getRuleId));
        return rules.stream().map(rule -> this.toRuleBO((XianyuKeywordReplyRule)rule, contentMap.getOrDefault(rule.getId(), Collections.emptyList()))).collect(Collectors.toList());
    }

    @Override
    public KeywordReplyRuleBO addRule(Long accountId, String xyGoodsId, String keyword) {
        this.requireOwnedGoods(accountId, xyGoodsId);
        XianyuKeywordReplyRule existing = this.ruleMapper.selectByKeyword(accountId, xyGoodsId, keyword);
        if (existing != null) {
            return this.toRuleBO(existing, Collections.emptyList());
        }
        XianyuKeywordReplyRule rule = new XianyuKeywordReplyRule();
        rule.setXianyuAccountId(accountId);
        rule.setXyGoodsId(xyGoodsId);
        rule.setKeyword(keyword);
        rule.setMatchMode(1);
        rule.setIsFallback(0);
        this.ruleMapper.insert(rule);
        KeywordReplyRuleBO bo = new KeywordReplyRuleBO();
        bo.setId(rule.getId());
        bo.setXianyuAccountId(accountId);
        bo.setXyGoodsId(xyGoodsId);
        bo.setKeyword(keyword);
        bo.setMatchMode(1);
        bo.setIsFallback(0);
        bo.setContents(Collections.emptyList());
        return bo;
    }

    @Override
    public void deleteRule(Long accountId, Long ruleId) {
        this.requireOwnedRule(accountId, ruleId);
        this.contentMapper.deleteByRuleId(ruleId);
        this.ruleMapper.deleteById(ruleId);
    }

    @Override
    public void updateKeyword(Long accountId, Long ruleId, String keyword) {
        XianyuKeywordReplyRule rule = this.requireOwnedRule(accountId, ruleId);
        rule.setKeyword(keyword);
        this.ruleMapper.updateById(rule);
    }

    @Override
    public void updateMatchMode(Long accountId, Long ruleId, Integer matchMode) {
        XianyuKeywordReplyRule rule = this.requireOwnedRule(accountId, ruleId);
        rule.setMatchMode(matchMode);
        this.ruleMapper.updateById(rule);
    }

    @Override
    public KeywordReplyRuleBO ensureFallbackRule(Long accountId, String xyGoodsId) {
        this.requireOwnedGoods(accountId, xyGoodsId);
        XianyuKeywordReplyRule existing = this.ruleMapper.selectFallback(accountId, xyGoodsId);
        if (existing != null) {
            List<XianyuKeywordReplyContent> contents = this.contentMapper.selectByRuleId(existing.getId());
            return this.toRuleBO(existing, contents != null ? contents : Collections.emptyList());
        }
        XianyuKeywordReplyRule rule = new XianyuKeywordReplyRule();
        rule.setXianyuAccountId(accountId);
        rule.setXyGoodsId(xyGoodsId);
        rule.setKeyword("__fallback__");
        rule.setMatchMode(1);
        rule.setIsFallback(1);
        this.ruleMapper.insert(rule);
        KeywordReplyRuleBO bo = new KeywordReplyRuleBO();
        bo.setId(rule.getId());
        bo.setXianyuAccountId(accountId);
        bo.setXyGoodsId(xyGoodsId);
        bo.setKeyword("__fallback__");
        bo.setMatchMode(1);
        bo.setIsFallback(1);
        bo.setContents(Collections.emptyList());
        return bo;
    }

    @Override
    public KeywordReplyRuleBO.KeywordReplyContentBO addContent(Long accountId, Long ruleId, String replyText, String replyImageUrl) {
        this.requireOwnedRule(accountId, ruleId);
        XianyuKeywordReplyContent content = new XianyuKeywordReplyContent();
        content.setRuleId(ruleId);
        content.setReplyText(replyText);
        content.setReplyImageUrl(replyImageUrl);
        this.contentMapper.insert(content);
        KeywordReplyRuleBO.KeywordReplyContentBO bo = new KeywordReplyRuleBO.KeywordReplyContentBO();
        bo.setId(content.getId());
        bo.setRuleId(ruleId);
        bo.setReplyText(replyText);
        bo.setReplyImageUrl(replyImageUrl);
        return bo;
    }

    @Override
    public void updateContent(Long accountId, Long contentId, String replyText, String replyImageUrl) {
        XianyuKeywordReplyContent content = this.requireOwnedContent(accountId, contentId);
        content.setReplyText(replyText);
        content.setReplyImageUrl(replyImageUrl);
        this.contentMapper.updateById(content);
    }

    @Override
    public void deleteContent(Long accountId, Long contentId) {
        this.requireOwnedContent(accountId, contentId);
        this.contentMapper.deleteById(contentId);
    }

    @Override
    public List<KeywordReplyRuleBO> matchKeyword(Long accountId, String xyGoodsId, String message) {
        List<XianyuKeywordReplyContent> contents;
        if (message == null || message.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String msg = message.trim();
        List<XianyuKeywordReplyRule> exactMatches = this.ruleMapper.matchExact(accountId, xyGoodsId, msg);
        List<XianyuKeywordReplyRule> fuzzyMatches = this.ruleMapper.matchFuzzy(accountId, xyGoodsId, msg);
        HashSet<Long> matchedIds = new HashSet<Long>();
        ArrayList<XianyuKeywordReplyRule> allMatches = new ArrayList<XianyuKeywordReplyRule>();
        for (XianyuKeywordReplyRule r : exactMatches) {
            if (!matchedIds.add(r.getId())) continue;
            allMatches.add(r);
        }
        for (XianyuKeywordReplyRule r : fuzzyMatches) {
            if (!matchedIds.add(r.getId())) continue;
            allMatches.add(r);
        }
        if (!allMatches.isEmpty()) {
            return allMatches.stream().map(rule -> {
                List<XianyuKeywordReplyContent> contents = this.contentMapper.selectByRuleId(rule.getId());
                return this.toRuleBO((XianyuKeywordReplyRule)rule, contents != null ? contents : Collections.emptyList());
            }).collect(Collectors.toList());
        }
        XianyuKeywordReplyRule fallback = this.ruleMapper.selectFallback(accountId, xyGoodsId);
        if (fallback != null && (contents = this.contentMapper.selectByRuleId(fallback.getId())) != null && !contents.isEmpty()) {
            return Collections.singletonList(this.toRuleBO(fallback, contents));
        }
        return Collections.emptyList();
    }

    @Override
    public boolean isKeywordReplyEnabled(Long accountId, String xyGoodsId) {
        if (accountId == null || xyGoodsId == null) {
            return false;
        }
        try {
            XianyuGoodsConfig config = this.goodsConfigMapper.selectByAccountAndGoodsId(accountId, xyGoodsId);
            return config != null && config.getXianyuKeywordReplyOn() != null && config.getXianyuKeywordReplyOn() == 1;
        }
        catch (Exception e) {
            log.error("\u68c0\u67e5\u5173\u952e\u8bcd\u56de\u590d\u5f00\u5173\u5f02\u5e38: accountId={}, xyGoodsId={}", new Object[]{accountId, xyGoodsId, e});
            return false;
        }
    }

    private KeywordReplyRuleBO toRuleBO(XianyuKeywordReplyRule rule, List<XianyuKeywordReplyContent> contents) {
        KeywordReplyRuleBO bo = new KeywordReplyRuleBO();
        bo.setId(rule.getId());
        bo.setXianyuAccountId(rule.getXianyuAccountId());
        bo.setXyGoodsId(rule.getXyGoodsId());
        bo.setKeyword(rule.getKeyword());
        bo.setMatchMode(rule.getMatchMode());
        bo.setIsFallback(rule.getIsFallback());
        bo.setContents(contents.stream().map(c -> {
            KeywordReplyRuleBO.KeywordReplyContentBO cbo = new KeywordReplyRuleBO.KeywordReplyContentBO();
            cbo.setId(c.getId());
            cbo.setRuleId(c.getRuleId());
            cbo.setReplyText(c.getReplyText());
            cbo.setReplyImageUrl(c.getReplyImageUrl());
            return cbo;
        }).collect(Collectors.toList()));
        return bo;
    }

    private boolean accountExists(Long accountId) {
        return accountId != null && accountId > 0L && this.accountMapper.selectById(accountId) != null;
    }

    private boolean ownsGoods(Long accountId, String xyGoodsId) {
        if (!this.accountExists(accountId) || xyGoodsId == null || xyGoodsId.isBlank()) {
            return false;
        }
        return this.goodsInfoMapper.selectCount((Wrapper)((LambdaQueryWrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId)).eq(XianyuGoodsInfo::getXyGoodId, (Object)xyGoodsId)) > 0L;
    }

    private void requireOwnedGoods(Long accountId, String xyGoodsId) {
        if (!this.ownsGoods(accountId, xyGoodsId)) {
            throw new BusinessException("\u5546\u54c1\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
    }

    private XianyuKeywordReplyRule requireOwnedRule(Long accountId, Long ruleId) {
        if (!this.accountExists(accountId) || ruleId == null || ruleId <= 0L) {
            throw new BusinessException("\u5173\u952e\u8bcd\u89c4\u5219\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
        XianyuKeywordReplyRule rule = (XianyuKeywordReplyRule)this.ruleMapper.selectById(ruleId);
        if (rule == null || !accountId.equals(rule.getXianyuAccountId())) {
            throw new BusinessException("\u5173\u952e\u8bcd\u89c4\u5219\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
        return rule;
    }

    private XianyuKeywordReplyContent requireOwnedContent(Long accountId, Long contentId) {
        if (!this.accountExists(accountId) || contentId == null || contentId <= 0L) {
            throw new BusinessException("\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
        XianyuKeywordReplyContent content = (XianyuKeywordReplyContent)this.contentMapper.selectById(contentId);
        if (content == null) {
            throw new BusinessException("\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
        XianyuKeywordReplyRule rule = (XianyuKeywordReplyRule)this.ruleMapper.selectById(content.getRuleId());
        if (rule == null || !accountId.equals(rule.getXianyuAccountId())) {
            throw new BusinessException("\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
        return content;
    }
}

