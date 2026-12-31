/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PostConstruct
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.jdbc.core.JdbcTemplate
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.utils;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseChecker {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DatabaseChecker.class);
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void checkAutoDeliveryConfigData() {
        try {
            String checkTableSql = "SELECT name FROM sqlite_master WHERE type='table' AND name='xianyu_goods_auto_delivery_config'";
            List tableExists = this.jdbcTemplate.queryForList(checkTableSql);
            if (tableExists.isEmpty()) {
                log.info("\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u8868\u4e0d\u5b58\u5728,\u8df3\u8fc7\u6570\u636e\u68c0\u67e5(\u8868\u5c06\u5728\u540e\u7eed\u81ea\u52a8\u521b\u5efa)");
                return;
            }
            String sql = "SELECT id, xianyu_account_id, xy_goods_id, create_time, update_time FROM xianyu_goods_auto_delivery_config LIMIT 5";
            List results = this.jdbcTemplate.queryForList(sql);
            log.info("\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u8868\u6570\u636e\u68c0\u67e5:");
            if (results.isEmpty()) {
                log.info("  \u8868\u4e2d\u6682\u65e0\u6570\u636e");
            } else {
                for (Map row : results) {
                    log.info("  ID: {}, \u8d26\u53f7ID: {}, \u5546\u54c1ID: {}, \u521b\u5efa\u65f6\u95f4: {}, \u66f4\u65b0\u65f6\u95f4: {}", new Object[]{row.get("id"), row.get("xianyu_account_id"), row.get("xy_goods_id"), row.get("create_time"), row.get("update_time")});
                }
            }
        }
        catch (Exception e) {
            log.warn("\u68c0\u67e5\u81ea\u52a8\u53d1\u8d27\u914d\u7f6e\u8868\u6570\u636e\u65f6\u51fa\u73b0\u5f02\u5e38: {}", (Object)e.getMessage());
        }
    }

    @PostConstruct
    public void addAutoDeliveryImageUrlColumn() {
        try {
            String checkTableSql = "SELECT name FROM sqlite_master WHERE type='table' AND name='xianyu_goods_auto_delivery_config'";
            List tableExists = this.jdbcTemplate.queryForList(checkTableSql);
            if (tableExists.isEmpty()) {
                return;
            }
            String checkColumnSql = "PRAGMA table_info(xianyu_goods_auto_delivery_config)";
            List columns = this.jdbcTemplate.queryForList(checkColumnSql);
            boolean hasImageUrl = columns.stream().anyMatch(col -> "auto_delivery_image_url".equals(col.get("name")));
            if (!hasImageUrl) {
                this.jdbcTemplate.execute("ALTER TABLE xianyu_goods_auto_delivery_config ADD COLUMN auto_delivery_image_url TEXT");
                log.info("\u5df2\u4e3axianyu_goods_auto_delivery_config\u8868\u6dfb\u52a0auto_delivery_image_url\u5217");
            }
        }
        catch (Exception e) {
            log.warn("\u6dfb\u52a0auto_delivery_image_url\u5217\u65f6\u51fa\u73b0\u5f02\u5e38: {}", (Object)e.getMessage());
        }
    }
}

