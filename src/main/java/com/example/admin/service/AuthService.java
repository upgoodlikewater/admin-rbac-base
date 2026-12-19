package com.example.admin.service;

import com.example.admin.dto.LoginDTO;
import com.example.admin.vo.CurrentUserVO;
import com.example.admin.vo.LoginVO;

/**
 * 认证相关服务。
 */
public interface AuthService {

    /** 登录：校验账号密码，签发 token（写入 Redis） */
    LoginVO login(LoginDTO dto);

    /** 当前登录用户的信息、角色、权限标识和菜单树 */
    CurrentUserVO me();
}
