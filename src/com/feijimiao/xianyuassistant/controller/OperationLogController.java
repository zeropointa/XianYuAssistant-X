/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/operation-log"})
@CrossOrigin(origins={"*"})
public class OperationLogController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OperationLogController.class);
    @Autowired
    private OperationLogService operationLogService;

    @PostMapping(value={"/query"})
    public ResultObject<Map<String, Object>> queryLogs(@RequestBody QueryLogsReqDTO reqDTO) {
        try {
            log.info("\u67e5\u8be2\u64cd\u4f5c\u8bb0\u5f55: accountId={}, type={}, module={}, status={}, page={}, pageSize={}", new Object[]{reqDTO.getAccountId(), reqDTO.getOperationType(), reqDTO.getOperationModule(), reqDTO.getOperationStatus(), reqDTO.getPage(), reqDTO.getPageSize()});
            if (reqDTO.getAccountId() == null) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getPage() == null || reqDTO.getPage() < 1) {
                reqDTO.setPage(1);
            }
            if (reqDTO.getPageSize() == null || reqDTO.getPageSize() < 1) {
                reqDTO.setPageSize(20);
            }
            Map<String, Object> result = this.operationLogService.queryLogs(reqDTO.getAccountId(), reqDTO.getOperationType(), reqDTO.getOperationModule(), reqDTO.getOperationStatus(), reqDTO.getPage(), reqDTO.getPageSize());
            log.info("\u67e5\u8be2\u7ed3\u679c: total={}, logs={}", result.get("total"), (Object)(result.get("logs") != null ? ((List)result.get("logs")).size() : 0));
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u64cd\u4f5c\u8bb0\u5f55\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/deleteOld"})
    public ResultObject<Integer> deleteOldLogs(@RequestBody DeleteOldLogsReqDTO reqDTO) {
        try {
            log.info("\u5220\u9664\u65e7\u64cd\u4f5c\u8bb0\u5f55: days={}", (Object)reqDTO.getDays());
            if (reqDTO.getDays() == null || reqDTO.getDays() < 1) {
                return ResultObject.failed("\u5929\u6570\u5fc5\u987b\u5927\u4e8e0");
            }
            int deleted = this.operationLogService.deleteOldLogs(reqDTO.getDays());
            return ResultObject.success(deleted);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u65e7\u64cd\u4f5c\u8bb0\u5f55\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5931\u8d25: " + e.getMessage());
        }
    }

    public static class QueryLogsReqDTO {
        private Long accountId;
        private String operationType;
        private String operationModule;
        private Integer operationStatus;
        private Integer page;
        private Integer pageSize;

        @Generated
        public QueryLogsReqDTO() {
        }

        @Generated
        public Long getAccountId() {
            return this.accountId;
        }

        @Generated
        public String getOperationType() {
            return this.operationType;
        }

        @Generated
        public String getOperationModule() {
            return this.operationModule;
        }

        @Generated
        public Integer getOperationStatus() {
            return this.operationStatus;
        }

        @Generated
        public Integer getPage() {
            return this.page;
        }

        @Generated
        public Integer getPageSize() {
            return this.pageSize;
        }

        @Generated
        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        @Generated
        public void setOperationType(String operationType) {
            this.operationType = operationType;
        }

        @Generated
        public void setOperationModule(String operationModule) {
            this.operationModule = operationModule;
        }

        @Generated
        public void setOperationStatus(Integer operationStatus) {
            this.operationStatus = operationStatus;
        }

        @Generated
        public void setPage(Integer page) {
            this.page = page;
        }

        @Generated
        public void setPageSize(Integer pageSize) {
            this.pageSize = pageSize;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof QueryLogsReqDTO)) {
                return false;
            }
            QueryLogsReqDTO other = (QueryLogsReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$accountId = this.getAccountId();
            Long other$accountId = other.getAccountId();
            if (this$accountId == null ? other$accountId != null : !((Object)this$accountId).equals(other$accountId)) {
                return false;
            }
            Integer this$operationStatus = this.getOperationStatus();
            Integer other$operationStatus = other.getOperationStatus();
            if (this$operationStatus == null ? other$operationStatus != null : !((Object)this$operationStatus).equals(other$operationStatus)) {
                return false;
            }
            Integer this$page = this.getPage();
            Integer other$page = other.getPage();
            if (this$page == null ? other$page != null : !((Object)this$page).equals(other$page)) {
                return false;
            }
            Integer this$pageSize = this.getPageSize();
            Integer other$pageSize = other.getPageSize();
            if (this$pageSize == null ? other$pageSize != null : !((Object)this$pageSize).equals(other$pageSize)) {
                return false;
            }
            String this$operationType = this.getOperationType();
            String other$operationType = other.getOperationType();
            if (this$operationType == null ? other$operationType != null : !this$operationType.equals(other$operationType)) {
                return false;
            }
            String this$operationModule = this.getOperationModule();
            String other$operationModule = other.getOperationModule();
            return !(this$operationModule == null ? other$operationModule != null : !this$operationModule.equals(other$operationModule));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof QueryLogsReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $accountId = this.getAccountId();
            result = result * 59 + ($accountId == null ? 43 : ((Object)$accountId).hashCode());
            Integer $operationStatus = this.getOperationStatus();
            result = result * 59 + ($operationStatus == null ? 43 : ((Object)$operationStatus).hashCode());
            Integer $page = this.getPage();
            result = result * 59 + ($page == null ? 43 : ((Object)$page).hashCode());
            Integer $pageSize = this.getPageSize();
            result = result * 59 + ($pageSize == null ? 43 : ((Object)$pageSize).hashCode());
            String $operationType = this.getOperationType();
            result = result * 59 + ($operationType == null ? 43 : $operationType.hashCode());
            String $operationModule = this.getOperationModule();
            result = result * 59 + ($operationModule == null ? 43 : $operationModule.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "OperationLogController.QueryLogsReqDTO(accountId=" + this.getAccountId() + ", operationType=" + this.getOperationType() + ", operationModule=" + this.getOperationModule() + ", operationStatus=" + this.getOperationStatus() + ", page=" + this.getPage() + ", pageSize=" + this.getPageSize() + ")";
        }
    }

    public static class DeleteOldLogsReqDTO {
        private Integer days;

        @Generated
        public DeleteOldLogsReqDTO() {
        }

        @Generated
        public Integer getDays() {
            return this.days;
        }

        @Generated
        public void setDays(Integer days) {
            this.days = days;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof DeleteOldLogsReqDTO)) {
                return false;
            }
            DeleteOldLogsReqDTO other = (DeleteOldLogsReqDTO)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Integer this$days = this.getDays();
            Integer other$days = other.getDays();
            return !(this$days == null ? other$days != null : !((Object)this$days).equals(other$days));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof DeleteOldLogsReqDTO;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Integer $days = this.getDays();
            result = result * 59 + ($days == null ? 43 : ((Object)$days).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "OperationLogController.DeleteOldLogsReqDTO(days=" + this.getDays() + ")";
        }
    }
}

