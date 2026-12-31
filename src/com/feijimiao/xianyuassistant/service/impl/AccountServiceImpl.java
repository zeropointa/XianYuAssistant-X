/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.PlatformTransactionManager
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.transaction.support.TransactionTemplate
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.feijimiao.xianyuassistant.config.PlaywrightManager;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuCookie;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import com.feijimiao.xianyuassistant.entity.XianyuKamiConfig;
import com.feijimiao.xianyuassistant.entity.XianyuKamiItem;
import com.feijimiao.xianyuassistant.entity.XianyuKamiUsageRecord;
import com.feijimiao.xianyuassistant.entity.XianyuKeywordReplyContent;
import com.feijimiao.xianyuassistant.entity.XianyuKeywordReplyRule;
import com.feijimiao.xianyuassistant.entity.XianyuRiskControlLog;
import com.feijimiao.xianyuassistant.exception.BusinessException;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountRiskStateMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuChatMessageMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuCookieMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoReplyRecordMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsSkuMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsSkuPropertyMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuHumanInterventionRecordMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiItemMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiUsageRecordMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKeywordReplyContentMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKeywordReplyRuleMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuOperationLogMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuOrderReconciliationMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuRiskControlLogMapper;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.service.WebSocketTokenService;
import com.feijimiao.xianyuassistant.utils.AccountDisplayNameUtils;
import com.feijimiao.xianyuassistant.utils.XianyuDeviceUtils;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AccountServiceImpl
implements AccountService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuCookieMapper cookieMapper;
    @Autowired
    private XianyuChatMessageMapper chatMessageMapper;
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired
    private EmailNotifyService emailNotifyService;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private XianyuGoodsAutoReplyRecordMapper autoReplyRecordMapper;
    @Autowired
    private XianyuOperationLogMapper operationLogMapper;
    @Autowired
    @Lazy
    private AccountRiskGuardService riskGuardService;
    @Autowired
    @Lazy
    private WebSocketTokenService webSocketTokenService;
    @Autowired
    private AccountDisplayNameUtils accountDisplayNameUtils;
    @Autowired
    private XianyuKamiConfigMapper kamiConfigMapper;
    @Autowired
    private XianyuKamiItemMapper kamiItemMapper;
    @Autowired
    private XianyuKamiUsageRecordMapper kamiUsageRecordMapper;
    @Autowired
    private XianyuKeywordReplyRuleMapper keywordReplyRuleMapper;
    @Autowired
    private XianyuKeywordReplyContentMapper keywordReplyContentMapper;
    @Autowired
    private XianyuGoodsSkuMapper goodsSkuMapper;
    @Autowired
    private XianyuGoodsSkuPropertyMapper goodsSkuPropertyMapper;
    @Autowired
    private XianyuHumanInterventionRecordMapper humanInterventionRecordMapper;
    @Autowired
    private XianyuRiskControlLogMapper riskControlLogMapper;
    @Autowired
    private XianyuAccountRiskStateMapper accountRiskStateMapper;
    @Autowired
    private XianyuOrderReconciliationMapper orderReconciliationMapper;
    @Autowired
    @Lazy
    private WebSocketService webSocketService;
    @Autowired
    private PlaywrightManager playwrightManager;
    @Autowired
    private PlatformTransactionManager transactionManager;
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String getCurrentTimeString() {
        return LocalDateTime.now().format(DATETIME_FORMATTER);
    }

    private String getFutureTimeString(int days) {
        return LocalDateTime.now().plusDays(days).format(DATETIME_FORMATTER);
    }

    private Map<String, String> parseCookieText(String cookieText) {
        HashMap<String, String> values = new HashMap<String, String>();
        if (cookieText == null || cookieText.isBlank()) {
            return values;
        }
        for (String part : cookieText.split(";\\s*")) {
            int separator = part.indexOf(61);
            if (separator <= 0) continue;
            values.put(part.substring(0, separator).trim(), part.substring(separator + 1).trim());
        }
        return values;
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public Long saveAccountAndCookie(String accountNote, String unb, String cookieText) {
        return this.saveAccountAndCookie(accountNote, unb, cookieText, null);
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public Long saveAccountAndCookie(String accountNote, String unb, String cookieText, String mH5Tk) {
        try {
            Long accountId;
            XianyuAccount existingAccount;
            if (cookieText == null || cookieText.isBlank()) {
                throw new BusinessException("Cookie\u4e0d\u80fd\u4e3a\u7a7a");
            }
            Map<String, String> parsedCookies = this.parseCookieText(cookieText);
            String cookieUnb = parsedCookies.get("unb");
            if (unb == null || unb.isBlank()) {
                unb = cookieUnb;
            }
            if (unb == null || unb.isBlank()) {
                throw new BusinessException("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6UNB");
            }
            if (cookieUnb != null && !cookieUnb.isBlank() && !unb.equals(cookieUnb)) {
                throw new BusinessException("UNB\u4e0eCookie\u4e0d\u4e00\u81f4");
            }
            if (accountNote != null && accountNote.length() > 100) {
                throw new BusinessException("\u8d26\u53f7\u5907\u6ce8\u4e0d\u80fd\u8d85\u8fc7100\u4e2a\u5b57\u7b26");
            }
            if (mH5Tk == null || mH5Tk.isBlank()) {
                mH5Tk = parsedCookies.get("_m_h5_tk");
            }
            LambdaQueryWrapper accountQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)accountQuery.eq(XianyuAccount::getUnb, (Object)unb)).last("LIMIT 2");
            List matchingAccounts = this.accountMapper.selectList((Wrapper)accountQuery);
            if (matchingAccounts.size() > 1) {
                log.warn("\u53d1\u73b0\u91cd\u590dUNB\u8d26\u53f7\u8bb0\u5f55\uff0c\u62d2\u7edd\u81ea\u52a8\u9009\u62e9\u6216\u8986\u76d6: \u547d\u4e2d\u6570\u91cf\u81f3\u5c11\u4e3a2");
                throw new BusinessException("\u53d1\u73b0\u91cd\u590dUNB\u8d26\u53f7\u8bb0\u5f55\uff0c\u8bf7\u5148\u4eba\u5de5\u6838\u67e5\u540e\u518d\u66f4\u65b0Cookie");
            }
            XianyuAccount xianyuAccount = existingAccount = matchingAccounts.isEmpty() ? null : (XianyuAccount)matchingAccounts.get(0);
            if (existingAccount != null) {
                accountId = existingAccount.getId();
                String generatedNote = "\u8d26\u53f7_" + unb.substring(0, Math.min(8, unb.length()));
                if (existingAccount.getAccountNote() == null || existingAccount.getAccountNote().isBlank() || accountNote != null && !accountNote.isBlank() && !accountNote.equals(generatedNote)) {
                    existingAccount.setAccountNote(accountNote);
                }
                existingAccount.setStatus(1);
                existingAccount.setUpdatedTime(this.getCurrentTimeString());
                this.accountMapper.updateById(existingAccount);
                accountNote = existingAccount.getAccountNote();
            } else {
                XianyuAccount account = new XianyuAccount();
                account.setAccountNote(accountNote);
                account.setUnb(unb);
                account.setStatus(1);
                account.setCreatedTime(this.getCurrentTimeString());
                account.setUpdatedTime(this.getCurrentTimeString());
                this.accountMapper.insert(account);
                accountId = account.getId();
                log.info("\u521b\u5efa\u65b0\u8d26\u53f7\u6210\u529f: accountId={}", (Object)accountId);
                accountNote = account.getAccountNote();
            }
            this.accountDisplayNameUtils.updateCache(accountId, accountNote);
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie existingCookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (existingCookie != null) {
                this.cookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getId, (Object)existingCookie.getId())).set(XianyuCookie::getCookieText, (Object)cookieText)).set(XianyuCookie::getMH5Tk, (Object)mH5Tk)).set(XianyuCookie::getCookieStatus, (Object)1)).set(XianyuCookie::getWebsocketToken, null)).set(XianyuCookie::getTokenExpireTime, (Object)0L)).set(XianyuCookie::getExpireTime, (Object)this.getFutureTimeString(30))).set(XianyuCookie::getUpdatedTime, (Object)this.getCurrentTimeString()));
                log.info("\u66f4\u65b0Cookie\u6210\u529f: cookieId={}, m_h5_tk={}", (Object)existingCookie.getId(), (Object)(mH5Tk != null ? "\u5df2\u4fdd\u5b58" : "\u672a\u63d0\u4f9b"));
            } else {
                XianyuCookie cookie = new XianyuCookie();
                cookie.setXianyuAccountId(accountId);
                cookie.setCookieText(cookieText);
                cookie.setMH5Tk(mH5Tk);
                cookie.setCookieStatus(1);
                cookie.setWebsocketToken(null);
                cookie.setTokenExpireTime(0L);
                cookie.setExpireTime(this.getFutureTimeString(30));
                cookie.setCreatedTime(this.getCurrentTimeString());
                cookie.setUpdatedTime(this.getCurrentTimeString());
                this.cookieMapper.insert(cookie);
                log.info("\u521b\u5efa\u65b0Cookie\u6210\u529f: cookieId={}, m_h5_tk={}", (Object)cookie.getId(), (Object)(mH5Tk != null ? "\u5df2\u4fdd\u5b58" : "\u672a\u63d0\u4f9b"));
            }
            this.webSocketTokenService.clearCaptchaWait(accountId);
            if (mH5Tk != null && !mH5Tk.isBlank()) {
                this.riskGuardService.clearRiskStateManually(accountId, "\u66f4\u65b0\u6709\u6548Cookie");
            }
            log.info("\u4fdd\u5b58\u8d26\u53f7\u548cCookie\u5b8c\u6210: accountId={}", (Object)accountId);
            return accountId;
        }
        catch (BusinessException e) {
            throw e;
        }
        catch (Exception e) {
            log.error("\u4fdd\u5b58\u8d26\u53f7\u548cCookie\u5931\u8d25", (Throwable)e);
            throw new BusinessException("\u4fdd\u5b58\u8d26\u53f7\u548cCookie\u5931\u8d25", e);
        }
    }

    @Override
    public String getCookieByAccountId(Long accountId) {
        try {
            log.info("\u6839\u636e\u8d26\u53f7ID\u83b7\u53d6Cookie: accountId={}", (Object)accountId);
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).eq(XianyuCookie::getCookieStatus, (Object)1)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie == null) {
                log.warn("\u672a\u627e\u5230\u6709\u6548Cookie: accountId={}", (Object)accountId);
                return null;
            }
            log.info("\u83b7\u53d6Cookie\u6210\u529f: accountId={}", (Object)accountId);
            return cookie.getCookieText();
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6Cookie\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return null;
        }
    }

    @Override
    public String getCookieByUnb(String unb) {
        try {
            LambdaQueryWrapper accountQuery = new LambdaQueryWrapper();
            accountQuery.eq(XianyuAccount::getUnb, (Object)unb);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectOne((Wrapper)accountQuery);
            if (account == null) {
                log.warn("\u672a\u627e\u5230\u8d26\u53f7: unb={}", (Object)unb);
                return null;
            }
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)account.getId())).eq(XianyuCookie::getCookieStatus, (Object)1)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie == null) {
                log.warn("\u672a\u627e\u5230\u6709\u6548Cookie: accountId={}", (Object)account.getId());
                return null;
            }
            log.info("\u83b7\u53d6Cookie\u6210\u529f: unb={}, accountId={}", (Object)unb, (Object)account.getId());
            return cookie.getCookieText();
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6Cookie\u5931\u8d25: unb={}", (Object)unb, (Object)e);
            return null;
        }
    }

    @Override
    public String getCookieByAccountNote(String accountNote) {
        try {
            LambdaQueryWrapper accountQuery = new LambdaQueryWrapper();
            accountQuery.eq(XianyuAccount::getAccountNote, (Object)accountNote);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectOne((Wrapper)accountQuery);
            if (account == null) {
                log.warn("\u672a\u627e\u5230\u8d26\u53f7: accountNote={}", (Object)accountNote);
                return null;
            }
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)account.getId())).eq(XianyuCookie::getCookieStatus, (Object)1)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie == null) {
                log.warn("\u672a\u627e\u5230\u6709\u6548Cookie: accountId={}", (Object)account.getId());
                return null;
            }
            log.info("\u83b7\u53d6Cookie\u6210\u529f: accountNote={}, accountId={}", (Object)accountNote, (Object)account.getId());
            return cookie.getCookieText();
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6Cookie\u5931\u8d25: accountNote={}", (Object)accountNote, (Object)e);
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateCookie(Long accountId, String cookieText) {
        try {
            log.info("\u66f4\u65b0Cookie: accountId={}", (Object)accountId);
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)accountId);
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie != null) {
                cookie.setCookieText(cookieText);
                cookie.setCookieStatus(1);
                cookie.setExpireTime(this.getFutureTimeString(30));
                cookie.setUpdatedTime(this.getCurrentTimeString());
                this.cookieMapper.updateById(cookie);
            } else {
                cookie = new XianyuCookie();
                cookie.setXianyuAccountId(accountId);
                cookie.setCookieText(cookieText);
                cookie.setCookieStatus(1);
                cookie.setExpireTime(this.getFutureTimeString(30));
                cookie.setCreatedTime(this.getCurrentTimeString());
                cookie.setUpdatedTime(this.getCurrentTimeString());
                this.cookieMapper.insert(cookie);
            }
            log.info("\u66f4\u65b0Cookie\u6210\u529f: accountId={}", (Object)accountId);
            return true;
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0Cookie\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return false;
        }
    }

    @Override
    public String getMh5tkByAccountId(Long accountId) {
        try {
            log.info("\u6839\u636e\u8d26\u53f7ID\u83b7\u53d6m_h5_tk: accountId={}", (Object)accountId);
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).eq(XianyuCookie::getCookieStatus, (Object)1)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie == null) {
                log.warn("\u672a\u627e\u5230Cookie\u8bb0\u5f55: accountId={}", (Object)accountId);
                return null;
            }
            String mH5Tk = cookie.getMH5Tk();
            if (mH5Tk != null && !mH5Tk.isEmpty()) {
                log.info("\u83b7\u53d6m_h5_tk\u6210\u529f: accountId={}", (Object)accountId);
            } else {
                log.warn("m_h5_tk\u4e3a\u7a7a: accountId={}", (Object)accountId);
            }
            return mH5Tk;
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6m_h5_tk\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return null;
        }
    }

    @Override
    public Long getAccountIdByAccountNote(String accountNote) {
        try {
            log.info("\u6839\u636e\u8d26\u53f7\u5907\u6ce8\u83b7\u53d6\u8d26\u53f7ID: accountNote={}", (Object)accountNote);
            LambdaQueryWrapper accountQuery = new LambdaQueryWrapper();
            accountQuery.eq(XianyuAccount::getAccountNote, (Object)accountNote);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectOne((Wrapper)accountQuery);
            if (account == null) {
                log.warn("\u672a\u627e\u5230\u8d26\u53f7: accountNote={}", (Object)accountNote);
                return null;
            }
            log.info("\u83b7\u53d6\u8d26\u53f7ID\u6210\u529f: accountNote={}, accountId={}", (Object)accountNote, (Object)account.getId());
            return account.getId();
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8d26\u53f7ID\u5931\u8d25: accountNote={}", (Object)accountNote, (Object)e);
            return null;
        }
    }

    @Override
    public Long getAccountIdByUnb(String unb) {
        try {
            log.info("\u6839\u636eUNB\u83b7\u53d6\u8d26\u53f7ID: unb={}", (Object)unb);
            LambdaQueryWrapper accountQuery = new LambdaQueryWrapper();
            accountQuery.eq(XianyuAccount::getUnb, (Object)unb);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectOne((Wrapper)accountQuery);
            if (account == null) {
                log.warn("\u672a\u627e\u5230\u8d26\u53f7: unb={}", (Object)unb);
                return null;
            }
            log.info("\u83b7\u53d6\u8d26\u53f7ID\u6210\u529f: unb={}, accountId={}", (Object)unb, (Object)account.getId());
            return account.getId();
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8d26\u53f7ID\u5931\u8d25: unb={}", (Object)unb, (Object)e);
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateCookieStatus(Long accountId, Integer cookieStatus) {
        return this.updateCookieStatus(accountId, cookieStatus, false);
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateCookieStatus(Long accountId, Integer cookieStatus, boolean sendNotify) {
        try {
            log.info("\u66f4\u65b0Cookie\u72b6\u6001: accountId={}, cookieStatus={}, sendNotify={}", new Object[]{accountId, cookieStatus, sendNotify});
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)accountId);
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie == null) {
                log.warn("\u672a\u627e\u5230Cookie\u8bb0\u5f55: accountId={}", (Object)accountId);
                return false;
            }
            Integer oldStatus = cookie.getCookieStatus();
            cookie.setCookieStatus(cookieStatus);
            cookie.setUpdatedTime(this.getCurrentTimeString());
            this.cookieMapper.updateById(cookie);
            log.info("\u66f4\u65b0Cookie\u72b6\u6001\u6210\u529f: accountId={}, cookieStatus={}", (Object)accountId, (Object)cookieStatus);
            if (sendNotify && Objects.equals(cookieStatus, 2) && !Objects.equals(oldStatus, 2)) {
                try {
                    XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
                    String accountNote = account != null ? account.getAccountNote() : null;
                    log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u5df2\u786e\u8ba4\u65e0\u6cd5\u81ea\u52a8\u7eed\u671f\uff0c\u89e6\u53d1Cookie\u8fc7\u671f\u901a\u77e5\u6d41\u7a0b", (Object)accountId);
                    this.emailNotifyService.sendCookieExpireNotifyEmail(accountId, accountNote);
                }
                catch (Exception e) {
                    log.error("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001Cookie\u8fc7\u671f\u90ae\u4ef6\u901a\u77e5\u5931\u8d25", (Object)accountId, (Object)e);
                }
            } else if (Objects.equals(cookieStatus, 2) && !Objects.equals(oldStatus, 2)) {
                log.info("\u3010\u8d26\u53f7{}\u3011Cookie\u88ab\u6807\u8bb0\u4e3a\u8fc7\u671f\uff0c\u4f46\u672a\u6307\u5b9a\u53d1\u9001\u901a\u77e5\uff08\u53ef\u80fd\u7cfb\u7edf\u5c06\u5c1d\u8bd5\u81ea\u52a8\u7eed\u671f\uff09", (Object)accountId);
            }
            return true;
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0Cookie\u72b6\u6001\u5931\u8d25: accountId={}, cookieStatus={}", new Object[]{accountId, cookieStatus, e});
            return false;
        }
    }

    @Override
    public boolean deleteAccountAndRelatedData(Long accountId) {
        if (accountId == null || accountId <= 0L) {
            throw new BusinessException("\u8d26\u53f7ID\u65e0\u6548");
        }
        if (!this.webSocketService.beginStopping(accountId)) {
            throw new BusinessException("\u8d26\u53f7\u6b63\u5728\u5220\u9664\u4e2d\uff0c\u8bf7\u7a0d\u5019");
        }
        try {
            this.webSocketService.stopWebSocket(accountId);
            this.webSocketTokenService.clearCaptchaWait(accountId);
            TransactionTemplate transaction = new TransactionTemplate(this.transactionManager);
            transaction.setPropagationBehavior(3);
            Integer deletedAccountCount = (Integer)transaction.execute(status -> {
                LambdaQueryWrapper kamiConfigQuery = new LambdaQueryWrapper();
                kamiConfigQuery.eq(XianyuKamiConfig::getXianyuAccountId, (Object)accountId);
                List kamiConfigs = this.kamiConfigMapper.selectList((Wrapper)kamiConfigQuery);
                List<Long> kamiConfigIds = kamiConfigs.stream().map(XianyuKamiConfig::getId).filter(Objects::nonNull).toList();
                this.kamiUsageRecordMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuKamiUsageRecord::getXianyuAccountId, (Object)accountId));
                if (!kamiConfigIds.isEmpty()) {
                    this.kamiItemMapper.delete((Wrapper)new LambdaQueryWrapper().in(XianyuKamiItem::getKamiConfigId, kamiConfigIds));
                }
                this.kamiConfigMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuKamiConfig::getXianyuAccountId, (Object)accountId));
                LambdaQueryWrapper keywordRuleQuery = new LambdaQueryWrapper();
                keywordRuleQuery.eq(XianyuKeywordReplyRule::getXianyuAccountId, (Object)accountId);
                List<Long> keywordRuleIds = this.keywordReplyRuleMapper.selectList((Wrapper)keywordRuleQuery).stream().map(XianyuKeywordReplyRule::getId).filter(Objects::nonNull).toList();
                if (!keywordRuleIds.isEmpty()) {
                    this.keywordReplyContentMapper.delete((Wrapper)new LambdaQueryWrapper().in(XianyuKeywordReplyContent::getRuleId, keywordRuleIds));
                }
                this.keywordReplyRuleMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuKeywordReplyRule::getXianyuAccountId, (Object)accountId));
                this.goodsSkuPropertyMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuGoodsSkuProperty::getXianyuAccountId, (Object)accountId));
                this.goodsSkuMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuGoodsSku::getXianyuAccountId, (Object)accountId));
                this.humanInterventionRecordMapper.deleteByAccountId(accountId);
                this.orderReconciliationMapper.deleteByAccountId(accountId);
                this.riskControlLogMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuRiskControlLog::getXianyuAccountId, (Object)accountId));
                this.accountRiskStateMapper.deleteById(accountId);
                this.chatMessageMapper.deleteByAccountId(accountId);
                this.autoReplyRecordMapper.deleteByAccountId(accountId);
                this.orderMapper.deleteByAccountId(accountId);
                this.autoDeliveryConfigMapper.deleteByAccountId(accountId);
                this.goodsConfigMapper.deleteByAccountId(accountId);
                this.goodsInfoMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuGoodsInfo::getXianyuAccountId, (Object)accountId));
                this.operationLogMapper.deleteByAccountId(accountId);
                this.cookieMapper.delete((Wrapper)new LambdaQueryWrapper().eq(XianyuCookie::getXianyuAccountId, (Object)accountId));
                return this.accountMapper.deleteById(accountId);
            });
            if (deletedAccountCount == null || deletedAccountCount == 0) {
                boolean bl = false;
                return bl;
            }
            try {
                this.accountDisplayNameUtils.clearCache(accountId);
            }
            catch (Exception cleanupError) {
                log.error("\u8d26\u53f7\u5df2\u5220\u9664\uff0c\u4f46\u6e05\u7406\u663e\u793a\u540d\u79f0\u7f13\u5b58\u5931\u8d25: accountId={}", (Object)accountId, (Object)cleanupError);
            }
            try {
                this.riskGuardService.evictAccountCache(accountId);
            }
            catch (Exception cleanupError) {
                log.error("\u8d26\u53f7\u5df2\u5220\u9664\uff0c\u4f46\u6e05\u7406\u98ce\u63a7\u7f13\u5b58\u5931\u8d25: accountId={}", (Object)accountId, (Object)cleanupError);
            }
            try {
                this.playwrightManager.deleteAccountProfileDirectory(accountId);
            }
            catch (Exception cleanupError) {
                log.error("\u8d26\u53f7\u5df2\u5220\u9664\uff0c\u4f46\u6e05\u7406\u6d4f\u89c8\u5668Profile\u5931\u8d25: accountId={}", (Object)accountId, (Object)cleanupError);
            }
            log.info("\u8d26\u53f7\u53ca\u5176\u5168\u90e8\u5173\u8054\u6570\u636e\u5220\u9664\u6210\u529f: accountId={}", (Object)accountId);
            boolean bl = true;
            return bl;
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u8d26\u53f7\u53ca\u5176\u5173\u8054\u6570\u636e\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            if (e instanceof BusinessException) {
                BusinessException businessException = (BusinessException)e;
                throw businessException;
            }
            throw new BusinessException("\u5220\u9664\u8d26\u53f7\u5931\u8d25", e);
        }
        finally {
            this.webSocketService.endStopping(accountId);
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateAccountCookie(Long accountId, String unb, String cookieText) {
        try {
            if (accountId == null || accountId <= 0L) {
                throw new BusinessException("\u8d26\u53f7ID\u65e0\u6548");
            }
            if (cookieText == null || cookieText.isBlank()) {
                throw new BusinessException("Cookie\u4e0d\u80fd\u4e3a\u7a7a");
            }
            Map<String, String> parsedCookies = this.parseCookieText(cookieText);
            String cookieUnb = parsedCookies.get("unb");
            if (unb == null || unb.isBlank() || cookieUnb == null || cookieUnb.isBlank()) {
                throw new BusinessException("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6UNB");
            }
            if (!unb.equals(cookieUnb)) {
                throw new BusinessException("UNB\u4e0eCookie\u4e0d\u4e00\u81f4");
            }
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account == null) {
                throw new BusinessException("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            if (account.getUnb() != null && !account.getUnb().isBlank() && !account.getUnb().equals(unb)) {
                throw new BusinessException("Cookie\u5bf9\u5e94\u7684\u95f2\u9c7c\u8d26\u53f7(UNB)\u4e0e\u5f53\u524d\u8d26\u53f7\u4e0d\u4e00\u81f4\uff0c\u7981\u6b62\u8986\u76d6\uff0c\u8bf7\u91cd\u65b0\u9009\u62e9\u6b63\u786e\u8d26\u53f7");
            }
            LambdaQueryWrapper ownerQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)ownerQuery.eq(XianyuAccount::getUnb, (Object)unb)).ne(XianyuAccount::getId, (Object)accountId)).last("LIMIT 1");
            XianyuAccount otherOwner = (XianyuAccount)this.accountMapper.selectOne((Wrapper)ownerQuery);
            if (otherOwner != null) {
                throw new BusinessException("\u8be5\u95f2\u9c7c\u8d26\u53f7\u5df2\u5b58\u5728\uff0c\u8bf7\u52ff\u91cd\u590d\u7ed1\u5b9a");
            }
            account.setUnb(unb);
            account.setUpdatedTime(this.getCurrentTimeString());
            this.accountMapper.updateById(account);
            String mH5Tk = parsedCookies.get("_m_h5_tk");
            LambdaQueryWrapper cookieQuery = new LambdaQueryWrapper();
            ((LambdaQueryWrapper)((LambdaQueryWrapper)cookieQuery.eq(XianyuCookie::getXianyuAccountId, (Object)accountId)).orderByDesc(XianyuCookie::getCreatedTime)).last("LIMIT 1");
            XianyuCookie cookie = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)cookieQuery);
            if (cookie != null) {
                this.cookieMapper.update(null, (Wrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)((LambdaUpdateWrapper)new LambdaUpdateWrapper().eq(XianyuCookie::getId, (Object)cookie.getId())).set(XianyuCookie::getCookieText, (Object)cookieText)).set(XianyuCookie::getMH5Tk, (Object)mH5Tk)).set(XianyuCookie::getCookieStatus, (Object)1)).set(XianyuCookie::getWebsocketToken, null)).set(XianyuCookie::getTokenExpireTime, (Object)0L)).set(XianyuCookie::getExpireTime, (Object)this.getFutureTimeString(30))).set(XianyuCookie::getUpdatedTime, (Object)this.getCurrentTimeString()));
                log.info("\u66f4\u65b0Cookie\u6210\u529f: accountId={}", (Object)accountId);
            } else {
                cookie = new XianyuCookie();
                cookie.setXianyuAccountId(accountId);
                cookie.setCookieText(cookieText);
                cookie.setMH5Tk(mH5Tk);
                cookie.setCookieStatus(1);
                cookie.setWebsocketToken(null);
                cookie.setTokenExpireTime(0L);
                cookie.setExpireTime(this.getFutureTimeString(30));
                cookie.setCreatedTime(this.getCurrentTimeString());
                cookie.setUpdatedTime(this.getCurrentTimeString());
                this.cookieMapper.insert(cookie);
                log.info("\u521b\u5efaCookie\u6210\u529f: accountId={}", (Object)accountId);
            }
            if (account.getStatus() != null && account.getStatus() == -2) {
                account.setStatus(1);
                account.setUpdatedTime(this.getCurrentTimeString());
                this.accountMapper.updateById(account);
            }
            this.webSocketTokenService.clearCaptchaWait(accountId);
            if (mH5Tk != null && !mH5Tk.isBlank()) {
                this.riskGuardService.clearRiskStateManually(accountId, "\u7ba1\u7406\u5458\u624b\u52a8\u66f4\u65b0\u6709\u6548Cookie");
            }
            return true;
        }
        catch (BusinessException e) {
            throw e;
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u8d26\u53f7Cookie\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            throw new BusinessException("\u66f4\u65b0\u8d26\u53f7Cookie\u5931\u8d25", e);
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateAccountAutoConnect(Long accountId, Integer autoConnect) {
        if (accountId == null || accountId <= 0L) {
            throw new BusinessException("\u8d26\u53f7ID\u65e0\u6548");
        }
        if (autoConnect == null || autoConnect != 0 && autoConnect != 1) {
            throw new BusinessException("autoConnect\u53ea\u80fd\u4e3a0\u62161");
        }
        XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
        if (account == null) {
            throw new BusinessException("\u8d26\u53f7\u4e0d\u5b58\u5728");
        }
        account.setAutoConnect(autoConnect);
        account.setUpdatedTime(this.getCurrentTimeString());
        return this.accountMapper.updateById(account) > 0;
    }

    @Override
    public String getOrGenerateDeviceId(Long accountId, String unb) {
        try {
            log.info("\u83b7\u53d6\u6216\u751f\u6210\u8bbe\u5907ID: accountId={}, unb={}", (Object)accountId, (Object)unb);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account == null) {
                log.warn("\u8d26\u53f7\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return null;
            }
            String existingDeviceId = account.getDeviceId();
            if (existingDeviceId != null && !existingDeviceId.isEmpty()) {
                log.info("\u4f7f\u7528\u5df2\u6709\u8bbe\u5907ID: accountId={}, deviceId={}", (Object)accountId, (Object)existingDeviceId);
                return existingDeviceId;
            }
            String newDeviceId = XianyuDeviceUtils.generateDeviceId(unb);
            log.info("\u751f\u6210\u65b0\u8bbe\u5907ID: accountId={}, unb={}, deviceId={}", new Object[]{accountId, unb, newDeviceId});
            account.setDeviceId(newDeviceId);
            account.setUpdatedTime(this.getCurrentTimeString());
            this.accountMapper.updateById(account);
            log.info("\u8bbe\u5907ID\u5df2\u4fdd\u5b58\u5230\u6570\u636e\u5e93: accountId={}, deviceId={}", (Object)accountId, (Object)newDeviceId);
            return newDeviceId;
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u6216\u751f\u6210\u8bbe\u5907ID\u5931\u8d25: accountId={}, unb={}", new Object[]{accountId, unb, e});
            return null;
        }
    }

    @Override
    public boolean updateDeviceId(Long accountId, String deviceId) {
        try {
            log.info("\u66f4\u65b0\u8bbe\u5907ID: accountId={}, deviceId={}", (Object)accountId, (Object)deviceId);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account == null) {
                log.warn("\u8d26\u53f7\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return false;
            }
            account.setDeviceId(deviceId);
            account.setUpdatedTime(this.getCurrentTimeString());
            this.accountMapper.updateById(account);
            log.info("\u8bbe\u5907ID\u66f4\u65b0\u6210\u529f: accountId={}, deviceId={}", (Object)accountId, (Object)deviceId);
            return true;
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u8bbe\u5907ID\u5931\u8d25: accountId={}, deviceId={}", new Object[]{accountId, deviceId, e});
            return false;
        }
    }

    @Override
    public String getXianyuUserId(Long accountId) {
        try {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
            if (account == null) {
                log.warn("\u8d26\u53f7\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
                return null;
            }
            String unb = account.getUnb();
            log.debug("\u83b7\u53d6\u95f2\u9c7c\u7528\u6237ID: accountId={}, unb={}", (Object)accountId, (Object)unb);
            return unb;
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u95f2\u9c7c\u7528\u6237ID\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return null;
        }
    }
}

