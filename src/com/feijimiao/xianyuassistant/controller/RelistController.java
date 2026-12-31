package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.service.ItemRelistService;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品批量（重新）上架：先拉当前账号的商品清单供勾选，再按勾选结果逐个 editDetail + edit。
 */
@RestController
@RequestMapping(value={"/api/relist"})
@CrossOrigin(origins={"*"})
public class RelistController {
    private static final Logger log = LoggerFactory.getLogger(RelistController.class);

    @Autowired
    private ItemRelistService itemRelistService;

    @PostMapping(value={"/candidates"})
    public ResultObject<Map<String, Object>> candidates(@RequestBody RelistCandidatesReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            return ResultObject.success(this.itemRelistService.listItems(reqDTO.getXianyuAccountId(), reqDTO.getPageNumber(), reqDTO.getPageSize(), reqDTO.getItemStatus(), reqDTO.getKeyword(), reqDTO.getForceRefresh()));
        }
        catch (Exception e) {
            log.error("\u62c9\u53d6\u5f85\u4e0a\u67b6\u5546\u54c1\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u62c9\u53d6\u5546\u54c1\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/batch"})
    public ResultObject<Map<String, Object>> batch(@RequestBody RelistBatchReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            List<String> itemIds = reqDTO.getItemIds();
            if (itemIds == null || itemIds.isEmpty()) {
                return ResultObject.failed("\u8bf7\u5148\u52fe\u9009\u8981\u4e0a\u67b6\u7684\u5546\u54c1");
            }
            if (itemIds.size() > 200) {
                return ResultObject.failed("\u5355\u6b21\u6700\u591a\u4e0a\u67b6 200 \u4e2a\u5546\u54c1");
            }
            return ResultObject.success(this.itemRelistService.relistBatch(reqDTO.getXianyuAccountId(), itemIds, reqDTO.getItemStatus(), reqDTO.getDryRun()));
        }
        catch (Exception e) {
            log.error("\u6279\u91cf\u4e0a\u67b6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6279\u91cf\u4e0a\u67b6\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/downshelf"})
    public ResultObject<Map<String, Object>> downshelf(@RequestBody RelistBatchReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            List<String> itemIds = reqDTO.getItemIds();
            if (itemIds == null || itemIds.isEmpty()) {
                return ResultObject.failed("请先勾选要下架的商品");
            }
            if (itemIds.size() > 200) {
                return ResultObject.failed("单次最多下架 200 个商品");
            }
            return ResultObject.success(this.itemRelistService.downshelfBatch(reqDTO.getXianyuAccountId(), itemIds, reqDTO.getDryRun()));
        }
        catch (Exception e) {
            log.error("批量下架失败", (Throwable)e);
            return ResultObject.failed("批量下架失败: " + e.getMessage());
        }
    }

    @PostMapping(value={"/batchAsync"})
    public ResultObject<Map<String, Object>> batchAsync(@RequestBody RelistBatchReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("账号ID不能为空");
            }
            List<String> itemIds = reqDTO.getItemIds();
            if (itemIds == null || itemIds.isEmpty()) {
                return ResultObject.failed("请先勾选要上架的商品");
            }
            if (itemIds.size() > 200) {
                return ResultObject.failed("单次最多上架 200 个商品");
            }
            return ResultObject.success(this.itemRelistService.startBatchTask("relist", reqDTO.getXianyuAccountId(), itemIds, reqDTO.getItemStatus(), reqDTO.getDryRun()));
        }
        catch (Exception e) {
            log.error("启动异步上架任务失败", (Throwable)e);
            return ResultObject.failed("启动异步上架任务失败: " + e.getMessage());
        }
    }

    @PostMapping(value={"/downshelfAsync"})
    public ResultObject<Map<String, Object>> downshelfAsync(@RequestBody RelistBatchReqDTO reqDTO) {
        try {
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.failed("账号ID不能为空");
            }
            List<String> itemIds = reqDTO.getItemIds();
            if (itemIds == null || itemIds.isEmpty()) {
                return ResultObject.failed("请先勾选要下架的商品");
            }
            if (itemIds.size() > 200) {
                return ResultObject.failed("单次最多下架 200 个商品");
            }
            return ResultObject.success(this.itemRelistService.startBatchTask("downshelf", reqDTO.getXianyuAccountId(), itemIds, null, reqDTO.getDryRun()));
        }
        catch (Exception e) {
            log.error("启动异步下架任务失败", (Throwable)e);
            return ResultObject.failed("启动异步下架任务失败: " + e.getMessage());
        }
    }

    @PostMapping(value={"/taskStatus"})
    public ResultObject<Map<String, Object>> taskStatus(@RequestBody TaskStatusReqDTO reqDTO) {
        return ResultObject.success(this.itemRelistService.getTaskStatus(reqDTO == null ? null : reqDTO.getTaskId()));
    }

    public static class TaskStatusReqDTO {
        private String taskId;

        public String getTaskId() {
            return this.taskId;
        }

        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }
    }

    public static class RelistCandidatesReqDTO {
        private Long xianyuAccountId;
        private Integer pageNumber;
        private Integer pageSize;
        private String itemStatus;
        private String keyword;
        private Boolean forceRefresh;

        public String getKeyword() {
            return this.keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public Boolean getForceRefresh() {
            return this.forceRefresh;
        }

        public void setForceRefresh(Boolean forceRefresh) {
            this.forceRefresh = forceRefresh;
        }

        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        public Integer getPageNumber() {
            return this.pageNumber;
        }

        public void setPageNumber(Integer pageNumber) {
            this.pageNumber = pageNumber;
        }

        public Integer getPageSize() {
            return this.pageSize;
        }

        public void setPageSize(Integer pageSize) {
            this.pageSize = pageSize;
        }

        public String getItemStatus() {
            return this.itemStatus;
        }

        public void setItemStatus(String itemStatus) {
            this.itemStatus = itemStatus;
        }
    }

    public static class RelistBatchReqDTO {
        private Long xianyuAccountId;
        private List<String> itemIds;
        private String itemStatus;
        private Boolean dryRun;

        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        public List<String> getItemIds() {
            return this.itemIds;
        }

        public void setItemIds(List<String> itemIds) {
            this.itemIds = itemIds;
        }

        public String getItemStatus() {
            return this.itemStatus;
        }

        public void setItemStatus(String itemStatus) {
            this.itemStatus = itemStatus;
        }

        public Boolean getDryRun() {
            return this.dryRun;
        }

        public void setDryRun(Boolean dryRun) {
            this.dryRun = dryRun;
        }
    }
}
