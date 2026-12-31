/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.msgpack.core.MessagePack
 *  org.msgpack.core.MessageUnpacker
 *  org.msgpack.value.ImmutableValue
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.feijimiao.xianyuassistant.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.Generated;
import org.msgpack.core.MessagePack;
import org.msgpack.core.MessageUnpacker;
import org.msgpack.value.ImmutableValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MessageDecryptUtils {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(MessageDecryptUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String decrypt(String encryptedData) {
        String string;
        block17: {
            byte[] decodedBytes;
            if (encryptedData == null || encryptedData.isEmpty()) {
                log.warn("\u52a0\u5bc6\u6570\u636e\u4e3a\u7a7a");
                return null;
            }
            log.debug("\u539f\u59cb\u52a0\u5bc6\u6570\u636e: {}", (Object)encryptedData);
            log.debug("\u52a0\u5bc6\u6570\u636e\u957f\u5ea6: {}", (Object)encryptedData.length());
            Object cleanedData = encryptedData;
            try {
                ((String)cleanedData).getBytes(StandardCharsets.US_ASCII);
            }
            catch (Exception e) {
                cleanedData = new String(encryptedData.getBytes(StandardCharsets.UTF_8), StandardCharsets.US_ASCII);
                log.debug("\u6e05\u7406\u540e\u7684\u6570\u636e: {}", cleanedData);
            }
            try {
                decodedBytes = Base64.getDecoder().decode((String)cleanedData);
                log.debug("Base64\u89e3\u7801\u6210\u529f\uff0c\u5b57\u8282\u957f\u5ea6: {}", (Object)decodedBytes.length);
            }
            catch (IllegalArgumentException e) {
                log.debug("Base64\u89e3\u7801\u5931\u8d25\uff0c\u5c1d\u8bd5\u6dfb\u52a0\u586b\u5145: {}", (Object)e.getMessage());
                int missingPadding = ((String)cleanedData).length() % 4;
                if (missingPadding > 0) {
                    cleanedData = (String)cleanedData + "=".repeat(4 - missingPadding);
                    log.debug("\u6dfb\u52a0\u586b\u5145\u540e: {}", cleanedData);
                }
                decodedBytes = Base64.getDecoder().decode((String)cleanedData);
                log.debug("\u6dfb\u52a0\u586b\u5145\u540eBase64\u89e3\u7801\u6210\u529f\uff0c\u5b57\u8282\u957f\u5ea6: {}", (Object)decodedBytes.length);
            }
            MessageUnpacker unpacker = MessagePack.newDefaultUnpacker((byte[])decodedBytes);
            try {
                ImmutableValue value = unpacker.unpackValue();
                log.debug("MessagePack\u89e3\u7801\u6210\u529f");
                String jsonString = value.toJson();
                log.debug("\u8f6c\u6362\u4e3aJSON: {}", (Object)jsonString);
                Object jsonObject = objectMapper.readValue(jsonString, Object.class);
                String result = objectMapper.writeValueAsString(jsonObject);
                log.debug("\u683c\u5f0f\u5316\u540e\u7684JSON: {}", (Object)result);
                string = result;
                if (unpacker == null) break block17;
            }
            catch (Throwable value) {
                try {
                    try {
                        if (unpacker != null) {
                            try {
                                unpacker.close();
                            }
                            catch (Throwable throwable) {
                                value.addSuppressed(throwable);
                            }
                        }
                        throw value;
                    }
                    catch (Exception e) {
                        log.error("MessagePack\u89e3\u7801\u5931\u8d25", (Throwable)e);
                        String fallback = new String(decodedBytes, StandardCharsets.UTF_8);
                        log.debug("\u4f7f\u7528fallback\u8fd4\u56de: {}", (Object)fallback);
                        return fallback;
                    }
                }
                catch (Exception e) {
                    log.error("\u6d88\u606f\u89e3\u5bc6\u5931\u8d25: {}", (Object)e.getMessage(), (Object)e);
                    return null;
                }
            }
            unpacker.close();
        }
        return string;
    }

    public static String tryDecrypt(String message) {
        try {
            String decrypted = MessageDecryptUtils.decrypt(message);
            return decrypted != null ? decrypted : message;
        }
        catch (Exception e) {
            log.error("\u6d88\u606f\u89e3\u5bc6\u5931\u8d25\uff0c\u8fd4\u56de\u539f\u59cb\u6d88\u606f: {}", (Object)e.getMessage(), (Object)e);
            return message;
        }
    }
}

