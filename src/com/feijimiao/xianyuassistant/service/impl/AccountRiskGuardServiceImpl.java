/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PostConstruct
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuAccountRiskState;
import com.feijimiao.xianyuassistant.entity.XianyuRiskControlLog;
import com.feijimiao.xianyuassistant.enums.RiskLevel;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountRiskStateMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuRiskControlLogMapper;
import com.feijimiao.xianyuassistant.service.AccountRiskGuardService;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.WebSocketService;
import com.feijimiao.xianyuassistant.utils.SensitiveMaskUtils;
import jakarta.annotation.PostConstruct;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class AccountRiskGuardServiceImpl
implements AccountRiskGuardService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountRiskGuardServiceImpl.class);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final long NOTICE_DEBOUNCE_MINUTES = 30L;
    private final ConcurrentHashMap<Long, XianyuAccountRiskState> stateCache = new ConcurrentHashMap();
    private final ConcurrentHashMap<Long, ReentrantLock> accountLocks = new ConcurrentHashMap();
    @Autowired
    private XianyuAccountRiskStateMapper stateMapper;
    @Autowired
    private XianyuRiskControlLogMapper logMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired(required=false)
    private EmailNotifyService emailNotifyService;
    @Autowired(required=false)
    @Lazy
    private WebSocketService webSocketService;

    @PostConstruct
    public void loadPersistedStates() {
        this.stateMapper.selectAllStates().forEach(state -> this.stateCache.put(state.getXianyuAccountId(), (XianyuAccountRiskState)state));
    }

    @Override
    public boolean isOperationAllowed(Long accountId, String operation) {
        if (accountId == null || accountId <= 0L) {
            return false;
        }
        return this.withAccountLock(accountId, state -> {
            RiskLevel level = this.parseLevel(state.getRiskLevel());
            if (level == RiskLevel.RISK_BLOCKED) {
                return false;
            }
            if (level == RiskLevel.COOLDOWN && this.isFuture(state.getCooldownUntil())) {
                return false;
            }
            return !this.isSessionRenewalOperation(operation) || !this.isFuture(state.getSessionCooldownUntil());
        });
    }

    @Override
    public boolean isSessionRenewalCooled(Long accountId) {
        return accountId != null && this.withAccountLock(accountId, state -> this.isFuture(state.getSessionCooldownUntil())) != false;
    }

    @Override
    public void recordSuccess(Long accountId, String operation) {
        this.withAccountLock(accountId, state -> {
            LocalDate today = LocalDate.now();
            this.resetDailyCounterIfNeeded((XianyuAccountRiskState)state, today);
            state.setDailyRequestCount(this.value(state.getDailyRequestCount()) + 1);
            state.setConsecutiveFailCount(0);
            if (this.parseLevel(state.getRiskLevel()) == RiskLevel.COOLDOWN && !this.isFuture(state.getCooldownUntil())) {
                state.setRiskLevel(RiskLevel.NORMAL.name());
                state.setRiskCode(null);
                state.setRiskReason(null);
                state.setCooldownUntil(null);
                this.appendLog(accountId, "cooldown_recovered", operation, null, "\u9650\u6d41\u51b7\u5374\u7ed3\u675f\u540e\u8bf7\u6c42\u6210\u529f");
            }
            this.saveState((XianyuAccountRiskState)state);
            return null;
        });
    }

    @Override
    public void recordFailure(Long accountId, String operation, String riskCode, String reason, String captchaUrl) {
        if (accountId == null || accountId <= 0L) {
            return;
        }
        boolean blocked = this.withAccountLock(accountId, state -> {
            this.resetDailyCounterIfNeeded((XianyuAccountRiskState)state, LocalDate.now());
            state.setDailyRequestCount(this.value(state.getDailyRequestCount()) + 1);
            state.setConsecutiveFailCount(this.value(state.getConsecutiveFailCount()) + 1);
            String safeReason = this.safeReason(reason);
            state.setRiskCode(this.safeText(riskCode, 100));
            state.setRiskReason(safeReason);
            state.setCaptchaUrl(this.safeText(captchaUrl, 1000));
            RiskLevel previousLevel = this.parseLevel(state.getRiskLevel());
            if (previousLevel == RiskLevel.RISK_BLOCKED) {
                state.setRiskLevel(RiskLevel.RISK_BLOCKED.name());
                this.appendLog(accountId, "operation_blocked", operation, riskCode, safeReason);
            } else if (this.isRiskBlock(riskCode, reason)) {
                state.setRiskLevel(RiskLevel.RISK_BLOCKED.name());
                state.setCooldownUntil(null);
                this.appendLog(accountId, "risk_blocked", operation, riskCode, safeReason);
                this.notifyRiskIfDue(accountId, (XianyuAccountRiskState)state, safeReason);
            } else if (this.isRateLimit(riskCode, reason)) {
                state.setRiskLevel(RiskLevel.COOLDOWN.name());
                state.setCooldownUntil(TIME_FORMAT.format(this.nextCooldown(this.value(state.getConsecutiveFailCount()))));
                this.appendLog(accountId, "rate_limited", operation, riskCode, safeReason);
            } else {
                this.appendLog(accountId, "operation_failed", operation, riskCode, safeReason);
                if (previousLevel == RiskLevel.RISK_BLOCKED) {
                    state.setRiskLevel(RiskLevel.RISK_BLOCKED.name());
                }
            }
            this.saveState((XianyuAccountRiskState)state);
            return this.parseLevel(state.getRiskLevel()) == RiskLevel.RISK_BLOCKED;
        });
        if (blocked && this.webSocketService != null) {
            try {
                this.webSocketService.forceStopForRiskControl(accountId, "\u8d26\u53f7\u98ce\u63a7\u72b6\u6001\u8fdb\u5165 RISK_BLOCKED");
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u98ce\u63a7\u7194\u65ad\u505c\u6b62 WebSocket \u5931\u8d25", (Object)accountId, (Object)e);
            }
        }
    }

    @Override
    public void recordSessionExpired(Long accountId, String operation, String reason) {
        if (accountId == null || accountId <= 0L) {
            return;
        }
        this.withAccountLock(accountId, state -> {
            state.setSessionCooldownUntil(TIME_FORMAT.format(LocalDateTime.now().plusMinutes(10L)));
            state.setRiskCode("SESSION_EXPIRED");
            state.setRiskReason(this.safeReason(reason));
            this.appendLog(accountId, "session_expired", operation, "SESSION_EXPIRED", this.safeReason(reason));
            this.saveState((XianyuAccountRiskState)state);
            return null;
        });
        if (this.webSocketService != null) {
            try {
                this.webSocketService.forceStopForRiskControl(accountId, "\u8d26\u53f7\u4f1a\u8bdd\u8fc7\u671f\uff0c\u6682\u505c WebSocket \u8fde\u63a5");
            }
            catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u4f1a\u8bdd\u8fc7\u671f\u540e\u505c\u6b62 WebSocket \u5931\u8d25", (Object)accountId, (Object)e);
            }
        }
    }

    @Override
    public Map<String, Object> getRiskStatus(Long accountId) {
        return this.withAccountLock(accountId, state -> {
            LinkedHashMap<String, Object> status = new LinkedHashMap<String, Object>();
            status.put("accountId", accountId);
            status.put("riskLevel", state.getRiskLevel());
            status.put("riskCode", state.getRiskCode());
            status.put("riskReason", state.getRiskReason());
            status.put("captchaUrl", state.getCaptchaUrl());
            status.put("cooldownUntil", state.getCooldownUntil());
            status.put("sessionCooldownUntil", state.getSessionCooldownUntil());
            status.put("consecutiveFailCount", this.value(state.getConsecutiveFailCount()));
            status.put("dailyRequestCount", this.value(state.getDailyRequestCount()));
            status.put("dailyRequestDate", state.getDailyRequestDate());
            status.put("updatedTime", state.getUpdatedTime());
            return status;
        });
    }

    @Override
    public Map<String, Object> getRiskLogs(Long accountId, int limit) {
        int safeLimit = Math.max(1, Math.min(200, limit));
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("items", this.logMapper.selectRecent(accountId, safeLimit));
        LinkedHashMap<String, Object> todayStats = new LinkedHashMap<String, Object>();
        for (Map<String, Object> row : this.logMapper.selectTodayStats()) {
            todayStats.put(String.valueOf(row.get("eventType")), row.get("count"));
        }
        result.put("todayStats", todayStats);
        return result;
    }

    @Override
    public boolean clearRiskStateManually(Long accountId, String note) {
        if (accountId == null || accountId <= 0L) {
            return false;
        }
        return this.withAccountLock(accountId, state -> {
            state.setRiskLevel(RiskLevel.NORMAL.name());
            state.setRiskCode(null);
            state.setRiskReason(null);
            state.setCaptchaUrl(null);
            state.setCooldownUntil(null);
            state.setSessionCooldownUntil(null);
            state.setConsecutiveFailCount(0);
            this.saveState((XianyuAccountRiskState)state);
            this.appendLog(accountId, "manual_clear", "ADMIN", null, this.safeText(note, 500));
            return true;
        });
    }

    @Override
    public void evictAccountCache(Long accountId) {
        if (accountId == null || accountId <= 0L) {
            return;
        }
        ReentrantLock lock = this.accountLocks.computeIfAbsent(accountId, ignored -> new ReentrantLock());
        lock.lock();
        try {
            this.stateCache.remove(accountId);
            this.accountLocks.remove(accountId, lock);
        }
        finally {
            lock.unlock();
        }
    }

    private XianyuAccountRiskState currentState(Long accountId) {
        if (accountId == null) {
            return this.newState(null);
        }
        return this.stateCache.computeIfAbsent(accountId, id -> {
            XianyuAccountRiskState persisted = (XianyuAccountRiskState)this.stateMapper.selectById((Serializable)id);
            return persisted == null ? this.newState((Long)id) : persisted;
        });
    }

    private void saveState(XianyuAccountRiskState state) {
        state.setUpdatedTime(TIME_FORMAT.format(LocalDateTime.now()));
        this.stateMapper.upsert(state);
        this.stateCache.put(state.getXianyuAccountId(), state);
    }

    private void appendLog(Long accountId, String eventType, String operation, String riskCode, String reason) {
        XianyuRiskControlLog event = new XianyuRiskControlLog();
        event.setXianyuAccountId(accountId);
        event.setEventType(eventType);
        event.setOperation(this.safeText(operation, 100));
        event.setRiskCode(this.safeText(riskCode, 100));
        event.setReason(this.safeText(reason, 500));
        this.logMapper.insertLog(event);
    }

    private void notifyRiskIfDue(Long accountId, XianyuAccountRiskState state, String reason) {
        if (this.emailNotifyService == null) {
            return;
        }
        LocalDateTime lastNotice = this.parseTime(state.getLastNoticeTime());
        if (lastNotice != null && lastNotice.plusMinutes(30L).isAfter(LocalDateTime.now())) {
            return;
        }
        XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
        try {
            this.emailNotifyService.sendCaptchaRequiredEmail(accountId, account == null ? null : account.getAccountNote(), reason);
            state.setLastNoticeTime(TIME_FORMAT.format(LocalDateTime.now()));
        }
        catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u53d1\u9001\u98ce\u63a7\u544a\u8b66\u90ae\u4ef6\u5931\u8d25", (Object)accountId, (Object)e);
        }
    }

    private LocalDateTime nextCooldown(int failures) {
        int index = Math.min(2, Math.max(0, failures - 1));
        long baseMinutes = (new long[]{5L, 15L, 30L})[index];
        double jitter = ThreadLocalRandom.current().nextDouble(0.8, 1.2);
        return LocalDateTime.now().plusSeconds(Math.max(1L, Math.round((double)(baseMinutes * 60L) * jitter)));
    }

    private void resetDailyCounterIfNeeded(XianyuAccountRiskState state, LocalDate today) {
        String todayText = today.toString();
        if (!todayText.equals(state.getDailyRequestDate())) {
            state.setDailyRequestDate(todayText);
            state.setDailyRequestCount(0);
        }
    }

    private boolean isFuture(String dateText) {
        LocalDateTime date = this.parseTime(dateText);
        return date != null && date.isAfter(LocalDateTime.now());
    }

    private LocalDateTime parseTime(String dateText) {
        if (dateText == null || dateText.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateText, TIME_FORMAT);
        }
        catch (Exception ignored) {
            try {
                return LocalDateTime.parse(dateText.replace(' ', 'T'));
            }
            catch (Exception ignoredAgain) {
                return null;
            }
        }
    }

    private boolean isRiskBlock(String riskCode, String reason) {
        String text = String.valueOf(riskCode) + " " + String.valueOf(reason);
        return text.contains("RGV587") || text.contains("CAPTCHA") || text.contains("\u9a8c\u8bc1\u7801") || text.contains("\u6ed1\u5757");
    }

    private boolean isRateLimit(String riskCode, String reason) {
        String text = String.valueOf(riskCode) + " " + String.valueOf(reason);
        return text.contains("RATE_LIMIT") || text.contains("\u88ab\u6324\u7206") || text.contains("429");
    }

    private boolean isSessionRenewalOperation(String operation) {
        return operation != null && (operation.contains("SESSION") || operation.contains("TOKEN_RENEW"));
    }

    private RiskLevel parseLevel(String value) {
        try {
            return value == null ? RiskLevel.NORMAL : RiskLevel.valueOf(value);
        }
        catch (IllegalArgumentException e) {
            return RiskLevel.NORMAL;
        }
    }

    private int value(Integer number) {
        return number == null ? 0 : number;
    }

    private String safeReason(String value) {
        return this.safeText(SensitiveMaskUtils.maskText(value), 500);
    }

    private String safeText(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String clean = SensitiveMaskUtils.maskText(value);
        return clean.length() <= maxLength ? clean : clean.substring(0, maxLength);
    }

    private XianyuAccountRiskState newState(Long accountId) {
        XianyuAccountRiskState state = new XianyuAccountRiskState();
        state.setXianyuAccountId(accountId);
        state.setRiskLevel(RiskLevel.NORMAL.name());
        state.setConsecutiveFailCount(0);
        state.setDailyRequestCount(0);
        state.setDailyRequestDate(LocalDate.now().toString());
        return state;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private <T> T withAccountLock(Long accountId, Function<XianyuAccountRiskState, T> action) {
        ReentrantLock accountLock = this.accountLocks.computeIfAbsent(accountId, ignored -> new ReentrantLock());
        accountLock.lock();
        try {
            T t = action.apply(this.currentState(accountId));
            return t;
        }
        finally {
            accountLock.unlock();
        }
    }
}

