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
 *  org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.feijimiao.xianyuassistant.cache.CacheService;
import com.feijimiao.xianyuassistant.entity.SysLoginToken;
import com.feijimiao.xianyuassistant.entity.SysUser;
import com.feijimiao.xianyuassistant.mapper.SysLoginTokenMapper;
import com.feijimiao.xianyuassistant.mapper.SysUserMapper;
import com.feijimiao.xianyuassistant.service.AuthService;
import com.feijimiao.xianyuassistant.service.bo.ChangePasswordReqBO;
import com.feijimiao.xianyuassistant.service.bo.CheckUserExistsRespBO;
import com.feijimiao.xianyuassistant.service.bo.LoginReqBO;
import com.feijimiao.xianyuassistant.service.bo.LoginRespBO;
import com.feijimiao.xianyuassistant.service.bo.RegisterReqBO;
import com.feijimiao.xianyuassistant.util.JwtUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl
implements AuthService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long LOGIN_ATTEMPT_WINDOW_MS = 600000L;
    private static final String LOGIN_ATTEMPT_PREFIX = "login_attempt:";
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysLoginTokenMapper sysLoginTokenMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private CacheService cacheService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public CheckUserExistsRespBO checkUserExists() {
        CheckUserExistsRespBO respBO = new CheckUserExistsRespBO();
        long count = this.sysUserMapper.selectCount(null);
        respBO.setExists(count > 0L);
        return respBO;
    }

    @Override
    public LoginRespBO register(RegisterReqBO reqBO) {
        long count = this.sysUserMapper.selectCount(null);
        if (count > 0L) {
            throw new RuntimeException("\u5df2\u6709\u8d26\u53f7\uff0c\u65e0\u6cd5\u6ce8\u518c");
        }
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(SysUser::getUsername, (Object)reqBO.getUsername());
        SysUser existing = (SysUser)this.sysUserMapper.selectOne((Wrapper)wrapper);
        if (existing != null) {
            throw new RuntimeException("\u7528\u6237\u540d\u5df2\u5b58\u5728");
        }
        SysUser user = new SysUser();
        user.setUsername(reqBO.getUsername());
        user.setPassword(this.passwordEncoder.encode((CharSequence)reqBO.getPassword()));
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now().format(FORMATTER));
        user.setUpdatedTime(LocalDateTime.now().format(FORMATTER));
        this.sysUserMapper.insert(user);
        log.info("[Auth] \u6ce8\u518c\u6210\u529f: username={}", (Object)reqBO.getUsername());
        LoginReqBO loginReqBO = new LoginReqBO();
        loginReqBO.setUsername(reqBO.getUsername());
        loginReqBO.setPassword(reqBO.getPassword());
        return this.login(loginReqBO);
    }

    @Override
    public LoginRespBO login(LoginReqBO reqBO) {
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(SysUser::getUsername, (Object)reqBO.getUsername());
        SysUser user = (SysUser)this.sysUserMapper.selectOne((Wrapper)wrapper);
        if (user == null) {
            throw new RuntimeException("\u7528\u6237\u540d\u6216\u5bc6\u7801\u9519\u8bef");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("\u8d26\u53f7\u5df2\u88ab\u7981\u7528");
        }
        if (!this.passwordEncoder.matches((CharSequence)reqBO.getPassword(), user.getPassword())) {
            throw new RuntimeException("\u7528\u6237\u540d\u6216\u5bc6\u7801\u9519\u8bef");
        }
        String token = this.jwtUtil.generateToken(user.getId(), user.getUsername());
        LambdaQueryWrapper tokenWrapper = new LambdaQueryWrapper();
        tokenWrapper.eq(SysLoginToken::getUserId, (Object)user.getId());
        this.sysLoginTokenMapper.delete((Wrapper)tokenWrapper);
        SysLoginToken loginToken = new SysLoginToken();
        loginToken.setUserId(user.getId());
        loginToken.setToken(token);
        loginToken.setDeviceId(reqBO.getDeviceId());
        loginToken.setLoginIp(reqBO.getIp());
        loginToken.setExpireTime(LocalDateTime.now().plusDays(30L).format(FORMATTER));
        loginToken.setCreatedTime(LocalDateTime.now().format(FORMATTER));
        loginToken.setUpdatedTime(LocalDateTime.now().format(FORMATTER));
        this.sysLoginTokenMapper.insert(loginToken);
        user.setLastLoginTime(LocalDateTime.now().format(FORMATTER));
        user.setLastLoginIp(reqBO.getIp());
        this.sysUserMapper.updateById(user);
        this.cacheService.put("token:" + token, user.getId(), 30L, TimeUnit.DAYS);
        log.info("[Auth] \u767b\u5f55\u6210\u529f: username={}, ip={}", (Object)reqBO.getUsername(), (Object)reqBO.getIp());
        LoginRespBO respBO = new LoginRespBO();
        respBO.setToken(token);
        respBO.setUsername(user.getUsername());
        return respBO;
    }

    @Override
    public boolean isTokenValid(String token) {
        Object cached = this.cacheService.get("token:" + token);
        if (cached != null) {
            return true;
        }
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(SysLoginToken::getToken, (Object)token);
        SysLoginToken loginToken = (SysLoginToken)this.sysLoginTokenMapper.selectOne((Wrapper)wrapper);
        if (loginToken == null) {
            return false;
        }
        try {
            LocalDateTime expireTime = LocalDateTime.parse(loginToken.getExpireTime(), FORMATTER);
            if (expireTime.isBefore(LocalDateTime.now())) {
                this.sysLoginTokenMapper.deleteById(loginToken.getId());
                return false;
            }
        }
        catch (Exception e) {
            log.warn("[Auth] \u89e3\u6790Token\u8fc7\u671f\u65f6\u95f4\u5931\u8d25: {}", (Object)loginToken.getExpireTime());
        }
        this.cacheService.put("token:" + token, loginToken.getUserId(), 30L, TimeUnit.DAYS);
        return true;
    }

    @Override
    public boolean checkLoginAttempt(String ip) {
        String key = LOGIN_ATTEMPT_PREFIX + ip;
        Object count = this.cacheService.get(key);
        if (count == null) {
            return true;
        }
        if (count instanceof Number) {
            return ((Number)count).intValue() < 5;
        }
        try {
            long val = Long.parseLong(count.toString());
            return val < 5L;
        }
        catch (Exception e) {
            return true;
        }
    }

    @Override
    public void recordLoginFailure(String ip) {
        String key = LOGIN_ATTEMPT_PREFIX + ip;
        if (!this.cacheService.containsKey(key)) {
            this.cacheService.put(key, this.cacheService.increment(key), 600000L, TimeUnit.MILLISECONDS);
        } else {
            this.cacheService.increment(key);
            if (this.cacheService.getExpire(key) == -1L) {
                this.cacheService.expire(key, 600000L, TimeUnit.MILLISECONDS);
            }
        }
    }

    @Override
    public void clearLoginFailure(String ip) {
        String key = LOGIN_ATTEMPT_PREFIX + ip;
        this.cacheService.remove(key);
    }

    @Override
    public SysUser getCurrentUser(Long userId) {
        return (SysUser)this.sysUserMapper.selectById(userId);
    }

    @Override
    public void changePassword(ChangePasswordReqBO reqBO) {
        SysUser user = (SysUser)this.sysUserMapper.selectById(reqBO.getUserId());
        if (user == null) {
            throw new RuntimeException("\u7528\u6237\u4e0d\u5b58\u5728");
        }
        if (!this.passwordEncoder.matches((CharSequence)reqBO.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("\u539f\u5bc6\u7801\u9519\u8bef");
        }
        user.setPassword(this.passwordEncoder.encode((CharSequence)reqBO.getNewPassword()));
        user.setUpdatedTime(LocalDateTime.now().format(FORMATTER));
        this.sysUserMapper.updateById(user);
        log.info("[Auth] \u4fee\u6539\u5bc6\u7801\u6210\u529f: userId={}", (Object)reqBO.getUserId());
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        LambdaQueryWrapper wrapper = new LambdaQueryWrapper();
        wrapper.eq(SysLoginToken::getToken, (Object)token);
        this.sysLoginTokenMapper.delete((Wrapper)wrapper);
        this.cacheService.remove("token:" + token);
        log.info("[Auth] \u9000\u51fa\u767b\u5f55\u6210\u529f");
    }
}

