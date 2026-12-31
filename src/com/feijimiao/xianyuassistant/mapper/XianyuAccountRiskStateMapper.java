/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.mapper.BaseMapper
 *  org.apache.ibatis.annotations.Insert
 *  org.apache.ibatis.annotations.Mapper
 *  org.apache.ibatis.annotations.Param
 *  org.apache.ibatis.annotations.Select
 */
package com.feijimiao.xianyuassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.feijimiao.xianyuassistant.entity.XianyuAccountRiskState;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuAccountRiskStateMapper
extends BaseMapper<XianyuAccountRiskState> {
    @Select(value={"SELECT * FROM xianyu_account_risk_state"})
    public List<XianyuAccountRiskState> selectAllStates();

    @Insert(value={"INSERT INTO xianyu_account_risk_state (xianyu_account_id, risk_level, risk_code, risk_reason, captcha_url, cooldown_until, session_cooldown_until, consecutive_fail_count, daily_request_count, daily_request_date, last_notice_time, updated_time) VALUES (#{state.xianyuAccountId}, #{state.riskLevel}, #{state.riskCode}, #{state.riskReason}, #{state.captchaUrl}, #{state.cooldownUntil}, #{state.sessionCooldownUntil}, #{state.consecutiveFailCount}, #{state.dailyRequestCount}, #{state.dailyRequestDate}, #{state.lastNoticeTime}, datetime('now','localtime')) ON CONFLICT(xianyu_account_id) DO UPDATE SET risk_level=excluded.risk_level, risk_code=excluded.risk_code, risk_reason=excluded.risk_reason, captcha_url=excluded.captcha_url, cooldown_until=excluded.cooldown_until, session_cooldown_until=excluded.session_cooldown_until, consecutive_fail_count=excluded.consecutive_fail_count, daily_request_count=excluded.daily_request_count, daily_request_date=excluded.daily_request_date, last_notice_time=excluded.last_notice_time, updated_time=datetime('now','localtime')"})
    public int upsert(@Param(value="state") XianyuAccountRiskState var1);
}

