/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.mapper.BaseMapper
 *  org.apache.ibatis.annotations.Delete
 *  org.apache.ibatis.annotations.Mapper
 *  org.apache.ibatis.annotations.Param
 *  org.apache.ibatis.annotations.Select
 */
package com.feijimiao.xianyuassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.feijimiao.xianyuassistant.entity.XianyuOperationLog;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuOperationLogMapper
extends BaseMapper<XianyuOperationLog> {
    @Select(value={"<script>SELECT * FROM xianyu_operation_log WHERE xianyu_account_id = #{accountId} <if test='operationType != null and operationType != \"\"'>  AND operation_type = #{operationType} </if><if test='operationModule != null and operationModule != \"\"'>  AND operation_module = #{operationModule} </if><if test='operationStatus != null'>  AND operation_status = #{operationStatus} </if>ORDER BY create_time DESC LIMIT #{pageSize} OFFSET #{offset}</script>"})
    public List<XianyuOperationLog> selectByPage(@Param(value="accountId") Long var1, @Param(value="operationType") String var2, @Param(value="operationModule") String var3, @Param(value="operationStatus") Integer var4, @Param(value="pageSize") Integer var5, @Param(value="offset") Integer var6);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_operation_log WHERE xianyu_account_id = #{accountId} <if test='operationType != null and operationType != \"\"'>  AND operation_type = #{operationType} </if><if test='operationModule != null and operationModule != \"\"'>  AND operation_module = #{operationModule} </if><if test='operationStatus != null'>  AND operation_status = #{operationStatus} </if></script>"})
    public Integer countByCondition(@Param(value="accountId") Long var1, @Param(value="operationType") String var2, @Param(value="operationModule") String var3, @Param(value="operationStatus") Integer var4);

    @Delete(value={"DELETE FROM xianyu_operation_log WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);

    @Delete(value={"DELETE FROM xianyu_operation_log WHERE create_time < #{cutoff}"})
    public int deleteOlderThan(@Param(value="cutoff") long var1);
}

