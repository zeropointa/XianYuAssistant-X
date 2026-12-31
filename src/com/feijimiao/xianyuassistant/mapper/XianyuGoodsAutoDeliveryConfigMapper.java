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
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface XianyuGoodsAutoDeliveryConfigMapper
extends BaseMapper<XianyuGoodsAutoDeliveryConfig> {
    @Select(value={"SELECT id, xianyu_account_id, xianyu_goods_id, xy_goods_id, delivery_mode, sku_id, sku_name, auto_delivery_content, kami_config_ids, kami_delivery_template, auto_delivery_image_url, auto_confirm_shipment, auto_bargain_free_shipping, rag_delay_seconds, strftime('%Y-%m-%d %H:%M:%S', create_time) as create_time, strftime('%Y-%m-%d %H:%M:%S', update_time) as update_time FROM xianyu_goods_auto_delivery_config WHERE xianyu_account_id = #{xianyuAccountId} AND xy_goods_id = #{xyGoodsId} AND sku_id = #{skuId} LIMIT 1"})
    public XianyuGoodsAutoDeliveryConfig findByAccountIdAndGoodsIdAndSkuId(@Param(value="xianyuAccountId") Long var1, @Param(value="xyGoodsId") String var2, @Param(value="skuId") String var3);

    @Select(value={"SELECT id, xianyu_account_id, xianyu_goods_id, xy_goods_id, delivery_mode, sku_id, sku_name, auto_delivery_content, kami_config_ids, kami_delivery_template, auto_delivery_image_url, auto_confirm_shipment, auto_bargain_free_shipping, rag_delay_seconds, strftime('%Y-%m-%d %H:%M:%S', create_time) as create_time, strftime('%Y-%m-%d %H:%M:%S', update_time) as update_time FROM xianyu_goods_auto_delivery_config WHERE xianyu_account_id = #{xianyuAccountId} AND xy_goods_id = #{xyGoodsId} AND (sku_id IS NULL OR sku_id = '') LIMIT 1"})
    public XianyuGoodsAutoDeliveryConfig findByAccountIdAndGoodsIdNoSku(@Param(value="xianyuAccountId") Long var1, @Param(value="xyGoodsId") String var2);

    @Select(value={"SELECT id, xianyu_account_id, xianyu_goods_id, xy_goods_id, delivery_mode, sku_id, sku_name, auto_delivery_content, kami_config_ids, kami_delivery_template, auto_delivery_image_url, auto_confirm_shipment, auto_bargain_free_shipping, rag_delay_seconds, strftime('%Y-%m-%d %H:%M:%S', create_time) as create_time, strftime('%Y-%m-%d %H:%M:%S', update_time) as update_time FROM xianyu_goods_auto_delivery_config WHERE xianyu_account_id = #{xianyuAccountId} AND xy_goods_id = #{xyGoodsId} ORDER BY sku_id ASC"})
    public List<XianyuGoodsAutoDeliveryConfig> findByAccountIdAndGoodsId(@Param(value="xianyuAccountId") Long var1, @Param(value="xyGoodsId") String var2);

    @Select(value={"SELECT id, xianyu_account_id, xianyu_goods_id, xy_goods_id, delivery_mode, sku_id, sku_name, auto_delivery_content, kami_config_ids, kami_delivery_template, auto_delivery_image_url, auto_confirm_shipment, auto_bargain_free_shipping, rag_delay_seconds, strftime('%Y-%m-%d %H:%M:%S', create_time) as create_time, strftime('%Y-%m-%d %H:%M:%S', update_time) as update_time FROM xianyu_goods_auto_delivery_config WHERE xianyu_account_id = #{xianyuAccountId} ORDER BY create_time DESC"})
    public List<XianyuGoodsAutoDeliveryConfig> findByAccountId(@Param(value="xianyuAccountId") Long var1);

    @Delete(value={"DELETE FROM xianyu_goods_auto_delivery_config WHERE xianyu_account_id = #{xianyuAccountId}"})
    public int deleteByAccountId(@Param(value="xianyuAccountId") Long var1);
}

