package com.example.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.LoginDTO;
import com.example.admin.entity.SysDept;
import com.example.admin.entity.SysRole;
import com.example.admin.entity.SysUser;
import com.example.admin.mapper.SysDeptMapper;
import com.example.admin.mapper.SysRoleMapper;
import com.example.admin.mapper.SysUserMapper;
import com.example.admin.service.AuthService;
import com.example.admin.service.SysMenuService;
import com.example.admin.vo.CurrentUserVO;
import com.example.admin.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 认证服务实现：登录、当前用户信息。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysDeptMapper deptMapper;
    private final SysMenuService menuService;
    private final PasswordEncoder passwordEncoder;

    /**
     * 登录流程：
     * 1. 按登录名查用户；
     * 2. 用户存在、状态正常、BCrypt 校验通过；
     * 3. StpUtil.login(userId) 签发 token 并写入 Redis；
     * 4. 更新最后登录时间，返回 token。
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        // 用户不存在和密码错误返回同一句提示，不暴露账号是否存在
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "账号或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(401, "账号已停用");
        }

        StpUtil.login(user.getId());
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getLastLoginAt, LocalDateTime.now()));

        return new LoginVO(StpUtil.getTokenValue(), user.getId(), user.getUsername(), user.getNickname());
    }

    @Override
    public CurrentUserVO me() {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }

        List<SysRole> roles = roleMapper.selectRolesByUserId(userId);
        List<String> roleCodes = new ArrayList<>(roles.size());
        boolean admin = false;
        for (SysRole role : roles) {
            roleCodes.add(role.getRoleCode());
            if ("ADMIN".equals(role.getRoleCode())) {
                admin = true;
            }
        }

        CurrentUserVO vo = new CurrentUserVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setDeptId(user.getDeptId());
        if (user.getDeptId() != null && user.getDeptId() != 0) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }
        vo.setRoles(roleCodes);
        // 通过 StpInterfaceImpl 计算：管理员为 ["*"]，普通用户为其角色关联的按钮/接口权限
        vo.setPerms(StpUtil.getPermissionList());
        vo.setMenus(menuService.getUserMenuTree(userId, admin));
        return vo;
    }
}
