/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.service.RiskControlService;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RiskControlServiceImpl
implements RiskControlService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(RiskControlServiceImpl.class);
    private static final String RISK_CONTROL_ERROR = "RGV587_ERROR";
    private static final String RATE_LIMIT_ERROR = "\u88ab\u6324\u7206\u5566";
    private static final String TOKEN_EXPIRED_ERROR = "TOKEN_EXPIRED";
    private static final String SUCCESS_FLAG = "SUCCESS::\u8c03\u7528\u6210\u529f";

    @Override
    public boolean detectRiskControl(Map<String, Object> response) {
        String errorMsg;
        List retList;
        boolean hasSuccess;
        if (response == null) {
            return false;
        }
        Object retObj = response.get("ret");
        return retObj instanceof List && !(hasSuccess = (retList = (List)retObj).stream().anyMatch(ret -> ret != null && ret.contains(SUCCESS_FLAG))) && ((errorMsg = retList.toString()).contains(RISK_CONTROL_ERROR) || errorMsg.contains(RATE_LIMIT_ERROR));
    }

    @Override
    public RiskControlService.RiskControlResult handleRiskControl(Long accountId, Map<String, Object> response) {
        if (response == null) {
            return RiskControlService.RiskControlResult.NORMAL;
        }
        if (this.isTokenExpired(response)) {
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c Token\u5931\u6548\uff0c\u9700\u8981\u5237\u65b0Token", (Object)accountId);
            return RiskControlService.RiskControlResult.TOKEN_EXPIRED;
        }
        if (this.detectRiskControl(response)) {
            Object retObj = response.get("ret");
            String errorMsg = retObj != null ? retObj.toString() : "\u672a\u77e5\u9519\u8bef";
            log.error("\u3010\u8d26\u53f7{}\u3011\u274c \u89e6\u53d1\u98ce\u63a7: {}", (Object)accountId, (Object)errorMsg);
            log.error("\u3010\u8d26\u53f7{}\u3011\ud83d\udd34 \u7cfb\u7edf\u76ee\u524d\u65e0\u6cd5\u81ea\u52a8\u89e3\u51b3\uff0c\u8bf7\u8fdb\u5165\u95f2\u9c7c\u7f51\u9875\u7248-\u70b9\u51fb\u6d88\u606f-\u8fc7\u6ed1\u5757-\u590d\u5236\u6700\u65b0\u7684Cookie", (Object)accountId);
            if (errorMsg.contains(RATE_LIMIT_ERROR)) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u89e6\u53d1\u9650\u6d41\uff0c\u5efa\u8bae\u7a0d\u540e\u91cd\u8bd5", (Object)accountId);
                return RiskControlService.RiskControlResult.RATE_LIMITED;
            }
            return RiskControlService.RiskControlResult.RISK_CONTROL_DETECTED;
        }
        return RiskControlService.RiskControlResult.NORMAL;
    }

    @Override
    public boolean isTokenExpired(Map<String, Object> response) {
        List retList;
        String errorMsg;
        Object retObj;
        if (response == null) {
            return false;
        }
        Object codeObj = response.get("code");
        if (codeObj != null) {
            int code = 0;
            if (codeObj instanceof Number) {
                code = ((Number)codeObj).intValue();
            } else if (codeObj instanceof String) {
                try {
                    code = Integer.parseInt((String)codeObj);
                }
                catch (NumberFormatException numberFormatException) {
                    // empty catch block
                }
            }
            if (code == 401) {
                return true;
            }
        }
        return (retObj = response.get("ret")) instanceof List && ((errorMsg = (retList = (List)retObj).toString()).contains(TOKEN_EXPIRED_ERROR) || errorMsg.contains("TOKEN_FAIL") || errorMsg.contains("\u767b\u5f55\u8fc7\u671f"));
    }
}

