/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.entity.bo.KeywordReplyRuleBO;
import com.feijimiao.xianyuassistant.service.KeywordReplyService;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/keyword-reply"})
@CrossOrigin(origins={"*"})
public class KeywordReplyController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KeywordReplyController.class);
    @Autowired
    private KeywordReplyService keywordReplyService;

    @PostMapping(value={"/rules"})
    public ResultObject<List<KeywordReplyRuleBO>> getRules(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            String xyGoodsId = params.get("xyGoodsId").toString();
            List<KeywordReplyRuleBO> rules = this.keywordReplyService.getRules(accountId, xyGoodsId);
            return ResultObject.success(rules);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5173\u952e\u8bcd\u56de\u590d\u89c4\u5219\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u5173\u952e\u8bcd\u56de\u590d\u89c4\u5219\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/addRule"})
    public ResultObject<KeywordReplyRuleBO> addRule(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            String xyGoodsId = params.get("xyGoodsId").toString();
            String keyword = params.get("keyword").toString();
            KeywordReplyRuleBO rule = this.keywordReplyService.addRule(accountId, xyGoodsId, keyword);
            return ResultObject.success(rule);
        }
        catch (Exception e) {
            log.error("\u6dfb\u52a0\u5173\u952e\u8bcd\u89c4\u5219\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6dfb\u52a0\u5173\u952e\u8bcd\u89c4\u5219\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/deleteRule"})
    public ResultObject<?> deleteRule(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            Long ruleId = Long.valueOf(params.get("ruleId").toString());
            this.keywordReplyService.deleteRule(accountId, ruleId);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5173\u952e\u8bcd\u89c4\u5219\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5173\u952e\u8bcd\u89c4\u5219\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateKeyword"})
    public ResultObject<?> updateKeyword(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            Long ruleId = Long.valueOf(params.get("ruleId").toString());
            String keyword = params.get("keyword").toString();
            this.keywordReplyService.updateKeyword(accountId, ruleId, keyword);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u4fee\u6539\u5173\u952e\u8bcd\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4fee\u6539\u5173\u952e\u8bcd\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateMatchMode"})
    public ResultObject<?> updateMatchMode(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            Long ruleId = Long.valueOf(params.get("ruleId").toString());
            Integer matchMode = Integer.valueOf(params.get("matchMode").toString());
            this.keywordReplyService.updateMatchMode(accountId, ruleId, matchMode);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u5339\u914d\u6a21\u5f0f\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u5339\u914d\u6a21\u5f0f\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/ensureFallbackRule"})
    public ResultObject<KeywordReplyRuleBO> ensureFallbackRule(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            String xyGoodsId = params.get("xyGoodsId").toString();
            KeywordReplyRuleBO rule = this.keywordReplyService.ensureFallbackRule(accountId, xyGoodsId);
            return ResultObject.success(rule);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u672a\u5339\u914d\u56de\u590d\u89c4\u5219\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u672a\u5339\u914d\u56de\u590d\u89c4\u5219\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/addContent"})
    public ResultObject<KeywordReplyRuleBO.KeywordReplyContentBO> addContent(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            Long ruleId = Long.valueOf(params.get("ruleId").toString());
            String replyText = params.get("replyText") != null ? params.get("replyText").toString() : null;
            String replyImageUrl = params.get("replyImageUrl") != null ? params.get("replyImageUrl").toString() : null;
            KeywordReplyRuleBO.KeywordReplyContentBO content = this.keywordReplyService.addContent(accountId, ruleId, replyText, replyImageUrl);
            return ResultObject.success(content);
        }
        catch (Exception e) {
            log.error("\u6dfb\u52a0\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6dfb\u52a0\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateContent"})
    public ResultObject<?> updateContent(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            Long contentId = Long.valueOf(params.get("contentId").toString());
            String replyText = params.get("replyText") != null ? params.get("replyText").toString() : null;
            String replyImageUrl = params.get("replyImageUrl") != null ? params.get("replyImageUrl").toString() : null;
            this.keywordReplyService.updateContent(accountId, contentId, replyText, replyImageUrl);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/deleteContent"})
    public ResultObject<?> deleteContent(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = this.requiredLong(params, "xianyuAccountId");
            Long contentId = Long.valueOf(params.get("contentId").toString());
            this.keywordReplyService.deleteContent(accountId, contentId);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5173\u952e\u8bcd\u56de\u590d\u5185\u5bb9\u5931\u8d25: " + e.getMessage());
        }
    }

    private Long requiredLong(Map<String, Object> params, String key) {
        Object value;
        Object object = value = params == null ? null : params.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException(key + "\u4e0d\u80fd\u4e3a\u7a7a");
        }
        return Long.valueOf(value.toString());
    }
}

