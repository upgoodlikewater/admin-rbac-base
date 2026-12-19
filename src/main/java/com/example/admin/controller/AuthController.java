package com.example.admin.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.admin.common.R;
import com.example.admin.dto.LoginDTO;
import com.example.admin.service.AuthService;
import com.example.admin.vo.CurrentUserVO;
import com.example.admin.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录、退出、当前用户信息。
 */
@Tag(name = "认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录：返回 token，后续请求放到请求头 satoken")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @Operation(summary = "退出登录：注销当前 token")
    @PostMapping("/logout")
    public R<Void> logout() {
        StpUtil.logout();
        return R.ok();
    }

    @Operation(summary = "当前登录用户信息、角色、权限标识和菜单树")
    @GetMapping("/me")
    public R<CurrentUserVO> me() {
        return R.ok(authService.me());
    }
}
