package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import com.feijimiao.xianyuassistant.utils.XianyuApiCallUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 交易状态同步 + 一键好评（4.0.0 版）。
 *
 * confirm_state 的正确语义是「买家确认收货」：只有闲鱼把订单推到「交易成功」
 * （或存在 finishTime）时才允许置 1。原先官方在发货/确认发货成功后就无条件置 1，
 * 导致买家没点确认收货时列表也显示「已确认」。
 */
@Service
public class TradeSyncService {
    private static final Logger log = LoggerFactory.getLogger(TradeSyncService.class);

    private static final String API_SOLD_ORDERS = "mtop.taobao.idle.trade.merchant.sold.get";
    private static final String API_CREATE_RATE = "mtop.taobao.idle.rate.create#4.0";
    private static final String API_ORDER_FULL_INFO = "mtop.taobao.idle.trade.merchant.full.info";
    private static final String ORDER_STATUS_SUCCESS = "\u4ea4\u6613\u6210\u529f";
    private static final String ORDER_STATUS_SHIPPED = "\u5df2\u53d1\u8d27";
    /** 兜底探测：最近成交但仍显示「已评价」的单，最多每轮深挖多少个 / 只挖最近多少天 */
    private static final int RATE_DEEP_MAX_PER_RUN = 20;
    private static final int RATE_DEEP_WINDOW_DAYS = 7;
    private static final String DEFAULT_RATE_FEEDBACK =
            "\u611f\u8c22\u4eb2\u7684\u652f\u6301\uff0c\u5b9d\u8d1d\u5df2\u7b7e\u6536\uff0c\u795d\u4f7f\u7528\u6109\u5feb\uff0c\u6b22\u8fce\u4e0b\u6b21\u5149\u4e34\uff01";
    private static final int PAGE_SIZE = 20;
    /** 默认扫描页数：一页 20 单，20 页 = 400 单，覆盖大部分卖家的全部历史订单。 */
    private static final int DEFAULT_MAX_PAGES = 20;
    /** 平台已经评价过的返回文案关键字。 */
    private static final String RET_ALREADY_RATED = "\u5df2\u7ecf\u8bc4\u4ef7";
    private static final String RET_ALREADY_RATED2 = "\u5df2\u8bc4\u4ef7";
    /** 待评价筛选用到的查询码（sold.get 的 queryCode）。 */
    private static final String QUERY_CODE_NOT_RATE = "NOT_RATE";

    @Autowired
    private XianyuApiCallUtils apiCallUtils;
    @Autowired
    private AccountService accountService;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    @org.springframework.context.annotation.Lazy
    private RemindReceiptService remindReceiptService;

    private final Random random = new Random();
    private volatile boolean syncing = false;

    /* ------------------------------------------------------------------ */
    /* 拉取已卖出订单                                                       */
    /* ------------------------------------------------------------------ */

    public List<Map<String, Object>> fetchSoldOrders(Long accountId, int maxPages) {
        return this.fetchSoldOrdersInternal(accountId, maxPages, null);
    }

    /* ---------------- 扫描缓存：同一轮操作内不重复打接口 ---------------- */

    private static final long SCAN_CACHE_MS = 600000L;
    private static final long RECENT_RATE_GUARD_MS = 600000L;
    private final java.util.concurrent.ConcurrentHashMap<String, Long> recentRateGuard =
            new java.util.concurrent.ConcurrentHashMap<String, Long>();

    private static final class ScanCache {
        final List<Map<String, Object>> items;
        final long at;
        final Long accountId;
        final int pages;

        ScanCache(List<Map<String, Object>> items, Long accountId, int pages) {
            this.items = items;
            this.at = System.currentTimeMillis();
            this.accountId = accountId;
            this.pages = pages;
        }

        boolean fresh(Long acc, int needPages) {
            return this.accountId != null && this.accountId.equals(acc)
                    && this.pages >= needPages
                    && System.currentTimeMillis() - this.at < SCAN_CACHE_MS;
        }
    }

    private volatile ScanCache soldScanCache;
    private volatile ScanCache recentScanCache;
    private volatile long scanStartedAt = 0L;
    private volatile boolean scanRunning = false;
    private volatile ScanCache pendingScanCache;

    /** 手动清缓存（发货/同步/评价之后调用，保证下次扫描看到最新状态）。 */
    public void invalidateScanCache() {
        this.soldScanCache = null;
        this.recentScanCache = null;
        this.pendingScanCache = null;
    }

