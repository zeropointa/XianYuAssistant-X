/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.KamiBatchImportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiConfigReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiConfigRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiExportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemQueryReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.KamiItemRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuKamiConfig;
import com.feijimiao.xianyuassistant.entity.XianyuKamiItem;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiItemMapper;
import com.feijimiao.xianyuassistant.service.EmailNotifyService;
import com.feijimiao.xianyuassistant.service.KamiConfigService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KamiConfigServiceImpl
implements KamiConfigService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(KamiConfigServiceImpl.class);
    @Autowired
    private XianyuKamiConfigMapper kamiConfigMapper;
    @Autowired
    private XianyuKamiItemMapper kamiItemMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private EmailNotifyService emailNotifyService;
    private final ReentrantLock acquireLock = new ReentrantLock();
    private final ConcurrentHashMap<Long, ReentrantLock> configLocks = new ConcurrentHashMap();
    private final ConcurrentHashMap<Long, Long> stockOutEmailSentTime = new ConcurrentHashMap();
    private static final long STOCK_OUT_EMAIL_INTERVAL_MS = 600000L;

    @Override
    public ResultObject<KamiConfigRespDTO> createOrUpdateConfig(KamiConfigReqDTO reqDTO) {
        try {
            XianyuKamiConfig config;
            if (!this.accountExists(reqDTO.getXianyuAccountId())) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            if (reqDTO.getId() != null) {
                config = (XianyuKamiConfig)this.kamiConfigMapper.selectById(reqDTO.getId());
                if (config == null) {
                    return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728");
                }
                if (!reqDTO.getXianyuAccountId().equals(config.getXianyuAccountId())) {
                    return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7\uff0c\u7981\u6b62\u4fee\u6539");
                }
            } else {
                config = new XianyuKamiConfig();
                config.setXianyuAccountId(reqDTO.getXianyuAccountId());
                config.setTotalCount(0);
                config.setUsedCount(0);
            }
            if (reqDTO.getAliasName() != null) {
                config.setAliasName(reqDTO.getAliasName());
            }
            if (reqDTO.getAlertEnabled() != null) {
                config.setAlertEnabled(reqDTO.getAlertEnabled());
            }
            if (reqDTO.getAlertThresholdType() != null) {
                config.setAlertThresholdType(reqDTO.getAlertThresholdType());
            }
            if (reqDTO.getAlertThresholdValue() != null) {
                config.setAlertThresholdValue(reqDTO.getAlertThresholdValue());
            }
            if (reqDTO.getAlertEmail() != null) {
                config.setAlertEmail(reqDTO.getAlertEmail());
            }
            if (reqDTO.getId() != null) {
                this.kamiConfigMapper.updateById(config);
            } else {
                this.kamiConfigMapper.insert(config);
            }
            return ResultObject.success(this.toConfigRespDTO(config));
        }
        catch (Exception e) {
            log.error("\u521b\u5efa/\u66f4\u65b0\u5361\u5bc6\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u521b\u5efa/\u66f4\u65b0\u5361\u5bc6\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<List<KamiConfigRespDTO>> getConfigsByAccountId(Long xianyuAccountId) {
        try {
            if (!this.accountExists(xianyuAccountId)) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            List<XianyuKamiConfig> configs = this.kamiConfigMapper.findByAccountId(xianyuAccountId);
            List result = configs.stream().map(this::toConfigRespDTO).collect(Collectors.toList());
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<KamiConfigRespDTO> getConfigById(Long id, Long xianyuAccountId) {
        try {
            XianyuKamiConfig config = this.findOwnedConfig(id, xianyuAccountId);
            if (config == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            return ResultObject.success(this.toConfigRespDTO(config));
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResultObject<Void> deleteConfig(Long id, Long xianyuAccountId) {
        try {
            if (this.findOwnedConfig(id, xianyuAccountId) == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            List<XianyuKamiItem> items = this.kamiItemMapper.findByConfigId(id);
            for (XianyuKamiItem item : items) {
                this.kamiItemMapper.deleteById(item.getId());
            }
            this.kamiConfigMapper.deleteById(id);
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5361\u5bc6\u914d\u7f6e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5361\u5bc6\u914d\u7f6e\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResultObject<KamiItemRespDTO> addKamiItem(KamiItemReqDTO reqDTO) {
        try {
            XianyuKamiConfig config = this.findOwnedConfig(reqDTO.getKamiConfigId(), reqDTO.getXianyuAccountId());
            if (config == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            XianyuKamiItem item = new XianyuKamiItem();
            item.setKamiConfigId(reqDTO.getKamiConfigId());
            String content = reqDTO.getKamiContent().trim();
            item.setKamiContent(content);
            item.setStatus(0);
            item.setSortOrder(this.kamiItemMapper.countByConfigId(reqDTO.getKamiConfigId()));
            boolean duplicated = this.kamiItemMapper.countByConfigIdAndContent(reqDTO.getKamiConfigId(), content) > 0;
            this.kamiItemMapper.insert(item);
            this.refreshConfigCounts(reqDTO.getKamiConfigId());
            if (duplicated) {
                return ResultObject.success(this.toItemRespDTO(item), "\u5361\u5bc6\u5185\u5bb9\u91cd\u590d\uff0c\u5df2\u5bfc\u5165");
            }
            return ResultObject.success(this.toItemRespDTO(item));
        }
        catch (Exception e) {
            log.error("\u6dfb\u52a0\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6dfb\u52a0\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResultObject<Integer> batchImportKamiItems(KamiBatchImportReqDTO reqDTO) {
        try {
            XianyuKamiConfig config = this.findOwnedConfig(reqDTO.getKamiConfigId(), reqDTO.getXianyuAccountId());
            if (config == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            String[] lines = reqDTO.getKamiContents().split("\\r?\\n");
            int baseOrder = this.kamiItemMapper.countByConfigId(reqDTO.getKamiConfigId());
            int added = 0;
            int duplicated = 0;
            for (String line : lines) {
                boolean dup;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                boolean bl = dup = this.kamiItemMapper.countByConfigIdAndContent(reqDTO.getKamiConfigId(), trimmed) > 0;
                if (dup) {
                    ++duplicated;
                }
                XianyuKamiItem item = new XianyuKamiItem();
                item.setKamiConfigId(reqDTO.getKamiConfigId());
                item.setKamiContent(trimmed);
                item.setStatus(0);
                item.setSortOrder(baseOrder + added);
                this.kamiItemMapper.insert(item);
                ++added;
            }
            this.refreshConfigCounts(reqDTO.getKamiConfigId());
            String msg = duplicated > 0 ? String.format("\u6210\u529f\u5bfc\u5165%d\u6761\uff0c\u5176\u4e2d\u91cd\u590d%d\u6761", added, duplicated) : String.format("\u6210\u529f\u5bfc\u5165%d\u6761", added);
            return ResultObject.success(added, msg);
        }
        catch (Exception e) {
            log.error("\u6279\u91cf\u5bfc\u5165\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6279\u91cf\u5bfc\u5165\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<List<KamiItemRespDTO>> getKamiItemsByConfigId(Long kamiConfigId, Long xianyuAccountId) {
        try {
            if (this.findOwnedConfig(kamiConfigId, xianyuAccountId) == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            List<XianyuKamiItem> items = this.kamiItemMapper.findByConfigId(kamiConfigId);
            List result = items.stream().map(this::toItemRespDTO).collect(Collectors.toList());
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<List<KamiItemRespDTO>> getKamiItemsByConfigIdWithFilter(KamiItemQueryReqDTO reqDTO) {
        try {
            if (this.findOwnedConfig(reqDTO.getKamiConfigId(), reqDTO.getXianyuAccountId()) == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            List<XianyuKamiItem> items = this.kamiItemMapper.findByConfigIdWithFilter(reqDTO.getKamiConfigId(), reqDTO.getStatus(), reqDTO.getKeyword());
            List result = items.stream().map(this::toItemRespDTO).collect(Collectors.toList());
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u5361\u5bc6\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResultObject<Void> deleteKamiItem(Long id, Long xianyuAccountId) {
        try {
            XianyuKamiItem item = (XianyuKamiItem)this.kamiItemMapper.selectById(id);
            if (item == null || this.findOwnedConfig(item.getKamiConfigId(), xianyuAccountId) == null) {
                return ResultObject.failed("\u5361\u5bc6\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            this.kamiItemMapper.deleteById(id);
            this.refreshConfigCounts(item.getKamiConfigId());
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResultObject<Void> resetKamiItem(Long id, Long xianyuAccountId) {
        try {
            XianyuKamiItem item = (XianyuKamiItem)this.kamiItemMapper.selectById(id);
            if (item == null || this.findOwnedConfig(item.getKamiConfigId(), xianyuAccountId) == null) {
                return ResultObject.failed("\u5361\u5bc6\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            int rows = this.kamiItemMapper.markUnused(id);
            if (rows == 0) {
                return ResultObject.failed("\u5361\u5bc6\u72b6\u6001\u91cd\u7f6e\u5931\u8d25\uff0c\u53ef\u80fd\u5df2\u662f\u672a\u4f7f\u7528\u72b6\u6001");
            }
            return ResultObject.success(null);
        }
        catch (Exception e) {
            log.error("\u91cd\u7f6e\u5361\u5bc6\u72b6\u6001\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u91cd\u7f6e\u5361\u5bc6\u72b6\u6001\u5931\u8d25: " + e.getMessage());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public XianyuKamiItem acquireKami(Long kamiConfigId, String orderId) {
        ReentrantLock configLock = this.configLocks.computeIfAbsent(kamiConfigId, k -> new ReentrantLock());
        configLock.lock();
        try {
            XianyuKamiConfig config = (XianyuKamiConfig)this.kamiConfigMapper.selectById(kamiConfigId);
            if (config == null) {
                log.warn("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728: kamiConfigId={}", (Object)kamiConfigId);
                XianyuKamiItem xianyuKamiItem = null;
                return xianyuKamiItem;
            }
            XianyuKamiItem item = this.kamiItemMapper.findNextUnused(kamiConfigId);
            if (item == null) {
                log.warn("\u5361\u5bc6\u914d\u7f6e[{}]\u65e0\u53ef\u7528\u5361\u5bc6\uff0c\u4e0d\u89e6\u53d1\u53d1\u8d27\u6d41\u7a0b", (Object)kamiConfigId);
                this.sendStockOutEmailIfNeeded(config, kamiConfigId, orderId);
                XianyuKamiItem xianyuKamiItem = null;
                return xianyuKamiItem;
            }
            int marked = this.kamiItemMapper.markUsed(item.getId(), orderId);
            if (marked == 0) {
                log.warn("\u5361\u5bc6[{}]\u5df2\u88ab\u5176\u4ed6\u8ba2\u5355\u5360\u7528\uff0c\u5e76\u53d1\u51b2\u7a81\uff0c\u5c1d\u8bd5\u91cd\u65b0\u83b7\u53d6", (Object)item.getId());
                item = this.kamiItemMapper.findNextUnused(kamiConfigId);
                if (item == null) {
                    log.warn("\u5361\u5bc6\u914d\u7f6e[{}]\u5e76\u53d1\u51b2\u7a81\u540e\u65e0\u53ef\u7528\u5361\u5bc6", (Object)kamiConfigId);
                    this.sendStockOutEmailIfNeeded(config, kamiConfigId, orderId);
                    XianyuKamiItem xianyuKamiItem = null;
                    return xianyuKamiItem;
                }
                marked = this.kamiItemMapper.markUsed(item.getId(), orderId);
                if (marked == 0) {
                    log.warn("\u5361\u5bc6[{}]\u4e8c\u6b21\u5e76\u53d1\u51b2\u7a81\uff0c\u653e\u5f03\u672c\u6b21\u83b7\u53d6", (Object)item.getId());
                    XianyuKamiItem xianyuKamiItem = null;
                    return xianyuKamiItem;
                }
            }
            this.refreshConfigCounts(kamiConfigId);
            this.checkAndSendAlert(config, kamiConfigId);
            XianyuKamiItem xianyuKamiItem = item;
            return xianyuKamiItem;
        }
        finally {
            configLock.unlock();
        }
    }

    private void sendStockOutEmailIfNeeded(XianyuKamiConfig config, Long kamiConfigId, String orderId) {
        Long lastSentTime = this.stockOutEmailSentTime.get(kamiConfigId);
        long now = System.currentTimeMillis();
        if (lastSentTime != null && now - lastSentTime < 600000L) {
            log.debug("\u5361\u5bc6\u5e93\u5b58\u4e0d\u8db3\u90ae\u4ef610\u5206\u949f\u5185\u5df2\u53d1\u9001\u8fc7\uff0c\u8df3\u8fc7: configId={}", (Object)kamiConfigId);
            return;
        }
        this.stockOutEmailSentTime.put(kamiConfigId, now);
        Object configName = config.getAliasName() != null ? config.getAliasName() : "\u5361\u5bc6\u914d\u7f6e" + kamiConfigId;
        this.emailNotifyService.sendKamiStockOutEmail(config.getAlertEmail(), (String)configName, orderId);
    }

    @Override
    public XianyuKamiConfig getConfig(Long kamiConfigId) {
        return (XianyuKamiConfig)this.kamiConfigMapper.selectById(kamiConfigId);
    }

    @Override
    public ResultObject<List<KamiItemRespDTO>> exportKamiItems(KamiExportReqDTO reqDTO) {
        try {
            boolean includeUsed;
            if (this.findOwnedConfig(reqDTO.getKamiConfigId(), reqDTO.getXianyuAccountId()) == null) {
                return ResultObject.failed("\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
            }
            List<Object> items = new ArrayList();
            boolean includeUnused = reqDTO.getIncludeUnused() != null && reqDTO.getIncludeUnused() != false;
            boolean bl = includeUsed = reqDTO.getIncludeUsed() != null && reqDTO.getIncludeUsed() != false;
            if (includeUnused && includeUsed) {
                items = this.kamiItemMapper.findByConfigId(reqDTO.getKamiConfigId());
            } else if (includeUnused) {
                items = this.kamiItemMapper.findByConfigIdAndStatus(reqDTO.getKamiConfigId(), 0);
            } else if (includeUsed) {
                items = this.kamiItemMapper.findByConfigIdAndStatus(reqDTO.getKamiConfigId(), 1);
            }
            List result = items.stream().map(this::toItemRespDTO).collect(Collectors.toList());
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u5bfc\u51fa\u5361\u5bc6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5bfc\u51fa\u5361\u5bc6\u5931\u8d25: " + e.getMessage());
        }
    }

    private void refreshConfigCounts(Long kamiConfigId) {
        int total = this.kamiItemMapper.countByConfigId(kamiConfigId);
        int used = this.kamiItemMapper.countUsed(kamiConfigId);
        XianyuKamiConfig config = (XianyuKamiConfig)this.kamiConfigMapper.selectById(kamiConfigId);
        if (config != null) {
            config.setTotalCount(total);
            config.setUsedCount(used);
            this.kamiConfigMapper.updateById(config);
        }
    }

    private boolean accountExists(Long accountId) {
        return accountId != null && accountId > 0L && this.accountMapper.selectById(accountId) != null;
    }

    private XianyuKamiConfig findOwnedConfig(Long configId, Long accountId) {
        if (!this.accountExists(accountId) || configId == null || configId <= 0L) {
            return null;
        }
        XianyuKamiConfig config = (XianyuKamiConfig)this.kamiConfigMapper.selectById(configId);
        return config != null && accountId.equals(config.getXianyuAccountId()) ? config : null;
    }

    private KamiConfigRespDTO toConfigRespDTO(XianyuKamiConfig config) {
        KamiConfigRespDTO dto = new KamiConfigRespDTO();
        dto.setId(config.getId());
        dto.setXianyuAccountId(config.getXianyuAccountId());
        dto.setAliasName(config.getAliasName());
        dto.setAlertEnabled(config.getAlertEnabled());
        dto.setAlertThresholdType(config.getAlertThresholdType());
        dto.setAlertThresholdValue(config.getAlertThresholdValue());
        dto.setAlertEmail(config.getAlertEmail());
        dto.setTotalCount(config.getTotalCount());
        dto.setUsedCount(config.getUsedCount());
        int unused = this.kamiItemMapper.countUnused(config.getId());
        dto.setAvailableCount(unused);
        dto.setCreateTime(config.getCreateTime());
        dto.setUpdateTime(config.getUpdateTime());
        return dto;
    }

    private KamiItemRespDTO toItemRespDTO(XianyuKamiItem item) {
        KamiItemRespDTO dto = new KamiItemRespDTO();
        dto.setId(item.getId());
        dto.setKamiConfigId(item.getKamiConfigId());
        dto.setKamiContent(item.getKamiContent());
        dto.setStatus(item.getStatus());
        dto.setOrderId(item.getOrderId());
        dto.setUsedTime(item.getUsedTime());
        dto.setSortOrder(item.getSortOrder());
        dto.setCreateTime(item.getCreateTime());
        return dto;
    }

    private void checkAndSendAlert(XianyuKamiConfig config, Long kamiConfigId) {
        if (config == null || config.getAlertEnabled() == null || config.getAlertEnabled() != 1) {
            return;
        }
        int availableCount = this.kamiItemMapper.countUnused(kamiConfigId);
        int totalCount = config.getTotalCount() != null ? config.getTotalCount() : 0;
        int thresholdValue = config.getAlertThresholdValue() != null ? config.getAlertThresholdValue() : 10;
        int thresholdType = config.getAlertThresholdType() != null ? config.getAlertThresholdType() : 1;
        boolean shouldAlert = false;
        if (thresholdType == 1) {
            shouldAlert = availableCount < thresholdValue;
        } else if (totalCount > 0) {
            int percentage = availableCount * 100 / totalCount;
            boolean bl = shouldAlert = percentage < thresholdValue;
        }
        if (shouldAlert) {
            log.info("\u5361\u5bc6\u5e93\u5b58\u89e6\u53d1\u9884\u8b66: configId={}, available={}, total={}, thresholdType={}, thresholdValue={}", new Object[]{kamiConfigId, availableCount, totalCount, thresholdType, thresholdValue});
            this.emailNotifyService.sendKamiAlertEmail(config.getAlertEmail(), config.getAliasName(), availableCount, totalCount);
        }
    }
}

