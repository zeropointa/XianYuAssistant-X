/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.controller.dto.ItemDTO;
import com.feijimiao.xianyuassistant.controller.dto.SyncProgressRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.GoodsInfoService;
import com.feijimiao.xianyuassistant.service.GoodsSkuPropertyService;
import com.feijimiao.xianyuassistant.service.GoodsSkuService;
import com.feijimiao.xianyuassistant.service.ItemDetailSyncService;
import com.feijimiao.xianyuassistant.utils.ItemDetailUtils;
import com.feijimiao.xianyuassistant.utils.XianyuApiUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ItemDetailSyncServiceImpl
implements ItemDetailSyncService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ItemDetailSyncServiceImpl.class);
    @Autowired
    private AccountService accountService;
    @Autowired
    private GoodsInfoService goodsInfoService;
    @Autowired
    private GoodsSkuService goodsSkuService;
    @Autowired
    private GoodsSkuPropertyService goodsSkuPropertyService;
    @Autowired
    private ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, SyncProgress> progressMap = new ConcurrentHashMap();
    private final ConcurrentHashMap<Long, String> accountSyncMap = new ConcurrentHashMap();

    @Override
    public String startSync(Long accountId, List<ItemDTO> items) {
        if (this.isSyncing(accountId)) {
            String existingSyncId = this.accountSyncMap.get(accountId);
            log.info("\u8d26\u53f7\u5df2\u6709\u540c\u6b65\u4efb\u52a1\u8fdb\u884c\u4e2d: accountId={}, syncId={}", (Object)accountId, (Object)existingSyncId);
            return existingSyncId;
        }
        String syncId = UUID.randomUUID().toString();
        SyncProgress progress = new SyncProgress();
        progress.syncId = syncId;
        progress.accountId = accountId;
        progress.totalCount = items.size();
        progress.startTime = System.currentTimeMillis();
        this.progressMap.put(syncId, progress);
        this.accountSyncMap.put(accountId, syncId);
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        this.executeSync(syncId, accountId, items, cookieStr);
        log.info("\u542f\u52a8\u5f02\u6b65\u8be6\u60c5\u540c\u6b65: syncId={}, accountId={}, itemCount={}", new Object[]{syncId, accountId, items.size()});
        return syncId;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Async
    public void executeSync(String syncId, Long accountId, List<ItemDTO> items, String cookieStr) {
        SyncProgress progress = this.progressMap.get(syncId);
        if (progress == null) {
            log.error("\u540c\u6b65\u8fdb\u5ea6\u4e0d\u5b58\u5728: syncId={}", (Object)syncId);
            return;
        }
        try {
            for (ItemDTO item : items) {
                String itemId;
                if (progress.cancelled) {
                    progress.message = "\u540c\u6b65\u5df2\u53d6\u6d88";
                    break;
                }
                String string = itemId = item.getDetailParams() != null ? item.getDetailParams().getItemId() : item.getId();
                if (itemId == null || itemId.isEmpty()) {
                    ++progress.completedCount;
                    ++progress.failedCount;
                    continue;
                }
                progress.currentItemId = itemId;
                try {
                    Thread.sleep(new Random().nextInt(501));
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                boolean success = this.fetchAndSaveDetail(itemId, cookieStr, accountId);
                ++progress.completedCount;
                if (success) {
                    ++progress.successCount;
                } else {
                    ++progress.failedCount;
                }
                progress.message = String.format("\u540c\u6b65\u8fdb\u5ea6: %d/%d", progress.completedCount, progress.totalCount);
            }
            progress.isCompleted = true;
            progress.isRunning = false;
            progress.currentItemId = null;
            progress.message = String.format("\u540c\u6b65\u5b8c\u6210: \u6210\u529f%d, \u5931\u8d25%d", progress.successCount, progress.failedCount);
        }
        catch (Exception e) {
            log.error("\u5f02\u6b65\u540c\u6b65\u5f02\u5e38: syncId={}", (Object)syncId, (Object)e);
            progress.isCompleted = true;
            progress.isRunning = false;
            progress.message = "\u540c\u6b65\u5931\u8d25: " + e.getMessage();
        }
        finally {
            this.accountSyncMap.remove(accountId);
        }
    }

    private boolean fetchAndSaveDetail(String itemId, String cookieStr, Long accountId) {
        try {
            List<XianyuGoodsSku> skuList;
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("itemId", itemId);
            String response = XianyuApiUtils.callApi("mtop.taobao.idle.pc.detail", dataMap, cookieStr);
            if (response == null) {
                log.warn("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25\uff0c\u54cd\u5e94\u4e3a\u7a7a: itemId={}", (Object)itemId);
                return false;
            }
            log.info("mtop.taobao.idle.pc.detail \u5b8c\u6574\u54cd\u5e94: itemId={}, response={}", (Object)itemId, (Object)response);
            String extractedDesc = this.extractDescFromDetailJson(response);
            if (extractedDesc != null && !extractedDesc.isEmpty()) {
                this.goodsInfoService.updateDetailInfo(accountId, itemId, extractedDesc);
            }
            if (!(skuList = ItemDetailUtils.extractSkuList(response)).isEmpty()) {
                this.goodsSkuService.saveSkus(itemId, accountId, skuList);
                this.goodsInfoService.updateSkuCount(accountId, itemId, skuList.size());
                List<XianyuGoodsSkuProperty> propertyList = ItemDetailUtils.extractSkuPropertyList(response);
                if (!propertyList.isEmpty()) {
                    this.goodsSkuPropertyService.saveProperties(itemId, accountId, propertyList);
                }
            } else {
                this.goodsSkuService.deleteByAccountIdAndXyGoodsId(accountId, itemId);
                this.goodsSkuPropertyService.deleteByAccountIdAndXyGoodsId(accountId, itemId);
                this.goodsInfoService.updateSkuCount(accountId, itemId, 0);
            }
            log.debug("\u5546\u54c1\u8be6\u60c5\u540c\u6b65\u6210\u529f: itemId={}", (Object)itemId);
            return true;
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5f02\u5e38: itemId={}", (Object)itemId, (Object)e);
            return false;
        }
    }

    @Override
    public boolean syncSingleItem(Long accountId, String itemId) {
        if (accountId == null || itemId == null || itemId.isEmpty()) {
            log.warn("\u540c\u6b65\u5355\u4e2a\u5546\u54c1\u53c2\u6570\u65e0\u6548: accountId={}, itemId={}", (Object)accountId, (Object)itemId);
            return false;
        }
        String cookieStr = this.accountService.getCookieByAccountId(accountId);
        if (cookieStr == null || cookieStr.isEmpty()) {
            log.warn("\u8d26\u53f7Cookie\u4e0d\u5b58\u5728: accountId={}", (Object)accountId);
            return false;
        }
        log.info("\u540c\u6b65\u5355\u4e2a\u5546\u54c1: accountId={}, itemId={}", (Object)accountId, (Object)itemId);
        return this.fetchAndSaveDetail(itemId, cookieStr, accountId);
    }

    private String extractDescFromDetailJson(String detailJson) {
        try {
            JsonNode rootNode = this.objectMapper.readTree(detailJson);
            JsonNode dataNode = rootNode.get("data");
            if (dataNode == null || dataNode.isNull()) {
                log.warn("\u672a\u627e\u5230data\u5b57\u6bb5");
                return null;
            }
            JsonNode itemDONode = dataNode.get("itemDO");
            if (itemDONode == null || itemDONode.isNull()) {
                log.warn("\u672a\u627e\u5230itemDO\u5b57\u6bb5");
                return null;
            }
            JsonNode descNode = itemDONode.get("desc");
            if (descNode != null && !descNode.isNull()) {
                return descNode.asText();
            }
            log.warn("itemDO\u4e2d\u672a\u627e\u5230desc\u5b57\u6bb5");
            return null;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790\u5546\u54c1\u8be6\u60c5JSON\u5931\u8d25", (Throwable)e);
            return null;
        }
    }

    @Override
    public SyncProgressRespDTO getProgress(String syncId) {
        SyncProgress progress = this.progressMap.get(syncId);
        if (progress == null) {
            return null;
        }
        SyncProgressRespDTO dto = new SyncProgressRespDTO();
        dto.setSyncId(progress.syncId);
        dto.setAccountId(progress.accountId);
        dto.setTotalCount(progress.totalCount);
        dto.setCompletedCount(progress.completedCount);
        dto.setSuccessCount(progress.successCount);
        dto.setFailedCount(progress.failedCount);
        dto.setIsCompleted(progress.isCompleted);
        dto.setIsRunning(progress.isRunning);
        dto.setCurrentItemId(progress.currentItemId);
        dto.setMessage(progress.message);
        dto.setStartTime(progress.startTime);
        if (progress.completedCount > 0 && progress.totalCount > 0) {
            long elapsed = System.currentTimeMillis() - progress.startTime;
            long avgTimePerItem = elapsed / (long)progress.completedCount;
            long remainingItems = progress.totalCount - progress.completedCount;
            dto.setEstimatedRemainingTime(avgTimePerItem * remainingItems);
        }
        return dto;
    }

    @Override
    public void cancelSync(String syncId) {
        SyncProgress progress = this.progressMap.get(syncId);
        if (progress != null) {
            progress.cancelled = true;
            progress.message = "\u6b63\u5728\u53d6\u6d88\u540c\u6b65...";
            log.info("\u53d6\u6d88\u540c\u6b65: syncId={}", (Object)syncId);
        }
    }

    @Override
    public boolean isSyncing(Long accountId) {
        String syncId = this.accountSyncMap.get(accountId);
        if (syncId == null) {
            return false;
        }
        SyncProgress progress = this.progressMap.get(syncId);
        return progress != null && progress.isRunning && !progress.isCompleted;
    }

    private static class SyncProgress {
        String syncId;
        Long accountId;
        int totalCount;
        int completedCount = 0;
        int successCount = 0;
        int failedCount = 0;
        boolean isCompleted = false;
        boolean isRunning = true;
        String currentItemId = null;
        String message = "\u540c\u6b65\u4e2d...";
        long startTime;
        boolean cancelled = false;

        private SyncProgress() {
        }
    }
}