    /** 预热：页面加载时后台跑一次扫描，用户点「一键好评」时直接命中缓存出弹窗。 */
    public void primeScanAsync(final Long accountId) {
        if (accountId == null) {
            return;
        }
        if (this.scanRunning) {
            return;
        }
        this.scanRunning = true;
        this.scanStartedAt = System.currentTimeMillis();
        this.scanPool.submit(new Runnable(){
            @Override
            public void run() {
                try {
                    TradeSyncService.this.fetchRecentSoldOrders(accountId, 8, 8);
                    TradeSyncService.this.fetchPendingRateOrders(accountId, 3);
                    log.info("\u3010\u8d26\u53f7{}\u3011\u597d\u8bc4\u626b\u63cf\u9884\u70ed\u5b8c\u6210", (Object)accountId);
                } catch (Throwable t) {
                    log.warn("\u597d\u8bc4\u626b\u63cf\u9884\u70ed\u5931\u8d25: {}", (Object)t.getMessage());
                } finally {
                    TradeSyncService.this.scanRunning = false;
                }
            }
        });
    }

    /** 供前端轮询：扫描是否已有缓存 / 是否正在跑，避免按钮干等十几秒。 */
    public java.util.Map<String, Object> scanStatus(Long accountId) {
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<String, Object>();
        ScanCache cache = this.recentScanCache;
        boolean cached = cache != null && cache.fresh(accountId, 1);
        out.put("cached", Boolean.valueOf(cached));
        out.put("running", Boolean.valueOf(this.scanRunning));
        out.put("count", Integer.valueOf(cache == null ? 0 : cache.items.size()));
        out.put("elapsedMs", Long.valueOf(this.scanStartedAt == 0L ? 0L : System.currentTimeMillis() - this.scanStartedAt));
        return out;
    }

