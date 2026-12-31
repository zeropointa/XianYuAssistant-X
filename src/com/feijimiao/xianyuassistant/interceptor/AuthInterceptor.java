/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  jakarta.servlet.http.HttpServletRequest
 *  jakarta.servlet.http.HttpServletResponse
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 *  org.springframework.web.method.HandlerMethod
 *  org.springframework.web.servlet.HandlerInterceptor
 */
package com.feijimiao.xianyuassistant.interceptor;

import com.feijimiao.xianyuassistant.annotation.NoAuth;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.context.UserContext;
import com.feijimiao.xianyuassistant.service.AuthService;
import com.feijimiao.xianyuassistant.util.JwtUtil;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor
implements HandlerInterceptor {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthService authService;
    private final Gson gson = new Gson();

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod)handler;
        if (handlerMethod.getMethodAnnotation(NoAuth.class) != null || handlerMethod.getBeanType().getAnnotation(NoAuth.class) != null) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || token.isEmpty()) {
            this.writeUnauthorized(response, "\u6682\u672a\u767b\u5f55\u6216token\u5df2\u7ecf\u8fc7\u671f");
            return false;
        }
        if (!this.jwtUtil.validateToken(token)) {
            this.writeUnauthorized(response, "Token\u65e0\u6548\u6216\u5df2\u8fc7\u671f");
            return false;
        }
        if (!this.authService.isTokenValid(token)) {
            this.writeUnauthorized(response, "\u8d26\u53f7\u5df2\u5728\u5176\u4ed6\u8bbe\u5907\u767b\u5f55");
            return false;
        }
        Long userId = this.jwtUtil.getUserIdFromToken(token);
        String username = this.jwtUtil.getUsernameFromToken(token);
        request.setAttribute("currentUserId", (Object)userId);
        request.setAttribute("currentUsername", (Object)username);
        UserContext.set(userId, username);
        return true;
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        ResultObject<Object> result = ResultObject.unauthorized(null);
        result.setMsg(message);
        response.getWriter().write(this.gson.toJson(result));
    }
}

