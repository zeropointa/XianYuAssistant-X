package com.feijimiao.xianyuassistant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuSysSetting;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuOperationLogMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuSysSettingMapper;
import com.feijimiao.xianyuassistant.utils.XianyuApiCallUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 提醒买家确认收货。
 *
 * 接口：com.taobao.idle.trade.consign.remind，参数 {orderId}
 * 说明：闲鱼限制同一订单每天只能提醒一次，重复提醒返回「今天已提醒过，请勿重复提醒」。
 */
@Service
public class RemindReceiptService {
    private static final Logger log = LoggerFactory.getLogger(RemindReceiptService.class);

    private static final String API_REMIND_RECEIPT = "com.taobao.idle.trade.consign.remind";

    /** 开关：发货后是否自动提醒买家确认收货。 */
    private static final String KEY_ENABLED = "auto_remind_receipt";
    /** 发货后延迟多少分钟再去提醒（默认 30 分钟，给买家一点收货时间）。 */
    private static final String KEY_DELAY_MINUTES = "auto_remind_receipt_delay_minutes";
    /** 一键好评的默认文案（前端输入框回填用）。 */
    private static final String KEY_RATE_FEEDBACK = "auto_rate_feedback";
    /** 开关：收到闲鱼「快给ta一个评价吧～ / 我完成了评价」卡片时立刻自动好评。 */
    private static final String KEY_AUTO_RATE_ON_CARD = "auto_rate_on_card";

    /** 待提醒队列：setting_key = remind_pending_<orderId>，值 = accountId|dueEpochMillis|tries */
    private static final String PENDING_PREFIX = "remind_pending_";
    /** 已处理留痕：setting_key = remind_done_<orderId>，值 = 时间 + 结果 */
    private static final String DONE_PREFIX = "remind_done_";
    /** 好评探测留痕：setting_key = rate_checked_<orderId>，值 = 时间 + 结果（同一单只深挖一次） */
    private static final String RATE_CHECKED_PREFIX = "rate_checked_";

    private static final String RET_ALREADY_REMINDED = "已提醒过";
    private static final String RET_NO_NEED_REMIND = "无需提醒";
    private static final int MAX_TRIES = 3;
    private static final long RETRY_GAP_MS = 600000L;
    private static final long CLEANUP_RETENTION_DAYS = 90L;
    private static final long OPLOG_RETENTION_DAYS = 30L;
    private static final String ORDER_STATUS_SHIPPED = "已发货";
    private static final int DEFAULT_DELAY_MINUTES = 30;

    @Autowired
    private XianyuApiCallUtils apiCallUtils;
    @Autowired
    private AccountService accountService;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuSysSettingMapper sysSettingMapper;
    @Autowired(required = false)
    private XianyuOperationLogMapper operationLogMapper;
    @Autowired
    private TradeSyncService tradeSyncService;

    private volatile boolean processing = false;

    /* ------------------------------------------------------------------ */
    /* 配置读写                                                             */
    /* ------------------------------------------------------------------ */

    public Map<String, Object> getSettings() {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("autoRemindReceipt", Boolean.valueOf("1".equals(this.getSetting(KEY_ENABLED, "0"))));
        out.put("remindDelayMinutes", Integer.valueOf(this.getIntSetting(KEY_DELAY_MINUTES, DEFAULT_DELAY_MINUTES)));
        out.put("rateFeedback", this.getSetting(KEY_RATE_FEEDBACK, ""));
        out.put("autoRateOnCard", Boolean.valueOf("1".equals(this.getSetting(KEY_AUTO_RATE_ON_CARD, "1"))));
        return out;
    }

    public Map<String, Object> saveSettings(Boolean autoRemindReceipt, Integer remindDelayMinutes, String rateFeedback) {
        return this.saveSettings(autoRemindReceipt, remindDelayMinutes, rateFeedback, null);
    }

