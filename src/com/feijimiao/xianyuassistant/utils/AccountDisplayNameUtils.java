/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.utils;

import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AccountDisplayNameUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountDisplayNameUtils.class);
    @Autowired
    private XianyuAccountMapper accountMapper;
    private final Map<Long, String> accountNoteCache = new ConcurrentHashMap<Long, String>();

    public String getDisplayName(Long accountId) {
        if (accountId == null) {
            return "\u672a\u77e5\u8d26\u53f7";
        }
        String accountNote = this.accountNoteCache.get(accountId);
        if (accountNote == null) {
            try {
                XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(accountId);
                if (account != null && (accountNote = account.getAccountNote()) != null) {
                    this.accountNoteCache.put(accountId, accountNote);
                }
            }
            catch (Exception e) {
                log.debug("\u83b7\u53d6\u8d26\u53f7\u5907\u6ce8\u5931\u8d25: accountId={}, error={}", (Object)accountId, (Object)e.getMessage());
            }
        }
        if (accountNote != null && !accountNote.isEmpty()) {
            return String.format("%s\uff08%d\uff09", accountNote, accountId);
        }
        return String.format("\u8d26\u53f7%d", accountId);
    }

    public String getDisplayName(String accountId) {
        try {
            Long id = Long.parseLong(accountId);
            return this.getDisplayName(id);
        }
        catch (NumberFormatException e) {
            return "\u8d26\u53f7" + accountId;
        }
    }

    public void updateCache(Long accountId, String accountNote) {
        if (accountId != null && accountNote != null) {
            this.accountNoteCache.put(accountId, accountNote);
        }
    }

    public void clearCache(Long accountId) {
        if (accountId != null) {
            this.accountNoteCache.remove(accountId);
        }
    }

    public void clearAllCache() {
        this.accountNoteCache.clear();
    }
}

