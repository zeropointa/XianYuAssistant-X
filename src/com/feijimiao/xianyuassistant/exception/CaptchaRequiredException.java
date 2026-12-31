/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.exception;

public class CaptchaRequiredException
extends RuntimeException {
    private final String captchaUrl;

    public CaptchaRequiredException(String captchaUrl) {
        super("\u9700\u8981\u5b8c\u6210\u6ed1\u5757\u9a8c\u8bc1");
        this.captchaUrl = captchaUrl;
    }

    public String getCaptchaUrl() {
        return this.captchaUrl;
    }
}

