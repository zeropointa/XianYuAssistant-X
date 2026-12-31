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
import com.feijimiao.xianyuassistant.entity.XianyuKeywordReplyContent;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuKeywordReplyContentMapper
extends BaseMapper<XianyuKeywordReplyContent> {
    @Select(value={"SELECT * FROM xianyu_keyword_reply_content WHERE rule_id = #{ruleId}"})
    public List<XianyuKeywordReplyContent> selectByRuleId(@Param(value="ruleId") Long var1);

    @Delete(value={"DELETE FROM xianyu_keyword_reply_content WHERE rule_id = #{ruleId}"})
    public int deleteByRuleId(@Param(value="ruleId") Long var1);
}

