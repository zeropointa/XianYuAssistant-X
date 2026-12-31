/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.constants;

public class OperationConstants {

    public static class TargetType {
        public static final String ACCOUNT = "ACCOUNT";
        public static final String MESSAGE = "MESSAGE";
        public static final String ORDER = "ORDER";
        public static final String GOODS = "GOODS";
        public static final String COOKIE = "COOKIE";
        public static final String TOKEN = "TOKEN";
        public static final String WEBSOCKET = "WEBSOCKET";
    }

    public static class Status {
        public static final int SUCCESS = 1;
        public static final int FAIL = 0;
        public static final int PARTIAL = 2;
    }

    public static class Module {
        public static final String WEBSOCKET = "WEBSOCKET";
        public static final String ACCOUNT = "ACCOUNT";
        public static final String COOKIE = "COOKIE";
        public static final String TOKEN = "TOKEN";
        public static final String MESSAGE = "MESSAGE";
        public static final String ORDER = "ORDER";
        public static final String GOODS = "GOODS";
        public static final String AUTO_DELIVERY = "AUTO_DELIVERY";
        public static final String QR_LOGIN = "QR_LOGIN";
        public static final String HEARTBEAT = "HEARTBEAT";
    }

    public static class Type {
        public static final String CONNECT = "CONNECT";
        public static final String DISCONNECT = "DISCONNECT";
        public static final String RECONNECT = "RECONNECT";
        public static final String LOGIN = "LOGIN";
        public static final String ADD = "ADD";
        public static final String UPDATE = "UPDATE";
        public static final String DELETE = "DELETE";
        public static final String REFRESH = "REFRESH";
        public static final String SEND = "SEND";
        public static final String RECEIVE = "RECEIVE";
        public static final String SYNC = "SYNC";
        public static final String VERIFY = "VERIFY";
    }
}

