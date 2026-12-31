/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.common;

public class ResultObject<T> {
    private Integer code;
    private String msg;
    private T data;

    public ResultObject() {
    }

    public ResultObject(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> ResultObject<T> success(T data) {
        return new ResultObject<T>(200, "\u64cd\u4f5c\u6210\u529f", data);
    }

    public static <T> ResultObject<T> success(T data, String message) {
        return new ResultObject<T>(200, message, data);
    }

    public static <T> ResultObject<T> failed(String message) {
        return new ResultObject<Object>(500, message, null);
    }

    public static <T> ResultObject<T> failed(Integer code, String message) {
        return new ResultObject<Object>(code, message, null);
    }

    public static <T> ResultObject<T> validateFailed(String message) {
        return new ResultObject<Object>(404, message, null);
    }

    public static <T> ResultObject<T> unauthorized(T data) {
        return new ResultObject<T>(401, "\u6682\u672a\u767b\u5f55\u6216token\u5df2\u7ecf\u8fc7\u671f", data);
    }

    public static <T> ResultObject<T> forbidden(T data) {
        return new ResultObject<T>(403, "\u6ca1\u6709\u76f8\u5173\u6743\u9650", data);
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return this.data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String toString() {
        return "ResultObject{code=" + this.code + ", msg='" + this.msg + "', data=" + String.valueOf(this.data) + "}";
    }
}

