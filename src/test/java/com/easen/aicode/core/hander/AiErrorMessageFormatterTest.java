package com.easen.aicode.core.hander;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiErrorMessageFormatterTest {

    @Test
    void shouldFormatProviderOverloadedError() {
        RuntimeException error = new RuntimeException("""
                {"error":{"message":"The engine is currently overloaded, please try again later","type":"engine_overloaded_error"}}
                """);

        assertEquals("AI 平台当前繁忙，请稍后重试。", AiErrorMessageFormatter.format(error));
    }

    @Test
    void shouldFormatModelPermissionError() {
        RuntimeException error = new RuntimeException("Not found the model kimi-latest or Permission denied");

        assertEquals("AI 模型配置不可用，请检查模型名称或 API Key。", AiErrorMessageFormatter.format(error));
    }

    @Test
    void shouldLimitUnknownErrorLength() {
        RuntimeException error = new RuntimeException("x".repeat(500));

        assertTrue(AiErrorMessageFormatter.format(error).length() <= 200);
    }
}
