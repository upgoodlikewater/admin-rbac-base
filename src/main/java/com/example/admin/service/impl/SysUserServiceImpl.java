package com.example.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.ResetPasswordDTO;
import com.example.admin.dto.UserCreateDTO;
import com.example.admin.dto.UserUpdateDTO;
import com.example.admin.entity.SysDept;
import com.example.admin.entity.SysRole;
import com.example.admin.entity.SysUser;
import com.example.admin.entity.SysUserRole;
import com.example.admin.mapper.SysDeptMapper;
import com.example.admin.mapper.SysRoleMapper;
import com.example.admin.mapper.SysUserMapper;
import com.example.admin.mapper.SysUserRoleMapper;
import com.example.admin.service.SysUserService;
import com.example.admin.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 用户管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysDeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public IPage<UserVO> page(int pageNum, int pageSize, String username, String nickname, Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(nickname)) {
            wrapper.like(SysUser::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getId);
        Page<SysUser> userPage = userMapper.selectPage(page, wrapper);

        List<SysUser> users = userPage.getRecords();
        if (users.isEmpty()) {
            return new Page<UserVO>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        }

        // 一次性查全量角色和部门做映射，避免循环里逐条查库
        Map<Long, String> roleNameMap = new HashMap<>();
        for (SysRole role : roleMapper.selectList(null)) {
            roleNameMap.put(role.getId(), role.getRoleName());
        }
        Map<Long, String> deptNameMap = new HashMap<>();
        for (SysDept dept : deptMapper.selectList(null)) {
            deptNameMap.put(dept.getId(), dept.getDeptName());
        }

        Map<Long, List<Long>> userRoleMap = new HashMap<>();
        List<Long> userIds = users.stream().map(SysUser::getId).toList();
        List<SysUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .in(SysUserRole::getUserId, userIds));
        for (SysUserRole relation : relations) {
            userRoleMap.computeIfAbsent(relation.getUserId(), k -> new ArrayList<>()).add(relation.getRoleId());
        }

        List<UserVO> records = new ArrayList<>(users.size());
        for (SysUser user : users) {
            records.add(toVO(user, userRoleMap.getOrDefault(user.getId(), Collections.emptyList()), roleNameMap, deptNameMap));
        }
        Page<UserVO> result = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        result.setRecords(records);
        return result;
    }

    @Override
    public UserVO detail(Long id) {
        SysUser user = getExistingUser(id);
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(id);
        Map<Long, String> roleNameMap = new HashMap<>();
        for (SysRole role : roleMapper.selectList(null)) {
            roleNameMap.put(role.getId(), role.getRoleName());
        }
        Map<Long, String> deptNameMap = new HashMap<>();
        for (SysDept dept : deptMapper.selectList(null)) {
            deptNameMap.put(dept.getId(), dept.getDeptName());
        }
        return toVO(user, roleIds, roleNameMap, deptNameMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(UserCreateDTO dto) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException("登录名已存在");
        }
        if (dto.getDeptId() != null && dto.getDeptId() != 0) {
            checkDeptExists(dto.getDeptId());
        }
        validateRoleIds(dto.getRoleIds());

        if (dto.getNickname() != null && !StringUtils.hasText(dto.getNickname())) {
            throw new BusinessException("昵称不能为空");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        // 密码只存 BCrypt 哈希
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        // 昵称不填时默认用登录名，保证不会存空字符串
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setDeptId(dto.getDeptId() == null ? 0L : dto.getDeptId());
        // 可选字段统一用空字符串表示「空」，不存 null（对应库里 NOT NULL DEFAULT ''）
        user.setEmail(dto.getEmail() == null ? "" : dto.getEmail().trim());
        user.setPhone(dto.getPhone() == null ? "" : dto.getPhone().trim());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        userMapper.insert(user);

        saveUserRoles(user.getId(), dto.getRoleIds());
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UserUpdateDTO dto) {
        getExistingUser(id);
        if (dto.getDeptId() != null && dto.getDeptId() != 0) {
            checkDeptExists(dto.getDeptId());
        }
        validateRoleIds(dto.getRoleIds());

        // 至少传一个要修改的字段，避免空请求也算「修改成功」
        if (dto.getNickname() == null && dto.getDeptId() == null && dto.getEmail() == null
                && dto.getPhone() == null && dto.getStatus() == null && dto.getRoleIds() == null) {
            throw new BusinessException("没有需要修改的字段");
        }
        // 约定：字段不传(null) = 不改；可选字段传空字符串 = 清空；
        // 昵称是必填字段，传了就不能是空白
        checkNotBlank(dto.getNickname(), "昵称");
        // 不允许停用当前登录账号，避免把自己锁在外面
        if (dto.getStatus() != null && dto.getStatus() == 0) {
            Object current = StpUtil.getLoginIdDefaultNull();
            if (current != null && String.valueOf(id).equals(String.valueOf(current))) {
                throw new BusinessException("不能停用当前登录账号");
            }
        }

        // 只更新传了值的字段（null 表示不修改）
        LambdaUpdateWrapper<SysUser> update = new LambdaUpdateWrapper<>();
        update.eq(SysUser::getId, id);
        boolean changed = false;
        if (dto.getNickname() != null) {
            update.set(SysUser::getNickname, dto.getNickname());
            changed = true;
        }
        if (dto.getDeptId() != null) {
            update.set(SysUser::getDeptId, dto.getDeptId());
            changed = true;
        }
        // 邮箱、手机号可以为空：传 "" 就是清空成空字符串
        if (dto.getEmail() != null) {
            update.set(SysUser::getEmail, dto.getEmail().trim());
            changed = true;
        }
        if (dto.getPhone() != null) {
            update.set(SysUser::getPhone, dto.getPhone().trim());
            changed = true;
        }
        if (dto.getStatus() != null) {
            update.set(SysUser::getStatus, dto.getStatus());
            changed = true;
        }
        if (changed) {
            userMapper.update(null, update);
        }
        // roleIds 为 null 表示不改角色；空列表表示清空角色
        if (dto.getRoleIds() != null) {
            saveUserRoles(id, dto.getRoleIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysUser user = getExistingUser(id);
        Object currentLoginId = StpUtil.getLoginIdDefaultNull();
        if (currentLoginId != null && String.valueOf(id).equals(String.valueOf(currentLoginId))) {
            throw new BusinessException("不能删除当前登录账号");
        }
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("内置管理员账号不可删除");
        }
        userMapper.deleteById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
    }

    @Override
    public void resetPassword(Long id, ResetPasswordDTO dto) {
        getExistingUser(id);
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, id)
                .set(SysUser::getPassword, passwordEncoder.encode(dto.getNewPassword())));
    }

    private SysUser getExistingUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    private void checkDeptExists(Long deptId) {
        if (deptMapper.selectById(deptId) == null) {
            throw new BusinessException("部门不存在");
        }
    }

    /** 校验角色 ID 都存在（去重后比对数量） */
    private void validateRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        Set<Long> distinct = new LinkedHashSet<>();
        for (Long roleId : roleIds) {
            if (roleId == null) {
                throw new BusinessException("角色ID不能为空");
            }
            distinct.add(roleId);
        }
        if (distinct.isEmpty()) {
            return;
        }
        Long count = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>().in(SysRole::getId, distinct));
        if (count == null || count != distinct.size()) {
            throw new BusinessException("角色不存在");
        }
    }

    /** 覆盖式保存用户角色：先删旧关系，再插入新关系 */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        List<Long> distinct = roleIds.stream().filter(Objects::nonNull).distinct().toList();
        for (Long roleId : distinct) {
            userRoleMapper.insert(new SysUserRole(userId, roleId));
        }
    }

    /** 字段允许为 null（不修改），但如果传了就不能是空白字符串 */
    private void checkNotBlank(String value, String fieldName) {
        if (value != null && !StringUtils.hasText(value)) {
            throw new BusinessException(fieldName + "不能为空");
        }
    }

    private UserVO toVO(SysUser user, List<Long> roleIds, Map<Long, String> roleNameMap, Map<Long, String> deptNameMap) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setDeptId(user.getDeptId());
        vo.setDeptName(user.getDeptId() == null ? null : deptNameMap.get(user.getDeptId()));
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        vo.setLastLoginAt(user.getLastLoginAt());
        vo.setCreatedAt(user.getCreatedAt());
        vo.setRoleIds(roleIds);
        List<String> names = new ArrayList<>();
        for (Long roleId : roleIds) {
            String name = roleNameMap.get(roleId);
            if (name != null) {
                names.add(name);
            }
        }
        vo.setRoleNames(names);
        return vo;
    }
}
