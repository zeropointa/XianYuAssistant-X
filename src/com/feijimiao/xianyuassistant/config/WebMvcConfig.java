/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.core.io.ClassPathResource
 *  org.springframework.core.io.Resource
 *  org.springframework.web.servlet.HandlerInterceptor
 *  org.springframework.web.servlet.config.annotation.InterceptorRegistry
 *  org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
 *  org.springframework.web.servlet.config.annotation.WebMvcConfigurer
 *  org.springframework.web.servlet.resource.PathResourceResolver
 *  org.springframework.web.servlet.resource.ResourceResolver
 */
package com.feijimiao.xianyuassistant.config;

import com.feijimiao.xianyuassistant.interceptor.AuthInterceptor;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import org.springframework.web.servlet.resource.ResourceResolver;

@Configuration
public class WebMvcConfig
implements WebMvcConfigurer {
    @Autowired
    private AuthInterceptor authInterceptor;

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor((HandlerInterceptor)this.authInterceptor).addPathPatterns(new String[]{"/api/**", "/ai/**"}).excludePathPatterns(new String[]{"/api/login/**", "/api/system/version", "/api/system/checkUpdate"});
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // no-cache + must-revalidate：避免浏览器缓存旧的扩展脚本（xianyu-extra.js）
        registry.addResourceHandler(new String[]{"/**"}).addResourceLocations(new String[]{"classpath:/static/"}).setCacheControl(org.springframework.http.CacheControl.noCache().mustRevalidate()).resourceChain(true).addResolver((ResourceResolver)new PathResourceResolver(){

            protected Resource getResource(String resourcePath, Resource location) throws IOException {
                Resource requestedResource = location.createRelative(resourcePath);
                if (requestedResource.exists() && requestedResource.isReadable()) {
                    return requestedResource;
                }
                if (resourcePath.startsWith("api/")) {
                    return null;
                }
                return new ClassPathResource("/static/index.html");
            }
        });
    }
}

