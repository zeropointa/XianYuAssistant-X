/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.mapper.BaseMapper
 *  org.apache.ibatis.annotations.Mapper
 *  org.apache.ibatis.annotations.Param
 *  org.apache.ibatis.annotations.Select
 *  org.apache.ibatis.annotations.Update
 */
package com.feijimiao.xianyuassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.feijimiao.xianyuassistant.entity.XianyuKamiItem;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface XianyuKamiItemMapper
extends BaseMapper<XianyuKamiItem> {
    @Select(value={"SELECT * FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} AND status = 0 ORDER BY sort_order ASC LIMIT 1"})
    public XianyuKamiItem findNextUnused(@Param(value="kamiConfigId") Long var1);

    @Select(value={"SELECT * FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} AND status = 0 ORDER BY RANDOM() LIMIT 1"})
    public XianyuKamiItem findRandomUnused(@Param(value="kamiConfigId") Long var1);

    @Select(value={"SELECT * FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} ORDER BY sort_order ASC"})
    public List<XianyuKamiItem> findByConfigId(@Param(value="kamiConfigId") Long var1);

    @Select(value={"<script>SELECT * FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} <if test='status != null'>AND status = #{status} </if><if test='keyword != null and keyword != \"\"'>AND kami_content LIKE '%' || #{keyword} || '%' </if>ORDER BY sort_order ASC</script>"})
    public List<XianyuKamiItem> findByConfigIdWithFilter(@Param(value="kamiConfigId") Long var1, @Param(value="status") Integer var2, @Param(value="keyword") String var3);

    @Select(value={"SELECT COUNT(*) FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} AND status = 0"})
    public int countUnused(@Param(value="kamiConfigId") Long var1);

    @Select(value={"SELECT COUNT(*) FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} AND status = 1"})
    public int countUsed(@Param(value="kamiConfigId") Long var1);

    @Select(value={"SELECT COUNT(*) FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId}"})
    public int countByConfigId(@Param(value="kamiConfigId") Long var1);

    @Select(value={"SELECT COUNT(*) FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} AND kami_content = #{kamiContent}"})
    public int countByConfigIdAndContent(@Param(value="kamiConfigId") Long var1, @Param(value="kamiContent") String var2);

    @Update(value={"UPDATE xianyu_kami_item SET status = 1, order_id = #{orderId}, used_time = datetime('now', 'localtime') WHERE id = #{id} AND status = 0"})
    public int markUsed(@Param(value="id") Long var1, @Param(value="orderId") String var2);

    @Update(value={"UPDATE xianyu_kami_item SET status = 0, order_id = NULL, used_time = NULL WHERE id = #{id} AND status = 1"})
    public int markUnused(@Param(value="id") Long var1);

    @Select(value={"SELECT * FROM xianyu_kami_item WHERE kami_config_id = #{kamiConfigId} AND status = #{status} ORDER BY sort_order ASC"})
    public List<XianyuKamiItem> findByConfigIdAndStatus(@Param(value="kamiConfigId") Long var1, @Param(value="status") Integer var2);
}

