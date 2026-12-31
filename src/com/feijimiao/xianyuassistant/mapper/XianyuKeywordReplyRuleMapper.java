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
import com.feijimiao.xianyuassistant.entity.XianyuKeywordReplyRule;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuKeywordReplyRuleMapper
extends BaseMapper<XianyuKeywordReplyRule> {
    @Select(value={"SELECT * FROM xianyu_keyword_reply_rule WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId}"})
    public List<XianyuKeywordReplyRule> selectByAccountAndGoodsId(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2);

    @Select(value={"SELECT * FROM xianyu_keyword_reply_rule WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId} AND keyword = #{keyword} AND is_fallback = 0"})
    public XianyuKeywordReplyRule selectByKeyword(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="keyword") String var3);

    @Select(value={"SELECT * FROM xianyu_keyword_reply_rule WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId} AND is_fallback = 1"})
    public XianyuKeywordReplyRule selectFallback(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2);

    @Select(value={"SELECT * FROM xianyu_keyword_reply_rule WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId} AND match_mode = 2 AND keyword = #{message} AND is_fallback = 0"})
    public List<XianyuKeywordReplyRule> matchExact(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="message") String var3);

    @Select(value={"SELECT * FROM xianyu_keyword_reply_rule WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId} AND match_mode = 1 AND #{message} LIKE '%' || keyword || '%' AND is_fallback = 0"})
    public List<XianyuKeywordReplyRule> matchFuzzy(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="message") String var3);

    @Delete(value={"DELETE FROM xianyu_keyword_reply_rule WHERE id = #{id}"})
    public int deleteById(@Param(value="id") Long var1);
}