    public Map<String, Object> saveSettings(Boolean autoRemindReceipt, Integer remindDelayMinutes, String rateFeedback,
                                            Boolean autoRateOnCard) {
        if (autoRemindReceipt != null) {
            this.putSetting(KEY_ENABLED, autoRemindReceipt.booleanValue() ? "1" : "0", "发货后自动提醒买家确认收货");
            log.info("自动提醒收货开关 -> {}", autoRemindReceipt.booleanValue() ? "开启" : "关闭");
        }
        if (remindDelayMinutes != null) {
            int minutes = Math.max(0, Math.min(1440, remindDelayMinutes.intValue()));
            this.putSetting(KEY_DELAY_MINUTES, String.valueOf(minutes), "发货后延迟多少分钟提醒收货");
        }
        if (rateFeedback != null) {
            this.putSetting(KEY_RATE_FEEDBACK, rateFeedback, "一键好评默认文案");
        }
        if (autoRateOnCard != null) {
            this.putSetting(KEY_AUTO_RATE_ON_CARD, autoRateOnCard.booleanValue() ? "1" : "0", "收到评价提醒卡片时自动好评");
            log.info("评价卡片自动好评开关 -> {}", autoRateOnCard.booleanValue() ? "开启" : "关闭");
        }
        return this.getSettings();
    }

    /** 收到「快给ta一个评价吧～」这类卡片时是否自动好评。 */
    public boolean isAutoRateOnCardEnabled() {
        return "1".equals(this.getSetting(KEY_AUTO_RATE_ON_CARD, "1"));
    }

