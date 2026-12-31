/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.ai.model.openai.autoconfigure.OpenAiAudioSpeechAutoConfiguration
 *  org.springframework.ai.model.openai.autoconfigure.OpenAiAudioTranscriptionAutoConfiguration
 *  org.springframework.ai.model.openai.autoconfigure.OpenAiChatAutoConfiguration
 *  org.springframework.ai.model.openai.autoconfigure.OpenAiEmbeddingAutoConfiguration
 *  org.springframework.ai.model.openai.autoconfigure.OpenAiImageAutoConfiguration
 *  org.springframework.ai.model.openai.autoconfigure.OpenAiModerationAutoConfiguration
 *  org.springframework.boot.SpringApplication
 *  org.springframework.boot.autoconfigure.SpringBootApplication
 *  org.springframework.scheduling.annotation.EnableAsync
 *  org.springframework.scheduling.annotation.EnableScheduling
 */
package com.feijimiao.xianyuassistant;

import org.springframework.ai.model.openai.autoconfigure.OpenAiAudioSpeechAutoConfiguration;
import org.springframework.ai.model.openai.autoconfigure.OpenAiAudioTranscriptionAutoConfiguration;
import org.springframework.ai.model.openai.autoconfigure.OpenAiChatAutoConfiguration;
import org.springframework.ai.model.openai.autoconfigure.OpenAiEmbeddingAutoConfiguration;
import org.springframework.ai.model.openai.autoconfigure.OpenAiImageAutoConfiguration;
import org.springframework.ai.model.openai.autoconfigure.OpenAiModerationAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableAsync
@SpringBootApplication(exclude={OpenAiChatAutoConfiguration.class, OpenAiEmbeddingAutoConfiguration.class, OpenAiAudioSpeechAutoConfiguration.class, OpenAiAudioTranscriptionAutoConfiguration.class, OpenAiImageAutoConfiguration.class, OpenAiModerationAutoConfiguration.class})
public class XianYuAssistantApplication {
    public static void main(String[] args) {
        SpringApplication.run(XianYuAssistantApplication.class, (String[])args);
    }
}

