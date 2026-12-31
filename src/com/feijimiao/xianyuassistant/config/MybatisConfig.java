/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PostConstruct
 *  org.apache.ibatis.session.SqlSessionFactory
 *  org.apache.ibatis.type.JdbcType
 *  org.apache.ibatis.type.TypeHandlerRegistry
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Configuration
 */
package com.feijimiao.xianyuassistant.config;

import com.feijimiao.xianyuassistant.config.CustomLocalDateTimeTypeHandler;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisConfig {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @PostConstruct
    public void registerTypeHandlers() {
        TypeHandlerRegistry registry = this.sqlSessionFactory.getConfiguration().getTypeHandlerRegistry();
        registry.register(LocalDateTime.class, JdbcType.TIMESTAMP, CustomLocalDateTimeTypeHandler.class);
    }
}

