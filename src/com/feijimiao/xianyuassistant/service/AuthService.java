/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.SysUser;
import com.feijimiao.xianyuassistant.service.bo.ChangePasswordReqBO;
import com.feijimiao.xianyuassistant.service.bo.CheckUserExistsRespBO;
import com.feijimiao.xianyuassistant.service.bo.LoginReqBO;
import com.feijimiao.xianyuassistant.service.bo.LoginRespBO;
import com.feijimiao.xianyuassistant.service.bo.RegisterReqBO;

public interface AuthService {
    public CheckUserExistsRespBO checkUserExists();

    public LoginRespBO register(RegisterReqBO var1);

    public LoginRespBO login(LoginReqBO var1);

    public boolean isTokenValid(String var1);

    public boolean checkLoginAttempt(String var1);

    public void recordLoginFailure(String var1);

    public void clearLoginFailure(String var1);

    public SysUser getCurrentUser(Long var1);

    public void changePassword(ChangePasswordReqBO var1);

    public void logout(String var1);
}

