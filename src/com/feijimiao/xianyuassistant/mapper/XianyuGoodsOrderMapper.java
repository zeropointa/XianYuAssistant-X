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

import com.feijimiao.xianyuassistant.entity.XianyuGoodsOrder;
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
public interface XianyuGoodsOrderMapper {
    @Insert(value={"INSERT INTO xianyu_goods_order (xianyu_account_id, xianyu_goods_id, xy_goods_id, pnm_id, order_id, buyer_user_id, buyer_user_name, sid, content, state, fail_reason, confirm_state, goods_title, sku_name, order_create_time, pay_success_time, consign_time, total_price, buy_num, is_bargain, bargain_stage) VALUES (#{xianyuAccountId}, #{xianyuGoodsId}, #{xyGoodsId}, #{pnmId}, #{orderId}, #{buyerUserId}, #{buyerUserName}, #{sid}, #{content}, #{state}, #{failReason}, #{confirmState}, #{goodsTitle}, #{skuName}, #{orderCreateTime}, #{paySuccessTime}, #{consignTime}, #{totalPrice}, #{buyNum}, COALESCE(#{isBargain}, 0), #{bargainStage})"})
    @Options(useGeneratedKeys=true, keyProperty="id")
    public int insert(XianyuGoodsOrder var1);

    @Select(value={"SELECT * FROM xianyu_goods_order WHERE xianyu_account_id = #{accountId} ORDER BY create_time DESC"})
    public List<XianyuGoodsOrder> selectByAccountId(@Param(value="accountId") Long var1);

