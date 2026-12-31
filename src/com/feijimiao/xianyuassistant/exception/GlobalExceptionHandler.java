/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.web.bind.annotation.ExceptionHandler
 *  org.springframework.web.bind.annotation.RestControllerAdvice
 */
package com.feijimiao.xianyuassistant.exception;

import com.feijimiao.xianyuassistant.exception.BusinessException;
import com.feijimiao.xianyuassistant.exception.CaptchaRequiredException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(value={BusinessException.class})
    public Map<String, Object> handleBusinessException(BusinessException e) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        result.put("code", e.getCode());
        result.put("message", e.getMessage());
        return result;
    }

    @ExceptionHandler(value={CaptchaRequiredException.class})
    public Map<String, Object> handleCaptchaRequiredException(CaptchaRequiredException e) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        result.put("code", 401);
        result.put("message", e.getMessage());
        result.put("captchaUrl", e.getCaptchaUrl());
        return result;
    }

    @ExceptionHandler(value={Exception.class})
    public Map<String, Object> handleException(Exception e) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        result.put("code", 500);
        result.put("message", e.getMessage() != null ? e.getMessage() : "\u7cfb\u7edf\u5f02\u5e38");
        return result;
    }
}

