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
import com.feijimiao.xianyuassistant.entity.XianyuRiskControlLog;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuRiskControlLogMapper
extends BaseMapper<XianyuRiskControlLog> {
    @Select(value={"<script>SELECT * FROM xianyu_risk_control_log <where><if test='accountId != null'>xianyu_account_id = #{accountId}</if></where> ORDER BY id DESC LIMIT #{limit}</script>"})
    public List<XianyuRiskControlLog> selectRecent(@Param(value="accountId") Long var1, @Param(value="limit") int var2);

    @Select(value={"SELECT event_type AS eventType, COUNT(*) AS count FROM xianyu_risk_control_log WHERE date(created_time)=date('now','localtime') GROUP BY event_type"})
    public List<Map<String, Object>> selectTodayStats();

    @Insert(value={"INSERT INTO xianyu_risk_control_log (xianyu_account_id, event_type, operation, risk_code, reason) VALUES (#{log.xianyuAccountId}, #{log.eventType}, #{log.operation}, #{log.riskCode}, #{log.reason})"})
    public int insertLog(@Param(value="log") XianyuRiskControlLog var1);
}

