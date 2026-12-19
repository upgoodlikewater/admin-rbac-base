package com.example.admin.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录成功返回结果。
 */
@Data
@AllArgsConstructor
public class LoginVO {

    /** 登录 token，后续请求放在请求头 satoken 中 */
    private String token;

    private Long userId;

    private String username;

    private String nickname;
}
