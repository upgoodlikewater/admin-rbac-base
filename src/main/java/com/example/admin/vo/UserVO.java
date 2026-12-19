package com.example.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户列表 / 详情返回对象（不含密码）。
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    private Long deptId;

    private String deptName;

    private String email;

    private String phone;

    private Integer status;

    private LocalDateTime lastLoginAt;

    private List<Long> roleIds;

    private List<String> roleNames;

    private LocalDateTime createdAt;
}
