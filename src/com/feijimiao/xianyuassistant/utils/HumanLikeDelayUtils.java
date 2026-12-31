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

public class HumanLikeDelayUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(HumanLikeDelayUtils.class);
    private static final Random random = new Random();

    public static void shortDelay() {
        HumanLikeDelayUtils.delay(500, 1500);
    }

    public static void mediumDelay() {
        HumanLikeDelayUtils.delay(1000, 3000);
    }

    public static void longDelay() {
        HumanLikeDelayUtils.delay(2000, 5000);
    }

    public static void delay(int minMs, int maxMs) {
        if (minMs < 0 || maxMs < minMs) {
            log.warn("\u5ef6\u8fdf\u53c2\u6570\u65e0\u6548: minMs={}, maxMs={}", (Object)minMs, (Object)maxMs);
            return;
        }
        int delayMs = minMs + random.nextInt(maxMs - minMs + 1);
        try {
            log.info("\u23f1\ufe0f \u6a21\u62df\u4eba\u5de5\u64cd\u4f5c\u5ef6\u8fdf: {}\u79d2 ({}\u6beb\u79d2)", (Object)String.format("%.1f", (double)delayMs / 1000.0), (Object)delayMs);
            Thread.sleep(delayMs);
        }
        catch (InterruptedException e) {
            log.warn("\u5ef6\u8fdf\u88ab\u4e2d\u65ad", (Throwable)e);
            Thread.currentThread().interrupt();
        }
    }

    public static void readingDelay(int textLength) {
        int baseDelay = textLength * 50;
        int randomDelay = random.nextInt(textLength * 50 + 1);
        int totalDelay = Math.min(baseDelay + randomDelay, 5000);
        try {
            log.debug("\u6a21\u62df\u9605\u8bfb\u5ef6\u8fdf: {}ms (\u6587\u672c\u957f\u5ea6: {})", (Object)totalDelay, (Object)textLength);
            Thread.sleep(totalDelay);
        }
        catch (InterruptedException e) {
            log.warn("\u5ef6\u8fdf\u88ab\u4e2d\u65ad", (Throwable)e);
            Thread.currentThread().interrupt();
        }
    }

    public static void thinkingDelay() {
        HumanLikeDelayUtils.delay(1000, 4000);
    }

    public static void typingDelay(int textLength) {
        int baseDelay = textLength * 100;
        int randomDelay = random.nextInt(textLength * 100 + 1);
        int totalDelay = Math.min(baseDelay + randomDelay, 10000);
        try {
            log.debug("\u6a21\u62df\u6253\u5b57\u5ef6\u8fdf: {}ms (\u6587\u672c\u957f\u5ea6: {})", (Object)totalDelay, (Object)textLength);
            Thread.sleep(totalDelay);
        }
        catch (InterruptedException e) {
            log.warn("\u5ef6\u8fdf\u88ab\u4e2d\u65ad", (Throwable)e);
            Thread.currentThread().interrupt();
        }
    }

    public static void pageScrollDelay() {
        HumanLikeDelayUtils.delay(800, 2000);
    }
}

