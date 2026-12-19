package com.example.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * admin-rbac-base 启动类。
 *
 * <p>作品一：通用后台管理底座（登录鉴权 + RBAC + 操作日志）。</p>
 */
@SpringBootApplication
@MapperScan("com.example.admin.mapper")
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
