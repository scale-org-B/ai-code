package com.easen.aicode.core.hander;

import cn.hutool.core.util.StrUtil;

/**
 * Converts provider-level AI errors into user-facing messages.
 */
final class AiErrorMessageFormatter {

    private AiErrorMessageFormatter() {
    }

    static String format(Throwable error) {
        String rawMessage = error == null ? "" : error.getMessage();
        if (StrUtil.isBlank(rawMessage)) {
            return "AI 平台响应异常，请稍后重试。";
        }
        String lowerMessage = rawMessage.toLowerCase();
        if (lowerMessage.contains("engine_overloaded") || lowerMessage.contains("currently overloaded")) {
            return "AI 平台当前繁忙，请稍后重试。";
        }
        if (lowerMessage.contains("permission denied") || lowerMessage.contains("not found the model")) {
            return "AI 模型配置不可用，请检查模型名称或 API Key。";
        }
        if (lowerMessage.contains("rate limit") || lowerMessage.contains("too many requests")) {
            return "AI 调用频率过高，请稍后重试。";
        }
        if (lowerMessage.contains("timeout") || lowerMessage.contains("timed out")) {
            return "AI 平台响应超时，请稍后重试。";
        }
        return StrUtil.subPre("AI 回复失败：" + rawMessage, 200);
    }
}
