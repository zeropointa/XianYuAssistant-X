/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.core.conditions.Wrapper
 *  com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.controller.dto.ItemDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsAutoDeliveryConfig;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.entity.XianyuSysSetting;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoDeliveryConfigMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuSysSettingMapper;
import com.feijimiao.xianyuassistant.service.GoodsInfoService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoodsInfoServiceImpl
implements GoodsInfoService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(GoodsInfoServiceImpl.class);
    @Autowired
    private XianyuGoodsInfoMapper goodsInfoMapper;
    @Autowired(required = false)
    private XianyuGoodsAutoDeliveryConfigMapper autoDeliveryConfigMapper;
    @Autowired(required = false)
    private XianyuSysSettingMapper sysSettingMapper;
    private static final String KEY_AUTO_BARGAIN_DEFAULT = "auto_bargain_default_on";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String getCurrentTimeString() {
        return LocalDateTime.now().format(DATETIME_FORMATTER);
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean saveOrUpdateGoodsInfo(ItemDTO itemDTO, Long xianyuAccountId) {
        try {
            if (itemDTO == null || itemDTO.getDetailParams() == null || xianyuAccountId == null || xianyuAccountId <= 0L) {
                log.warn("\u5546\u54c1\u4fe1\u606f\u4e3a\u7a7a\uff0c\u8df3\u8fc7\u4fdd\u5b58");
                return false;
            }
            String xyGoodId = itemDTO.getDetailParams().getItemId();
            if (xyGoodId == null || xyGoodId.isEmpty()) {
                log.warn("\u5546\u54c1ID\u4e3a\u7a7a\uff0c\u8df3\u8fc7\u4fdd\u5b58");
                return false;
            }
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getXyGoodId, xyGoodId).eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            XianyuGoodsInfo existingGoods = this.goodsInfoMapper.selectOne(queryWrapper);
            XianyuGoodsInfo goodsInfo = new XianyuGoodsInfo();
            goodsInfo.setXyGoodId(xyGoodId);
            goodsInfo.setTitle(itemDTO.getDetailParams().getTitle());
            goodsInfo.setCoverPic(itemDTO.getDetailParams().getPicUrl());
            String infoPic = itemDTO.getDetailParams().getImageInfos();
            goodsInfo.setInfoPic(infoPic);
            goodsInfo.setDetailUrl(itemDTO.getDetailUrl());
            goodsInfo.setXianyuAccountId(xianyuAccountId);
            if (itemDTO.getPriceInfo() != null) {
                goodsInfo.setSoldPrice(itemDTO.getPriceInfo().getPrice());
            }
            goodsInfo.setStatus(itemDTO.getItemStatus());
            if (existingGoods != null) {
                goodsInfo.setId(existingGoods.getId());
                goodsInfo.setUpdatedTime(this.getCurrentTimeString());
                int updated = this.goodsInfoMapper.updateById(goodsInfo);
                log.info("\u66f4\u65b0\u5546\u54c1\u4fe1\u606f: xyGoodId={}, title={}, accountId={}", new Object[]{xyGoodId, goodsInfo.getTitle(), xianyuAccountId});
                return updated > 0;
            }
            goodsInfo.setCreatedTime(this.getCurrentTimeString());
            goodsInfo.setUpdatedTime(this.getCurrentTimeString());
            int inserted = this.goodsInfoMapper.insert(goodsInfo);
            log.info("\u65b0\u589e\u5546\u54c1\u4fe1\u606f: xyGoodId={}, title={}, id={}, accountId={}", new Object[]{xyGoodId, goodsInfo.getTitle(), goodsInfo.getId(), xianyuAccountId});
            if (inserted > 0) {
                this.ensureDefaultBargainFreeShipping(xianyuAccountId, xyGoodId);
            }
            return inserted > 0;
        }
        catch (Exception e) {
            log.error("\u4fdd\u5b58\u6216\u66f4\u65b0\u5546\u54c1\u4fe1\u606f\u5931\u8d25: itemId={}", (Object)(itemDTO.getDetailParams() != null ? itemDTO.getDetailParams().getItemId() : "null"), (Object)e);
            throw new RuntimeException("\u4fdd\u5b58\u6216\u66f4\u65b0\u5546\u54c1\u4fe1\u606f\u5931\u8d25: " + e.getMessage(), e);
        }
    }

    private void ensureDefaultBargainFreeShipping(Long accountId, String xyGoodId) {
        if (this.autoDeliveryConfigMapper == null) {
            return;
        }
        try {
            if (this.sysSettingMapper != null) {
                XianyuSysSetting setting = this.sysSettingMapper.selectOne(
                        new LambdaQueryWrapper<XianyuSysSetting>().eq(XianyuSysSetting::getSettingKey, KEY_AUTO_BARGAIN_DEFAULT).last("LIMIT 1"));
                if (setting != null && "0".equals(setting.getSettingValue())) {
                    return;
                }
            }
            XianyuGoodsAutoDeliveryConfig existing = this.autoDeliveryConfigMapper.findByAccountIdAndGoodsIdNoSku(accountId, xyGoodId);
            if (existing == null) {
                XianyuGoodsAutoDeliveryConfig cfg = new XianyuGoodsAutoDeliveryConfig();
                cfg.setXianyuAccountId(accountId);
                cfg.setXyGoodsId(xyGoodId);
                cfg.setAutoBargainFreeShipping(1);
                this.autoDeliveryConfigMapper.insert(cfg);
                log.info("\u65b0\u5546\u54c1\u5df2\u9ed8\u8ba4\u5f00\u542f\u62fc\u4e00\u5200\u81ea\u52a8\u514d\u62fc: accountId={}, xyGoodId={}", (Object)accountId, (Object)xyGoodId);
            }
        }
        catch (Exception e) {
            log.warn("\u65b0\u5546\u54c1\u9ed8\u8ba4\u5f00\u542f\u62fc\u4e00\u5200\u514d\u62fc\u5931\u8d25: xyGoodId={}, err={}", (Object)xyGoodId, (Object)e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public int batchSaveOrUpdateGoodsInfo(List<ItemDTO> itemList, Long xianyuAccountId) {
        if (itemList == null || itemList.isEmpty()) {
            log.warn("\u5546\u54c1\u5217\u8868\u4e3a\u7a7a\uff0c\u8df3\u8fc7\u6279\u91cf\u4fdd\u5b58");
            return 0;
        }
        int successCount = 0;
        for (ItemDTO itemDTO : itemList) {
            try {
                if (!this.saveOrUpdateGoodsInfo(itemDTO, xianyuAccountId)) continue;
                ++successCount;
            }
            catch (Exception e) {
                log.error("\u6279\u91cf\u4fdd\u5b58\u5546\u54c1\u4fe1\u606f\u65f6\u51fa\u9519: itemId={}", (Object)(itemDTO.getDetailParams() != null ? itemDTO.getDetailParams().getItemId() : "null"), (Object)e);
            }
        }
        log.info("\u6279\u91cf\u4fdd\u5b58\u5546\u54c1\u4fe1\u606f\u5b8c\u6210: \u603b\u6570={}, \u6210\u529f={}, accountId={}", new Object[]{itemList.size(), successCount, xianyuAccountId});
        return successCount;
    }

    @Override
    public XianyuGoodsInfo getByAccountIdAndXyGoodId(Long xianyuAccountId, String xyGoodId) {
        try {
            if (xianyuAccountId == null || xianyuAccountId <= 0L || xyGoodId == null || xyGoodId.isBlank()) {
                return null;
            }
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getXyGoodId, xyGoodId).eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            return this.goodsInfoMapper.selectOne(queryWrapper);
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u8d26\u53f7\u548c\u95f2\u9c7c\u5546\u54c1ID\u67e5\u8be2\u5546\u54c1\u4fe1\u606f\u5931\u8d25: accountId={}, xyGoodId={}", new Object[]{xianyuAccountId, xyGoodId, e});
            return null;
        }
    }

    @Override
    public List<XianyuGoodsInfo> listByStatus(Integer status) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getStatus, status);
            queryWrapper.last("ORDER BY CAST(xy_good_id AS INTEGER) DESC, id DESC");
            return this.goodsInfoMapper.selectList(queryWrapper);
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u72b6\u6001\u67e5\u8be2\u5546\u54c1\u5217\u8868\u5931\u8d25: status={}", (Object)status, (Object)e);
            return null;
        }
    }

    @Override
    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer status, Long xianyuAccountId) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getStatus, status);
            if (xianyuAccountId != null) {
                queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            }
            queryWrapper.last("ORDER BY CAST(xy_good_id AS INTEGER) DESC, id DESC");
            return this.goodsInfoMapper.selectList(queryWrapper);
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u72b6\u6001\u548c\u8d26\u53f7ID\u67e5\u8be2\u5546\u54c1\u5217\u8868\u5931\u8d25: status={}, accountId={}", new Object[]{status, xianyuAccountId, e});
            return null;
        }
    }

    @Override
    public List<XianyuGoodsInfo> listByStatus(Integer status, int pageNum, int pageSize) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getStatus, status);
            int offset = (pageNum - 1) * pageSize;
            return this.goodsInfoMapper.selectList(queryWrapper.last("ORDER BY CAST(xy_good_id AS INTEGER) DESC, id DESC LIMIT " + offset + ", " + pageSize));
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u72b6\u6001\u67e5\u8be2\u5546\u54c1\u5217\u8868\u5931\u8d25: status={}, pageNum={}, pageSize={}", new Object[]{status, pageNum, pageSize, e});
            return new ArrayList<XianyuGoodsInfo>();
        }
    }

    private void applyKeyword(LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper, String keyword) {
        if (keyword == null) {
            return;
        }
        String kw = keyword.trim();
        if (kw.isEmpty()) {
            return;
        }
        String escaped = kw.toLowerCase(java.util.Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        String pattern = "%" + escaped + "%";
        queryWrapper.and(w -> w
                .apply("LOWER(title) LIKE {0} ESCAPE '\\'", pattern)
                .or()
                .apply("LOWER(xy_good_id) LIKE {0} ESCAPE '\\'", pattern));
    }

    private void applyDeliveryFilter(LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper, String deliveryFilter) {
        if (deliveryFilter == null) {
            return;
        }
        String f = deliveryFilter.trim().toLowerCase(java.util.Locale.ROOT);
        if (f.isEmpty() || "all".equals(f)) {
            return;
        }
        switch (f) {
            case "on":
                queryWrapper.apply("EXISTS (SELECT 1 FROM xianyu_goods_config gc WHERE gc.xianyu_account_id = xianyu_goods.xianyu_account_id AND gc.xy_goods_id = xianyu_goods.xy_good_id AND gc.xianyu_auto_delivery_on = 1)");
                break;
            case "off":
                queryWrapper.apply("NOT EXISTS (SELECT 1 FROM xianyu_goods_config gc WHERE gc.xianyu_account_id = xianyu_goods.xianyu_account_id AND gc.xy_goods_id = xianyu_goods.xy_good_id AND gc.xianyu_auto_delivery_on = 1)");
                break;
            case "no_confirm":
                queryWrapper.apply("NOT EXISTS (SELECT 1 FROM xianyu_goods_auto_delivery_config ac WHERE ac.xianyu_account_id = xianyu_goods.xianyu_account_id AND ac.xy_goods_id = xianyu_goods.xy_good_id AND (ac.sku_id IS NULL OR ac.sku_id = '') AND ac.auto_confirm_shipment = 1)");
                break;
            case "text":
                queryWrapper.apply("EXISTS (SELECT 1 FROM xianyu_goods_auto_delivery_config ac WHERE ac.xianyu_account_id = xianyu_goods.xianyu_account_id AND ac.xy_goods_id = xianyu_goods.xy_good_id AND (ac.sku_id IS NULL OR ac.sku_id = '') AND (ac.delivery_mode = 1 OR ac.delivery_mode IS NULL) AND ac.auto_delivery_content IS NOT NULL AND TRIM(ac.auto_delivery_content) != '')");
                break;
            case "kami":
                queryWrapper.apply("EXISTS (SELECT 1 FROM xianyu_goods_auto_delivery_config ac WHERE ac.xianyu_account_id = xianyu_goods.xianyu_account_id AND ac.xy_goods_id = xianyu_goods.xy_good_id AND (ac.sku_id IS NULL OR ac.sku_id = '') AND ac.delivery_mode = 2)");
                break;
            default:
                break;
        }
    }

    @Override
    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer status, Long xianyuAccountId, int pageNum, int pageSize) {
        return this.listByStatusAndAccountId(status, xianyuAccountId, null, null, pageNum, pageSize);
    }

    @Override
    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer status, Long xianyuAccountId, String keyword, int pageNum, int pageSize) {
        return this.listByStatusAndAccountId(status, xianyuAccountId, keyword, null, pageNum, pageSize);
    }

    @Override
    public List<XianyuGoodsInfo> listByStatusAndAccountId(Integer status, Long xianyuAccountId, String keyword, String deliveryFilter, int pageNum, int pageSize) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getStatus, status);
            if (xianyuAccountId != null) {
                queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            }
            this.applyKeyword(queryWrapper, keyword);
            this.applyDeliveryFilter(queryWrapper, deliveryFilter);
            int offset = (pageNum - 1) * pageSize;
            return this.goodsInfoMapper.selectList(queryWrapper.last("ORDER BY CAST(xy_good_id AS INTEGER) DESC, id DESC LIMIT " + offset + ", " + pageSize));
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u72b6\u6001\u548c\u8d26\u53f7ID\u67e5\u8be2\u5546\u54c1\u5217\u8868\u5931\u8d25: status={}, accountId={}, keyword={}, filter={}, pageNum={}, pageSize={}", new Object[]{status, xianyuAccountId, keyword, deliveryFilter, pageNum, pageSize, e});
            return new ArrayList<XianyuGoodsInfo>();
        }
    }

    @Override
    public List<XianyuGoodsInfo> listByAccountId(Long xianyuAccountId, int pageNum, int pageSize) {
        return this.listByAccountId(xianyuAccountId, null, null, pageNum, pageSize);
    }

    @Override
    public List<XianyuGoodsInfo> listByAccountId(Long xianyuAccountId, String keyword, int pageNum, int pageSize) {
        return this.listByAccountId(xianyuAccountId, keyword, null, pageNum, pageSize);
    }

    @Override
    public List<XianyuGoodsInfo> listByAccountId(Long xianyuAccountId, String keyword, String deliveryFilter, int pageNum, int pageSize) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            if (xianyuAccountId != null) {
                queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            }
            this.applyKeyword(queryWrapper, keyword);
            this.applyDeliveryFilter(queryWrapper, deliveryFilter);
            int offset = (pageNum - 1) * pageSize;
            return this.goodsInfoMapper.selectList(queryWrapper.last("ORDER BY CAST(xy_good_id AS INTEGER) DESC, id DESC LIMIT " + offset + ", " + pageSize));
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u8d26\u53f7ID\u67e5\u8be2\u5546\u54c1\u5217\u8868\u5931\u8d25: accountId={}, keyword={}, filter={}, pageNum={}, pageSize={}", new Object[]{xianyuAccountId, keyword, deliveryFilter, pageNum, pageSize, e});
            return new ArrayList<XianyuGoodsInfo>();
        }
    }

    @Override
    public int countByStatusAndAccountId(Integer status, Long xianyuAccountId) {
        return this.countByStatusAndAccountId(status, xianyuAccountId, null, null);
    }

    @Override
    public int countByStatusAndAccountId(Integer status, Long xianyuAccountId, String keyword) {
        return this.countByStatusAndAccountId(status, xianyuAccountId, keyword, null);
    }

    @Override
    public int countByStatusAndAccountId(Integer status, Long xianyuAccountId, String keyword, String deliveryFilter) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getStatus, status);
            if (xianyuAccountId != null) {
                queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            }
            this.applyKeyword(queryWrapper, keyword);
            this.applyDeliveryFilter(queryWrapper, deliveryFilter);
            return Math.toIntExact(this.goodsInfoMapper.selectCount(queryWrapper));
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u72b6\u6001\u548c\u8d26\u53f7ID\u7edf\u8ba1\u5546\u54c1\u6570\u91cf\u5931\u8d25: status={}, accountId={}, keyword={}, filter={}", new Object[]{status, xianyuAccountId, keyword, deliveryFilter, e});
            return 0;
        }
    }

    @Override
    public int countByAccountId(Long xianyuAccountId) {
        return this.countByAccountId(xianyuAccountId, null, null);
    }

    @Override
    public int countByAccountId(Long xianyuAccountId, String keyword) {
        return this.countByAccountId(xianyuAccountId, keyword, null);
    }

    @Override
    public int countByAccountId(Long xianyuAccountId, String keyword, String deliveryFilter) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            if (xianyuAccountId != null) {
                queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            }
            this.applyKeyword(queryWrapper, keyword);
            this.applyDeliveryFilter(queryWrapper, deliveryFilter);
            return Math.toIntExact(this.goodsInfoMapper.selectCount(queryWrapper));
        }
        catch (Exception e) {
            log.error("\u6839\u636e\u8d26\u53f7ID\u7edf\u8ba1\u5546\u54c1\u6570\u91cf\u5931\u8d25: accountId={}, keyword={}, filter={}", new Object[]{xianyuAccountId, keyword, deliveryFilter, e});
            return 0;
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateDetailInfo(Long xianyuAccountId, String xyGoodId, String detailInfo) {
        try {
            if (xianyuAccountId == null || xianyuAccountId <= 0L) {
                return false;
            }
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getXyGoodId, xyGoodId).eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            XianyuGoodsInfo existingGoods = this.goodsInfoMapper.selectOne(queryWrapper);
            if (existingGoods == null) {
                log.warn("\u5546\u54c1\u4e0d\u5b58\u5728\uff0c\u65e0\u6cd5\u66f4\u65b0\u8be6\u60c5: xyGoodId={}", (Object)xyGoodId);
                return false;
            }
            existingGoods.setDetailInfo(detailInfo);
            existingGoods.setUpdatedTime(this.getCurrentTimeString());
            int updated = this.goodsInfoMapper.updateById(existingGoods);
            log.info("\u66f4\u65b0\u5546\u54c1\u8be6\u60c5\u6210\u529f: xyGoodId={}, \u8be6\u60c5\u957f\u5ea6={}", (Object)xyGoodId, (Object)(detailInfo != null ? detailInfo.length() : 0));
            return updated > 0;
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u5546\u54c1\u8be6\u60c5\u5931\u8d25: xyGoodId={}", (Object)xyGoodId, (Object)e);
            throw new RuntimeException("\u66f4\u65b0\u5546\u54c1\u8be6\u60c5\u5931\u8d25: " + e.getMessage(), e);
        }
    }

    @Override
    public String getDetailInfoByGoodsId(Long xianyuAccountId, String xyGoodId) {
        if (xianyuAccountId == null || xianyuAccountId <= 0L) {
            return null;
        }
        LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
        queryWrapper.eq(XianyuGoodsInfo::getXyGoodId, xyGoodId).eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
        XianyuGoodsInfo goods = this.goodsInfoMapper.selectOne(queryWrapper);
        return goods != null ? goods.getDetailInfo() : null;
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean deleteGoodsInfo(Long xianyuAccountId, String xyGoodId) {
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getXyGoodId, xyGoodId);
            queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            XianyuGoodsInfo existingGoods = this.goodsInfoMapper.selectOne(queryWrapper);
            if (existingGoods == null) {
                log.warn("\u5546\u54c1\u4e0d\u5b58\u5728\uff0c\u65e0\u6cd5\u5220\u9664: xyGoodId={}, accountId={}", (Object)xyGoodId, (Object)xianyuAccountId);
                return false;
            }
            int deleted = this.goodsInfoMapper.deleteById(existingGoods.getId());
            log.info("\u5220\u9664\u5546\u54c1\u6210\u529f: xyGoodId={}, title={}, id={}, accountId={}", new Object[]{xyGoodId, existingGoods.getTitle(), existingGoods.getId(), xianyuAccountId});
            return deleted > 0;
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u5546\u54c1\u5931\u8d25: xyGoodId={}, accountId={}", new Object[]{xyGoodId, xianyuAccountId, e});
            throw new RuntimeException("\u5220\u9664\u5546\u54c1\u5931\u8d25: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor={Exception.class})
    public boolean updateSkuCount(Long xianyuAccountId, String xyGoodId, int skuCount) {
        try {
            if (xianyuAccountId == null || xianyuAccountId <= 0L) {
                return false;
            }
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getXyGoodId, xyGoodId).eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            XianyuGoodsInfo existingGoods = this.goodsInfoMapper.selectOne(queryWrapper);
            if (existingGoods == null) {
                log.warn("\u5546\u54c1\u4e0d\u5b58\u5728\uff0c\u65e0\u6cd5\u66f4\u65b0SKU\u6570\u91cf: xyGoodId={}", (Object)xyGoodId);
                return false;
            }
            existingGoods.setSkuCount(skuCount);
            existingGoods.setUpdatedTime(this.getCurrentTimeString());
            int updated = this.goodsInfoMapper.updateById(existingGoods);
            log.info("\u66f4\u65b0\u5546\u54c1SKU\u6570\u91cf\u6210\u529f: xyGoodId={}, skuCount={}", (Object)xyGoodId, (Object)skuCount);
            return updated > 0;
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u5546\u54c1SKU\u6570\u91cf\u5931\u8d25: xyGoodId={}", (Object)xyGoodId, (Object)e);
            return false;
        }
    }

    @Override
    public void markOfflineIfNotInRemote(Long xianyuAccountId, Set<String> remoteItemIds) {
        if (xianyuAccountId == null || remoteItemIds == null) {
            return;
        }
        try {
            LambdaQueryWrapper<XianyuGoodsInfo> queryWrapper = new LambdaQueryWrapper<XianyuGoodsInfo>();
            queryWrapper.eq(XianyuGoodsInfo::getXianyuAccountId, xianyuAccountId);
            queryWrapper.in(XianyuGoodsInfo::getStatus, 0, 1);
            List<XianyuGoodsInfo> localItems = this.goodsInfoMapper.selectList(queryWrapper);
            int markedCount = 0;
            for (XianyuGoodsInfo localItem : localItems) {
                if (remoteItemIds.contains(localItem.getXyGoodId())) continue;
                localItem.setStatus(-1);
                localItem.setUpdatedTime(this.getCurrentTimeString());
                this.goodsInfoMapper.updateById(localItem);
                ++markedCount;
                log.info("\u5546\u54c1\u5df2\u5220\u9664(\u8fdc\u7a0b\u4e0d\u5b58\u5728): xyGoodId={}, title={}", (Object)localItem.getXyGoodId(), (Object)localItem.getTitle());
            }
            if (markedCount > 0) {
                log.info("\u3010\u8d26\u53f7{}\u3011\u540c\u6b65\u65f6\u6807\u8bb0{}\u4e2a\u5546\u54c1\u4e3a\u5df2\u5220\u9664(status=-1)", (Object)xianyuAccountId, (Object)markedCount);
            }
        }
        catch (Exception e) {
            log.error("\u6807\u8bb0\u5220\u9664\u5546\u54c1\u5931\u8d25: accountId={}", (Object)xianyuAccountId, (Object)e);
        }
    }
}

