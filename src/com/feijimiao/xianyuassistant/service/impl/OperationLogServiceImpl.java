/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Async
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.entity.XianyuOperationLog;
import com.feijimiao.xianyuassistant.mapper.XianyuOperationLogMapper;
import com.feijimiao.xianyuassistant.service.OperationLogService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl
implements OperationLogService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(OperationLogServiceImpl.class);
    @Autowired
    private XianyuOperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Async
    public void log(XianyuOperationLog operationLog) {
        try {
            if (operationLog.getCreateTime() == null) {
                operationLog.setCreateTime(System.currentTimeMillis());
            }
            this.operationLogMapper.insert(operationLog);
            log.debug("\u64cd\u4f5c\u65e5\u5fd7\u5df2\u8bb0\u5f55: accountId={}, type={}, module={}", new Object[]{operationLog.getXianyuAccountId(), operationLog.getOperationType(), operationLog.getOperationModule()});
        }
        catch (Exception e) {
            log.error("\u8bb0\u5f55\u64cd\u4f5c\u65e5\u5fd7\u5931\u8d25", (Throwable)e);
        }
    }

    @Override
    @Async
    public void log(Long accountId, String operationType, String operationDesc, Integer status) {
        this.log(accountId, operationType, null, operationDesc, status, null, null, null, null, null, null);
    }

    @Override
    @Async
    public void log(Long accountId, String operationType, String operationModule, String operationDesc, Integer status, String targetType, String targetId, String requestParams, String responseResult, String errorMessage, Integer durationMs) {
        try {
            XianyuOperationLog operationLog = new XianyuOperationLog();
            operationLog.setXianyuAccountId(accountId);
            operationLog.setOperationType(operationType);
            operationLog.setOperationModule(operationModule);
            operationLog.setOperationDesc(operationDesc);
            operationLog.setOperationStatus(status);
            operationLog.setTargetType(targetType);
            operationLog.setTargetId(targetId);
            operationLog.setRequestParams(requestParams);
            operationLog.setResponseResult(responseResult);
            operationLog.setErrorMessage(errorMessage);
            operationLog.setDurationMs(durationMs);
            operationLog.setCreateTime(System.currentTimeMillis());
            this.operationLogMapper.insert(operationLog);
            log.debug("\u64cd\u4f5c\u65e5\u5fd7\u5df2\u8bb0\u5f55: accountId={}, type={}, module={}, status={}", new Object[]{accountId, operationType, operationModule, status});
        }
        catch (Exception e) {
            log.error("\u8bb0\u5f55\u64cd\u4f5c\u65e5\u5fd7\u5931\u8d25", (Throwable)e);
        }
    }

    @Override
    public Map<String, Object> queryLogs(Long accountId, String operationType, String operationModule, Integer operationStatus, Integer page, Integer pageSize) {
        try {
            if (page == null || page < 1) {
                page = 1;
            }
            if (pageSize == null || pageSize < 1) {
                pageSize = 20;
            }
            int offset = (page - 1) * pageSize;
            List<XianyuOperationLog> logs = this.operationLogMapper.selectByPage(accountId, operationType, operationModule, operationStatus, pageSize, offset);
            Integer total = this.operationLogMapper.countByCondition(accountId, operationType, operationModule, operationStatus);
            HashMap<String, Object> result = new HashMap<String, Object>();
            result.put("logs", logs);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int)Math.ceil((double)total.intValue() / (double)pageSize.intValue()));
            return result;
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u64cd\u4f5c\u65e5\u5fd7\u5931\u8d25", (Throwable)e);
            return new HashMap<String, Object>();
        }
    }

    @Override
    public int deleteOldLogs(int days) {
        try {
            long threshold = System.currentTimeMillis() - (long)days * 24L * 60L * 60L * 1000L;
            LambdaQueryWrapper queryWrapper = new LambdaQueryWrapper();
            queryWrapper.lt(XianyuOperationLog::getCreateTime, (Object)threshold);
            int deleted = this.operationLogMapper.delete((Wrapper)queryWrapper);
            log.info("\u5df2\u5220\u9664{}\u5929\u524d\u7684\u64cd\u4f5c\u65e5\u5fd7: {}\u6761", (Object)days, (Object)deleted);
            return deleted;
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u65e7\u65e5\u5fd7\u5931\u8d25", (Throwable)e);
            return 0;
        }
    }
}

