/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AllItemsReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteItemReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteItemRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDetailReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDetailRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListFromDbReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListFromDbRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemWithConfigDTO;
import com.feijimiao.xianyuassistant.controller.dto.RagAutoReplyConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.RagAutoReplyConfigRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.RefreshItemsRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoDeliveryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoDeliveryRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoReplyReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoReplyRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateRagAutoReplyConfigReqDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSku;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsSkuProperty;
import com.feijimiao.xianyuassistant.exception.BusinessException;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.service.AutoDeliveryService;
import com.feijimiao.xianyuassistant.service.GoodsInfoService;
import com.feijimiao.xianyuassistant.service.GoodsSkuPropertyService;
import com.feijimiao.xianyuassistant.service.GoodsSkuService;
import com.feijimiao.xianyuassistant.service.ItemDetailSyncService;
import com.feijimiao.xianyuassistant.service.ItemService;
import com.feijimiao.xianyuassistant.utils.HumanLikeDelayUtils;
import com.feijimiao.xianyuassistant.utils.ItemDetailUtils;
import com.feijimiao.xianyuassistant.utils.XianyuApiUtils;
import com.feijimiao.xianyuassistant.utils.XianyuSignUtils;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ItemServiceImpl
implements ItemService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ItemServiceImpl.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private AccountService accountService;
    @Autowired
    private GoodsInfoService goodsInfoService;
    @Autowired
    private GoodsSkuService goodsSkuService;
    @Autowired
    private GoodsSkuPropertyService goodsSkuPropertyService;
    @Autowired
    private AutoDeliveryService autoDeliveryService;
    @Autowired
    private ItemDetailSyncService itemDetailSyncService;
    @Autowired
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;

    private ResultObject<ItemListRespDTO> getItemList(ItemListReqDTO reqDTO) {
        try {
            log.info("\u5f00\u59cb\u83b7\u53d6\u5546\u54c1\u5217\u8868: {}", (Object)reqDTO);
            String cookiesStr = this.getCookieFromDb(reqDTO.getCookieId());
            if (cookiesStr == null || cookiesStr.isEmpty()) {
                log.error("\u672a\u627e\u5230\u8d26\u53f7Cookie: cookieId={}", (Object)reqDTO.getCookieId());
                return ResultObject.failed("\u672a\u627e\u5230\u8d26\u53f7Cookie");
            }
            log.info("Cookie\u83b7\u53d6\u6210\u529f\uff0c\u957f\u5ea6: {}", (Object)cookiesStr.length());
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookiesStr);
            if (!cookies.containsKey("_m_h5_tk") || cookies.get("_m_h5_tk").isEmpty()) {
                log.error("Cookie\u4e2d\u7f3a\u5c11_m_h5_tk\u5b57\u6bb5\uff01\u8bf7\u91cd\u65b0\u767b\u5f55");
                return ResultObject.failed("Cookie\u4e2d\u7f3a\u5c11_m_h5_tk\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55");
            }
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("needGroupInfo", false);
            dataMap.put("pageNumber", reqDTO.getPageNumber());
            dataMap.put("pageSize", reqDTO.getPageSize());
            dataMap.put("groupName", "\u5728\u552e");
            dataMap.put("groupId", "58877261");
            dataMap.put("defaultGroup", true);
            dataMap.put("userId", cookies.get("unb"));
            log.info("\u8c03\u7528\u5546\u54c1\u5217\u8868API: pageNumber={}, pageSize={}", (Object)reqDTO.getPageNumber(), (Object)reqDTO.getPageSize());
            String response = XianyuApiUtils.callApi("mtop.idle.web.xyh.item.list", dataMap, cookiesStr, "a21ybx.im.0.0", "a21ybx.collection.menu.1.272b5141NafCNK");
            if (response == null) {
                log.error("API\u8c03\u7528\u5931\u8d25\uff1a\u54cd\u5e94\u4e3a\u7a7a");
                return ResultObject.failed("\u8bf7\u6c42\u95f2\u9c7cAPI\u5931\u8d25");
            }
            log.info("API\u8c03\u7528\u6210\u529f\uff0c\u54cd\u5e94\u957f\u5ea6: {}", (Object)response.length());
            log.info("API\u54cd\u5e94\u5b8c\u6574\u5185\u5bb9: {}", (Object)response);
            log.info("\u5f00\u59cb\u89e3\u6790\u54cd\u5e94JSON...");
            Map responseMap = (Map)this.objectMapper.readValue(response, Map.class);
            log.info("JSON\u89e3\u6790\u6210\u529f\uff0c\u54cd\u5e94\u5b57\u6bb5: {}", responseMap.keySet());
            ItemListRespDTO respDTO = this.parseItemListResponse(responseMap, reqDTO.getPageNumber(), reqDTO.getPageSize());
            log.info("\u54cd\u5e94\u89e3\u6790\u5b8c\u6210\uff0csuccess={}, \u5546\u54c1\u6570\u91cf={}", (Object)respDTO.getSuccess(), (Object)respDTO.getCurrentCount());
            if (respDTO.getSuccess().booleanValue()) {
                log.info("\u83b7\u53d6\u5546\u54c1\u5217\u8868\u6210\u529f: cookieId={}, \u5546\u54c1\u6570\u91cf={}", (Object)reqDTO.getCookieId(), (Object)respDTO.getCurrentCount());
                if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
                    try {
                        Long accountId = this.getAccountIdFromCookieId(reqDTO.getCookieId());
                        int savedCount = this.goodsInfoService.batchSaveOrUpdateGoodsInfo(respDTO.getItems(), accountId);
                        log.info("\u5546\u54c1\u4fe1\u606f\u5df2\u4fdd\u5b58\u5230\u6570\u636e\u5e93: \u6210\u529f\u6570\u91cf={}, accountId={}", (Object)savedCount, (Object)accountId);
                    }
                    catch (Exception e) {
                        log.error("\u4fdd\u5b58\u5546\u54c1\u4fe1\u606f\u5230\u6570\u636e\u5e93\u5931\u8d25", (Throwable)e);
                    }
                }
                return ResultObject.success(respDTO);
            }
            log.error("\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5931\u8d25: success=false");
            return ResultObject.failed("\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5931\u8d25");
        }
        catch (BusinessException e) {
            log.error("\u4e1a\u52a1\u5f02\u5e38: cookieId={}, message={}", (Object)reqDTO.getCookieId(), (Object)e.getMessage());
            if (e.getMessage().contains("\u4ee4\u724c\u5df2\u8fc7\u671f")) {
                try {
                    Long accountId = this.getAccountIdFromCookieId(reqDTO.getCookieId());
                    if (accountId != null) {
                        this.accountService.updateCookieStatus(accountId, 2);
                        log.info("\u5df2\u66f4\u65b0Cookie\u72b6\u6001\u4e3a\u8fc7\u671f: accountId={}", (Object)accountId);
                    }
                }
                catch (Exception ex) {
                    log.error("\u66f4\u65b0Cookie\u72b6\u6001\u5931\u8d25: cookieId={}", (Object)reqDTO.getCookieId(), (Object)ex);
                }
            }
            throw e;
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5f02\u5e38: cookieId={}", (Object)reqDTO.getCookieId(), (Object)e);
            return ResultObject.failed("\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5f02\u5e38: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<RefreshItemsRespDTO> refreshItems(AllItemsReqDTO reqDTO) {
        try {
            log.info("\u5f00\u59cb\u5237\u65b0\u5546\u54c1\u6570\u636e: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            if (reqDTO.getXianyuAccountId() == null) {
                log.error("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            String cookieStr = this.accountService.getCookieByAccountId(reqDTO.getXianyuAccountId());
            if (cookieStr == null || cookieStr.isEmpty()) {
                log.error("\u672a\u627e\u5230\u8d26\u53f7Cookie: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
                return ResultObject.failed("\u672a\u627e\u5230\u8d26\u53f7Cookie\uff0c\u8bf7\u5148\u767b\u5f55");
            }
            log.info("\u83b7\u53d6\u8d26\u53f7Cookie\u6210\u529f: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            RefreshItemsRespDTO respDTO = new RefreshItemsRespDTO();
            respDTO.setSuccess(false);
            respDTO.setUpdatedItemIds(new ArrayList<String>());
            ArrayList<ItemDTO> allItems = new ArrayList<ItemDTO>();
            int pageNumber = 1;
            while (true) {
                if (reqDTO.getMaxPages() != null && reqDTO.getMaxPages() > 0 && pageNumber > reqDTO.getMaxPages()) {
                    log.info("\u8fbe\u5230\u6700\u5927\u9875\u6570\u9650\u5236: {}", (Object)reqDTO.getMaxPages());
                    break;
                }
                ItemListReqDTO pageReqDTO = new ItemListReqDTO();
                pageReqDTO.setCookieId(String.valueOf(reqDTO.getXianyuAccountId()));
                pageReqDTO.setPageNumber(pageNumber);
                pageReqDTO.setPageSize(reqDTO.getPageSize());
                ResultObject<ItemListRespDTO> pageResult = this.getItemList(pageReqDTO);
                if (pageResult.getCode() != 200 || pageResult.getData() == null || !pageResult.getData().getSuccess().booleanValue()) {
                    log.error("\u83b7\u53d6\u7b2c{}\u9875\u5931\u8d25", (Object)pageNumber);
                    if (pageNumber != 1) break;
                    return ResultObject.failed(pageResult.getMsg() != null ? pageResult.getMsg() : "\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5931\u8d25");
                }
                ItemListRespDTO pageData = pageResult.getData();
                if (pageData.getItems() == null || pageData.getItems().isEmpty()) {
                    log.info("\u7b2c{}\u9875\u6ca1\u6709\u6570\u636e\uff0c\u5237\u65b0\u5b8c\u6210", (Object)pageNumber);
                    break;
                }
                allItems.addAll(pageData.getItems());
                log.info("\u7b2c{}\u9875\u83b7\u53d6\u5230{}\u4e2a\u5546\u54c1", (Object)pageNumber, (Object)pageData.getItems().size());
                if (pageData.getItems().size() < reqDTO.getPageSize()) {
                    log.info("\u7b2c{}\u9875\u5546\u54c1\u6570\u91cf({})\u5c11\u4e8e\u9875\u9762\u5927\u5c0f({})\uff0c\u5237\u65b0\u5b8c\u6210", new Object[]{pageNumber, pageData.getItems().size(), reqDTO.getPageSize()});
                    break;
                }
                ++pageNumber;
                log.debug("\u6a21\u62df\u4eba\u5de5\u7ffb\u9875\u5ef6\u8fdf...");
                HumanLikeDelayUtils.pageScrollDelay();
            }
            respDTO.setTotalCount(allItems.size());
            if (!allItems.isEmpty()) {
                Long accountId = reqDTO.getXianyuAccountId();
                HashSet<String> remoteItemIds = new HashSet<String>();
                for (ItemDTO item : allItems) {
                    if (item.getDetailParams() == null || item.getDetailParams().getItemId() == null) continue;
                    remoteItemIds.add(item.getDetailParams().getItemId());
                }
                this.goodsInfoService.markOfflineIfNotInRemote(accountId, remoteItemIds);
                for (ItemDTO item : allItems) {
                    try {
                        if (!this.goodsInfoService.saveOrUpdateGoodsInfo(item, accountId) || item.getDetailParams() == null || item.getDetailParams().getItemId() == null) continue;
                        respDTO.getUpdatedItemIds().add(item.getDetailParams().getItemId());
                    }
                    catch (Exception e) {
                        log.error("\u4fdd\u5b58\u5546\u54c1\u5931\u8d25: itemId={}", (Object)(item.getDetailParams() != null ? item.getDetailParams().getItemId() : "null"), (Object)e);
                    }
                }
                respDTO.setSuccessCount(respDTO.getUpdatedItemIds().size());
                respDTO.setSuccess(true);
                respDTO.setMessage("\u5237\u65b0\u6210\u529f");
                String syncId = this.itemDetailSyncService.startSync(reqDTO.getXianyuAccountId(), allItems);
                respDTO.setSyncId(syncId);
                log.info("\u5237\u65b0\u5546\u54c1\u6570\u636e\u5b8c\u6210: xianyuAccountId={}, \u603b\u6570={}, \u6210\u529f={}, syncId={}", new Object[]{reqDTO.getXianyuAccountId(), respDTO.getTotalCount(), respDTO.getSuccessCount(), syncId});
            } else {
                respDTO.setSuccessCount(0);
                respDTO.setMessage("\u6ca1\u6709\u83b7\u53d6\u5230\u5546\u54c1\u6570\u636e");
                log.warn("\u5237\u65b0\u5546\u54c1\u6570\u636e\u5b8c\u6210\uff0c\u4f46\u6ca1\u6709\u83b7\u53d6\u5230\u4efb\u4f55\u5546\u54c1");
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u5237\u65b0\u5546\u54c1\u6570\u636e\u5f02\u5e38: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId(), (Object)e);
            return ResultObject.failed("\u5237\u65b0\u5546\u54c1\u6570\u636e\u5f02\u5e38: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<ItemListFromDbRespDTO> getItemsFromDb(ItemListFromDbReqDTO reqDTO) {
        try {
            List<XianyuGoodsInfo> pagedItems;
            boolean onlyOnSale;
            int totalCount;
            int totalPage;
            int pageNum;
            String keyword = reqDTO.getKeyword() == null ? null : reqDTO.getKeyword().trim();
            if (keyword != null && keyword.isEmpty()) {
                keyword = null;
            }
            String deliveryFilter = reqDTO.getDeliveryFilter() == null ? null : reqDTO.getDeliveryFilter().trim();
            if (deliveryFilter != null && deliveryFilter.isEmpty()) {
                deliveryFilter = null;
            }
            log.info("\u4ece\u6570\u636e\u5e93\u83b7\u53d6\u5546\u54c1\u5217\u8868: onlyOnSale={}, xianyuAccountId={}, pageNum={}, pageSize={}, keyword={}, filter={}", new Object[]{reqDTO.getOnlyOnSale(), reqDTO.getXianyuAccountId(), reqDTO.getPageNum(), reqDTO.getPageSize(), keyword, deliveryFilter});
            int rawPageSize = reqDTO.getPageSize() != null ? reqDTO.getPageSize() : 20;
            int pageSize = Math.max(1, Math.min(rawPageSize, 200));
            int n = pageNum = reqDTO.getPageNum() != null ? reqDTO.getPageNum() : 1;
            if (pageNum < 1) {
                pageNum = 1;
            }
            if ((totalPage = (int)Math.ceil((double)(totalCount = (onlyOnSale = reqDTO.getOnlyOnSale() == null || reqDTO.getOnlyOnSale() != false) ? this.goodsInfoService.countByStatusAndAccountId(0, reqDTO.getXianyuAccountId(), keyword, deliveryFilter) : this.goodsInfoService.countByAccountId(reqDTO.getXianyuAccountId(), keyword, deliveryFilter)) / (double)pageSize)) == 0) {
                totalPage = 1;
            }
            if (pageNum > totalPage && totalPage > 0) {
                pageNum = totalPage;
            }
            if ((pagedItems = onlyOnSale ? this.goodsInfoService.listByStatusAndAccountId(0, reqDTO.getXianyuAccountId(), keyword, deliveryFilter, pageNum, pageSize) : this.goodsInfoService.listByAccountId(reqDTO.getXianyuAccountId(), keyword, deliveryFilter, pageNum, pageSize)) == null) {
                pagedItems = new ArrayList<XianyuGoodsInfo>();
            }
            ArrayList<ItemWithConfigDTO> itemsWithConfig = new ArrayList<ItemWithConfigDTO>();
            for (XianyuGoodsInfo item : pagedItems) {
                ItemWithConfigDTO itemWithConfig = new ItemWithConfigDTO();
                itemWithConfig.setItem(item);
                if (item.getXianyuAccountId() != null) {
                    XianyuGoodsConfig config = this.autoDeliveryService.getGoodsConfig(item.getXianyuAccountId(), item.getXyGoodId());
                    if (config != null) {
                        itemWithConfig.setXianyuAutoDeliveryOn(config.getXianyuAutoDeliveryOn());
                        itemWithConfig.setXianyuAutoReplyOn(config.getXianyuAutoReplyOn());
                        itemWithConfig.setXianyuAutoReplyContextOn(config.getXianyuAutoReplyContextOn());
                        itemWithConfig.setXianyuKeywordReplyOn(config.getXianyuKeywordReplyOn());
                        itemWithConfig.setHumanInterventionOn(config.getHumanInterventionOn());
                        itemWithConfig.setHumanInterventionMinutes(config.getHumanInterventionMinutes());
                    } else {
                        itemWithConfig.setXianyuAutoDeliveryOn(0);
                        itemWithConfig.setXianyuAutoReplyOn(0);
                        itemWithConfig.setXianyuAutoReplyContextOn(0);
                        itemWithConfig.setXianyuKeywordReplyOn(0);
                        itemWithConfig.setHumanInterventionOn(0);
                        itemWithConfig.setHumanInterventionMinutes(10);
                    }
                    XianyuGoodsAutoDeliveryConfig deliveryConfig = this.autoDeliveryService.getAutoDeliveryConfig(item.getXianyuAccountId(), item.getXyGoodId());
                    if (deliveryConfig != null) {
                        itemWithConfig.setAutoDeliveryType(deliveryConfig.getDeliveryMode());
                        itemWithConfig.setAutoDeliveryContent(deliveryConfig.getAutoDeliveryContent());
                    }
                } else {
                    itemWithConfig.setXianyuAutoDeliveryOn(0);
                    itemWithConfig.setXianyuAutoReplyOn(0);
                    itemWithConfig.setXianyuAutoReplyContextOn(0);
                    itemWithConfig.setXianyuKeywordReplyOn(0);
                    itemWithConfig.setHumanInterventionOn(0);
                    itemWithConfig.setHumanInterventionMinutes(10);
                }
                itemsWithConfig.add(itemWithConfig);
            }
            ItemListFromDbRespDTO respDTO = new ItemListFromDbRespDTO();
            respDTO.setItemsWithConfig(itemsWithConfig);
            respDTO.setTotalCount(totalCount);
            respDTO.setPageNum(pageNum);
            respDTO.setPageSize(pageSize);
            respDTO.setTotalPage(totalPage);
            log.info("\u5206\u9875\u4fe1\u606f: totalCount={}, pageNum={}, pageSize={}, totalPage={}", new Object[]{totalCount, pageNum, pageSize, totalPage});
            log.info("\u4ece\u6570\u636e\u5e93\u83b7\u53d6\u5546\u54c1\u5217\u8868\u6210\u529f: \u603b\u6570={}, \u5f53\u524d\u9875={}, \u6bcf\u9875={}, \u603b\u9875\u6570={}", new Object[]{totalCount, pageNum, pageSize, totalPage});
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u4ece\u6570\u636e\u5e93\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u5546\u54c1\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<ItemDetailRespDTO> getItemDetail(ItemDetailReqDTO reqDTO) {
        try {
            if (reqDTO.getXyGoodId() == null || reqDTO.getXyGoodId().isBlank()) {
                return ResultObject.validateFailed("\u5546\u54c1ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            log.info("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5: xyGoodId={}, xianyuAccountId={}, cookieId={}", new Object[]{reqDTO.getXyGoodId(), reqDTO.getXianyuAccountId(), reqDTO.getCookieId()});
            Long accountId = null;
            if (reqDTO.getXianyuAccountId() != null && reqDTO.getXianyuAccountId() > 0L) {
                accountId = reqDTO.getXianyuAccountId();
            } else if (reqDTO.getCookieId() != null && !reqDTO.getCookieId().isBlank()) {
                accountId = this.getAccountIdFromCookieId(reqDTO.getCookieId());
            }
            if (accountId == null || accountId <= 0L) {
                return ResultObject.validateFailed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a\u6216\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            XianyuGoodsInfo item = this.goodsInfoService.getByAccountIdAndXyGoodId(accountId, reqDTO.getXyGoodId());
            if (item == null) {
                return ResultObject.failed("\u5546\u54c1\u4e0d\u5b58\u5728");
            }
            boolean needFetchDetail = false;
            if (item.getDetailInfo() == null || item.getDetailInfo().isEmpty()) {
                log.info("\u5546\u54c1\u8be6\u60c5\u4e3a\u7a7a\uff0c\u9700\u8981\u83b7\u53d6: xyGoodId={}", (Object)reqDTO.getXyGoodId());
                needFetchDetail = true;
            } else if (reqDTO.getCookieId() != null && !reqDTO.getCookieId().isEmpty()) {
                log.info("\u63d0\u4f9b\u4e86cookieId\uff0c\u5c1d\u8bd5\u66f4\u65b0\u5546\u54c1\u8be6\u60c5: xyGoodId={}", (Object)reqDTO.getXyGoodId());
                needFetchDetail = true;
            }
            if (needFetchDetail) {
                String cookieIdToUse = reqDTO.getCookieId();
                if (cookieIdToUse == null || cookieIdToUse.isEmpty()) {
                    if (item.getXianyuAccountId() != null) {
                        cookieIdToUse = String.valueOf(item.getXianyuAccountId());
                        log.info("\u4f7f\u7528\u5546\u54c1\u5173\u8054\u7684\u8d26\u53f7ID\u83b7\u53d6\u8be6\u60c5: xyGoodId={}, accountId={}", (Object)reqDTO.getXyGoodId(), (Object)item.getXianyuAccountId());
                    } else {
                        log.warn("\u5546\u54c1\u672a\u5173\u8054\u8d26\u53f7\u4e14\u672a\u63d0\u4f9bcookieId\uff0c\u65e0\u6cd5\u83b7\u53d6\u8be6\u60c5: xyGoodId={}", (Object)reqDTO.getXyGoodId());
                        ItemDetailRespDTO respDTO = new ItemDetailRespDTO();
                        respDTO.setItemWithConfig(this.buildItemWithConfig(item));
                        return ResultObject.failed("\u5546\u54c1\u8be6\u60c5\u4e3a\u7a7a\uff0c\u4e14\u5546\u54c1\u672a\u5173\u8054\u8d26\u53f7\uff0c\u8bf7\u63d0\u4f9bcookieId\u53c2\u6570\u4ee5\u83b7\u53d6\u8be6\u60c5");
                    }
                }
                if (cookieIdToUse == null || cookieIdToUse.isBlank()) {
                    cookieIdToUse = String.valueOf(accountId);
                }
                try {
                    String detailInfo = this.fetchItemDetailFromApi(reqDTO.getXyGoodId(), accountId, cookieIdToUse);
                    if (detailInfo != null && !detailInfo.isEmpty()) {
                        this.goodsInfoService.updateDetailInfo(accountId, reqDTO.getXyGoodId(), detailInfo);
                        item.setDetailInfo(detailInfo);
                        log.info("\u5546\u54c1\u8be6\u60c5\u5df2\u66f4\u65b0: xyGoodId={}", (Object)reqDTO.getXyGoodId());
                    } else {
                        log.warn("\u672a\u80fd\u83b7\u53d6\u5230\u5546\u54c1\u8be6\u60c5: xyGoodId={}", (Object)reqDTO.getXyGoodId());
                    }
                }
                catch (Exception e) {
                    log.error("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25\uff0c\u8fd4\u56de\u6570\u636e\u5e93\u4e2d\u7684\u4fe1\u606f: xyGoodId={}", (Object)reqDTO.getXyGoodId(), (Object)e);
                }
            }
            ItemDetailRespDTO respDTO = new ItemDetailRespDTO();
            respDTO.setItemWithConfig(this.buildItemWithConfig(item));
            log.info("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u6210\u529f: xyGoodId={}", (Object)reqDTO.getXyGoodId());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25: xyGoodId={}", (Object)reqDTO.getXyGoodId(), (Object)e);
            return ResultObject.failed("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25: " + e.getMessage());
        }
    }

    private ItemWithConfigDTO buildItemWithConfig(XianyuGoodsInfo item) {
        ItemWithConfigDTO itemWithConfig = new ItemWithConfigDTO();
        itemWithConfig.setItem(item);
        if (item.getXianyuAccountId() != null) {
            XianyuGoodsConfig config = this.autoDeliveryService.getGoodsConfig(item.getXianyuAccountId(), item.getXyGoodId());
            if (config != null) {
                itemWithConfig.setXianyuAutoDeliveryOn(config.getXianyuAutoDeliveryOn());
                itemWithConfig.setXianyuAutoReplyOn(config.getXianyuAutoReplyOn());
                itemWithConfig.setXianyuAutoReplyContextOn(config.getXianyuAutoReplyContextOn() != null ? config.getXianyuAutoReplyContextOn() : 1);
                itemWithConfig.setXianyuKeywordReplyOn(config.getXianyuKeywordReplyOn());
                itemWithConfig.setHumanInterventionOn(config.getHumanInterventionOn());
                itemWithConfig.setHumanInterventionMinutes(config.getHumanInterventionMinutes());
            } else {
                itemWithConfig.setXianyuAutoDeliveryOn(0);
                itemWithConfig.setXianyuAutoReplyOn(0);
                itemWithConfig.setXianyuAutoReplyContextOn(1);
                itemWithConfig.setXianyuKeywordReplyOn(0);
                itemWithConfig.setHumanInterventionOn(0);
                itemWithConfig.setHumanInterventionMinutes(10);
            }
            XianyuGoodsAutoDeliveryConfig deliveryConfig = this.autoDeliveryService.getAutoDeliveryConfig(item.getXianyuAccountId(), item.getXyGoodId());
            if (deliveryConfig != null) {
                itemWithConfig.setAutoDeliveryType(deliveryConfig.getDeliveryMode());
                itemWithConfig.setAutoDeliveryContent(deliveryConfig.getAutoDeliveryContent());
            }
        } else {
            itemWithConfig.setXianyuAutoDeliveryOn(0);
            itemWithConfig.setXianyuAutoReplyOn(0);
            itemWithConfig.setXianyuAutoReplyContextOn(1);
            itemWithConfig.setXianyuKeywordReplyOn(0);
            itemWithConfig.setHumanInterventionOn(0);
            itemWithConfig.setHumanInterventionMinutes(10);
        }
        return itemWithConfig;
    }

    private String fetchItemDetailFromApi(String itemId, Long accountId, String cookieId) {
        try {
            log.info("\u5f00\u59cb\u83b7\u53d6\u5546\u54c1\u8be6\u60c5: itemId={}, cookieId={}", (Object)itemId, (Object)cookieId);
            XianyuGoodsInfo cachedItem = this.goodsInfoService.getByAccountIdAndXyGoodId(accountId, itemId);
            if (cachedItem != null && cachedItem.getDetailInfo() != null && !cachedItem.getDetailInfo().isEmpty()) {
                if (this.isDetailInfoFresh(cachedItem.getUpdatedTime())) {
                    log.info("\u4f7f\u7528\u7f13\u5b58\u7684\u5546\u54c1\u8be6\u60c5: itemId={}, \u7f13\u5b58\u65f6\u95f4={}", (Object)itemId, (Object)cachedItem.getUpdatedTime());
                    return cachedItem.getDetailInfo();
                }
                log.info("\u7f13\u5b58\u7684\u5546\u54c1\u8be6\u60c5\u5df2\u8fc7\u671f\uff0c\u91cd\u65b0\u83b7\u53d6: itemId={}", (Object)itemId);
            } else {
                log.info("\u6570\u636e\u5e93\u4e2d\u6ca1\u6709\u5546\u54c1\u8be6\u60c5\u7f13\u5b58\uff0c\u9700\u8981\u8c03\u7528API\u83b7\u53d6: itemId={}", (Object)itemId);
            }
            String cookiesStr = this.getCookieFromDb(cookieId);
            if (cookiesStr == null || cookiesStr.isEmpty()) {
                log.error("\u672a\u627e\u5230\u8d26\u53f7Cookie: cookieId={}", (Object)cookieId);
                return null;
            }
            log.info("Cookie\u83b7\u53d6\u6210\u529f\uff0c\u51c6\u5907\u8c03\u7528API: itemId={}", (Object)itemId);
            String detailJson = this.fetchDetailFromApi(itemId, accountId, cookiesStr);
            if (detailJson != null && !detailJson.isEmpty()) {
                log.info("\u901a\u8fc7API\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u6210\u529f: itemId={}, \u8be6\u60c5\u957f\u5ea6={}", (Object)itemId, (Object)detailJson.length());
                return detailJson;
            }
            log.warn("API\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25\uff0c\u5907\u9009\u65b9\u5f0f\uff08\u6d4f\u89c8\u5668\u8bbf\u95ee\uff09\u6682\u672a\u5b9e\u73b0: itemId={}", (Object)itemId);
            if (cachedItem != null && cachedItem.getDetailInfo() != null && !cachedItem.getDetailInfo().isEmpty()) {
                log.info("\u8fd4\u56de\u8fc7\u671f\u7684\u7f13\u5b58\u8be6\u60c5: itemId={}", (Object)itemId);
                return cachedItem.getDetailInfo();
            }
            log.error("\u65e0\u6cd5\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\uff0c\u4e14\u6ca1\u6709\u53ef\u7528\u7684\u7f13\u5b58: itemId={}", (Object)itemId);
            return null;
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5f02\u5e38: itemId={}", (Object)itemId, (Object)e);
            return null;
        }
    }

    private String fetchDetailFromApi(String itemId, Long accountId, String cookiesStr) {
        try {
            log.info("\u8c03\u7528\u95f2\u9c7cAPI\u83b7\u53d6\u5546\u54c1\u8be6\u60c5: itemId={}", (Object)itemId);
            HashMap<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("itemId", itemId);
            String response = XianyuApiUtils.callApi("mtop.taobao.idle.pc.detail", dataMap, cookiesStr);
            if (response == null) {
                log.error("API\u8c03\u7528\u5931\u8d25\uff1a\u54cd\u5e94\u4e3a\u7a7a, itemId={}", (Object)itemId);
                return null;
            }
            log.info("API\u54cd\u5e94\u6210\u529f\uff0c\u54cd\u5e94\u957f\u5ea6: {}, itemId={}", (Object)response.length(), (Object)itemId);
            log.info("mtop.taobao.idle.pc.detail \u5b8c\u6574\u54cd\u5e94: itemId={}, response={}", (Object)itemId, (Object)response);
            if (!XianyuApiUtils.isSuccess(response)) {
                String error = XianyuApiUtils.extractError(response);
                log.error("API\u8fd4\u56de\u5931\u8d25: {}, itemId={}", (Object)error, (Object)itemId);
                log.error("\u5b8c\u6574\u54cd\u5e94\u5185\u5bb9: {}", (Object)response);
                return null;
            }
            log.info("API\u54cd\u5e94\u72b6\u6001\u68c0\u67e5\u901a\u8fc7\uff0c\u5f00\u59cb\u63d0\u53d6data\u5b57\u6bb5: itemId={}", (Object)itemId);
            Map<String, Object> data = XianyuApiUtils.extractData(response);
            if (data == null) {
                log.error("\u65e0\u6cd5\u63d0\u53d6data\u5b57\u6bb5, itemId={}", (Object)itemId);
                log.error("\u54cd\u5e94\u5185\u5bb9: {}", (Object)response);
                return null;
            }
            log.info("data\u5b57\u6bb5\u63d0\u53d6\u6210\u529f\uff0c\u5305\u542b {} \u4e2a\u5b57\u6bb5, itemId={}", (Object)data.size(), (Object)itemId);
            String detailJson = this.objectMapper.writeValueAsString(data);
            log.info("API\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u6210\u529f: itemId={}, \u8be6\u60c5\u957f\u5ea6={}", (Object)itemId, (Object)detailJson.length());
            String extractedDesc = ItemDetailUtils.extractDescFromDetailJson(detailJson);
            log.info("\u63d0\u53d6desc\u5b57\u6bb5\u6210\u529f: itemId={}, \u539f\u59cb\u957f\u5ea6={}, \u63d0\u53d6\u540e\u957f\u5ea6={}", new Object[]{itemId, detailJson.length(), extractedDesc.length()});
            List<XianyuGoodsSku> skuList = ItemDetailUtils.extractSkuList(detailJson);
            if (!skuList.isEmpty()) {
                this.goodsSkuService.saveSkus(itemId, accountId, skuList);
                this.goodsInfoService.updateSkuCount(accountId, itemId, skuList.size());
                List<XianyuGoodsSkuProperty> propertyList = ItemDetailUtils.extractSkuPropertyList(detailJson);
                if (!propertyList.isEmpty()) {
                    this.goodsSkuPropertyService.saveProperties(itemId, accountId, propertyList);
                }
            }
            return extractedDesc;
        }
        catch (Exception e) {
            log.error("API\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5f02\u5e38: itemId={}", (Object)itemId, (Object)e);
            return null;
        }
    }

    private boolean isDetailInfoFresh(String updatedTime) {
        if (updatedTime == null || updatedTime.isEmpty()) {
            return false;
        }
        try {
            LocalDateTime updateDateTime = LocalDateTime.parse(updatedTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            Duration duration = Duration.between(updateDateTime, LocalDateTime.now());
            long hours = duration.toHours();
            boolean isFresh = hours < 24L;
            log.debug("\u8be6\u60c5\u7f13\u5b58\u68c0\u67e5: \u66f4\u65b0\u65f6\u95f4={}, \u8ddd\u4eca{}\u5c0f\u65f6, \u662f\u5426\u65b0\u9c9c={}", new Object[]{updatedTime, hours, isFresh});
            return isFresh;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790\u66f4\u65b0\u65f6\u95f4\u5931\u8d25: {}", (Object)updatedTime, (Object)e);
            return false;
        }
    }

    private ItemListRespDTO parseItemListResponse(Map<String, Object> responseMap, int pageNumber, int pageSize) {
        ItemListRespDTO respDTO = new ItemListRespDTO();
        respDTO.setPageNumber(pageNumber);
        respDTO.setPageSize(pageSize);
        respDTO.setItems(new ArrayList<ItemDTO>());
        try {
            String retValue;
            log.info("\u5f00\u59cb\u89e3\u6790\u54cd\u5e94\uff0cresponseMap keys: {}", responseMap.keySet());
            List ret = (List)responseMap.get("ret");
            log.info("ret\u5b57\u6bb5: {}", (Object)ret);
            if (ret != null && !ret.isEmpty() && ((retValue = (String)ret.get(0)).contains("FAIL_SYS_TOKEN_EXOIRED") || retValue.contains("\u4ee4\u724c\u8fc7\u671f"))) {
                log.warn("API\u8c03\u7528\u5931\u8d25\uff0cret: {}", (Object)ret);
                throw new BusinessException("\u4ee4\u724c\u5df2\u8fc7\u671f\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55");
            }
            if (ret != null && !ret.isEmpty() && ((String)ret.get(0)).contains("SUCCESS")) {
                log.info("API\u8c03\u7528\u6210\u529f\uff0c\u5f00\u59cb\u89e3\u6790\u6570\u636e");
                respDTO.setSuccess(true);
                Map data = (Map)responseMap.get("data");
                log.info("data\u5b57\u6bb5\u5b58\u5728: {}, keys: {}", (Object)(data != null ? 1 : 0), data != null ? data.keySet() : "null");
                if (data != null) {
                    List cardList = (List)data.get("cardList");
                    log.info("cardList\u5b58\u5728: {}, size: {}", (Object)(cardList != null ? 1 : 0), (Object)(cardList != null ? cardList.size() : 0));
                    if (cardList != null) {
                        for (Object cardObj : cardList) {
                            Map card = (Map)cardObj;
                            Map cardData = (Map)card.get("cardData");
                            if (cardData == null) continue;
                            log.info("\u5546\u54c1cardData: {}", (Object)cardData);
                            ItemDTO itemDTO = (ItemDTO)this.objectMapper.convertValue((Object)cardData, ItemDTO.class);
                            respDTO.getItems().add(itemDTO);
                        }
                    }
                }
                respDTO.setCurrentCount(respDTO.getItems().size());
                respDTO.setSavedCount(respDTO.getItems().size());
                log.info("\u89e3\u6790\u5b8c\u6210\uff0c\u5546\u54c1\u6570\u91cf: {}", (Object)respDTO.getItems().size());
            } else {
                log.warn("API\u8c03\u7528\u5931\u8d25\uff0cret: {}", (Object)ret);
                respDTO.setSuccess(false);
            }
        }
        catch (BusinessException e) {
            throw e;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790\u5546\u54c1\u5217\u8868\u54cd\u5e94\u5931\u8d25", (Throwable)e);
            respDTO.setSuccess(false);
        }
        return respDTO;
    }

    private Long getAccountIdFromCookieId(String cookieId) {
        try {
            try {
                return Long.parseLong(cookieId);
            }
            catch (NumberFormatException e) {
                log.debug("cookieId\u4e0d\u662f\u6570\u5b57\uff0c\u5c1d\u8bd5\u5176\u4ed6\u67e5\u8be2\u65b9\u5f0f: {}", (Object)cookieId);
                Long accountId = this.accountService.getAccountIdByAccountNote(cookieId);
                if (accountId != null) {
                    log.info("\u901a\u8fc7\u8d26\u53f7\u5907\u6ce8\u83b7\u53d6\u8d26\u53f7ID\u6210\u529f: accountNote={}, accountId={}", (Object)cookieId, (Object)accountId);
                    return accountId;
                }
                accountId = this.accountService.getAccountIdByUnb(cookieId);
                if (accountId != null) {
                    log.info("\u901a\u8fc7UNB\u83b7\u53d6\u8d26\u53f7ID\u6210\u529f: unb={}, accountId={}", (Object)cookieId, (Object)accountId);
                    return accountId;
                }
                log.warn("\u672a\u627e\u5230\u8d26\u53f7ID: cookieId={}", (Object)cookieId);
                return null;
            }
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8d26\u53f7ID\u5931\u8d25: cookieId={}", (Object)cookieId, (Object)e);
            return null;
        }
    }

    private String getCookieFromDb(String cookieId) {
        try {
            log.info("\u4ece\u6570\u636e\u5e93\u67e5\u8be2Cookie: cookieId={}", (Object)cookieId);
            String cookie = null;
            try {
                Long accountId = Long.parseLong(cookieId);
                cookie = this.accountService.getCookieByAccountId(accountId);
                if (cookie != null) {
                    log.info("\u901a\u8fc7\u8d26\u53f7ID\u83b7\u53d6Cookie\u6210\u529f: accountId={}", (Object)accountId);
                    cookie = this.ensureMh5tkInCookie(cookie, accountId);
                    return cookie;
                }
            }
            catch (NumberFormatException e) {
                log.debug("cookieId\u4e0d\u662f\u6570\u5b57\uff0c\u5c1d\u8bd5\u5176\u4ed6\u67e5\u8be2\u65b9\u5f0f: {}", (Object)cookieId);
            }
            cookie = this.accountService.getCookieByAccountNote(cookieId);
            if (cookie != null) {
                log.info("\u901a\u8fc7\u8d26\u53f7\u5907\u6ce8\u83b7\u53d6Cookie\u6210\u529f: accountNote={}", (Object)cookieId);
                return cookie;
            }
            cookie = this.accountService.getCookieByUnb(cookieId);
            if (cookie != null) {
                log.info("\u901a\u8fc7UNB\u83b7\u53d6Cookie\u6210\u529f: unb={}", (Object)cookieId);
                return cookie;
            }
            log.warn("\u672a\u627e\u5230Cookie: cookieId={}", (Object)cookieId);
            return null;
        }
        catch (Exception e) {
            log.error("\u4ece\u6570\u636e\u5e93\u83b7\u53d6Cookie\u5931\u8d25: cookieId={}", (Object)cookieId, (Object)e);
            return null;
        }
    }

    @Override
    public ResultObject<UpdateAutoDeliveryRespDTO> updateAutoDeliveryStatus(UpdateAutoDeliveryReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u72b6\u6001: xianyuAccountId={}, xyGoodsId={}, status={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getXianyuAutoDeliveryOn()});
            XianyuGoodsConfig goodsConfig = this.autoDeliveryService.getGoodsConfig(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId());
            if (goodsConfig == null) {
                goodsConfig = new XianyuGoodsConfig();
                goodsConfig.setXianyuAccountId(reqDTO.getXianyuAccountId());
                goodsConfig.setXyGoodsId(reqDTO.getXyGoodsId());
                goodsConfig.setXianyuAutoDeliveryOn(reqDTO.getXianyuAutoDeliveryOn());
                goodsConfig.setXianyuAutoReplyOn(0);
                goodsConfig.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                goodsConfig.setUpdateTime(goodsConfig.getCreateTime());
            } else {
                goodsConfig.setXianyuAutoDeliveryOn(reqDTO.getXianyuAutoDeliveryOn());
                goodsConfig.setUpdateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            }
            this.autoDeliveryService.saveOrUpdateGoodsConfig(goodsConfig);
            UpdateAutoDeliveryRespDTO respDTO = new UpdateAutoDeliveryRespDTO();
            respDTO.setSuccess(true);
            respDTO.setMessage("\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u66f4\u65b0\u6210\u529f");
            log.info("\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u66f4\u65b0\u6210\u529f: xianyuAccountId={}, xyGoodsId={}, status={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getXianyuAutoDeliveryOn()});
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u5931\u8d25: xianyuAccountId={}, xyGoodsId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), e});
            return ResultObject.failed("\u66f4\u65b0\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<UpdateAutoReplyRespDTO> updateAutoReplyStatus(UpdateAutoReplyReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u56de\u590d\u72b6\u6001: xianyuAccountId={}, xyGoodsId={}, status={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getXianyuAutoReplyOn()});
            XianyuGoodsConfig goodsConfig = this.autoDeliveryService.getGoodsConfig(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId());
            if (goodsConfig == null) {
                goodsConfig = new XianyuGoodsConfig();
                goodsConfig.setXianyuAccountId(reqDTO.getXianyuAccountId());
                goodsConfig.setXyGoodsId(reqDTO.getXyGoodsId());
                goodsConfig.setXianyuAutoDeliveryOn(0);
                goodsConfig.setXianyuAutoReplyOn(reqDTO.getXianyuAutoReplyOn());
                if (reqDTO.getXianyuAutoReplyContextOn() != null) {
                    goodsConfig.setXianyuAutoReplyContextOn(reqDTO.getXianyuAutoReplyContextOn());
                } else {
                    goodsConfig.setXianyuAutoReplyContextOn(1);
                }
                goodsConfig.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                goodsConfig.setUpdateTime(goodsConfig.getCreateTime());
                if (reqDTO.getXianyuKeywordReplyOn() != null) {
                    goodsConfig.setXianyuKeywordReplyOn(reqDTO.getXianyuKeywordReplyOn());
                } else {
                    goodsConfig.setXianyuKeywordReplyOn(0);
                }
                if (reqDTO.getHumanInterventionOn() != null) {
                    goodsConfig.setHumanInterventionOn(reqDTO.getHumanInterventionOn());
                } else {
                    goodsConfig.setHumanInterventionOn(0);
                }
                if (reqDTO.getHumanInterventionMinutes() != null && reqDTO.getHumanInterventionMinutes() > 0) {
                    goodsConfig.setHumanInterventionMinutes(reqDTO.getHumanInterventionMinutes());
                } else {
                    goodsConfig.setHumanInterventionMinutes(10);
                }
            } else {
                goodsConfig.setXianyuAutoReplyOn(reqDTO.getXianyuAutoReplyOn());
                if (reqDTO.getXianyuAutoReplyContextOn() != null) {
                    goodsConfig.setXianyuAutoReplyContextOn(reqDTO.getXianyuAutoReplyContextOn());
                }
                if (reqDTO.getXianyuKeywordReplyOn() != null) {
                    goodsConfig.setXianyuKeywordReplyOn(reqDTO.getXianyuKeywordReplyOn());
                }
                if (reqDTO.getHumanInterventionOn() != null) {
                    goodsConfig.setHumanInterventionOn(reqDTO.getHumanInterventionOn());
                }
                if (reqDTO.getHumanInterventionMinutes() != null && reqDTO.getHumanInterventionMinutes() > 0) {
                    goodsConfig.setHumanInterventionMinutes(reqDTO.getHumanInterventionMinutes());
                }
                goodsConfig.setUpdateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            }
            this.autoDeliveryService.saveOrUpdateGoodsConfig(goodsConfig);
            UpdateAutoReplyRespDTO respDTO = new UpdateAutoReplyRespDTO();
            respDTO.setSuccess(true);
            respDTO.setMessage("\u81ea\u52a8\u56de\u590d\u72b6\u6001\u66f4\u65b0\u6210\u529f");
            log.info("\u81ea\u52a8\u56de\u590d\u72b6\u6001\u66f4\u65b0\u6210\u529f: xianyuAccountId={}, xyGoodsId={}, status={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getXianyuAutoReplyOn()});
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u72b6\u6001\u5931\u8d25: xianyuAccountId={}, xyGoodsId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), e});
            return ResultObject.failed("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<DeleteItemRespDTO> deleteItem(DeleteItemReqDTO reqDTO) {
        try {
            log.info("\u5f00\u59cb\u5220\u9664\u5546\u54c1: xianyuAccountId={}, xyGoodsId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getXyGoodsId());
            if (reqDTO.getXianyuAccountId() == null) {
                log.error("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getXyGoodsId() == null || reqDTO.getXyGoodsId().isEmpty()) {
                log.error("\u5546\u54c1ID\u4e0d\u80fd\u4e3a\u7a7a");
                return ResultObject.failed("\u5546\u54c1ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            boolean deleted = this.goodsInfoService.deleteGoodsInfo(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId());
            DeleteItemRespDTO respDTO = new DeleteItemRespDTO();
            if (deleted) {
                respDTO.setMessage("\u5546\u54c1\u5220\u9664\u6210\u529f");
                log.info("\u5546\u54c1\u5220\u9664\u6210\u529f: xianyuAccountId={}, xyGoodsId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getXyGoodsId());
                return ResultObject.success(respDTO);
            }
            respDTO.setMessage("\u5546\u54c1\u5220\u9664\u5931\u8d25\uff0c\u5546\u54c1\u53ef\u80fd\u4e0d\u5b58\u5728");
            log.warn("\u5546\u54c1\u5220\u9664\u5931\u8d25: xianyuAccountId={}, xyGoodsId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getXyGoodsId());
            return ResultObject.failed("\u5546\u54c1\u5220\u9664\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5546\u54c1\u5f02\u5e38: xianyuAccountId={}, xyGoodsId={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), e});
            return ResultObject.failed("\u5220\u9664\u5546\u54c1\u5f02\u5e38: " + e.getMessage());
        }
    }

    private String ensureMh5tkInCookie(String cookieText, Long accountId) {
        try {
            Map<String, String> cookies = XianyuSignUtils.parseCookies(cookieText);
            if (cookies.containsKey("_m_h5_tk") && !cookies.get("_m_h5_tk").isEmpty()) {
                return cookieText;
            }
            String mH5Tk = this.accountService.getMh5tkByAccountId(accountId);
            if (mH5Tk != null && !mH5Tk.isEmpty()) {
                log.info("\u4ece\u6570\u636e\u5e93m_h5_tk\u5b57\u6bb5\u8865\u5145token: accountId={}", (Object)accountId);
                cookies.put("_m_h5_tk", mH5Tk);
                return XianyuSignUtils.formatCookies(cookies);
            }
            log.warn("\u6570\u636e\u5e93\u4e2d\u4e5f\u6ca1\u6709m_h5_tk: accountId={}", (Object)accountId);
            return cookieText;
        }
        catch (Exception e) {
            log.error("\u8865\u5145m_h5_tk\u5931\u8d25: accountId={}", (Object)accountId, (Object)e);
            return cookieText;
        }
    }

    @Override
    public ResultObject<RagAutoReplyConfigRespDTO> getRagAutoReplyConfig(RagAutoReplyConfigReqDTO reqDTO) {
        try {
            Long accountId = reqDTO.getXianyuAccountId();
            String xyGoodsId = reqDTO.getXyGoodsId();
            XianyuGoodsAutoDeliveryConfig config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
            RagAutoReplyConfigRespDTO respDTO = new RagAutoReplyConfigRespDTO();
            if (config != null && config.getRagDelaySeconds() != null) {
                respDTO.setRagDelaySeconds(config.getRagDelaySeconds());
            } else {
                respDTO.setRagDelaySeconds(15);
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<?> updateRagAutoReplyConfig(UpdateRagAutoReplyConfigReqDTO reqDTO) {
        try {
            Long accountId = reqDTO.getXianyuAccountId();
            String xyGoodsId = reqDTO.getXyGoodsId();
            Integer ragDelaySeconds = reqDTO.getRagDelaySeconds();
            XianyuGoodsAutoDeliveryConfig config = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodsId);
            if (config == null) {
                config = new XianyuGoodsAutoDeliveryConfig();
                config.setXianyuAccountId(accountId);
                config.setXyGoodsId(xyGoodsId);
                config.setRagDelaySeconds(ragDelaySeconds != null ? ragDelaySeconds : 15);
                this.autoDeliveryConfigMapper.insert(config);
            } else {
                config.setRagDelaySeconds(ragDelaySeconds != null ? ragDelaySeconds : 15);
                this.autoDeliveryConfigMapper.updateById(config);
            }
            log.info("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u5ef6\u65f6\u914d\u7f6e\u6210\u529f: accountId={}, xyGoodsId={}, ragDelaySeconds={}", new Object[]{accountId, xyGoodsId, ragDelaySeconds});
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }
}