    /** 该订单是否已经做过「好评兜底探测」（成功/已评价过/硬失败都算，避免重复打接口）。 */
    public boolean isRateChecked(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return false;
        }
        return !this.getSetting(RATE_CHECKED_PREFIX + orderId.trim(), "").isEmpty();
    }

    public void markRateChecked(String orderId, String result) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return;
        }
        this.putSetting(RATE_CHECKED_PREFIX + orderId.trim(),
                java.time.LocalDateTime.now() + " " + (result == null ? "" : result),
                "好评兜底探测留痕");
    }

    public String getRateFeedback() {
        return this.getSetting(KEY_RATE_FEEDBACK, "");
    }

    public boolean isAutoRemindEnabled() {
        return "1".equals(this.getSetting(KEY_ENABLED, "0"));
    }

    public int getDelayMinutes() {
        return this.getIntSetting(KEY_DELAY_MINUTES, DEFAULT_DELAY_MINUTES);
    }

    /* ------------------------------------------------------------------ */
    /* 单个 / 批量提醒                                                       */
    /* ------------------------------------------------------------------ */

    public Map<String, Object> remindOne(Long accountId, String orderId) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("orderId", orderId);
        out.put("success", Boolean.FALSE);
        out.put("performed", Boolean.FALSE);
        if (orderId == null || orderId.trim().isEmpty()) {
            out.put("message", "缺少订单号");
            return out;
        }
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            out.put("message", "未找到账号 Cookie，请先登录");
            return out;
        }

        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("orderId", String.valueOf(orderId).trim());

        XianyuApiCallUtils.ApiCallResult result = null;
        String errMsg = null;
        try {
            result = this.apiCallUtils.callApiWithRetry(accountId, API_REMIND_RECEIPT, data, cookieStr);
        }
        catch (Exception e) {
            errMsg = String.valueOf(e.getMessage());
        }
        String message = errMsg != null ? errMsg
                : (result == null ? "空响应" : String.valueOf(result.getErrorMessage()));
        boolean success = result != null && result.isSuccess();
        out.put("success", Boolean.valueOf(success));
        out.put("performed", Boolean.valueOf(true));
        if (success) {
            out.put("message", "已提醒买家确认收货");
            log.info("【账号{}】订单{} 已提醒买家确认收货", new Object[]{accountId, orderId});
        }
        else {
            out.put("message", message);
            log.info("【账号{}】订单{} 提醒收货未成功: {}", new Object[]{accountId, orderId, message});
        }
        return out;
    }

    /**
     * 批量提醒：扫已卖出订单，找「已发货且仍可提醒」的单子逐单提醒。
     */
    public Map<String, Object> remindBatch(Long accountId, Integer maxPages, Boolean dryRun) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        boolean isDryRun = Boolean.TRUE.equals(dryRun);
        int pages = maxPages == null ? 3 : Math.max(1, Math.min(10, maxPages.intValue()));
        List<Map<String, Object>> items;
        try {
            items = this.tradeSyncService.fetchSoldOrders(accountId, pages);
        }
        catch (Exception e) {
            out.put("error", String.valueOf(e.getMessage()));
            items = new ArrayList<Map<String, Object>>();
        }
        List<Map<String, Object>> candidates = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> item : items) {
            if (!this.isRemindable(item)) {
                continue;
            }
            Map<String, Object> cd = this.asMap(item.get("commonData"));
            Map<String, Object> brief = new LinkedHashMap<String, Object>();
            brief.put("orderId", this.str(cd.get("orderId")));
            brief.put("orderStatus", this.str(cd.get("orderStatus")));
            brief.put("buyer", this.str(this.nested(item, "buyerInfoVO", "userNick")));
            brief.put("title", this.str(this.nested(item, "itemVO", "title")));
            candidates.add(brief);
        }

        out.put("dryRun", Boolean.valueOf(isDryRun));
        out.put("fetched", Integer.valueOf(items.size()));
        out.put("candidateCount", Integer.valueOf(candidates.size()));
        out.put("candidates", candidates);

        if (isDryRun) {
            return out;
        }
        int reminded = 0;
        int failed = 0;
        List<Map<String, Object>> results = new ArrayList<Map<String, Object>>();
        for (int idx = 0; idx < candidates.size(); ++idx) {
            Map<String, Object> c = candidates.get(idx);
            String orderId = String.valueOf(c.get("orderId"));
            Map<String, Object> r = this.remindOne(accountId, orderId);
            results.add(r);
            if (Boolean.TRUE.equals(r.get("success"))) {
                reminded++;
            }
            else {
                failed++;
            }
            if (idx < candidates.size() - 1) {
                try {
                    Thread.sleep(800L + (long)(Math.random() * 700.0));
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        out.put("reminded", Integer.valueOf(reminded));
        out.put("failed", Integer.valueOf(failed));
        out.put("results", results);
        return out;
    }

    /* ------------------------------------------------------------------ */
    /* 发货后自动提醒                                                       */
    /* ------------------------------------------------------------------ */

    /**
     * 发货成功后调用：若开关打开，按延迟时间排队一条提醒任务。
     */
    public void scheduleAfterDelivery(Long accountId, String orderId) {
        try {
            if (accountId == null || orderId == null || orderId.trim().isEmpty()) {
                return;
            }
            if (!this.isAutoRemindEnabled()) {
                return;
            }
            int delayMinutes = this.getDelayMinutes();
            long due = System.currentTimeMillis() + (long)delayMinutes * 60000L;
            this.putSetting(PENDING_PREFIX + orderId.trim(),
                    accountId + "|" + due + "|0",
                    "待自动提醒买家确认收货");
            log.info("【账号{}】订单{} 已排入自动提醒收货队列，{} 分钟后执行", new Object[]{accountId, orderId, delayMinutes});
        }
        catch (Throwable t) {
            log.warn("排入自动提醒收货失败: orderId={}, {}", new Object[]{orderId, t.getMessage()});
        }
    }

    /**
     * 每 60 秒检查一次到期任务。
     */
    @Scheduled(fixedDelay = 60000L, initialDelay = 150000L)
    public void processPending() {
        if (this.processing) {
            return;
        }
        this.processing = true;
        try {
            List<XianyuSysSetting> rows = this.selectByPrefix(PENDING_PREFIX);
            long now = System.currentTimeMillis();
            for (XianyuSysSetting row : rows) {
                try {
                    String key = row.getSettingKey();
                    if (key == null || !key.startsWith(PENDING_PREFIX)) {
                        continue;
                    }
                    String orderId = key.substring(PENDING_PREFIX.length());
                    String value = row.getSettingValue() == null ? "" : row.getSettingValue();
                    String[] parts = value.split("\\|");
                    Long accountId = parts.length > 0 ? this.toLong(parts[0]) : null;
                    long due = parts.length > 1 ? this.toLongValue(parts[1]) : now;
                    int tries = parts.length > 2 ? (int)this.toLongValue(parts[2]) : 0;
                    if (accountId == null) {
                        this.deleteSetting(key);
                        continue;
                    }
                    if (due > now) {
                        continue;
                    }
                    Map<String, Object> r = this.remindOne(accountId, orderId);
                    String message = String.valueOf(r.get("message"));
                    if (Boolean.TRUE.equals(r.get("success"))) {
                        this.markDone(row, orderId, "成功");
                        continue;
                    }
                    if (message != null && message.contains(RET_ALREADY_REMINDED)) {
                        this.markDone(row, orderId, "已提醒过");
                        continue;
                    }
                    if (message != null && message.contains(RET_NO_NEED_REMIND)) {
                        this.markDone(row, orderId, "无需提醒");
                        continue;
                    }
                    int nextTries = tries + 1;
                    if (nextTries >= MAX_TRIES) {
                        this.markDone(row, orderId, "失败:" + message);
                        continue;
                    }
                    row.setSettingValue(accountId + "|" + (now + RETRY_GAP_MS) + "|" + nextTries);
                    row.setUpdatedTime(String.valueOf(System.currentTimeMillis()));
                    this.sysSettingMapper.updateById(row);
                }
                catch (Exception e) {
                    log.warn("处理自动提醒任务异常: {}", (Object)e.getMessage());
                }
            }
        }
        catch (Exception e) {
            log.warn("自动提醒收货定时任务异常: {}", (Object)e.getMessage());
        }
        finally {
            this.processing = false;
        }
    }

    private void markDone(XianyuSysSetting row, String orderId, String note) {
        this.deleteSetting(row.getSettingKey());
        this.putSetting(DONE_PREFIX + orderId,
                System.currentTimeMillis() + " " + note,
                "已处理的自动提醒收货记录");
    }

    /**
     * 定期清理超过 90 天的 remind_done_* / rate_checked_* 留痕记录，防止 xianyu_sys_setting 无限膨胀。
     */
    @Scheduled(fixedDelay = 86400000L, initialDelay = 300000L)
    public void cleanupExpiredMarkers() {
        long cutoffMs = System.currentTimeMillis() - CLEANUP_RETENTION_DAYS * 86400000L;
        java.time.LocalDateTime cutoffLdt = java.time.LocalDateTime.now().minusDays(CLEANUP_RETENTION_DAYS);
        int removed = 0;
        try {
            for (XianyuSysSetting row : this.selectByPrefix(DONE_PREFIX)) {
                String val = row.getSettingValue() == null ? "" : row.getSettingValue().trim();
                int sp = val.indexOf(' ');
                String tsPart = sp > 0 ? val.substring(0, sp) : val;
                long ts = this.toLongValue(tsPart);
                if (ts > 0L && ts < cutoffMs) {
                    this.sysSettingMapper.deleteById(row.getId());
                    ++removed;
                }
            }
            for (XianyuSysSetting row : this.selectByPrefix(RATE_CHECKED_PREFIX)) {
                String val = row.getSettingValue() == null ? "" : row.getSettingValue().trim();
                int sp = val.indexOf(' ');
                String tsPart = sp > 0 ? val.substring(0, sp) : val;
                try {
                    java.time.LocalDateTime dt = java.time.LocalDateTime.parse(tsPart);
                    if (dt.isBefore(cutoffLdt)) {
                        this.sysSettingMapper.deleteById(row.getId());
                        ++removed;
                    }
                }
                catch (Exception ignore) {
                    /* 无法解析时间戳的旧条目保持不动 */
                }
            }
            if (removed > 0) {
                log.info("已清理过期留痕记录 {} 条（超过 {} 天）", Integer.valueOf(removed), Long.valueOf(CLEANUP_RETENTION_DAYS));
            }
            if (this.operationLogMapper != null) {
                long opCutoffMs = System.currentTimeMillis() - OPLOG_RETENTION_DAYS * 86400000L;
                int opRemoved = this.operationLogMapper.deleteOlderThan(opCutoffMs);
                if (opRemoved > 0) {
                    log.info("已清理过期操作日志 {} 条（超过 {} 天）", Integer.valueOf(opRemoved), Long.valueOf(OPLOG_RETENTION_DAYS));
                }
            }
        }
        catch (Exception e) {
            log.warn("清理过期留痕记录异常: {}", e.getMessage());
        }
    }

    /* ------------------------------------------------------------------ */
    /* 判定与小工具                                                         */
    /* ------------------------------------------------------------------ */

    private boolean isRemindable(Map<String, Object> item) {
        Map<String, Object> cd = this.asMap(item.get("commonData"));
        String orderId = this.str(cd.get("orderId"));
        if (orderId.isEmpty()) {
            return false;
        }
        String status = this.str(cd.get("orderStatus"));
        // 只有已发货、买家还没确认的订单才需要提醒
        if (!ORDER_STATUS_SHIPPED.equals(status)) {
            return false;
        }
        if (!this.str(cd.get("finishTime")).isEmpty()) {
            return false;
        }
        return this.hasRemindButton(item);
    }

    private boolean hasRemindButton(Map<String, Object> item) {
        Object right = item.get("rightVO");
        if (!(right instanceof Map)) {
            return false;
        }
        Object listObj = ((Map<?, ?>)right).get("btnList");
        if (!(listObj instanceof List)) {
            return false;
        }
        for (Object o : (List<?>)listObj) {
            if (!(o instanceof Map)) {
                continue;
            }
            Map<?, ?> btn = (Map<?, ?>)o;
            String action = this.str(btn.get("tradeAction"));
            String name = this.str(btn.get("name"));
            if (action.toUpperCase().contains("REMIND") || name.contains("提醒收货")) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object o) {
        if (o instanceof Map) {
            return (Map<String, Object>)o;
        }
        return new LinkedHashMap<String, Object>();
    }

    private Object nested(Map<String, Object> map, String key1, String key2) {
        Object v = map == null ? null : map.get(key1);
        if (v instanceof Map) {
            return ((Map<?, ?>)v).get(key2);
        }
        return null;
    }

    private String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }

    private Long toLong(String v) {
        try {
            return Long.valueOf(Long.parseLong(v.trim()));
        }
        catch (Exception e) {
            return null;
        }
    }

    private long toLongValue(String v) {
        try {
            return Long.parseLong(v.trim());
        }
        catch (Exception e) {
            return 0L;
        }
    }

    /* ------------------------------------------------------------------ */
    /* xianyu_sys_setting 读写                                              */
    /* ------------------------------------------------------------------ */

    private String getSetting(String key, String defaultValue) {
        XianyuSysSetting setting = this.findSetting(key);
        if (setting == null || setting.getSettingValue() == null) {
            return defaultValue;
        }
        return setting.getSettingValue();
    }

    private int getIntSetting(String key, int defaultValue) {
        try {
            return Integer.parseInt(this.getSetting(key, String.valueOf(defaultValue)).trim());
        }
        catch (Exception e) {
            return defaultValue;
        }
    }

    private XianyuSysSetting findSetting(String key) {
        QueryWrapper<XianyuSysSetting> wrapper = new QueryWrapper<XianyuSysSetting>();
        wrapper.eq("setting_key", key);
        List<XianyuSysSetting> rows = this.sysSettingMapper.selectList(wrapper);
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        return rows.get(0);
    }

    private List<XianyuSysSetting> selectByPrefix(String prefix) {
        QueryWrapper<XianyuSysSetting> wrapper = new QueryWrapper<XianyuSysSetting>();
        wrapper.likeRight("setting_key", prefix);
        List<XianyuSysSetting> rows = this.sysSettingMapper.selectList(wrapper);
        return rows == null ? new ArrayList<XianyuSysSetting>() : rows;
    }

    private void putSetting(String key, String value, String desc) {
        XianyuSysSetting existing = this.findSetting(key);
        String now = String.valueOf(System.currentTimeMillis());
        if (existing == null) {
            XianyuSysSetting setting = new XianyuSysSetting();
            setting.setSettingKey(key);
            setting.setSettingValue(value);
            setting.setSettingDesc(desc);
            setting.setCreatedTime(now);
            setting.setUpdatedTime(now);
            this.sysSettingMapper.insert(setting);
        }
        else {
            existing.setSettingValue(value);
            existing.setUpdatedTime(now);
            this.sysSettingMapper.updateById(existing);
        }
    }

    private void deleteSetting(String key) {
        QueryWrapper<XianyuSysSetting> wrapper = new QueryWrapper<XianyuSysSetting>();
        wrapper.eq("setting_key", key);
        this.sysSettingMapper.delete(wrapper);
    }
}
