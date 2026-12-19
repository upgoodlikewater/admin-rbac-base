package com.example.admin.vo;

import lombok.Data;

import java.util.List;

/**
 * /auth/me 返回的当前登录用户信息：基础资料 + 角色 + 权限标识 + 菜单树。
 */
@Data
public class CurrentUserVO {

    private Long userId;

    private String username;

    private String nickname;

    private Long deptId;

    private String deptName;

    /** 角色编码列表，如 ADMIN / OPERATOR */
    private List<String> roles;

    /** 权限标识列表；超级管理员为 * */
    private List<String> perms;

    /** 可见菜单树（仅 M/C 类型） */
    private List<MenuTreeVO> menus;
}
