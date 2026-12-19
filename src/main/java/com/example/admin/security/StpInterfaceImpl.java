package com.example.admin.security;

import cn.dev33.satoken.stp.StpInterface;
import com.example.admin.entity.SysRole;
import com.example.admin.entity.SysUser;
import com.example.admin.mapper.SysMenuMapper;
import com.example.admin.mapper.SysRoleMapper;
import com.example.admin.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限数据源：告诉框架「这个登录用户有哪些角色、哪些权限标识」。
 *
 * <p>查询链路：userId → sys_user_role → sys_role / sys_role_menu → sys_menu.perms。</p>
 * <p>注意：这个方法会被 Sa-Token 在每次鉴权时调用，这里直接查库，数据量小、逻辑最直观；
 * 如果想加缓存，在这一层加即可（注意角色/菜单变更时清缓存）。</p>
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    /**
     * 返回某用户的权限标识列表。
     * 超级管理员（ADMIN 角色）直接返回 " * "，Sa-Token 的通配符会放行全部权限。
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = Long.valueOf(String.valueOf(loginId));
        List<SysRole> roles = loadActiveRoles(userId);
        if (roles == null) {
            // 用户不存在或已停用，一律不给权限
            return Collections.emptyList();
        }
        boolean isAdmin = roles.stream().anyMatch(r -> "ADMIN".equals(r.getRoleCode()));
        if (isAdmin) {
            return Collections.singletonList("*");
        }
        return menuMapper.selectPermsByUserId(userId);
    }

    /**
     * 返回某用户的角色编码列表。
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.valueOf(String.valueOf(loginId));
        List<SysRole> roles = loadActiveRoles(userId);
        if (roles == null) {
            return Collections.emptyList();
        }
        List<String> codes = new ArrayList<>(roles.size());
        for (SysRole role : roles) {
            codes.add(role.getRoleCode());
        }
        return codes;
    }

    /**
     * 查询用户的有效角色；用户不存在或已停用返回 null。
     */
    private List<SysRole> loadActiveRoles(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            return null;
        }
        return roleMapper.selectRolesByUserId(userId);
    }
}
