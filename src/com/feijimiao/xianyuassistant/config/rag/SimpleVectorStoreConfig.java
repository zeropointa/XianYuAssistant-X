/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
 *  org.springframework.context.annotation.Configuration
 */
package com.feijimiao.xianyuassistant.config.rag;

import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name={"ai.enabled"}, havingValue="true")
public class SimpleVectorStoreConfig {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SimpleVectorStoreConfig.class);

    public SimpleVectorStoreConfig() {
        log.info("[SimpleVectorStoreConfig] AI \u529f\u80fd\u5df2\u542f\u7528\uff0cVectorStore \u5c06\u5ef6\u8fdf\u521d\u59cb\u5316");
    }
}

