/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.utils;

import java.util.Random;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XianyuDeviceUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(XianyuDeviceUtils.class);
    private static final String CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final Random random = new Random();

    public static String generateDeviceId(String userId) {
        char[] result = new char[36];
        for (int i = 0; i < 36; ++i) {
            if (i == 8 || i == 13 || i == 18 || i == 23) {
                result[i] = 45;
                continue;
            }
            if (i == 14) {
                result[i] = 52;
                continue;
            }
            int randomValue = random.nextInt(16);
            result[i] = i == 19 ? CHARS.charAt(3 & randomValue | 8) : CHARS.charAt(randomValue);
        }
        return new String(result) + "-" + userId;
    }

    public static String generateMid() {
        int randomPart = random.nextInt(1000);
        long timestamp = System.currentTimeMillis();
        return randomPart + String.valueOf(timestamp) + " 0";
    }

    public static String generateUuid() {
        long timestamp = System.currentTimeMillis();
        return "-" + timestamp + "1";
    }

    public static void main(String[] args) {
        String userId = "3888777108";
        String deviceId = XianyuDeviceUtils.generateDeviceId(userId);
        System.out.println("\u8bbe\u5907ID: " + deviceId);
        String mid = XianyuDeviceUtils.generateMid();
        System.out.println("\u6d88\u606fID: " + mid);
        String uuid = XianyuDeviceUtils.generateUuid();
        System.out.println("UUID: " + uuid);
    }
}

