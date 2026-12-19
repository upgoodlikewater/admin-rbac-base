package com.example.admin.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 操作日志脱敏工具测试。
 */
class SensitiveMaskUtilTest {

    @Test
    void shouldMaskSensitiveFields() {
        String json = "{\"username\":\"admin\",\"password\":\"Admin@123\","
                + "\"nested\":{\"oldPassword\":\"oldSecret\",\"newPassword\":\"newSecret\",\"token\":\"t-123\"}}";

        String masked = SensitiveMaskUtil.maskJson(json);

        assertTrue(masked.contains("\"username\":\"admin\""));
        assertTrue(masked.contains("\"password\":\"***\""));
        assertTrue(masked.contains("\"oldPassword\":\"***\""));
        assertTrue(masked.contains("\"newPassword\":\"***\""));
        assertTrue(masked.contains("\"token\":\"***\""));
        assertFalse(masked.contains("Admin@123"));
        assertFalse(masked.contains("oldSecret"));
        assertFalse(masked.contains("newSecret"));
        assertFalse(masked.contains("t-123"));
    }

    @Test
    void shouldHandleNullAndEmpty() {
        assertEquals("", SensitiveMaskUtil.maskJson(null));
        assertEquals("", SensitiveMaskUtil.maskJson(""));
    }

    @Test
    void shouldTruncateLongText() {
        assertEquals("abc", SensitiveMaskUtil.truncate("abcdef", 3));
        assertEquals("abc", SensitiveMaskUtil.truncate("abc", 3));
        assertEquals("", SensitiveMaskUtil.truncate(null, 10));
    }
}
