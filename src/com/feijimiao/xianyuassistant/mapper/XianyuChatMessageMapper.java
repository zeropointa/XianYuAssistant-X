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

import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuChatMessageMapper {
    @Insert(value={"INSERT INTO xianyu_chat_message (xianyu_account_id, lwp, pnm_id, s_id, content_type, msg_content, sender_user_name, sender_user_id, sender_app_v, sender_os_type, reminder_url, xy_goods_id, complete_msg, message_time) VALUES (#{xianyuAccountId}, #{lwp}, #{pnmId}, #{sId}, #{contentType}, #{msgContent}, #{senderUserName}, #{senderUserId}, #{senderAppV}, #{senderOsType}, #{reminderUrl}, #{xyGoodsId}, #{completeMsg}, #{messageTime})"})
    @Options(useGeneratedKeys=true, keyProperty="id")
    public int insert(XianyuChatMessage var1);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId} AND pnm_id = #{pnmId}"})
    public XianyuChatMessage findByPnmId(@Param(value="accountId") Long var1, @Param(value="pnmId") String var2);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId} ORDER BY message_time DESC LIMIT #{limit} OFFSET #{offset}"})
    public List<XianyuChatMessage> findByAccountId(@Param(value="accountId") Long var1, @Param(value="limit") int var2, @Param(value="offset") int var3);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE s_id = #{sId} ORDER BY message_time ASC"})
    public List<XianyuChatMessage> findBySId(@Param(value="sId") String var1);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE sender_user_id = #{senderUserId} ORDER BY message_time DESC"})
    public List<XianyuChatMessage> findBySenderUserId(@Param(value="senderUserId") String var1);

    @Delete(value={"DELETE FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);

    @Select(value={"<script>SELECT * FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId} <if test='xyGoodsId != null and xyGoodsId != \"\"'>AND xy_goods_id = #{xyGoodsId} </if><if test='senderUserId != null and senderUserId != \"\"'>AND sender_user_id != #{senderUserId} </if>ORDER BY message_time DESC LIMIT #{limit} OFFSET #{offset}</script>"})
    public List<XianyuChatMessage> findMessagesByPage(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="senderUserId") String var3, @Param(value="limit") int var4, @Param(value="offset") int var5);

    @Select(value={"<script>SELECT COUNT(*) FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId} <if test='xyGoodsId != null and xyGoodsId != \"\"'>AND xy_goods_id = #{xyGoodsId} </if><if test='senderUserId != null and senderUserId != \"\"'>AND sender_user_id != #{senderUserId} </if></script>"})
    public int countMessages(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="senderUserId") String var3);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE s_id = #{sId} ORDER BY message_time DESC LIMIT #{limit} OFFSET #{offset}"})
    public List<XianyuChatMessage> findRecentBySId(@Param(value="sId") String var1, @Param(value="limit") int var2, @Param(value="offset") int var3);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId} AND s_id = #{sId} ORDER BY message_time DESC LIMIT #{limit} OFFSET #{offset}"})
    public List<XianyuChatMessage> findRecentByAccountIdAndSId(@Param(value="accountId") Long var1, @Param(value="sId") String var2, @Param(value="limit") int var3, @Param(value="offset") int var4);

    @Select(value={"SELECT * FROM xianyu_chat_message WHERE xianyu_account_id = #{accountId} AND s_id = #{sId} ORDER BY message_time ASC"})
    public List<XianyuChatMessage> findByAccountIdAndSId(@Param(value="accountId") Long var1, @Param(value="sId") String var2);
}

