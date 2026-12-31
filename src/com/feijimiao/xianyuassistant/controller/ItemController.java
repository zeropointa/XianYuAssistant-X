/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.AllItemsReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AutoDeliveryRecordRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteItemReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteItemRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDetailReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemDetailRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListFromDbReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.ItemListFromDbRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.RagAutoReplyConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.RagAutoReplyConfigRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.RefreshItemsRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.SyncProgressRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoDeliveryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoDeliveryRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoReplyReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAutoReplyRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateRagAutoReplyConfigReqDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoReplyRecord;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoReplyRecordMapper;
import com.feijimiao.xianyuassistant.service.AutoDeliveryService;
import com.feijimiao.xianyuassistant.service.ItemDetailSyncService;
import com.feijimiao.xianyuassistant.service.ItemService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/items"})
@CrossOrigin(origins={"*"})
public class ItemController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ItemController.class);
    @Autowired
    private ItemService itemService;
    @Autowired
    private ItemDetailSyncService itemDetailSyncService;
    @Autowired
    private AutoDeliveryService autoDeliveryService;
    @Autowired
    private XianyuGoodsAutoReplyRecordMapper autoReplyRecordMapper;

    @PostMapping(value={"/refresh"})
    public ResultObject<RefreshItemsRespDTO> refreshItems(@RequestBody AllItemsReqDTO reqDTO) {
        try {
            log.info("\u5237\u65b0\u5546\u54c1\u6570\u636e\u8bf7\u6c42: xianyuAccountId={}", (Object)reqDTO.getXianyuAccountId());
            return this.itemService.refreshItems(reqDTO);
        }
        catch (Exception e) {
            log.error("\u5237\u65b0\u5546\u54c1\u6570\u636e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5237\u65b0\u5546\u54c1\u6570\u636e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/list"})
    public ResultObject<ItemListFromDbRespDTO> getItemsFromDb(@RequestBody ItemListFromDbReqDTO reqDTO) {
        try {
            log.info("\u4ece\u6570\u636e\u5e93\u83b7\u53d6\u5546\u54c1\u5217\u8868: onlyOnSale={}, pageNum={}, pageSize={}", new Object[]{reqDTO.getOnlyOnSale(), reqDTO.getPageNum(), reqDTO.getPageSize()});
            return this.itemService.getItemsFromDb(reqDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u6570\u636e\u5e93\u5546\u54c1\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u6570\u636e\u5e93\u5546\u54c1\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/detail"})
    public ResultObject<ItemDetailRespDTO> getItemDetail(@RequestBody ItemDetailReqDTO reqDTO) {
        try {
            log.info("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5: xyGoodId={}", (Object)reqDTO.getXyGoodId());
            return this.itemService.getItemDetail(reqDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u5546\u54c1\u8be6\u60c5\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateAutoDeliveryStatus"})
    public ResultObject<UpdateAutoDeliveryRespDTO> updateAutoDeliveryStatus(@RequestBody UpdateAutoDeliveryReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, status={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getXianyuAutoDeliveryOn()});
            return this.itemService.updateAutoDeliveryStatus(reqDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u53d1\u8d27\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateAutoConfirmShipment"})
    public ResultObject<String> updateAutoConfirmShipment(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = Long.parseLong(params.get("xianyuAccountId").toString());
            String xyGoodsId = params.get("xyGoodsId").toString();
            Integer autoConfirmShipment = Integer.parseInt(params.get("autoConfirmShipment").toString());
            log.info("\u66f4\u65b0\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u72b6\u6001: xianyuAccountId={}, xyGoodsId={}, autoConfirmShipment={}", new Object[]{accountId, xyGoodsId, autoConfirmShipment});
            this.autoDeliveryService.updateAutoConfirmShipment(accountId, xyGoodsId, autoConfirmShipment);
            return ResultObject.success("\u66f4\u65b0\u6210\u529f");
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u81ea\u52a8\u786e\u8ba4\u53d1\u8d27\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateAutoBargainFreeShipping"})
    public ResultObject<String> updateAutoBargainFreeShipping(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = Long.parseLong(params.get("xianyuAccountId").toString());
            String xyGoodsId = params.get("xyGoodsId").toString();
            Integer autoBargainFreeShipping = Integer.parseInt(params.get("autoBargainFreeShipping").toString());
            log.info("\u66f4\u65b0\u62fc\u4e00\u5200\u81ea\u52a8\u514d\u62fc\u72b6\u6001: xianyuAccountId={}, xyGoodsId={}, autoBargainFreeShipping={}", new Object[]{accountId, xyGoodsId, autoBargainFreeShipping});
            this.autoDeliveryService.updateAutoBargainFreeShipping(accountId, xyGoodsId, autoBargainFreeShipping);
            return ResultObject.success("\u66f4\u65b0\u6210\u529f");
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u62fc\u4e00\u5200\u81ea\u52a8\u514d\u62fc\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateAutoReplyStatus"})
    public ResultObject<UpdateAutoReplyRespDTO> updateAutoReplyStatus(@RequestBody UpdateAutoReplyReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u56de\u590d\u72b6\u6001\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, status={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getXianyuAutoReplyOn()});
            return this.itemService.updateAutoReplyStatus(reqDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u56de\u590d\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u5546\u54c1\u81ea\u52a8\u56de\u590d\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/delete"})
    public ResultObject<DeleteItemRespDTO> deleteItem(@RequestBody DeleteItemReqDTO reqDTO) {
        try {
            log.info("\u5220\u9664\u5546\u54c1\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getXyGoodsId());
            return this.itemService.deleteItem(reqDTO);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5546\u54c1\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5546\u54c1\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/syncSingle"})
    public ResultObject<String> syncSingleItem(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = Long.parseLong(params.get("xianyuAccountId").toString());
            String xyGoodsId = params.get("xyGoodsId").toString();
            log.info("\u540c\u6b65\u5355\u4e2a\u5546\u54c1: xianyuAccountId={}, xyGoodsId={}", (Object)accountId, (Object)xyGoodsId);
            boolean success = this.itemDetailSyncService.syncSingleItem(accountId, xyGoodsId);
            if (success) {
                return ResultObject.success("\u540c\u6b65\u6210\u529f");
            }
            return ResultObject.failed("\u540c\u6b65\u5931\u8d25");
        }
        catch (Exception e) {
            log.error("\u540c\u6b65\u5355\u4e2a\u5546\u54c1\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u540c\u6b65\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/autoDeliveryRecords"})
    public ResultObject<AutoDeliveryRecordRespDTO> getAutoDeliveryRecords(@RequestBody AutoDeliveryRecordReqDTO reqDTO) {
        try {
            log.info("\u83b7\u53d6\u81ea\u52a8\u53d1\u8d27\u8bb0\u5f55: xianyuAccountId={}, xyGoodsId={}, pageNum={}, pageSize={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getPageNum(), reqDTO.getPageSize()});
            AutoDeliveryRecordRespDTO respDTO = this.autoDeliveryService.getAutoDeliveryRecords(reqDTO);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u81ea\u52a8\u53d1\u8d27\u8bb0\u5f55\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u81ea\u52a8\u53d1\u8d27\u8bb0\u5f55\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/getRagAutoReplyConfig"})
    public ResultObject<RagAutoReplyConfigRespDTO> getRagAutoReplyConfig(@RequestBody RagAutoReplyConfigReqDTO reqDTO) {
        try {
            log.info("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u914d\u7f6e: xianyuAccountId={}, xyGoodsId={}", (Object)reqDTO.getXianyuAccountId(), (Object)reqDTO.getXyGoodsId());
            return this.itemService.getRagAutoReplyConfig(reqDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/updateRagAutoReplyConfig"})
    public ResultObject<?> updateRagAutoReplyConfig(@RequestBody UpdateRagAutoReplyConfigReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u914d\u7f6e: xianyuAccountId={}, xyGoodsId={}, ragDelaySeconds={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getRagDelaySeconds()});
            return this.itemService.updateRagAutoReplyConfig(reqDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u81ea\u52a8\u56de\u590d\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/autoReplyRecords"})
    public ResultObject<Map<String, Object>> getAutoReplyRecords(@RequestBody Map<String, Object> params) {
        try {
            Long accountId = Long.valueOf(params.get("xianyuAccountId").toString());
            String xyGoodsId = params.get("xyGoodsId").toString();
            int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
            int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 20;
            int offset = (pageNum - 1) * pageSize;
            List<XianyuGoodsAutoReplyRecord> records = this.autoReplyRecordMapper.selectByAccountIdAndGoodsId(accountId, xyGoodsId, pageSize, offset);
            int totalCount = this.autoReplyRecordMapper.countByAccountIdAndGoodsId(accountId, xyGoodsId);
            HashMap<String, Object> result = new HashMap<String, Object>();
            result.put("list", records);
            result.put("totalCount", totalCount);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u8bb0\u5f55\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u81ea\u52a8\u56de\u590d\u8bb0\u5f55\u5931\u8d25: " + e.getMessage());
        }
    }

    @GetMapping(value={"/syncProgress/{syncId}"})
    public ResultObject<SyncProgressRespDTO> getSyncProgress(@PathVariable String syncId) {
        try {
            SyncProgressRespDTO progress = this.itemDetailSyncService.getProgress(syncId);
            if (progress == null) {
                return ResultObject.failed("\u540c\u6b65\u4efb\u52a1\u4e0d\u5b58\u5728");
            }
            return ResultObject.success(progress);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u540c\u6b65\u8fdb\u5ea6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u540c\u6b65\u8fdb\u5ea6\u5931\u8d25: " + e.getMessage());
        }
    }

    @GetMapping(value={"/syncing/{accountId}"})
    public ResultObject<Boolean> isSyncing(@PathVariable Long accountId) {
        try {
            return ResultObject.success(this.itemDetailSyncService.isSyncing(accountId));
        }
        catch (Exception e) {
            log.error("\u68c0\u67e5\u540c\u6b65\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u68c0\u67e5\u540c\u6b65\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }
}

