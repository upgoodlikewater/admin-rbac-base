package com.example.admin.common;

import java.util.regex.Pattern;

/**
 * 操作日志脱敏 / 截断工具。
 */
public final class SensitiveMaskUtil {

    /** 匹配 JSON 中的敏感字段值：password / oldPassword / newPassword / token */
    private static final Pattern SENSITIVE_FIELD = Pattern.compile(
            "(\"(?:password|oldPassword|newPassword|token)\"\\s*:\\s*)\"([^\"]*)\"",
            Pattern.CASE_INSENSITIVE);

    private SensitiveMaskUtil() {
    }

    /**
     * 把 JSON 字符串里的敏感字段值替换成 ***。
     * 只做日志展示用，不保证覆盖所有序列化格式。
     */
    public static String maskJson(String json) {
        if (json == null || json.isEmpty()) {
            return "";
        }
        return SENSITIVE_FIELD.matcher(json).replaceAll("$1\"***\"");
    }

    /**
     * 截断过长文本，避免日志表字段超长。
     */
    public static String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        if (maxLen <= 0 || text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen);
    }
}
