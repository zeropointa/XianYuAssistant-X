package com.feijimiao.xianyuassistant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.utils.XianyuApiUtils;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 批量重新上架（重新发布已下架/已售出商品）。
 *
 * 链路：mtop.idle.web.xyh.item.list 取全量商品 → mtop.idle.pc.idleitem.editDetail 拿完整详情
 *      → 组装发布 payload → mtop.idle.pc.idleitem.edit 以 itemStatus=0 重新上架。
 */
@Service
public class ItemRelistService {
    private static final Logger log = LoggerFactory.getLogger(ItemRelistService.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final String API_ITEM_LIST = "mtop.idle.web.xyh.item.list";
    private static final String API_EDIT_DETAIL = "mtop.idle.pc.idleitem.editDetail";
    private static final String API_EDIT = "mtop.idle.pc.idleitem.edit";
    /* 通用编辑链路：PC 链路拒绝的 groupItem / 虚拟商品可用它重发布（真机实测成功） */
    private static final String API_EDIT_FALLBACK = "mtop.idle.idleitem.edit";
    /* 下架接口（闲鱼网页商品卡片“下架”按钮同款，2.0 版本） */
    private static final String API_DOWNSHELF = "mtop.taobao.idle.item.downshelf#2.0";
    /* 鱼小铺（seller.goofish.com）卖家工作台接口：商品全量列表 + 批量下架 */
    private static final String API_SELLER_ITEM_SEARCH = "mtop.alibaba.idle.seller.pc.common.item.search";
    private static final String API_SELLER_BATCH_OFFLINE = "mtop.alibaba.idle.seller.pc.item.batch.offline";
    private static final String API_SELLER_IDENTITY = "mtop.alibaba.idle.seller.platform.user.business.identity.get";
    private static final String SPM_CNT_SELLER = "a21107h.42826273.0.0";
    private static final String SPM_CNT_ITEM = "a21ybx.item.0.0";
    private static final String SPM_PRE_ITEM = "a21ybx.item.0.0";
    private static final String SPM_CNT_LIST = "a21ybx.im.0.0";
    private static final String SPM_PRE_LIST = "a21ybx.collection.menu.1.272b5141NafCNK";
    private static final String SPM_CNT_PUBLISH = "a21ybx.publish.0.0";
    private static final String SPM_PRE_PUBLISH = "a21ybx.publish.0.0";
    private static final String STATUS_ON_SALE = "0";
    /* 闲鱼 item.list 接口每页上限 20 个，传 60 会报 FAIL_BIZ_FORBIDDEN “最大可查看页数或者每页最大可查看商品数超限” */
    public static final int MAX_PAGE_SIZE = 20;

    private static final String[] SCALAR_KEYS = {
        "attribute_biz_line", "bizcode", "bucketId", "canBargain", "defaultPrice", "errorTipsMsg",
        "freebies", "itemStatus", "itemTypeStr", "quantity", "scene", "simpleItem",
        "supportBargainPrice", "topics"
    };
    private static final String[] OBJECT_KEYS = {
        "asyncSecurityInfo", "baseParams", "itemAddrDTO", "itemCatDTO", "itemGroupDTO",
        "itemPostFeeDTO", "itemPriceDTO", "itemTextDTO", "itemTopicParams", "yhbItemInfoDTO"
    };
    private static final String[] LIST_KEYS = {
        "imageInfoDOList", "itemLabelExtList", "itemProperties", "itemSkuList", "userRightsProtocols"
    };

    @Autowired
    private AccountService accountService;

    /* ------------------------------------------------------------------ */
    /* 1. 列出商品（供前端勾选）                                             */
    /* ------------------------------------------------------------------ */

    /* 聚合列表缓存：账号级 60 秒，翻页/翻回无需再请求上游 */
    private static final long LIST_CACHE_MS = 60000L;
    private static final long SELLER_IDENTITY_CACHE_MS = 600000L;
    private static final int MAX_TASKS = 20;
    private final java.util.Map<Long, java.util.Map<String, Object>> listCache =
            new ConcurrentHashMap<Long, java.util.Map<String, Object>>();
    private final ConcurrentHashMap<Long, java.util.Map<String, Object>> sellerIdentityCache =
            new ConcurrentHashMap<Long, java.util.Map<String, Object>>();
    private final ConcurrentHashMap<String, java.util.Map<String, Object>> asyncTasks =
            new ConcurrentHashMap<String, java.util.Map<String, Object>>();
    private final ExecutorService batchPool = Executors.newFixedThreadPool(2, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "xy-relist-batch");
            t.setDaemon(true);
            return t;
        }
    });
    private static final int MAX_LIST_PAGES = 50;

    @PreDestroy
    public void shutdownBatchPool() {
        this.batchPool.shutdownNow();
    }

    public Map<String, Object> listItems(Long accountId, Integer pageNumber, Integer pageSize) {
        return this.listItems(accountId, pageNumber, pageSize, null, null, Boolean.FALSE);
    }

    public Map<String, Object> listItems(Long accountId, Integer pageNumber, Integer pageSize, String itemStatusFilter) {
        return this.listItems(accountId, pageNumber, pageSize, itemStatusFilter, null, Boolean.FALSE);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> listItems(Long accountId, Integer pageNumber, Integer pageSize,
                                         String itemStatusFilter, String keyword, Boolean forceRefresh) {
        int page = pageNumber == null || pageNumber.intValue() <= 0 ? 1 : pageNumber.intValue();
        int size = pageSize == null || pageSize.intValue() <= 0 ? MAX_PAGE_SIZE : Math.min(pageSize.intValue(), MAX_PAGE_SIZE);

        Map<String, Object> resp = new LinkedHashMap<String, Object>();
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            resp.put("success", Boolean.FALSE);
            resp.put("message", "未找到账号 Cookie，请先登录");
            resp.put("items", new ArrayList<Object>());
            return resp;
        }
        if (Boolean.TRUE.equals(forceRefresh)) {
            this.listCache.remove(accountId);
            this.sellerIdentityCache.remove(accountId);
        }
        List<Map<String, Object>> all = null;
        long now = System.currentTimeMillis();
        Map<String, Object> cached = this.listCache.get(accountId);
        if (cached != null && now - ((Long) cached.get("at")).longValue() < LIST_CACHE_MS) {
            all = (List<Map<String, Object>>) cached.get("items");
        }
        if (all == null) {
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookieStr);
            String unb = cookies.get("unb");
            try {
                all = this.fetchAllItems(accountId, cookieStr, unb == null ? "" : unb);
            } catch (Exception e) {
                log.warn("【账号{}】拉取商品列表异常: {}", (Object)accountId, (Object)e.getMessage());
                resp.put("success", Boolean.FALSE);
                resp.put("message", e.getMessage() == null ? "拉取商品列表失败" : e.getMessage());
                resp.put("items", new ArrayList<Object>());
                return resp;
            }
            Map<String, Object> entry = new HashMap<String, Object>();
            entry.put("at", Long.valueOf(now));
            entry.put("items", all);
            this.listCache.put(accountId, entry);
        }
        boolean rawTruncated = all.size() >= MAX_LIST_PAGES * MAX_PAGE_SIZE;

        if (itemStatusFilter != null && !itemStatusFilter.trim().isEmpty()) {
            // 支持逗号分隔的多状态过滤，例如 "-2,-12,-3,-4" 表示任一下架/违规状态
            java.util.Set<String> wantSet = new java.util.HashSet<String>();
            String[] parts = itemStatusFilter.trim().split(",");
            for (String part : parts) {
                if (part != null && !part.trim().isEmpty()) {
                    wantSet.add(part.trim());
                }
            }
            if (!wantSet.isEmpty()) {
                List<Map<String, Object>> filtered = new ArrayList<Map<String, Object>>();
                for (Map<String, Object> it : all) {
                    if (wantSet.contains(str(it.get("itemStatus")))) {
                        filtered.add(it);
                    }
                }
                all = filtered;
            }
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase(Locale.ROOT);
            List<Map<String, Object>> filtered = new ArrayList<Map<String, Object>>();
            for (Map<String, Object> it : all) {
                String title = str(it.get("title")).toLowerCase(Locale.ROOT);
                String itemId = str(it.get("itemId")).toLowerCase(Locale.ROOT);
                if (title.contains(kw) || itemId.contains(kw)) {
                    filtered.add(it);
                }
            }
            all = filtered;
        }

        int total = all.size();
        int from = (page - 1) * size;
        List<Map<String, Object>> pageItems = new ArrayList<Map<String, Object>>();
        if (from < total) {
            int to = Math.min(from + size, total);
            pageItems.addAll(all.subList(from, to));
        }
        resp.put("success", Boolean.TRUE);
        resp.put("pageNumber", Integer.valueOf(page));
        resp.put("pageSize", Integer.valueOf(size));
        resp.put("totalCount", Integer.valueOf(total));
        resp.put("truncated", Boolean.valueOf(rawTruncated));
        resp.put("items", new ArrayList<Object>(pageItems));
        resp.put("hasMore", Boolean.valueOf(from + pageItems.size() < total));
        return resp;
    }

    /**
     * 拉全部商品：
     * 1) 默认列表（综合：在售 + 已售出）带 needGroupInfo=true，同时拿到 itemGroupList；
     * 2) 自定义分组必须 defaultGroup=false 才返回全部（含已下架 itemStatus=-3），按 nextPage 翻页；
     * 3) 按 itemId 去重，已下架排在前面。
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchAllItems(Long accountId, String cookieStr, String unb) {
        /* 鱼小铺账号优先走卖家工作台接口：能拿到普通 item.list 看不到的下架/违规/已删除全量商品 */
        List<Map<String, Object>> sellerItems = this.fetchSellerItems(accountId, cookieStr);
        if (sellerItems != null) {
            return sellerItems;
        }
        LinkedHashMap<String, Map<String, Object>> byId = new LinkedHashMap<String, Map<String, Object>>();
        Map<String, Object> firstData = null;
        int pageNo = 1;
        while (pageNo <= MAX_LIST_PAGES) {
            Map<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("needGroupInfo", Boolean.valueOf(pageNo == 1));
            dataMap.put("pageNumber", Integer.valueOf(pageNo));
            dataMap.put("pageSize", Integer.valueOf(MAX_PAGE_SIZE));
            dataMap.put("groupName", "");
            dataMap.put("groupId", "");
            dataMap.put("defaultGroup", Boolean.TRUE);
            dataMap.put("userId", unb);
            String response;
            try {
                response = XianyuApiUtils.callApi(API_ITEM_LIST, dataMap, cookieStr, SPM_CNT_LIST, SPM_PRE_LIST);
            } catch (Exception e) {
                response = null;
            }
            if (response == null || !XianyuApiUtils.isSuccess(response)) {
                String err = response == null ? "请求失败" : XianyuApiUtils.extractError(response);
                if (pageNo == 1) {
                    throw new IllegalStateException(err);
                }
                break;
            }
            Map<String, Object> data = XianyuApiUtils.extractData(response);
            if (data == null) {
                break;
            }
            if (firstData == null) {
                firstData = data;
            }
            int before = byId.size();
            this.collectCards(data, "综合", byId);
            if (!truthy(data.get("nextPage"))) {
                break;
            }
            if (pageNo > 1 && byId.size() == before) {
                break;
            }
            ++pageNo;
        }

        if (firstData != null) {
            Object groupListObj = firstData.get("itemGroupList");
            if (groupListObj instanceof List) {
                for (Object groupObj : (List<Object>) groupListObj) {
                    if (!(groupObj instanceof Map)) {
                        continue;
                    }
                    Map<String, Object> group = (Map<String, Object>) groupObj;
                    if (truthy(group.get("defaultGroup"))) {
                        continue; // 综合/在售/已售出 已由默认列表覆盖
                    }
                    int itemNumber = toInt(group.get("itemNumber"));
                    String groupId = str(group.get("groupId"));
                    String groupName = str(group.get("groupName"));
                    if (itemNumber <= 0 || groupId.isEmpty()) {
                        continue;
                    }
                    this.fetchGroupPages(accountId, groupId, groupName, cookieStr, unb, byId);
                }
            }
        }

        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>(byId.values());
        java.util.Collections.sort(out, new java.util.Comparator<Map<String, Object>>() {
            public int compare(Map<String, Object> a, Map<String, Object> b) {
                return Integer.compare(statusRank(a.get("itemStatus")), statusRank(b.get("itemStatus")));
            }
        });
        return out;
    }

    /* ---------------- 鱼小铺（seller.goofish.com）工作台接口 ---------------- */

    private String callSellerApi(String apiName, Map<String, Object> dataMap, String cookieStr) {
        Map<String, String> extraHeaders = new HashMap<String, String>();
        extraHeaders.put("Origin", "https://seller.goofish.com");
        extraHeaders.put("Referer", "https://seller.goofish.com/?site=COMMONPRO");
        extraHeaders.put("idle_site_biz_code", "COMMONPRO");
        Map<String, String> extraQuery = new HashMap<String, String>();
        extraQuery.put("idle_site_biz_code", "COMMONPRO");
        XianyuApiUtils.ApiCallResultWithHeaders r = XianyuApiUtils.callApiWithHeaders(
                apiName, dataMap, cookieStr, SPM_CNT_SELLER, null, extraHeaders, extraQuery);
        return r == null ? null : r.getBody();
    }

    private boolean isSellerAccount(Long accountId, String cookieStr) {
        if (accountId != null) {
            long now = System.currentTimeMillis();
            Map<String, Object> cached = this.sellerIdentityCache.get(accountId);
            if (cached != null && now - ((Long) cached.get("at")).longValue() < SELLER_IDENTITY_CACHE_MS) {
                return Boolean.TRUE.equals(cached.get("isSeller"));
            }
        }
        String resp = this.callSellerApi(API_SELLER_IDENTITY, new HashMap<String, Object>(), cookieStr);
        if (resp == null || !XianyuApiUtils.isSuccess(resp)) {
            return false;
        }
        Map<String, Object> root = XianyuApiUtils.extractData(resp);
        if (root == null) {
            return false;
        }
        boolean seller = false;
        Object listObj = root.get("data");
        if (listObj instanceof List) {
            for (Object o : (List<?>) listObj) {
                if (o instanceof Map && "COMMONPRO".equals(str(((Map<?, ?>) o).get("bizCode")))) {
                    seller = true;
                    break;
                }
            }
        }
        if (accountId != null) {
            Map<String, Object> entry = new HashMap<String, Object>();
            entry.put("at", Long.valueOf(System.currentTimeMillis()));
            entry.put("isSeller", Boolean.valueOf(seller));
            this.sellerIdentityCache.put(accountId, entry);
        }
        return seller;
    }

    /**
     * 鱼小铺商品全量列表（itemStatus="" 时返回全部状态：在卖/售出/下架/违规/用户删除/未认证等）。
     * 非鱼小铺账号或接口不可用时返回 null，调用方回退到普通 item.list 链路。
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchSellerItems(Long accountId, String cookieStr) {
        if (!this.isSellerAccount(accountId, cookieStr)) {
            return null;
        }
        try {
            LinkedHashMap<String, Map<String, Object>> byId = new LinkedHashMap<String, Map<String, Object>>();
            int pageNo = 1;
            while (pageNo <= MAX_LIST_PAGES) {
                Map<String, Object> dataMap = new LinkedHashMap<String, Object>();
                dataMap.put("pageNo", Integer.valueOf(pageNo));
                dataMap.put("pageSize", Integer.valueOf(MAX_PAGE_SIZE));
                dataMap.put("bizType", "commonPro");
                dataMap.put("searchRequest", "{}");
                dataMap.put("itemStatus", "");
                String response = this.callSellerApi(API_SELLER_ITEM_SEARCH, dataMap, cookieStr);
                if (response == null || !XianyuApiUtils.isSuccess(response)) {
                    if (pageNo == 1) {
                        return null;
                    }
                    break;
                }
                Map<String, Object> root = XianyuApiUtils.extractData(response);
                if (root == null || !(root.get("data") instanceof Map)) {
                    break;
                }
                Map<String, Object> data = (Map<String, Object>) root.get("data");
                Object listObj = data.get("itemSearchResponseList");
                int n = listObj instanceof List ? ((List<?>) listObj).size() : 0;
                if (listObj instanceof List) {
                    for (Object itemObj : (List<Object>) listObj) {
                        if (!(itemObj instanceof Map)) {
                            continue;
                        }
                        Map<String, Object> it = (Map<String, Object>) itemObj;
                        String itemId = str(it.get("itemId"));
                        if (itemId.isEmpty() || byId.containsKey(itemId)) {
                            continue;
                        }
                        Map<String, Object> row = new LinkedHashMap<String, Object>();
                        row.put("itemId", itemId);
                        row.put("title", str(it.get("title")));
                        row.put("itemStatus", it.get("itemStatus"));
                        String desc = str(it.get("itemStatusDesc"));
                        row.put("statusText", desc.isEmpty() ? statusText(it.get("itemStatus")) : desc);
                        row.put("price", str(it.get("reservePrice")));
                        row.put("picUrl", str(it.get("itemImageUrl")));
                        row.put("groupName", "鱼小铺");
                        byId.put(itemId, row);
                    }
                }
                if (n < MAX_PAGE_SIZE || !truthy(data.get("hasNextPage"))) {
                    break;
                }
                ++pageNo;
            }
            if (byId.isEmpty()) {
                return null;
            }
            List<Map<String, Object>> out = new ArrayList<Map<String, Object>>(byId.values());
            java.util.Collections.sort(out, new java.util.Comparator<Map<String, Object>>() {
                public int compare(Map<String, Object> a, Map<String, Object> b) {
                    return Integer.compare(statusRank(a.get("itemStatus")), statusRank(b.get("itemStatus")));
                }
            });
            return out;
        } catch (Exception e) {
            log.warn("【账号{}】鱼小铺商品列表读取异常: {}", (Object) accountId, (Object) e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private void fetchGroupPages(Long accountId, String groupId, String groupName, String cookieStr, String unb,
                                 LinkedHashMap<String, Map<String, Object>> byId) {
        int pageNo = 1;
        while (pageNo <= MAX_LIST_PAGES) {
            Map<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("needGroupInfo", Boolean.FALSE);
            dataMap.put("pageNumber", Integer.valueOf(pageNo));
            dataMap.put("pageSize", Integer.valueOf(MAX_PAGE_SIZE));
            dataMap.put("groupName", groupName);
            dataMap.put("groupId", groupId);
            dataMap.put("defaultGroup", Boolean.FALSE);
            dataMap.put("userId", unb);
            String response;
            try {
                response = XianyuApiUtils.callApi(API_ITEM_LIST, dataMap, cookieStr, SPM_CNT_LIST, SPM_PRE_LIST);
            } catch (Exception e) {
                response = null;
            }
            if (response == null || !XianyuApiUtils.isSuccess(response)) {
                log.warn("【账号{}】分组 {} 拉取商品失败: page={}", new Object[]{accountId, groupName, Integer.valueOf(pageNo)});
                break;
            }
            Map<String, Object> data = XianyuApiUtils.extractData(response);
            if (data == null) {
                break;
            }
            int before = byId.size();
            this.collectCards(data, groupName, byId);
            Object cardListObj = data.get("cardList");
            int n = cardListObj instanceof List ? ((List<?>) cardListObj).size() : 0;
            boolean hasNext = truthy(data.get("nextPage"));
            if (n < MAX_PAGE_SIZE) {
                break;
            }
            if (!hasNext && byId.size() == before) {
                break;
            }
            if (!hasNext) {
                break;
            }
            ++pageNo;
        }
    }

    @SuppressWarnings("unchecked")
    private void collectCards(Map<String, Object> data, String groupName,
                              LinkedHashMap<String, Map<String, Object>> byId) {
        Object cardListObj = data.get("cardList");
        if (!(cardListObj instanceof List)) {
            return;
        }
        for (Object cardObj : (List<Object>) cardListObj) {
            if (!(cardObj instanceof Map)) {
                continue;
            }
            Object cardDataObj = ((Map<String, Object>) cardObj).get("cardData");
            if (!(cardDataObj instanceof Map)) {
                continue;
            }
            Map<String, Object> cd = (Map<String, Object>) cardDataObj;
            String itemId = str(cd.get("id"));
            if (itemId.isEmpty()) {
                Object dp = cd.get("detailParams");
                if (dp instanceof Map) {
                    itemId = str(((Map<?, ?>) dp).get("itemId"));
                }
            }
            if (itemId.isEmpty()) {
                continue;
            }
            if (byId.containsKey(itemId)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("itemId", itemId);
            row.put("title", str(cd.get("title")));
            row.put("itemStatus", cd.get("itemStatus"));
            row.put("statusText", statusText(cd.get("itemStatus")));
            row.put("price", extractPrice(cd));
            row.put("picUrl", extractPic(cd));
            row.put("groupName", groupName == null ? "" : groupName);
            byId.put(itemId, row);
        }
    }

    private static boolean truthy(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        return "true".equalsIgnoreCase(String.valueOf(v).trim());
    }

    private static int toInt(Object v) {
        if (v == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(v).trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static int statusRank(Object st) {
        String v = str(st);
        if (v.startsWith("-")) {
            return 0; // 已下架优先
        }
        if ("0".equals(v)) {
            return 1; // 在售
        }
        if ("1".equals(v)) {
            return 2; // 已售出
        }
        return 3;
    }

    /* ------------------------------------------------------------------ */
    /* 2. 批量重新上架                                                       */
    /* ------------------------------------------------------------------ */

    public Map<String, Object> startBatchTask(final String mode, final Long accountId, final List<String> itemIds,
                                              final String itemStatus, final Boolean dryRun) {
        final List<String> deduped = this.dedupIds(itemIds);
        final String taskId = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        final Map<String, Object> task = new ConcurrentHashMap<String, Object>();
        task.put("taskId", taskId);
        task.put("mode", "downshelf".equals(mode) ? "downshelf" : "relist");
        task.put("status", "running");
        task.put("total", Integer.valueOf(deduped.size()));
        task.put("done", Integer.valueOf(0));
        task.put("succeeded", Integer.valueOf(0));
        task.put("failed", Integer.valueOf(0));
        task.put("currentItem", "");
        task.put("startedAt", Long.valueOf(System.currentTimeMillis()));
        this.pruneTasks();
        this.asyncTasks.put(taskId, task);

        this.batchPool.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    Map<String, Object> summary = "downshelf".equals(mode)
                            ? ItemRelistService.this.downshelfBatchInternal(accountId, deduped, Boolean.TRUE.equals(dryRun), task)
                            : ItemRelistService.this.relistBatchInternal(accountId, deduped, itemStatus, Boolean.TRUE.equals(dryRun), task);
                    task.put("summary", summary);
                    task.put("status", "done");
                    task.put("finishedAt", Long.valueOf(System.currentTimeMillis()));
                } catch (Throwable t) {
                    task.put("status", "error");
                    task.put("message", t.getMessage() == null ? t.toString() : t.getMessage());
                    task.put("finishedAt", Long.valueOf(System.currentTimeMillis()));
                }
            }
        });

        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("taskId", taskId);
        out.put("mode", task.get("mode"));
        out.put("status", "running");
        out.put("total", Integer.valueOf(deduped.size()));
        return out;
    }

    public Map<String, Object> getTaskStatus(String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            Map<String, Object> out = new LinkedHashMap<String, Object>();
            out.put("found", Boolean.FALSE);
            out.put("message", "缺少 taskId");
            return out;
        }
        Map<String, Object> task = this.asyncTasks.get(taskId.trim());
        if (task == null) {
            Map<String, Object> out = new LinkedHashMap<String, Object>();
            out.put("found", Boolean.FALSE);
            out.put("message", "任务不存在或已过期");
            return out;
        }
        Map<String, Object> out = new LinkedHashMap<String, Object>(task);
        out.put("found", Boolean.TRUE);
        return out;
    }

    private void pruneTasks() {
        if (this.asyncTasks.size() < MAX_TASKS) {
            return;
        }
        String oldestId = null;
        long oldestTs = Long.MAX_VALUE;
        for (Map.Entry<String, Map<String, Object>> e : this.asyncTasks.entrySet()) {
            Map<String, Object> t = e.getValue();
            if ("running".equals(t.get("status"))) {
                continue;
            }
            long ts = t.get("startedAt") instanceof Long ? ((Long) t.get("startedAt")).longValue() : 0L;
            if (ts < oldestTs) {
                oldestTs = ts;
                oldestId = e.getKey();
            }
        }
        if (oldestId != null) {
            this.asyncTasks.remove(oldestId);
        }
    }

    private List<String> dedupIds(List<String> itemIds) {
        LinkedHashSet<String> dedup = new LinkedHashSet<String>();
        if (itemIds != null) {
            for (String id : itemIds) {
                if (id != null && !id.trim().isEmpty()) {
                    dedup.add(id.trim());
                }
            }
        }
        return new ArrayList<String>(dedup);
    }

    private static boolean isRelistableStatus(String st) {
        return "-2".equals(st) || "-12".equals(st) || "-3".equals(st) || "-4".equals(st);
    }

    public Map<String, Object> relistBatch(Long accountId, List<String> itemIds, String itemStatus, Boolean dryRun) {
        return this.relistBatchInternal(accountId, this.dedupIds(itemIds), itemStatus, Boolean.TRUE.equals(dryRun), null);
    }

    private Map<String, Object> relistBatchInternal(Long accountId, List<String> ids, String itemStatus, boolean dry,
                                                    Map<String, Object> task) {
        String targetStatus = itemStatus == null || itemStatus.trim().isEmpty() ? STATUS_ON_SALE : itemStatus.trim();

        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        List<Object> results = new ArrayList<Object>();
        int success = 0;
        int failed = 0;

        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            summary.put("success", Boolean.FALSE);
            summary.put("message", "\u672a\u627e\u5230\u8d26\u53f7 Cookie\uff0c\u8bf7\u5148\u767b\u5f55");
            summary.put("results", results);
            return summary;
        }

        boolean interrupted = false;
        for (int idx = 0; idx < ids.size(); ++idx) {
            String itemId = ids.get(idx);
            Map<String, Object> one = new LinkedHashMap<String, Object>();
            one.put("itemId", itemId);
            if (task != null) {
                task.put("currentItem", itemId);
            }
            if (interrupted) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "interrupted");
                one.put("message", "任务已中断");
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            String detailResp;
            try {
                Map<String, Object> detailData = new LinkedHashMap<String, Object>();
                detailData.put("itemId", itemId);
                detailResp = XianyuApiUtils.callApi(API_EDIT_DETAIL, detailData, cookieStr, SPM_CNT_PUBLISH, SPM_PRE_PUBLISH);
            } catch (Exception e) {
                detailResp = null;
            }
            if (detailResp == null || !XianyuApiUtils.isSuccess(detailResp)) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "editDetail");
                one.put("message", detailResp == null ? "\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25" : XianyuApiUtils.extractError(detailResp));
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            Map<String, Object> detail = XianyuApiUtils.extractData(detailResp);
            if (detail == null) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "editDetail");
                one.put("message", "\u5546\u54c1\u8be6\u60c5\u4e3a\u7a7a");
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            one.put("title", str(detail.get("itemTextDTO") instanceof Map
                    ? ((Map<?, ?>)detail.get("itemTextDTO")).get("title") : null));
            one.put("beforeStatus", detail.get("itemStatus"));
            String beforeStatus = str(detail.get("itemStatus"));
            if (!isRelistableStatus(beforeStatus)) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "check");
                if (STATUS_ON_SALE.equals(beforeStatus)) {
                    one.put("message", "商品已在售，无需重新上架");
                } else if ("1".equals(beforeStatus)) {
                    one.put("message", "已售出商品不能重新上架，当前状态：" + statusText(detail.get("itemStatus")));
                } else if ("-1".equals(beforeStatus) || "-9".equals(beforeStatus)) {
                    one.put("message", "已删除商品不可恢复上架，当前状态：" + statusText(detail.get("itemStatus")));
                } else if ("-11".equals(beforeStatus)) {
                    one.put("message", "未认证商品暂不可重新上架，请先完成认证");
                } else {
                    one.put("message", "只有「已下架/违规」商品可尝试重新上架，当前状态：" + statusText(detail.get("itemStatus")));
                }
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }

            Map<String, Object> payload;
            try {
                payload = this.buildRelistPayload(detail, itemId, targetStatus);
            } catch (Exception e) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "buildPayload");
                one.put("message", String.valueOf(e.getMessage()));
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            if (dry) {
                one.put("success", Boolean.TRUE);
                one.put("stage", "dryRun");
                one.put("payloadKeys", payload.keySet());
                results.add(one);
                ++success;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            String editResp;
            try {
                editResp = XianyuApiUtils.callApi(API_EDIT, payload, cookieStr, SPM_CNT_PUBLISH, SPM_PRE_PUBLISH);
            } catch (Exception e) {
                editResp = null;
            }
            boolean ok = editResp != null && XianyuApiUtils.isSuccess(editResp);
            String err = null;
            if (!ok) {
                err = editResp == null ? "\u8bf7\u6c42\u5931\u8d25" : XianyuApiUtils.extractError(editResp);
                // PC 编辑链路拒绝（如 groupItem / 虚拟商品“暂不支持网页发布”）→ 换通用编辑链路重试
                if (err != null && (err.contains("FAIL_BIZ_PC_NOT_SUPPORT_PUBLISH_OR_EDIT")
                        || err.contains("LEAD_ITEM_NOT_SUPPORT_CURRENT_EDIT_PATH"))) {
                    try {
                        payload.put("uniqueCode", UUID.randomUUID().toString().replace("-", ""));
                        String fallbackResp = XianyuApiUtils.callApi(API_EDIT_FALLBACK, payload, cookieStr, SPM_CNT_PUBLISH, SPM_PRE_PUBLISH);
                        if (fallbackResp != null && XianyuApiUtils.isSuccess(fallbackResp)) {
                            ok = true;
                            one.put("stage", "editFallback");
                        } else if (fallbackResp != null) {
                            err = XianyuApiUtils.extractError(fallbackResp);
                        }
                    } catch (Exception e) {
                        // 保留 PC 链路原始错误
                    }
                }
            }
            one.put("success", Boolean.valueOf(ok));
            if (ok) {
                if (!one.containsKey("stage")) {
                    one.put("stage", "edit");
                }
                one.put("message", "\u91cd\u65b0\u4e0a\u67b6\u6210\u529f");
                ++success;
                log.info("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1{} \u91cd\u65b0\u4e0a\u67b6\u6210\u529f", (Object)accountId, (Object)itemId);
            } else {
                one.put("stage", "edit");
                one.put("message", err);
                ++failed;
                log.warn("\u3010\u8d26\u53f7{}\u3011\u5546\u54c1{} \u91cd\u65b0\u4e0a\u67b6\u5931\u8d25: {}", (Object)accountId, (Object)itemId, (Object)err);
            }
            results.add(one);
            this.updateTaskCounters(task, results.size(), success, failed);
            if (idx < ids.size() - 1) {
                try {
                    Thread.sleep(1500L + (long)(Math.random() * 1500.0));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    interrupted = true;
                }
            }
        }

        summary.put("success", Boolean.valueOf(failed == 0));
        summary.put("dryRun", Boolean.valueOf(dry));
        summary.put("requested", Integer.valueOf(ids.size()));
        summary.put("succeeded", Integer.valueOf(success));
        summary.put("failed", Integer.valueOf(failed));
        summary.put("targetStatus", targetStatus);
        summary.put("results", results);
        if (!dry) {
            this.listCache.remove(accountId);
        }
        return summary;
    }

    private void updateTaskCounters(Map<String, Object> task, int done, int succeeded, int failed) {
        if (task == null) {
            return;
        }
        task.put("done", Integer.valueOf(done));
        task.put("succeeded", Integer.valueOf(succeeded));
        task.put("failed", Integer.valueOf(failed));
    }

    /* ------------------------------------------------------------------ */
    /* 3. 批量下架                                                          */
    /* ------------------------------------------------------------------ */

    public Map<String, Object> downshelfBatch(Long accountId, List<String> itemIds, Boolean dryRun) {
        return this.downshelfBatchInternal(accountId, this.dedupIds(itemIds), Boolean.TRUE.equals(dryRun), null);
    }

    private Map<String, Object> downshelfBatchInternal(Long accountId, List<String> ids, boolean dry,
                                                       Map<String, Object> task) {
        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        List<Object> results = new ArrayList<Object>();
        int success = 0;
        int failed = 0;

        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            summary.put("success", Boolean.FALSE);
            summary.put("message", "未找到账号 Cookie，请先登录");
            summary.put("results", results);
            return summary;
        }

        if (this.isSellerAccount(accountId, cookieStr)) {
            Map<String, Object> sellerSummary = this.downshelfBatchSeller(accountId, ids, dry, cookieStr, task);
            if (sellerSummary != null) {
                if (!dry) {
                    this.listCache.remove(accountId);
                }
                return sellerSummary;
            }
        }

        boolean interrupted = false;
        for (int idx = 0; idx < ids.size(); ++idx) {
            String itemId = ids.get(idx);
            Map<String, Object> one = new LinkedHashMap<String, Object>();
            one.put("itemId", itemId);
            if (task != null) {
                task.put("currentItem", itemId);
            }
            if (interrupted) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "interrupted");
                one.put("message", "任务已中断");
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            String detailResp;
            try {
                Map<String, Object> detailData = new LinkedHashMap<String, Object>();
                detailData.put("itemId", itemId);
                detailResp = XianyuApiUtils.callApi(API_EDIT_DETAIL, detailData, cookieStr, SPM_CNT_PUBLISH, SPM_PRE_PUBLISH);
            } catch (Exception e) {
                detailResp = null;
            }
            if (detailResp == null || !XianyuApiUtils.isSuccess(detailResp)) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "editDetail");
                one.put("message", detailResp == null ? "获取商品详情失败" : XianyuApiUtils.extractError(detailResp));
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            Map<String, Object> detail = XianyuApiUtils.extractData(detailResp);
            if (detail == null) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "editDetail");
                one.put("message", "商品详情为空");
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            one.put("title", str(detail.get("itemTextDTO") instanceof Map
                    ? ((Map<?, ?>)detail.get("itemTextDTO")).get("title") : null));
            one.put("beforeStatus", detail.get("itemStatus"));
            if (!STATUS_ON_SALE.equals(str(detail.get("itemStatus")))) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "check");
                one.put("message", "只有「在售」商品可以下架，当前状态：" + statusText(detail.get("itemStatus")));
                results.add(one);
                ++failed;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            if (dry) {
                one.put("success", Boolean.TRUE);
                one.put("stage", "dryRun");
                results.add(one);
                ++success;
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            Map<String, Object> payload = new LinkedHashMap<String, Object>();
            payload.put("itemId", itemId);
            String downshelfResp;
            try {
                downshelfResp = XianyuApiUtils.callApi(API_DOWNSHELF, payload, cookieStr, SPM_CNT_ITEM, SPM_PRE_ITEM);
            } catch (Exception e) {
                downshelfResp = null;
            }
            boolean ok = downshelfResp != null && XianyuApiUtils.isSuccess(downshelfResp);
            one.put("success", Boolean.valueOf(ok));
            one.put("stage", "downshelf");
            if (ok) {
                one.put("message", "下架成功");
                ++success;
                log.info("【账号{}】商品{} 下架成功", (Object)accountId, (Object)itemId);
            } else {
                String err = downshelfResp == null ? "请求失败" : XianyuApiUtils.extractError(downshelfResp);
                one.put("message", err);
                ++failed;
                log.warn("【账号{}】商品{} 下架失败: {}", (Object)accountId, (Object)itemId, (Object)err);
            }
            results.add(one);
            this.updateTaskCounters(task, results.size(), success, failed);
            if (idx < ids.size() - 1) {
                try {
                    Thread.sleep(1500L + (long)(Math.random() * 1500.0));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    interrupted = true;
                }
            }
        }

        summary.put("success", Boolean.valueOf(failed == 0));
        summary.put("dryRun", Boolean.valueOf(dry));
        summary.put("requested", Integer.valueOf(ids.size()));
        summary.put("succeeded", Integer.valueOf(success));
        summary.put("failed", Integer.valueOf(failed));
        summary.put("targetStatus", "-3");
        summary.put("results", results);
        if (!dry) {
            this.listCache.remove(accountId);
        }
        return summary;
    }

    /**
     * 鱼小铺批量下架：走卖家工作台 mtop.alibaba.idle.seller.pc.item.batch.offline，
     * 一次最多 20 个商品 ID（逗号分隔）。优先复用 60 秒 listCache，避免每次重复拉全量列表。
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> downshelfBatchSeller(Long accountId, List<String> ids, boolean dry, String cookieStr,
                                                     Map<String, Object> task) {
        List<Map<String, Object>> all = null;
        Map<String, Object> cached = this.listCache.get(accountId);
        if (cached != null && System.currentTimeMillis() - ((Long) cached.get("at")).longValue() < LIST_CACHE_MS) {
            all = (List<Map<String, Object>>) cached.get("items");
        }
        if (all == null) {
            all = this.fetchSellerItems(accountId, cookieStr);
            if (all != null) {
                Map<String, Object> entry = new HashMap<String, Object>();
                entry.put("at", Long.valueOf(System.currentTimeMillis()));
                entry.put("items", all);
                this.listCache.put(accountId, entry);
            }
        }
        if (all == null) {
            return null;
        }
        Map<String, Map<String, Object>> statusById = new HashMap<String, Map<String, Object>>();
        for (Map<String, Object> it : all) {
            statusById.put(str(it.get("itemId")), it);
        }
        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        List<Object> results = new ArrayList<Object>();
        List<Map<String, Object>> eligible = new ArrayList<Map<String, Object>>();
        int success = 0;
        int failed = 0;

        for (String itemId : ids) {
            Map<String, Object> one = new LinkedHashMap<String, Object>();
            one.put("itemId", itemId);
            Map<String, Object> row = statusById.get(itemId);
            if (row == null) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "check");
                one.put("message", "未找到该商品");
                results.add(one);
                ++failed;
                continue;
            }
            one.put("title", row.get("title"));
            one.put("beforeStatus", row.get("itemStatus"));
            if (!STATUS_ON_SALE.equals(str(row.get("itemStatus")))) {
                one.put("success", Boolean.FALSE);
                one.put("stage", "check");
                one.put("message", "只有在售商品可以下架，当前状态：" + str(row.get("statusText")));
                results.add(one);
                ++failed;
                continue;
            }
            if (dry) {
                one.put("success", Boolean.TRUE);
                one.put("stage", "dryRun");
                results.add(one);
                ++success;
                continue;
            }
            eligible.add(one);
        }
        this.updateTaskCounters(task, results.size(), success, failed);

        boolean interrupted = false;
        for (int i = 0; i < eligible.size(); i += 20) {
            int end = Math.min(i + 20, eligible.size());
            List<Map<String, Object>> chunk = eligible.subList(i, end);
            if (interrupted) {
                for (Map<String, Object> one : chunk) {
                    one.put("success", Boolean.FALSE);
                    one.put("stage", "interrupted");
                    one.put("message", "任务已中断");
                    results.add(one);
                    ++failed;
                }
                this.updateTaskCounters(task, results.size(), success, failed);
                continue;
            }
            StringBuilder joint = new StringBuilder();
            for (Map<String, Object> one : chunk) {
                if (joint.length() > 0) {
                    joint.append(',');
                }
                joint.append(str(one.get("itemId")));
            }
            if (task != null) {
                task.put("currentItem", "批次 " + (i / 20 + 1) + "（" + chunk.size() + " 个）");
            }
            Map<String, Object> data = new HashMap<String, Object>();
            data.put("itemIds", joint.toString());
            String resp = this.callSellerApi(API_SELLER_BATCH_OFFLINE, data, cookieStr);
            boolean ok = resp != null && XianyuApiUtils.isSuccess(resp);
            String err = ok ? null : (resp == null ? "请求失败" : ("整批接口返回失败: " + XianyuApiUtils.extractError(resp)));
            for (Map<String, Object> one : chunk) {
                one.put("success", Boolean.valueOf(ok));
                one.put("stage", "downshelf");
                if (ok) {
                    one.put("message", "下架成功");
                    ++success;
                    log.info("【账号{}】商品{} 下架成功(鱼小铺批量)", (Object) accountId, (Object) one.get("itemId"));
                } else {
                    one.put("message", err);
                    ++failed;
                    log.warn("【账号{}】商品{} 下架失败(鱼小铺批量): {}", new Object[]{accountId, one.get("itemId"), err});
                }
                results.add(one);
            }
            this.updateTaskCounters(task, results.size(), success, failed);
            if (end < eligible.size()) {
                try {
                    Thread.sleep(800L + (long) (Math.random() * 700.0));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    interrupted = true;
                }
            }
        }

        summary.put("success", Boolean.valueOf(failed == 0));
        summary.put("dryRun", Boolean.valueOf(dry));
        summary.put("requested", Integer.valueOf(ids.size()));
        summary.put("succeeded", Integer.valueOf(success));
        summary.put("failed", Integer.valueOf(failed));
        summary.put("targetStatus", "-2");
        summary.put("results", results);
        return summary;
    }

    /* ------------------------------------------------------------------ */
    /* payload 组装（照抄 PC 发布页的字段白名单）                             */
    /* ------------------------------------------------------------------ */

    private Map<String, Object> buildRelistPayload(Map<String, Object> detail, String itemId, String itemStatus) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        for (String key : SCALAR_KEYS) {
            if (detail.containsKey(key)) {
                payload.put(key, detail.get(key));
            }
        }
        for (String key : OBJECT_KEYS) {
            if (detail.containsKey(key)) {
                payload.put(key, detail.get(key));
            }
        }
        for (String key : LIST_KEYS) {
            if (detail.containsKey(key)) {
                payload.put(key, detail.get(key));
            }
        }
        String resolvedItemId = itemId != null && !itemId.isEmpty() ? itemId : str(detail.get("itemId"));
        if (!resolvedItemId.isEmpty()) {
            payload.put("itemId", resolvedItemId);
        }
        payload.put("sourceId", resolvedItemId.isEmpty() ? "editDetail" : resolvedItemId);
        payload.put("uniqueCode", UUID.randomUUID().toString().replace("-", ""));
        payload.put("bizcode", "pcMainPublish");
        payload.put("publishScene", "pcMainPublish");
        payload.put("itemStatus", itemStatus);
        if (!payload.containsKey("quantity") || str(payload.get("quantity")).isEmpty()) {
            payload.put("quantity", "1");
        }
        if (!payload.containsKey("scene")) {
            payload.put("scene", "");
        }
        if (!payload.containsKey("itemTypeStr")) {
            payload.put("itemTypeStr", "b");
        }
        if (!payload.containsKey("asyncSecurityInfo")) {
            Map<String, Object> hit = new LinkedHashMap<String, Object>();
            hit.put("FORBIDDEN", new ArrayList<Object>());
            hit.put("WARN", new ArrayList<Object>());
            Map<String, Object> security = new LinkedHashMap<String, Object>();
            security.put("securityStrategyHitResult", hit);
            payload.put("asyncSecurityInfo", security);
        }
        // 标题兜底：部分老商品只有 desc
        Object textObj = payload.get("itemTextDTO");
        if (textObj instanceof Map) {
            Map<String, Object> text = new LinkedHashMap<String, Object>((Map<String, Object>)textObj);
            String title = str(text.get("title"));
            String desc = str(text.get("desc"));
            if (title.isEmpty() && !desc.isEmpty()) {
                String firstLine = desc.split("\n")[0];
                text.put("title", firstLine.length() > 60 ? firstLine.substring(0, 60) : firstLine);
            }
            payload.put("itemTextDTO", text);
        }
        // 布尔字段统一转字符串，服务端按字符串解析
        Object postFeeObj = payload.get("itemPostFeeDTO");
        if (postFeeObj instanceof Map) {
            Map<String, Object> postFee = new LinkedHashMap<String, Object>((Map<String, Object>)postFeeObj);
            for (String key : new String[]{"canFreeShipping", "supportFreight", "onlyTakeSelf"}) {
                if (postFee.containsKey(key)) {
                    postFee.put(key, normalizeBool(postFee.get(key)));
                }
            }
            payload.put("itemPostFeeDTO", postFee);
        }
        Object protocolsObj = payload.get("userRightsProtocols");
        if (protocolsObj instanceof List) {
            List<Object> normalized = new ArrayList<Object>();
            for (Object protocolObj : (List<?>)protocolsObj) {
                if (!(protocolObj instanceof Map)) {
                    continue;
                }
                Map<String, Object> protocol = new LinkedHashMap<String, Object>((Map<String, Object>)protocolObj);
                if (protocol.containsKey("enable")) {
                    protocol.put("enable", normalizeBool(protocol.get("enable")));
                }
                normalized.add(protocol);
            }
            payload.put("userRightsProtocols", normalized);
        }
        return payload;
    }

    private static String normalizeBool(Object value) {
        if (value instanceof Boolean) {
            return ((Boolean)value).booleanValue() ? "true" : "false";
        }
        if (value instanceof String) {
            return "true".equalsIgnoreCase(((String)value).trim()) ? "true" : "false";
        }
        return value == null ? "false" : "true";
    }

    /* ------------------------------------------------------------------ */
    /* 小工具                                                               */
    /* ------------------------------------------------------------------ */

    private static String extractPrice(Map<String, Object> cardData) {
        Object priceInfo = cardData.get("priceInfo");
        if (priceInfo instanceof Map) {
            Object price = ((Map<?, ?>)priceInfo).get("price");
            if (price != null) {
                return str(price);
            }
        }
        Object dp = cardData.get("detailParams");
        if (dp instanceof Map) {
            return str(((Map<?, ?>)dp).get("soldPrice"));
        }
        return "";
    }

    private static String extractPic(Map<String, Object> cardData) {
        Object picInfo = cardData.get("picInfo");
        if (picInfo instanceof Map) {
            Object url = ((Map<?, ?>)picInfo).get("picUrl");
            if (url != null) {
                return str(url);
            }
        }
        Object dp = cardData.get("detailParams");
        if (dp instanceof Map) {
            return str(((Map<?, ?>)dp).get("picUrl"));
        }
        return "";
    }

    private static String statusText(Object itemStatus) {
        if (itemStatus == null) {
            return "未知";
        }
        String v = String.valueOf(itemStatus).trim();
        if ("0".equals(v)) {
            return "在售";
        }
        if ("1".equals(v)) {
            return "已售出";
        }
        if ("-2".equals(v) || "-12".equals(v)) {
            return "已下架";
        }
        if ("-3".equals(v) || "-4".equals(v)) {
            return "违规";
        }
        if ("-1".equals(v)) {
            return "用户删除";
        }
        if ("-11".equals(v)) {
            return "未认证";
        }
        if ("-9".equals(v)) {
            return "已删除";
        }
        if ("2".equals(v)) {
            return "交易中";
        }
        return "状态" + v;
    }

    private static String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }
}
