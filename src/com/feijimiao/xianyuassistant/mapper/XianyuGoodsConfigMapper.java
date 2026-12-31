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

import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface XianyuGoodsConfigMapper {
    @Select(value={"SELECT * FROM xianyu_goods_config WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId}"})
    public XianyuGoodsConfig selectByAccountAndGoodsId(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2);

    @Select(value={"SELECT * FROM xianyu_goods_config WHERE xianyu_account_id = #{accountId}"})
    public List<XianyuGoodsConfig> selectByAccountId(@Param(value="accountId") Long var1);

    @Insert(value={"INSERT INTO xianyu_goods_config (xianyu_account_id, xianyu_goods_id, xy_goods_id, xianyu_auto_delivery_on, xianyu_auto_reply_on, xianyu_auto_reply_context_on, xianyu_keyword_reply_on, human_intervention_on, human_intervention_minutes, fixed_material) VALUES (#{xianyuAccountId}, #{xianyuGoodsId}, #{xyGoodsId}, #{xianyuAutoDeliveryOn}, #{xianyuAutoReplyOn}, #{xianyuAutoReplyContextOn}, #{xianyuKeywordReplyOn}, #{humanInterventionOn}, #{humanInterventionMinutes}, #{fixedMaterial})"})
    @Options(useGeneratedKeys=true, keyProperty="id")
    public int insert(XianyuGoodsConfig var1);

    @Update(value={"UPDATE xianyu_goods_config SET xianyu_auto_delivery_on = #{xianyuAutoDeliveryOn}, xianyu_auto_reply_on = #{xianyuAutoReplyOn}, xianyu_auto_reply_context_on = #{xianyuAutoReplyContextOn}, xianyu_keyword_reply_on = #{xianyuKeywordReplyOn}, human_intervention_on = #{humanInterventionOn}, human_intervention_minutes = #{humanInterventionMinutes}, fixed_material = #{fixedMaterial} WHERE id = #{id}"})
    public int update(XianyuGoodsConfig var1);

    @Update(value={"UPDATE xianyu_goods_config SET fixed_material = #{fixedMaterial} WHERE xianyu_account_id = #{accountId} AND xy_goods_id = #{xyGoodsId}"})
    public int updateFixedMaterial(@Param(value="accountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="fixedMaterial") String var3);

    @Delete(value={"DELETE FROM xianyu_goods_config WHERE xianyu_account_id = #{accountId}"})
    public int deleteByAccountId(@Param(value="accountId") Long var1);
}

