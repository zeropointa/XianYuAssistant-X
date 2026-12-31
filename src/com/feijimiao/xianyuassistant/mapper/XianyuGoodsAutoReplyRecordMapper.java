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
 *  org.apache.ibatis.annotations.Update
 */
package com.feijimiao.xianyuassistant.mapper;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoReplyRecord;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface XianyuGoodsAutoReplyRecordMapper {
    @Insert(value={"INSERT INTO xianyu_goods_auto_reply_record (xianyu_account_id, xianyu_goods_id, xy_goods_id, s_id, pnm_id, buyer_user_id, buyer_user_name, buyer_message, reply_content, reply_type, matched_keyword, trigger_context, state) VALUES (#{xianyuAccountId}, #{xianyuGoodsId}, #{xyGoodsId}, #{sId}, #{pnmId}, #{buyerUserId}, #{buyerUserName}, #{buyerMessage}, #{replyContent}, #{replyType}, #{matchedKeyword}, #{triggerContext}, #{state})"})
    @Options(useGeneratedKeys=true, keyProperty="id")
    public int insert(XianyuGoodsAutoReplyRecord var1);

    @Update(value={"UPDATE xianyu_goods_auto_reply_record SET state = #{state}, reply_content = #{replyContent} WHERE id = #{id}"})
    public int updateStateAndContent(@Param(value="id") Long var1, @Param(value="state") Integer var2, @Param(value="replyContent") String var3);

    @Update(value={"UPDATE xianyu_goods_auto_reply_record SET trigger_context = #{triggerContext} WHERE id = #{id}"})
    public int updateTriggerContext(@Param(value="id") Long var1, @Param(value="triggerContext") String var2);

    @Select(value={"SELECT * FROM xianyu_goods_auto_reply_record WHERE xianyu_account_id = #{accountId} ORDER BY create_time DESC"})
    public List<XianyuGoodsAutoReplyRecord> selectByAccountId(@Param(value="accountId") Long var1);

    @Select(value={"SELECT * FROM xianyu_goods_auto_reply_record WHERE xianyu_account_id = #{accountId} AND s_id = #{sId} ORDER BY create_time DESC LIMIT 1"})
    public XianyuGoodsAutoReplyRecord selectLatestByAccountIdAndSId(@Param(value="accountId") Long var1, @Param(value="sId") String var2);

    @Delete(value={"DELETE FROM xianyu_goods_auto_reply_record WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);

    @Select(value={"SELECT * FROM xianyu_goods_auto_reply_record WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId} ORDER BY create_time DESC LIMIT #{limit} OFFSET #{offset}"})
    public List<XianyuGoodsAutoReplyRecord> selectByAccountIdAndGoodsId(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="limit") int var3, @Param(value="offset") int var4);

    @Select(value={"SELECT COUNT(*) FROM xianyu_goods_auto_reply_record WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId}"})
    public int countByAccountIdAndGoodsId(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_goods_auto_reply_record WHERE date(create_time) = date('now', '-1 day', 'localtime')<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if></script>"})
    public int countYesterdayAiReplies(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_goods_auto_reply_record<where><if test='accountId != null'>xianyu_account_id = #{accountId}</if></where></script>"})
    public int countAllReplies(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_goods_auto_reply_record WHERE date(create_time) = #{date}<if test='accountId != null'> AND xianyu_account_id = #{accountId}</if></script>"})
    public int countAiRepliesByDate(@Param(value="date") String var1, @Param(value="accountId") Long var2);
}

