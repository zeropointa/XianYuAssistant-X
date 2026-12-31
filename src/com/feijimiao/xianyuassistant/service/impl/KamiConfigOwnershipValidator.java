/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.entity.XianyuKamiConfig;
import com.feijimiao.xianyuassistant.exception.BusinessException;
import com.feijimiao.xianyuassistant.mapper.XianyuKamiConfigMapper;

final class KamiConfigOwnershipValidator {
    private KamiConfigOwnershipValidator() {
    }

    static void validate(Long accountId, Integer deliveryMode, String kamiConfigIds, XianyuKamiConfigMapper configMapper) {
        if (!Integer.valueOf(2).equals(deliveryMode) || kamiConfigIds == null || kamiConfigIds.isBlank()) {
            return;
        }
        if (accountId == null || accountId <= 0L) {
            throw new BusinessException("\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
        }
        for (String value : kamiConfigIds.split(",")) {
            Long configId;
            String trimmed = value.trim();
            if (trimmed.isEmpty()) continue;
            try {
                configId = Long.valueOf(trimmed);
            }
            catch (NumberFormatException e) {
                throw new BusinessException("\u5361\u5bc6\u914d\u7f6eID\u683c\u5f0f\u65e0\u6548");
            }
            XianyuKamiConfig config = (XianyuKamiConfig)configMapper.selectById(configId);
            if (config != null && accountId.equals(config.getXianyuAccountId())) continue;
            throw new BusinessException("\u7ed1\u5b9a\u7684\u5361\u5bc6\u914d\u7f6e\u4e0d\u5b58\u5728\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u8d26\u53f7");
        }
    }
}

