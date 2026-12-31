/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.backup.handler;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.backup.DataBackupHandler;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuCookie;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuCookieMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AccountBackupHandler
implements DataBackupHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountBackupHandler.class);
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private XianyuCookieMapper cookieMapper;

    @Override
    public String getModuleKey() {
        return "account";
    }

    @Override
    public String getModuleName() {
        return "\u95f2\u9c7c\u8d26\u53f7";
    }

    @Override
    public Map<String, Object> exportData() {
        List accounts = this.accountMapper.selectList(null);
        List cookies = this.cookieMapper.selectList(null);
        ArrayList accountList = new ArrayList();
        for (Object account : accounts) {
            LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("unb", ((XianyuAccount)account).getUnb());
            map.put("accountNote", ((XianyuAccount)account).getAccountNote());
            map.put("deviceId", ((XianyuAccount)account).getDeviceId());
            map.put("status", ((XianyuAccount)account).getStatus());
            accountList.add(map);
        }
        ArrayList cookieList = new ArrayList();
        for (XianyuCookie cookie : cookies) {
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(cookie.getXianyuAccountId());
            if (account == null) continue;
            LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("unb", account.getUnb());
            map.put("cookieText", cookie.getCookieText());
            map.put("mH5Tk", cookie.getMH5Tk());
            map.put("cookieStatus", cookie.getCookieStatus());
            map.put("expireTime", cookie.getExpireTime());
            map.put("websocketToken", cookie.getWebsocketToken());
            map.put("tokenExpireTime", cookie.getTokenExpireTime());
            cookieList.add(map);
        }
        LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("accounts", accountList);
        data.put("cookies", cookieList);
        return data;
    }

    @Override
    public void importData(Map<String, Object> data, Map<String, Object> context) {
        if (data == null) {
            return;
        }
        HashMap<String, Long> unbToAccountId = new HashMap<String, Long>();
        List accountMaps = (List)data.get("accounts");
        if (accountMaps != null) {
            for (Map map : accountMaps) {
                try {
                    XianyuAccount account;
                    String unb = (String)map.get("unb");
                    if (unb == null) continue;
                    LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                    wrapper.eq(XianyuAccount::getUnb, (Object)unb);
                    XianyuAccount existing = (XianyuAccount)this.accountMapper.selectOne((Wrapper)wrapper);
                    if (existing == null) {
                        account = new XianyuAccount();
                        account.setUnb(unb);
                        account.setAccountNote((String)map.get("accountNote"));
                        account.setDeviceId((String)map.get("deviceId"));
                        account.setStatus(map.get("status") != null ? Integer.valueOf(((Number)map.get("status")).intValue()) : null);
                        this.accountMapper.insert(account);
                    } else {
                        account = existing;
                        if (map.get("accountNote") != null) {
                            account.setAccountNote((String)map.get("accountNote"));
                        }
                        if (map.get("deviceId") != null) {
                            account.setDeviceId((String)map.get("deviceId"));
                        }
                        if (map.get("status") != null) {
                            account.setStatus(((Number)map.get("status")).intValue());
                        }
                        this.accountMapper.updateById(account);
                    }
                    unbToAccountId.put(unb, account.getId());
                }
                catch (Exception e) {
                    log.warn("[AccountBackup] \u5bfc\u5165\u5355\u6761\u8d26\u53f7\u6570\u636e\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
        }
        context.put("unbToAccountId", unbToAccountId);
        List cookieMaps = (List)data.get("cookies");
        if (cookieMaps != null) {
            for (Map map : cookieMaps) {
                try {
                    String unb = (String)map.get("unb");
                    if (unb == null || !unbToAccountId.containsKey(unb)) continue;
                    Long accountId = (Long)unbToAccountId.get(unb);
                    LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
                    wrapper.eq(XianyuCookie::getXianyuAccountId, (Object)accountId);
                    XianyuCookie existing = (XianyuCookie)this.cookieMapper.selectOne((Wrapper)wrapper);
                    XianyuCookie cookie = new XianyuCookie();
                    cookie.setXianyuAccountId(accountId);
                    cookie.setCookieText((String)map.get("cookieText"));
                    cookie.setMH5Tk((String)map.get("mH5Tk"));
                    cookie.setCookieStatus(map.get("cookieStatus") != null ? Integer.valueOf(((Number)map.get("cookieStatus")).intValue()) : null);
                    cookie.setExpireTime((String)map.get("expireTime"));
                    cookie.setWebsocketToken((String)map.get("websocketToken"));
                    cookie.setTokenExpireTime(map.get("tokenExpireTime") != null ? Long.valueOf(((Number)map.get("tokenExpireTime")).longValue()) : null);
                    if (existing == null) {
                        this.cookieMapper.insert(cookie);
                        continue;
                    }
                    cookie.setId(existing.getId());
                    this.cookieMapper.updateById(cookie);
                }
                catch (Exception e) {
                    log.warn("[AccountBackup] \u5bfc\u5165\u5355\u6761Cookie\u6570\u636e\u5931\u8d25: {}", (Object)e.getMessage());
                }
            }
        }
    }
}

