/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/account/risk"})
public class AccountRiskController {
    @Autowired
    private AccountRiskGuardService riskGuardService;
    @Autowired
    private XianyuAccountMapper accountMapper;

    @GetMapping(value={"/status"})
    public ResultObject<Map<String, Object>> status(@RequestParam Long accountId) {
        if (accountId == null || accountId <= 0L || this.accountMapper.selectById(accountId) == null) {
            return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
        }
        return ResultObject.success(this.riskGuardService.getRiskStatus(accountId));
    }

    @GetMapping(value={"/logs"})
    public ResultObject<Map<String, Object>> logs(@RequestParam(required=false) Long accountId, @RequestParam(defaultValue="50") Integer limit) {
        if (accountId != null && (accountId <= 0L || this.accountMapper.selectById(accountId) == null)) {
            return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
        }
        int safeLimit = limit == null ? 50 : Math.max(1, Math.min(200, limit));
        return ResultObject.success(this.riskGuardService.getRiskLogs(accountId, safeLimit));
    }

    @PostMapping(value={"/clear"})
    public ResultObject<Boolean> clear(@RequestBody Map<String, Object> body) {
        String note;
        Long accountId = this.parseAccountId(body == null ? null : body.get("accountId"));
        String string = note = body == null || body.get("note") == null ? "" : String.valueOf(body.get("note")).trim();
        if (accountId == null || accountId <= 0L) {
            return ResultObject.validateFailed("accountId\u5fc5\u987b\u5927\u4e8e0");
        }
        if (note.length() > 200) {
            return ResultObject.validateFailed("note\u957f\u5ea6\u4e0d\u80fd\u8d85\u8fc7200");
        }
        if (this.accountMapper.selectById(accountId) == null) {
            return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
        }
        return ResultObject.success(this.riskGuardService.clearRiskStateManually(accountId, note));
    }

    private Long parseAccountId(Object rawId) {
        if (rawId instanceof Number) {
            Number number = (Number)rawId;
            return number.longValue();
        }
        if (rawId instanceof String) {
            String text = (String)rawId;
            try {
                return Long.parseLong(text);
            }
            catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}

