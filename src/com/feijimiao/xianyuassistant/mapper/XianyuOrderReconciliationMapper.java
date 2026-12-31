/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Delete
 *  org.apache.ibatis.annotations.Insert
 *  org.apache.ibatis.annotations.Mapper
 *  org.apache.ibatis.annotations.Options
 *  org.apache.ibatis.annotations.Param
 *  org.apache.ibatis.annotations.Result
 *  org.apache.ibatis.annotations.Results
 *  org.apache.ibatis.annotations.Select
 *  org.apache.ibatis.annotations.Update
 */
package com.feijimiao.xianyuassistant.mapper;

import com.feijimiao.xianyuassistant.entity.XianyuOrderReconciliation;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface XianyuOrderReconciliationMapper {
    @Delete(value={"DELETE FROM xianyu_order_reconciliation WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);

    @Insert(value={"INSERT INTO xianyu_order_reconciliation (xianyu_account_id, order_id, kind, status, attempt_count, last_error) VALUES (#{xianyuAccountId}, #{orderId}, #{kind}, #{status}, #{attemptCount}, #{lastError}) ON CONFLICT(xianyu_account_id, order_id, kind) DO UPDATE SET status = CASE WHEN xianyu_order_reconciliation.status = 'resolved' THEN 'resolved' ELSE excluded.status END, attempt_count = MAX(xianyu_order_reconciliation.attempt_count, excluded.attempt_count), last_error = excluded.last_error, updated_time = CURRENT_TIMESTAMP"})
    @Options(useGeneratedKeys=true, keyProperty="id")
    public int upsert(XianyuOrderReconciliation var1);

    @Select(value={"SELECT * FROM xianyu_order_reconciliation WHERE kind = 'confirm_shipment_only' AND status = 'pending' AND attempt_count < 5 ORDER BY created_time ASC LIMIT #{limit}"})
    @Results(value={@Result(property="id", column="id"), @Result(property="xianyuAccountId", column="xianyu_account_id"), @Result(property="orderId", column="order_id"), @Result(property="kind", column="kind"), @Result(property="status", column="status"), @Result(property="attemptCount", column="attempt_count"), @Result(property="lastError", column="last_error"), @Result(property="resolveNote", column="resolve_note"), @Result(property="createdTime", column="created_time"), @Result(property="updatedTime", column="updated_time")})
    public List<XianyuOrderReconciliation> selectPendingConfirmations(@Param(value="limit") int var1);

    @Select(value={"SELECT * FROM xianyu_order_reconciliation WHERE xianyu_account_id = #{accountId} AND order_id = #{orderId} AND kind = 'uncertain_ws_send' AND status = 'manual_required' LIMIT 1"})
    @Results(value={@Result(property="id", column="id"), @Result(property="xianyuAccountId", column="xianyu_account_id"), @Result(property="orderId", column="order_id"), @Result(property="kind", column="kind"), @Result(property="status", column="status"), @Result(property="attemptCount", column="attempt_count"), @Result(property="lastError", column="last_error"), @Result(property="resolveNote", column="resolve_note"), @Result(property="createdTime", column="created_time"), @Result(property="updatedTime", column="updated_time")})
    public XianyuOrderReconciliation selectBlockingUncertainSend(@Param(value="accountId") Long var1, @Param(value="orderId") String var2);

    @Update(value={"UPDATE xianyu_order_reconciliation SET status = 'resolved', resolve_note = #{note}, last_error = NULL, updated_time = CURRENT_TIMESTAMP WHERE id = #{id}"})
    public int markResolved(@Param(value="id") Long var1, @Param(value="note") String var2);

    @Update(value={"UPDATE xianyu_order_reconciliation SET attempt_count = attempt_count + 1, last_error = #{error}, status = CASE WHEN attempt_count + 1 >= 5 THEN 'manual_required' ELSE 'pending' END, updated_time = CURRENT_TIMESTAMP WHERE id = #{id}"})
    public int recordRetryFailure(@Param(value="id") Long var1, @Param(value="error") String var2);
}