    private final java.util.concurrent.ExecutorService scanPool =
            java.util.concurrent.Executors.newFixedThreadPool(2, new java.util.concurrent.ThreadFactory(){
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "xy-rate-scan");
                    t.setDaemon(true);
                    return t;
                }
            });

    @jakarta.annotation.PreDestroy
    public void shutdownScanPool() {
        this.scanPool.shutdownNow();
    }

    private void markRecentRated(String orderId) {
        if (orderId == null || orderId.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (this.recentRateGuard.size() > 2000) {
            this.recentRateGuard.entrySet().removeIf(e -> now - e.getValue().longValue() > RECENT_RATE_GUARD_MS);
        }
        this.recentRateGuard.put(orderId, Long.valueOf(now));
    }

    private boolean isRecentlyRated(String orderId) {
        if (orderId == null || orderId.isEmpty()) {
            return false;
        }
        Long ts = this.recentRateGuard.get(orderId);
        return ts != null && System.currentTimeMillis() - ts.longValue() < RECENT_RATE_GUARD_MS;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchSoldOrdersInternal(Long accountId, int maxPages, List<String> errorOut) {
        final int pages = maxPages <= 0 ? 5 : Math.min(maxPages, 20);
        ScanCache cache = this.soldScanCache;
        if (cache != null && cache.fresh(accountId, pages)) {
            log.info("【账号{}】已卖出订单命中缓存（{} 单）", (Object)accountId, (Object)Integer.valueOf(cache.items.size()));
            return new ArrayList<Map<String, Object>>(cache.items);
        }
        List<Map<String, Object>> all = this.fetchSoldOrdersPagewise(accountId, pages, 0, errorOut);
        this.soldScanCache = new ScanCache(all, accountId, pages);
        return new ArrayList<Map<String, Object>>(all);
    }

    /**
     * 只扫「最近 N 天」的已卖出订单：好评兜底复核只关心近期成交的单，
     * 遇到更早的页就直接停，冷启动从 20 个请求降到 3~4 个。
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fetchRecentSoldOrders(Long accountId, int maxPages, int daysBack) {
        int pages = maxPages <= 0 ? 4 : Math.min(maxPages, 20);
        ScanCache cache = this.recentScanCache;
        if (cache != null && cache.fresh(accountId, pages)) {
            return new ArrayList<Map<String, Object>>(cache.items);
        }
        List<Map<String, Object>> all = this.fetchSoldOrdersPagewise(accountId, pages, daysBack, null);
        this.recentScanCache = new ScanCache(all, accountId, pages);
        return new ArrayList<Map<String, Object>>(all);
    }

    /** 逐页拉取；daysBack>0 时遇到完成时间早于该窗口的页就提前结束。 */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchSoldOrdersPagewise(Long accountId, int pages, int daysBack, List<String> errorOut) {
        List<Map<String, Object>> all = new ArrayList<Map<String, Object>>();
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            if (errorOut != null) {
                errorOut.add("未找到账号 Cookie，请先登录");
            }
            return all;
        }
        java.time.LocalDateTime windowStart = daysBack > 0
                ? java.time.LocalDateTime.now().minusDays((long)daysBack) : null;
        for (int page = 1; page <= pages; ++page) {
            List<Map<String, Object>> got = this.fetchOneSoldPage(accountId, page, cookieStr, null);
            if (got == null) {
                if (errorOut != null) {
                    errorOut.add("第" + page + " 页拉取失败");
                }
                break;
            }
            all.addAll(got);
            if (got.size() < PAGE_SIZE) {
                break;
            }
            if (windowStart != null && page >= 2 && this.pageOlderThan(got, windowStart)) {
                log.info("【账号{}】第{} 页已超出 {} 天窗口，提前结束扫描", new Object[]{accountId, Integer.valueOf(page), Integer.valueOf(daysBack)});
                break;
            }
        }
        return all;
    }

    /** 该页所有订单的完成时间是否都早于窗口起点（无完成时间的单按「新单」处理，不提前结束）。 */
    private boolean pageOlderThan(List<Map<String, Object>> pageItems, java.time.LocalDateTime windowStart) {
        for (Map<String, Object> item : pageItems) {
            Object cd = item.get("commonData");
            if (!(cd instanceof Map)) {
                return false;
            }
            String ft = str(((Map<?, ?>)cd).get("finishTime"));
            if (ft.isEmpty()) {
                return false;
            }
            java.time.LocalDateTime t;
            try {
                t = java.time.LocalDateTime.parse(ft.trim(), java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception e) {
                return false;
            }
            if (!t.isBefore(windowStart)) {
                return false;
            }
        }
        return true;
    }

    /** 拉单页已卖出订单；失败返回 null。 */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchOneSoldPage(Long accountId, int page, String cookieStr,
                                                       Map<String, String> extraHeaders) {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("pageNumber", Integer.valueOf(page));
        data.put("pageSize", Integer.valueOf(PAGE_SIZE));
        XianyuApiCallUtils.ApiCallResult result;
        try {
            result = this.apiCallUtils.callApiWithRetry(accountId, API_SOLD_ORDERS, data, cookieStr);
        } catch (Exception e) {
            log.warn("【账号{}】拉取已卖出订单第{} 页异常: {}", new Object[]{accountId, Integer.valueOf(page), e.getMessage()});
            return null;
        }
        if (result == null || !result.isSuccess()) {
            log.warn("【账号{}】拉取已卖出订单第{} 页失败: {}", new Object[]{accountId, Integer.valueOf(page),
                    result == null ? "空响应" : result.getErrorMessage()});
            return null;
        }
        Map<String, Object> body = result.extractData();
        if (body == null) {
            return new ArrayList<Map<String, Object>>();
        }
        Object moduleObj = body.get("module");
        if (!(moduleObj instanceof Map)) {
            return new ArrayList<Map<String, Object>>();
        }
        Object itemsObj = ((Map<String, Object>)moduleObj).get("items");
        if (!(itemsObj instanceof List)) {
            return new ArrayList<Map<String, Object>>();
        }
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (Object item : (List<?>)itemsObj) {
            if (item instanceof Map) {
                out.add((Map<String, Object>)item);
            }
        }
        return out;
    }

/**
     * 单独拉一次「待评价」筛选列表（sold.get + queryCode=NOT_RATE）。
     * 平台自己维护的待评价集合是最权威的来源，用来兜住「按钮/状态字段看起来已经评价、
     * 实际还挂着待评价」的订单。
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fetchPendingRateOrders(Long accountId, int maxPages) {
        int pages = maxPages <= 0 ? 5 : Math.min(maxPages, 20);
        ScanCache cache = this.pendingScanCache;
        if (cache != null && cache.fresh(accountId, pages)) {
            return new ArrayList<Map<String, Object>>(cache.items);
        }
        List<Map<String, Object>> all = new ArrayList<Map<String, Object>>();
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            return all;
        }
        Map<String, String> extraHeaders = new LinkedHashMap<String, String>();
        extraHeaders.put("idle_site_biz_code", "COMMONPRO");
        extraHeaders.put("Origin", "https://seller.goofish.com");
        extraHeaders.put("Referer", "https://seller.goofish.com/");
        Map<String, String> extraQuery = new LinkedHashMap<String, String>();
        extraQuery.put("type", "json");
        extraQuery.put("valueType", "string");
        for (int page = 1; page <= pages; ++page) {
            Map<String, Object> data = new LinkedHashMap<String, Object>();
            data.put("pageNumber", Integer.valueOf(page));
            data.put("pageSize", Integer.valueOf(PAGE_SIZE));
            data.put("orderIds", "");
            data.put("queryCode", QUERY_CODE_NOT_RATE);
            data.put("orderSearchParam", "{}");
            XianyuApiCallUtils.ApiCallResult result;
            try {
                result = this.apiCallUtils.callApiWithRetry(accountId, API_SOLD_ORDERS, data, cookieStr,
                        extraHeaders, extraQuery);
            } catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u62c9\u53d6\u5f85\u8bc4\u4ef7\u8ba2\u5355\u5f02\u5e38: {}", (Object)accountId, (Object)e.getMessage());
                break;
            }
            if (result == null || !result.isSuccess()) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u62c9\u53d6\u5f85\u8bc4\u4ef7\u8ba2\u5355\u5931\u8d25: {}", (Object)accountId,
                        (Object)(result == null ? "\u7a7a\u54cd\u5e94" : result.getErrorMessage()));
                break;
            }
            Map<String, Object> body = result.extractData();
            if (body == null) {
                break;
            }
            Object moduleObj = body.get("module");
            if (!(moduleObj instanceof Map)) {
                break;
            }
            Object itemsObj = ((Map<String, Object>)moduleObj).get("items");
            if (!(itemsObj instanceof List)) {
                break;
            }
            List<Object> items = (List<Object>)itemsObj;
            if (items.isEmpty()) {
                break;
            }
            for (Object item : items) {
                if (item instanceof Map) {
                    all.add((Map<String, Object>)item);
                }
            }
            if (items.size() < PAGE_SIZE) {
                break;
            }
        }
        this.pendingScanCache = new ScanCache(all, accountId, pages);
        return all;
    }

    /* ------------------------------------------------------------------ */
    /* 同步确认收货状态                                                     */
    /* ------------------------------------------------------------------ */

    public Map<String, Object> syncTradeStates(Long accountId, Integer maxPages) {
        int pages = maxPages == null || maxPages.intValue() <= 0 ? DEFAULT_MAX_PAGES : Math.min(maxPages.intValue(), 50);
        List<String> errors = new ArrayList<String>();
        List<Map<String, Object>> items = this.fetchSoldOrdersInternal(accountId, pages, errors);

        int updated = 0;
        int missing = 0;
        int confirmed = 0;
        int unconfirmed = 0;
        for (Map<String, Object> item : items) {
            Object cdObj = item.get("commonData");
            if (!(cdObj instanceof Map)) {
                continue;
            }
            Map<?, ?> cd = (Map<?, ?>)cdObj;
            String orderId = str(cd.get("orderId"));
            if (orderId.isEmpty()) {
                continue;
            }
            String orderStatus = str(cd.get("orderStatus"));
            String finishTime = str(cd.get("finishTime"));
            String consignTime = str(cd.get("consignTime"));
            boolean buyerConfirmed = ORDER_STATUS_SUCCESS.equals(orderStatus) || !finishTime.isEmpty();
            boolean platformDelivered = buyerConfirmed || ORDER_STATUS_SHIPPED.equals(orderStatus);
            int confirmState = buyerConfirmed ? 1 : 0;
            try {
                int n = this.orderMapper.updateTradeState(accountId, orderId,
                        Integer.valueOf(confirmState), consignTime.isEmpty() ? null : consignTime,
                        Integer.valueOf(platformDelivered ? 1 : 0));
                if (n > 0) {
                    ++updated;
                } else {
                    ++missing;
                }
            } catch (Exception e) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u66f4\u65b0\u8ba2\u5355{}\u72b6\u6001\u5931\u8d25: {}", (Object)accountId, (Object)orderId, (Object)e.getMessage());
            }
            if (buyerConfirmed) {
                ++confirmed;
            } else {
                ++unconfirmed;
            }
        }

        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        summary.put("fetched", Integer.valueOf(items.size()));
        summary.put("updated", Integer.valueOf(updated));
        summary.put("notInLocalDb", Integer.valueOf(missing));
        summary.put("buyerConfirmed", Integer.valueOf(confirmed));
        summary.put("waitingConfirm", Integer.valueOf(unconfirmed));
        summary.put("errors", errors);
        log.info("\u3010\u8d26\u53f7{}\u3011\u786e\u8ba4\u72b6\u6001\u540c\u6b65\u5b8c\u6210: \u62c9\u53d6{} \u66f4\u65b0{} \u5df2\u786e\u8ba4{} \u672a\u786e\u8ba4{}",
                new Object[]{accountId, Integer.valueOf(items.size()), Integer.valueOf(updated),
                        Integer.valueOf(confirmed), Integer.valueOf(unconfirmed)});
        return summary;
    }

    /* ------------------------------------------------------------------ */
    /* 一键自动评价                                                         */
    /* ------------------------------------------------------------------ */

    @SuppressWarnings("unchecked")
    public Map<String, Object> autoRateOrders(Long accountId, String feedback, Integer maxPages,
                                              Integer maxCount, Boolean dryRun) {
        int pages = maxPages == null || maxPages.intValue() <= 0 ? DEFAULT_MAX_PAGES : Math.min(maxPages.intValue(), 50);
        int limit = maxCount == null || maxCount.intValue() <= 0 ? 50 : Math.min(maxCount.intValue(), 200);
        boolean dry = dryRun == null || dryRun.booleanValue();
        String fb = feedback == null || feedback.trim().isEmpty() ? DEFAULT_RATE_FEEDBACK : feedback.trim();

        List<String> errors = new ArrayList<String>();
        List<Map<String, Object>> items = this.fetchRecentSoldOrders(accountId, Math.min(pages, 8), 8);
        int scannedFromList = items.size();

        /* 平台「待评价」筛选是最权威的来源：先拉一遍，再与全量订单合并，避免只看按钮/状态字段漏单 */
        List<Map<String, Object>> pendingFiltered = new ArrayList<Map<String, Object>>();
        try {
            pendingFiltered = this.fetchPendingRateOrders(accountId, Math.min(pages, 10));
        } catch (Exception e) {
            log.warn("\u3010\u8d26\u53f7{}\u3011\u62c9\u53d6\u5e73\u53f0\u5f85\u8bc4\u4ef7\u5217\u8868\u5931\u8d25: {}", (Object)accountId, (Object)e.getMessage());
        }
        java.util.Set<String> pendingIds = new java.util.LinkedHashSet<String>();
        for (Map<String, Object> p : pendingFiltered) {
            String pid = str(getNested(p, "commonData", "orderId"));
            if (!pid.isEmpty()) {
                pendingIds.add(pid);
            }
        }
        java.util.Set<String> seenIds = new java.util.LinkedHashSet<String>();
        for (Map<String, Object> it : items) {
            String sid = str(getNested(it, "commonData", "orderId"));
            if (!sid.isEmpty()) {
                seenIds.add(sid);
            }
        }
        for (Map<String, Object> p : pendingFiltered) {
            String pid = str(getNested(p, "commonData", "orderId"));
            if (!pid.isEmpty() && !seenIds.contains(pid)) {
                items.add(p);
                seenIds.add(pid);
            }
        }

        List<Map<String, Object>> candidates = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> failures = new ArrayList<Map<String, Object>>();
        int rated = 0;
        int skipped = 0;
        int alreadyRated = 0;
        int pendingFromFilter = 0;
        int deepChecked = 0;

        String cookieStr = dry ? null : this.accountService.getCookieByAccountId(accountId);

        for (Map<String, Object> item : items) {
            Object cdObj = item.get("commonData");
            if (!(cdObj instanceof Map)) {
                ++skipped;
                continue;
            }
            Map<?, ?> cd = (Map<?, ?>)cdObj;
            String orderId = str(cd.get("orderId"));
            if (orderId.isEmpty()) {
                ++skipped;
                continue;
            }
            boolean pendingByFilter = pendingIds.contains(orderId);
            if (pendingByFilter) {
                ++pendingFromFilter;
            }
            String orderStatus = str(cd.get("orderStatus"));
            /* 只有「交易成功」的订单才允许评价；平台待评价筛选出来的单即便状态字段异常也放行。
             * 交易关闭 / 退款 的单在闲鱼不允许评价，必须排除（否则会出现大量无效候选）。 */
            boolean successTrade = ORDER_STATUS_SUCCESS.equals(orderStatus);
            if (!successTrade && !pendingByFilter) {
                ++skipped;
                continue;
            }
            /* 平台标记「已评价」但状态字段可能滞后/按钮缺失：对最近成交的单做一次兜底探测，
             * 同一单只探测一次（留痕 rate_checked_<orderId>），命中「已经评价过」就当已处理。 */
            boolean ratable = pendingByFilter || this.isRatable(item);
            if (!ratable) {
                if (!successTrade || deepChecked >= RATE_DEEP_MAX_PER_RUN
                        || this.remindReceiptService.isRateChecked(orderId)
                        || !this.isRecentlyFinished(str(cd.get("finishTime")))) {
                    ++skipped;
                    continue;
                }
                ++deepChecked;
            }
            Map<String, Object> candidate = new LinkedHashMap<String, Object>();
            candidate.put("orderId", orderId);
            candidate.put("buyer", str(getNested(item, "buyerInfoVO", "userNick")));
            candidate.put("goodsTitle", str(getNested(item, "itemVO", "title")));
            candidate.put("totalPrice", str(getNested(item, "priceVO", "totalPrice")));
            candidate.put("finishTime", str(cd.get("finishTime")));
            candidate.put("orderStatus", orderStatus);
            candidate.put("source", pendingByFilter ? "platformPending" : (ratable ? "orderList" : "deepCheck"));

            if (dry) {
                candidates.add(candidate);
                continue;
            }
            if (rated >= limit) {
                ++skipped;
                continue;
            }
            if (cookieStr == null || cookieStr.isEmpty()) {
                errors.add("\u672a\u627e\u5230\u8d26\u53f7 Cookie\uff0c\u8bf7\u5148\u767b\u5f55");
                break;
            }
            Map<String, Object> data = new LinkedHashMap<String, Object>();
            data.put("tradeId", orderId);
            data.put("rate", Integer.valueOf(1));
            data.put("feedback", fb);
            data.put("createOrAppend", Integer.valueOf(0));
            boolean ok = false;
            String errMsg = null;
            /* 提前登记短期去重标记，防止 rate.create 刚返回 6ms 后 WS 评价卡片回环重复评价 */
            this.markRecentRated(orderId);
            try {
                XianyuApiCallUtils.ApiCallResult result =
                        this.apiCallUtils.callApiWithRetry(accountId, API_CREATE_RATE, data, cookieStr);
                ok = result != null && result.isSuccess();
                if (!ok) {
                    errMsg = result == null ? "\u7a7a\u54cd\u5e94" : String.valueOf(result.getErrorMessage());
                }
            } catch (Exception e) {
                errMsg = String.valueOf(e.getMessage());
            }
            if (ok) {
                ++rated;
                candidates.add(candidate);
                try {
                    this.orderMapper.updateTradeState(accountId, orderId, Integer.valueOf(1), null, Integer.valueOf(1));
                } catch (Exception e) {
                    log.warn("\u8bc4\u4ef7\u6210\u529f\u540e\u56de\u5199\u786e\u8ba4\u72b6\u6001\u5931\u8d25: {}", (Object)e.getMessage());
                }
                this.remindReceiptService.markRateChecked(orderId, "rated");
                log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355{} \u8bc4\u4ef7\u6210\u529f", (Object)accountId, (Object)orderId);
            } else if (isAlreadyRatedMessage(errMsg)) {
                /* 平台已经评价过：不是失败，静默跳过，避免每次预览都冒出一堆假失败 */
                ++alreadyRated;
                this.remindReceiptService.markRateChecked(orderId, "already");
                log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355{} \u5e73\u53f0\u663e\u793a\u5df2\u8bc4\u4ef7\uff0c\u8df3\u8fc7", (Object)accountId, (Object)orderId);
            } else {
                this.recentRateGuard.remove(orderId);
                Map<String, Object> fail = new LinkedHashMap<String, Object>();
                fail.put("orderId", orderId);
                fail.put("message", errMsg == null ? "\u672a\u77e5\u9519\u8bef" : errMsg);
                failures.add(fail);
                log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355{} \u8bc4\u4ef7\u5931\u8d25: {}", (Object)accountId, (Object)orderId, (Object)errMsg);
            }
            try {
                Thread.sleep(1200L + (long)this.random.nextInt(1500));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (!dry) {
            this.invalidateScanCache();
        }
        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        summary.put("dryRun", Boolean.valueOf(dry));
        summary.put("fetched", Integer.valueOf(items.size()));
        summary.put("scanned", Integer.valueOf(scannedFromList));
        summary.put("platformPending", Integer.valueOf(pendingFromFilter));
        summary.put("rated", Integer.valueOf(rated));
        summary.put("alreadyRated", Integer.valueOf(alreadyRated));
        summary.put("deepChecked", Integer.valueOf(deepChecked));
        summary.put("candidateCount", Integer.valueOf(dry ? candidates.size() : rated));
        summary.put("skipped", Integer.valueOf(skipped));
        summary.put("candidates", candidates);
        summary.put("failures", failures);
        summary.put("feedback", fb);
        summary.put("errors", errors);
        return summary;
    }

    /** 单笔评价：给「收到评价提醒卡片」这类实时场景用，内部自己核对订单状态。 */
    public Map<String, Object> rateSingleOrder(Long accountId, String orderId, String feedback) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("orderId", orderId);
        out.put("success", Boolean.FALSE);
        if (orderId == null || orderId.trim().isEmpty()) {
            out.put("message", "\u8ba2\u5355\u53f7\u4e3a\u7a7a");
            return out;
        }
        String oid = orderId.trim();
        if (this.isRecentlyRated(oid) || this.remindReceiptService.isRateChecked(oid)) {
            out.put("success", Boolean.TRUE);
            out.put("skipped", Boolean.TRUE);
            out.put("alreadyRated", Boolean.TRUE);
            out.put("message", "\u8be5\u8ba2\u5355\u5df2\u5904\u7406\u8fc7\u8bc4\u4ef7\uff0c\u8df3\u8fc7\u91cd\u590d\u63d0\u4ea4");
            return out;
        }
        String fb = feedback == null || feedback.trim().isEmpty() ? this.resolveRateFeedback() : feedback.trim();
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            out.put("message", "\u672a\u627e\u5230\u8d26\u53f7 Cookie\uff0c\u8bf7\u5148\u767b\u5f55");
            return out;
        }
        String orderStatus = "";
        try {
            Map<String, Object> detail = new LinkedHashMap<String, Object>();
            detail.put("tid", oid);
            XianyuApiCallUtils.ApiCallResult dr =
                    this.apiCallUtils.callApiWithRetry(accountId, API_ORDER_FULL_INFO, detail, cookieStr);
            if (dr != null && dr.isSuccess()) {
                orderStatus = str(getNested(dr.extractData(), "module", "merchantCommonData", "orderStatus"));
            }
        } catch (Exception e) {
            log.warn("\u8bc4\u4ef7\u524d\u6838\u5bf9\u8ba2\u5355\u72b6\u6001\u5931\u8d25: {}", (Object)e.getMessage());
        }
        out.put("orderStatus", orderStatus);
        if (orderStatus.isEmpty()) {
            out.put("skipped", Boolean.TRUE);
            out.put("message", "\u672a\u80fd\u6838\u5bf9\u8ba2\u5355\u72b6\u6001\uff0c\u6682\u4e0d\u53d1\u8d77\u8bc4\u4ef7");
            return out;
        }
        if (!ORDER_STATUS_SUCCESS.equals(orderStatus)) {
            out.put("skipped", Boolean.TRUE);
            out.put("message", "\u8ba2\u5355\u72b6\u6001\u4e3a\u300c" + orderStatus + "\u300d\uff0c\u6682\u4e0d\u80fd\u8bc4\u4ef7");
            return out;
        }
        this.markRecentRated(oid);
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("tradeId", oid);
        data.put("rate", Integer.valueOf(1));
        data.put("feedback", fb);
        data.put("createOrAppend", Integer.valueOf(0));
        String errMsg = null;
        try {
            XianyuApiCallUtils.ApiCallResult result =
                    this.apiCallUtils.callApiWithRetry(accountId, API_CREATE_RATE, data, cookieStr);
            if (result != null && result.isSuccess()) {
                out.put("success", Boolean.TRUE);
                out.put("message", "\u8bc4\u4ef7\u6210\u529f");
                this.remindReceiptService.markRateChecked(oid, "rated");
                try {
                    this.orderMapper.updateTradeState(accountId, oid, Integer.valueOf(1), null, Integer.valueOf(1));
                } catch (Exception e) {
                    log.warn("\u8bc4\u4ef7\u6210\u529f\u540e\u56de\u5199\u786e\u8ba4\u72b6\u6001\u5931\u8d25: {}", (Object)e.getMessage());
                }
                log.info("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355{} \u8bc4\u4ef7\u6210\u529f\uff08\u5b9e\u65f6\u89e6\u53d1\uff09", (Object)accountId, (Object)oid);
                return out;
            }
            errMsg = result == null ? "\u7a7a\u54cd\u5e94" : String.valueOf(result.getErrorMessage());
        } catch (Exception e) {
            errMsg = String.valueOf(e.getMessage());
        }
        if (isAlreadyRatedMessage(errMsg)) {
            this.remindReceiptService.markRateChecked(oid, "already");
            out.put("success", Boolean.TRUE);
            out.put("alreadyRated", Boolean.TRUE);
            out.put("message", "\u8be5\u8ba2\u5355\u5e73\u53f0\u5df2\u8bc4\u4ef7\uff0c\u65e0\u9700\u91cd\u590d\u8bc4\u4ef7");
            return out;
        }
        this.recentRateGuard.remove(oid);
        out.put("message", errMsg == null ? "\u672a\u77e5\u9519\u8bef" : errMsg);
        log.warn("\u3010\u8d26\u53f7{}\u3011\u8ba2\u5355{} \u5b9e\u65f6\u8bc4\u4ef7\u5931\u8d25: {}", (Object)accountId, (Object)oid, (Object)errMsg);
        return out;
    }

    private static boolean isAlreadyRatedMessage(String msg) {
        if (msg == null) {
            return false;
        }
        return msg.contains(RET_ALREADY_RATED) || msg.contains(RET_ALREADY_RATED2 + "\u8fc7");
    }

    /** 默认好评文案：优先用用户在设置里填的，没填则用内置文案。 */
    private String resolveRateFeedback() {
        try {
            Object v = this.remindReceiptService.getSettings().get("rateFeedback");
            String s = v == null ? "" : String.valueOf(v).trim();
            if (!s.isEmpty()) {
                return s;
            }
        } catch (Throwable throwable) {
            /* ignore */
        }
        return DEFAULT_RATE_FEEDBACK;
    }

    /**
     * 是否还能由卖家评价。
     *
     * 旧实现只要 btnList 存在就 return false（要求必须有 tradeAction=RATE 的按钮），
     * 而闲鱼很多单子上「去评价」按钮的 tradeAction 并不是 RATE、甚至干脆不渲染按钮，
     * 于是这些真正待评价的订单被整批漏掉。现在改成按信号累加判断：
     * 1) 有 RATE / GO_RATE / SELLER_RATE 按钮  → 一定待评价
     * 2) sellerRateStatus == 5（未评价）        → 待评价
     * 3) sellerRateStatus 为空且没有 VIEW_RATE  → 待评价
     * 其它情况（rs=4 已评价 / rs=6 退款）才算已评价。
     */
    /** 成交时间是否在最近 N 天内（格式 yyyy-MM-dd HH:mm:ss，解析失败按「不深挖」处理）。 */
    private boolean isRecentlyFinished(String finishTime) {
        if (finishTime == null || finishTime.trim().isEmpty()) {
            return false;
        }
        try {
            java.time.LocalDateTime ft = java.time.LocalDateTime.parse(finishTime.trim(),
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return ft.isAfter(java.time.LocalDateTime.now().minusDays((long)RATE_DEEP_WINDOW_DAYS));
        } catch (Exception e) {
            return false;
        }
    }
    private boolean isRatable(Map<String, Object> item) {
        boolean hasViewRate = false;
        Object rightObj = item.get("rightVO");
        if (rightObj instanceof Map) {
            Object btns = ((Map<?, ?>)rightObj).get("btnList");
            if (btns instanceof List) {
                for (Object btn : (List<?>)btns) {
                    if (!(btn instanceof Map)) {
                        continue;
                    }
                    Object action = ((Map<?, ?>)btn).get("tradeAction");
                    String act = action == null ? "" : String.valueOf(action).trim().toUpperCase();
                    if ("RATE".equals(act) || "GO_RATE".equals(act) || "SELLER_RATE".equals(act)
                            || "TO_RATE".equals(act) || "RATE_SELLER".equals(act)) {
                        return true;
                    }
                    if ("VIEW_RATE".equals(act)) {
                        hasViewRate = true;
                    }
                }
            }
        }
        Object cdObj = item.get("commonData");
        if (cdObj instanceof Map) {
            Integer v = asInt(((Map<?, ?>)cdObj).get("sellerRateStatus"));
            if (v == null) {
                return !hasViewRate;
            }
            if (v.intValue() == 5) {
                return true;
            }
            return false;
        }
        return false;
    }

    /* ------------------------------------------------------------------ */
    /* 定时同步                                                             */
    /* ------------------------------------------------------------------ */

    @Scheduled(fixedDelay=600000L, initialDelay=180000L)
    public void scheduledSyncTradeStates() {
        if (this.syncing) {
            return;
        }
        this.syncing = true;
        try {
            List<?> accounts = this.accountMapper.selectList(null);
            for (Object obj : accounts) {
                try {
                    Long accountId = Long.valueOf(String.valueOf(obj.getClass().getMethod("getId").invoke(obj)));
                    this.syncTradeStates(accountId, Integer.valueOf(DEFAULT_MAX_PAGES));
                } catch (Exception e) {
                    log.warn("\u5b9a\u65f6\u540c\u6b65\u786e\u8ba4\u72b6\u6001\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
        } finally {
            this.syncing = false;
        }
    }

    /* ------------------------------------------------------------------ */
    /* 小工具                                                               */
    /* ------------------------------------------------------------------ */

    private static Object getNested(Map<String, Object> map, String key1, String key2) {
        if (map == null) {
            return null;
        }
        Object inner = map.get(key1);
        if (inner instanceof Map) {
            return ((Map<?, ?>)inner).get(key2);
        }
        return null;
    }

    private static Object getNested(Map<String, Object> map, String key1, String key2, String key3) {
        if (map == null) {
            return null;
        }
        Object inner = map.get(key1);
        if (inner instanceof Map) {
            Object inner2 = ((Map<?, ?>)inner).get(key2);
            if (inner2 instanceof Map) {
                return ((Map<?, ?>)inner2).get(key3);
            }
        }
        return null;
    }

    private static String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }

    private static Integer asInt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            return Integer.valueOf(((Number)v).intValue());
        }
        try {
            return Integer.valueOf(Integer.parseInt(String.valueOf(v).trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
