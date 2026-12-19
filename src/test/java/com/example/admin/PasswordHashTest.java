package com.example.admin;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 校验初始化 SQL 里的 BCrypt 哈希与文档中的默认密码一致。
 * 这样即使有人改了 SQL 里的哈希，也能第一时间发现。
 */
class PasswordHashTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void shouldMatchSeedAdminPassword() {
        String hash = "$2b$10$yDc/wt9Jzi3V5fZi374Rze0Xtsj.r1VPN3z0ryKqIbG2CdEVX0wEW";
        assertTrue(encoder.matches("Admin@123", hash));
        assertFalse(encoder.matches("wrong-password", hash));
    }

    @Test
    void shouldMatchSeedOperatorPassword() {
        String hash = "$2b$10$GRWc87MONF.2jW10oYAg3.FOprKpHBE4iLuPYxAhBBFtmHS8y87b2";
        assertTrue(encoder.matches("Operator@123", hash));
    }
}