    @Delete(value={"DELETE FROM xianyu_goods_order WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT r.*, g.title as goods_title FROM xianyu_goods_order r LEFT JOIN xianyu_goods g ON r.xy_goods_id = g.xy_good_id WHERE r.xianyu_account_id = #{accountId} <if test='xyGoodsId != null and xyGoodsId != \"\"'>AND r.xy_goods_id = #{xyGoodsId} </if><if test='keyword != null and keyword != \"\"'>AND (g.title LIKE '%' || #{keyword} || '%' OR r.sku_name LIKE '%' || #{keyword} || '%' OR r.buyer_user_name LIKE '%' || #{keyword} || '%' OR r.content LIKE '%' || #{keyword} || '%') </if>ORDER BY r.create_time DESC LIMIT #{limit} OFFSET #{offset}</script>"})
    @Results(value={@Result(property="id", column="id"), @Result(property="xianyuAccountId", column="xianyu_account_id"), @Result(property="xianyuGoodsId", column="xianyu_goods_id"), @Result(property="xyGoodsId", column="xy_goods_id"), @Result(property="pnmId", column="pnm_id"), @Result(property="orderId", column="order_id"), @Result(property="buyerUserId", column="buyer_user_id"), @Result(property="buyerUserName", column="buyer_user_name"), @Result(property="sid", column="sid"), @Result(property="content", column="content"), @Result(property="state", column="state"), @Result(property="failReason", column="fail_reason"), @Result(property="confirmState", column="confirm_state"), @Result(property="createTime", column="create_time"), @Result(property="goodsTitle", column="goods_title"), @Result(property="skuName", column="sku_name"), @Result(property="orderCreateTime", column="order_create_time"), @Result(property="paySuccessTime", column="pay_success_time"), @Result(property="consignTime", column="consign_time"), @Result(property="totalPrice", column="total_price"), @Result(property="buyNum", column="buy_num"), @Result(property="isBargain", column="is_bargain"), @Result(property="bargainStage", column="bargain_stage")})
    public List<XianyuGoodsOrder> selectByAccountIdWithPage(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="keyword") String var3, @Param(value="limit") int var4, @Param(value="offset") int var5);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_goods_order r LEFT JOIN xianyu_goods g ON r.xy_goods_id = g.xy_good_id WHERE r.xianyu_account_id = #{accountId} <if test='xyGoodsId != null and xyGoodsId != \"\"'>AND r.xy_goods_id = #{xyGoodsId} </if><if test='keyword != null and keyword != \"\"'>AND (g.title LIKE '%' || #{keyword} || '%' OR r.sku_name LIKE '%' || #{keyword} || '%' OR r.buyer_user_name LIKE '%' || #{keyword} || '%' OR r.content LIKE '%' || #{keyword} || '%') </if></script>"})
    public long countByAccountId(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="keyword") String var3);

    @Update(value={"UPDATE xianyu_goods_order SET state = #{state} WHERE id = #{id}"})
    public int updateState(@Param(value="id") Long var1, @Param(value="state") Integer var2);

    @Update(value={"UPDATE xianyu_goods_order SET state = #{state}, content = #{content} WHERE id = #{id}"})
    public int updateStateAndContent(@Param(value="id") Long var1, @Param(value="state") Integer var2, @Param(value="content") String var3);

    @Update(value={"UPDATE xianyu_goods_order SET state = #{state}, content = #{content}, fail_reason = #{failReason} WHERE id = #{id}"})
    public int updateStateContentAndFailReason(@Param(value="id") Long var1, @Param(value="state") Integer var2, @Param(value="content") String var3, @Param(value="failReason") String var4);

    @Select(value={"SELECT * FROM xianyu_goods_order WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId} AND order_id = #{orderId} LIMIT 1"})
    public XianyuGoodsOrder selectByOrderId(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="orderId") String var3);

    @Select(value={"SELECT * FROM xianyu_goods_order WHERE xianyu_account_id = #{accountId} AND order_id = #{orderId} LIMIT 1"})
    public XianyuGoodsOrder selectByAccountIdAndOrderId(@Param(value="accountId") Long var1, @Param(value="orderId") String var2);

    /**
     * 用平台真实状态回写订单：
     * confirm_state 只表示「买家确认收货」（交易成功 / finishTime 非空），
     * consign_time 取平台发货时间，delivered=1 时把本地 state 也推到「已发货」。
     */
    @Update(value={"UPDATE xianyu_goods_order SET confirm_state = #{confirmState}, consign_time = COALESCE(#{consignTime}, consign_time), state = CASE WHEN #{delivered} = 1 AND state < 1 THEN 1 ELSE state END WHERE xianyu_account_id = #{accountId} AND order_id = #{orderId}"})
    public int updateTradeState(@Param(value="accountId") Long var1, @Param(value="orderId") String var2, @Param(value="confirmState") Integer var3, @Param(value="consignTime") String var4, @Param(value="delivered") Integer var5);

    @Select(value={"SELECT * FROM xianyu_goods_order WHERE xianyu_account_id = #{accountId} AND pnm_id = #{pnmId}"})
    public XianyuGoodsOrder selectByPnmId(@Param(value="accountId") Long var1, @Param(value="pnmId") String var2);

    @Select(value={"<script>SELECT COUNT(DISTINCT xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) FROM xianyu_goods_order WHERE date(COALESCE(NULLIF(TRIM(pay_success_time), ''), create_time)) = date('now', '-1 day', 'localtime')<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if></script>"})
    public int countYesterdayOrders(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT COUNT(DISTINCT xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) FROM xianyu_goods_order WHERE state = 1<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if></script>"})
    public int countDeliverySuccess(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT COUNT(DISTINCT o.xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(o.order_id), ''), 'ROW_' || o.id)) FROM xianyu_goods_order o WHERE o.state = -1 AND NOT EXISTS (SELECT 1 FROM xianyu_goods_order s WHERE s.xianyu_account_id = o.xianyu_account_id AND s.state = 1 AND COALESCE(NULLIF(TRIM(s.order_id), ''), 'ROW_' || s.id) = COALESCE(NULLIF(TRIM(o.order_id), ''), 'ROW_' || o.id))<if test='accountId != null'> AND o.xianyu_account_id = #{accountId}</if></script>"})
    public int countDeliveryFail(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT COUNT(DISTINCT xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) FROM xianyu_goods_order<where><if test='accountId != null'>xianyu_account_id = #{accountId}</if></where></script>"})
    public int countAllOrders(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT COUNT(DISTINCT xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) FROM xianyu_goods_order WHERE date(COALESCE(NULLIF(TRIM(pay_success_time), ''), create_time)) = #{date}<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if></script>"})
    public int countOrdersByDate(@Param(value="date") String var1, @Param(value="accountId") Long var2);

    @Select(value={"<script>SELECT r.*, g.title as goods_title FROM xianyu_goods_order r LEFT JOIN xianyu_goods g ON r.xy_goods_id = g.xy_good_id WHERE 1=1 <if test='accountId != null'>AND r.xianyu_account_id = #{accountId} </if><if test='xyGoodsId != null and xyGoodsId != \"\"'>AND r.xy_goods_id = #{xyGoodsId} </if><if test='orderStatus != null'>AND r.state = #{orderStatus} </if><if test='keyword != null and keyword != \"\"'>AND (g.title LIKE '%' || #{keyword} || '%' OR r.sku_name LIKE '%' || #{keyword} || '%' OR r.buyer_user_name LIKE '%' || #{keyword} || '%' OR r.content LIKE '%' || #{keyword} || '%') </if>ORDER BY r.create_time DESC LIMIT #{limit} OFFSET #{offset}</script>"})
    @Results(value={@Result(property="id", column="id"), @Result(property="xianyuAccountId", column="xianyu_account_id"), @Result(property="xianyuGoodsId", column="xianyu_goods_id"), @Result(property="xyGoodsId", column="xy_goods_id"), @Result(property="pnmId", column="pnm_id"), @Result(property="orderId", column="order_id"), @Result(property="buyerUserId", column="buyer_user_id"), @Result(property="buyerUserName", column="buyer_user_name"), @Result(property="sid", column="sid"), @Result(property="content", column="content"), @Result(property="state", column="state"), @Result(property="failReason", column="fail_reason"), @Result(property="confirmState", column="confirm_state"), @Result(property="createTime", column="create_time"), @Result(property="goodsTitle", column="goods_title"), @Result(property="skuName", column="sku_name"), @Result(property="orderCreateTime", column="order_create_time"), @Result(property="paySuccessTime", column="pay_success_time"), @Result(property="consignTime", column="consign_time"), @Result(property="totalPrice", column="total_price"), @Result(property="buyNum", column="buy_num"), @Result(property="isBargain", column="is_bargain"), @Result(property="bargainStage", column="bargain_stage")})
    public List<XianyuGoodsOrder> selectByConditionWithPage(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="orderStatus") Integer var3, @Param(value="keyword") String var4, @Param(value="limit") int var5, @Param(value="offset") int var6);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_goods_order r LEFT JOIN xianyu_goods g ON r.xy_goods_id = g.xy_good_id WHERE 1=1 <if test='accountId != null'>AND r.xianyu_account_id = #{accountId} </if><if test='xyGoodsId != null and xyGoodsId != \"\"'>AND r.xy_goods_id = #{xyGoodsId} </if><if test='orderStatus != null'>AND r.state = #{orderStatus} </if><if test='keyword != null and keyword != \"\"'>AND (g.title LIKE '%' || #{keyword} || '%' OR r.sku_name LIKE '%' || #{keyword} || '%' OR r.buyer_user_name LIKE '%' || #{keyword} || '%' OR r.content LIKE '%' || #{keyword} || '%') </if></script>"})
    public long countByCondition(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="orderStatus") Integer var3, @Param(value="keyword") String var4);

    @Select(value={"<script>SELECT COUNT(DISTINCT xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) FROM xianyu_goods_order WHERE state = 1 AND date(COALESCE(NULLIF(TRIM(pay_success_time), ''), create_time)) = #{date}<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if></script>"})
    public int countDeliverySuccessByDate(@Param(value="date") String var1, @Param(value="accountId") Long var2);

    @Select(value={"<script>SELECT COUNT(DISTINCT o.xianyu_account_id || ':' || COALESCE(NULLIF(TRIM(o.order_id), ''), 'ROW_' || o.id)) FROM xianyu_goods_order o WHERE o.state = -1 AND date(COALESCE(NULLIF(TRIM(o.pay_success_time), ''), o.create_time)) = #{date} AND NOT EXISTS (SELECT 1 FROM xianyu_goods_order s WHERE s.xianyu_account_id = o.xianyu_account_id AND s.state = 1 AND COALESCE(NULLIF(TRIM(s.order_id), ''), 'ROW_' || s.id) = COALESCE(NULLIF(TRIM(o.order_id), ''), 'ROW_' || o.id))<if test='accountId != null'> AND o.xianyu_account_id = #{accountId}</if></script>"})
    public int countDeliveryFailByDate(@Param(value="date") String var1, @Param(value="accountId") Long var2);

    @Select(value={"<script>SELECT ROUND(COALESCE(SUM(order_amount), 0), 2) FROM (SELECT MAX(CAST(NULLIF(TRIM(total_price), '') AS REAL)) AS order_amount FROM xianyu_goods_order WHERE state = 1<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if> GROUP BY xianyu_account_id, COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) t WHERE order_amount IS NOT NULL AND order_amount &gt;= 0</script>"})
    public double sumDeliverySuccessAmount(@Param(value="accountId") Long var1);

    @Update(value={"UPDATE xianyu_goods_order SET sku_name = #{skuName} WHERE id = #{id}"})
    public int updateSkuName(@Param(value="id") Long var1, @Param(value="skuName") String var2);

    @Update(value={"UPDATE xianyu_goods_order SET buyer_user_name = #{buyerUserName}, order_create_time = #{orderCreateTime}, pay_success_time = #{paySuccessTime}, consign_time = #{consignTime}, sku_name = #{skuName}, goods_title = #{goodsTitle}, total_price = #{totalPrice}, buy_num = #{buyNum} WHERE id = #{id}"})
    public int updateOrderDetail(@Param(value="id") Long var1, @Param(value="buyerUserName") String var2, @Param(value="orderCreateTime") String var3, @Param(value="paySuccessTime") String var4, @Param(value="consignTime") String var5, @Param(value="skuName") String var6, @Param(value="goodsTitle") String var7, @Param(value="totalPrice") String var8, @Param(value="buyNum") Integer var9);

    @Select(value={"<script>SELECT ROUND(COALESCE(SUM(order_amount), 0), 2) FROM (SELECT COALESCE(MIN(date(NULLIF(TRIM(pay_success_time), ''))), MIN(date(create_time))) AS order_date, MAX(CAST(NULLIF(TRIM(total_price), '') AS REAL)) AS order_amount FROM xianyu_goods_order WHERE state = 1<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if> GROUP BY xianyu_account_id, COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) t WHERE order_amount IS NOT NULL AND order_amount &gt;= 0 AND order_date = #{date}</script>"})
    public double sumDeliverySuccessAmountByDate(@Param(value="date") String var1, @Param(value="accountId") Long var2);

    @Select(value={"<script>SELECT ROUND(COALESCE(SUM(order_amount), 0), 2) FROM (SELECT COALESCE(MIN(date(NULLIF(TRIM(pay_success_time), ''))), MIN(date(create_time))) AS order_date, MAX(CAST(NULLIF(TRIM(total_price), '') AS REAL)) AS order_amount FROM xianyu_goods_order WHERE state = 1<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if> GROUP BY xianyu_account_id, COALESCE(NULLIF(TRIM(order_id), ''), 'ROW_' || id)) t WHERE order_amount IS NOT NULL AND order_amount &gt;= 0 AND order_date &gt;= #{startDate} AND order_date &lt;= #{endDate}</script>"})
    public double sumDeliverySuccessAmountByDateRange(@Param(value="startDate") String var1, @Param(value="endDate") String var2, @Param(value="accountId") Long var3);

    @Update(value={"UPDATE xianyu_goods_order SET is_bargain = #{isBargain}, bargain_stage = #{bargainStage}, fail_reason = #{failReason} WHERE id = #{id}"})
    public int updateBargainStage(@Param(value="id") Long var1, @Param(value="isBargain") Integer var2, @Param(value="bargainStage") String var3, @Param(value="failReason") String var4);

    @Update(value={"UPDATE xianyu_goods_order SET is_bargain = 1, bargain_stage = #{bargainStage}, sid = COALESCE(NULLIF(#{sid}, ''), sid), buyer_user_id = COALESCE(NULLIF(#{buyerUserId}, ''), buyer_user_id), buyer_user_name = COALESCE(NULLIF(#{buyerUserName}, ''), buyer_user_name), fail_reason = NULL WHERE id = #{id}"})
    public int markBargainReady(@Param(value="id") Long var1, @Param(value="sid") String var2, @Param(value="buyerUserId") String var3, @Param(value="buyerUserName") String var4, @Param(value="bargainStage") String var5);
}

