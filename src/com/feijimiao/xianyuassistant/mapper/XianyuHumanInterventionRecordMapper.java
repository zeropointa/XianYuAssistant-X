/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Delete
 *  org.apache.ibatis.annotations.Insert
 *  org.apache.ibatis.annotations.Mapper
 *  org.apache.ibatis.annotations.Options
 *  org.apache.ibatis.annotations.Param
 *  org.apache.ibatis.annotations.Select
 */
package com.feijimiao.xianyuassistant.mapper;

import com.feijimiao.xianyuassistant.entity.XianyuHumanInterventionRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuHumanInterventionRecordMapper {
    @Insert(value={"INSERT INTO xianyu_human_intervention_record (xianyu_account_id, xy_goods_id, s_id, end_time) VALUES (#{xianyuAccountId}, #{xyGoodsId}, #{sId}, #{endTime})"})
    @Options(useGeneratedKeys=true, keyProperty="id")
    public int insert(XianyuHumanInterventionRecord var1);

    @Select(value={"SELECT * FROM xianyu_human_intervention_record WHERE s_id = #{sId} AND end_time > datetime('now', 'localtime') ORDER BY end_time DESC LIMIT 1"})
    public XianyuHumanInterventionRecord findActiveBySId(@Param(value="sId") String var1);

    @Delete(value={"DELETE FROM xianyu_human_intervention_record WHERE end_time < datetime('now', 'localtime')"})
    public int cleanExpired();

    @Delete(value={"DELETE FROM xianyu_human_intervention_record WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);
}

