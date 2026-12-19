package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.RoleDTO;
import com.example.admin.entity.SysMenu;
import com.example.admin.entity.SysRole;
import com.example.admin.entity.SysRoleMenu;
import com.example.admin.entity.SysUserRole;
import com.example.admin.mapper.SysMenuMapper;
import com.example.admin.mapper.SysRoleMapper;
import com.example.admin.mapper.SysRoleMenuMapper;
import com.example.admin.mapper.SysUserRoleMapper;
import com.example.admin.service.SysRoleService;
import com.example.admin.vo.RoleVO;
import lombok.RequiredArgsConstructor;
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
 * 角色管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public List<RoleVO> list(String roleName) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        wrapper.orderByAsc(SysRole::getSort).orderByAsc(SysRole::getId);
        List<SysRole> roles = roleMapper.selectList(wrapper);
        if (roles.isEmpty()) {
            return Collections.emptyList();
        }

        // 一次性查全部角色—菜单关系，再按角色分组
        Map<Long, List<Long>> roleMenuMap = new HashMap<>();
        for (SysRoleMenu relation : roleMenuMapper.selectList(null)) {
            roleMenuMap.computeIfAbsent(relation.getRoleId(), k -> new ArrayList<>()).add(relation.getMenuId());
        }

        List<RoleVO> result = new ArrayList<>(roles.size());
        for (SysRole role : roles) {
            RoleVO vo = new RoleVO();
            vo.setId(role.getId());
            vo.setRoleCode(role.getRoleCode());
            vo.setRoleName(role.getRoleName());
            vo.setSort(role.getSort());
            vo.setStatus(role.getStatus());
            vo.setRemark(role.getRemark());
            vo.setMenuIds(roleMenuMap.getOrDefault(role.getId(), Collections.emptyList()));
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RoleDTO dto) {
        Long exists = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, dto.getRoleCode()));
        if (exists != null && exists > 0) {
            throw new BusinessException("角色编码已存在");
        }
        validateMenuIds(dto.getMenuIds());

        SysRole role = new SysRole();
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        role.setSort(dto.getSort() == null ? 0 : dto.getSort());
        role.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        role.setRemark(dto.getRemark() == null ? "" : dto.getRemark());
        roleMapper.insert(role);

        saveRoleMenus(role.getId(), dto.getMenuIds());
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, RoleDTO dto) {
        SysRole existing = getExistingRole(id);
        Long duplicate = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, dto.getRoleCode())
                .ne(SysRole::getId, id));
        if (duplicate != null && duplicate > 0) {
            throw new BusinessException("角色编码已存在");
        }
        // 内置管理员角色不允许改编码，避免权限判断失效
        if ("ADMIN".equals(existing.getRoleCode()) && !"ADMIN".equals(dto.getRoleCode())) {
            throw new BusinessException("内置管理员角色编码不可修改");
        }

        LambdaUpdateWrapper<SysRole> update = new LambdaUpdateWrapper<>();
        update.eq(SysRole::getId, id)
                .set(SysRole::getRoleCode, dto.getRoleCode())
                .set(SysRole::getRoleName, dto.getRoleName());
        if (dto.getSort() != null) {
            update.set(SysRole::getSort, dto.getSort());
        }
        if (dto.getStatus() != null) {
            update.set(SysRole::getStatus, dto.getStatus());
        }
        if (dto.getRemark() != null) {
            update.set(SysRole::getRemark, dto.getRemark());
        }
        roleMapper.update(null, update);

        // menuIds 为 null 表示不改菜单；空列表表示清空
        if (dto.getMenuIds() != null) {
            validateMenuIds(dto.getMenuIds());
            saveRoleMenus(id, dto.getMenuIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysRole role = getExistingRole(id);
        if ("ADMIN".equals(role.getRoleCode())) {
            throw new BusinessException("内置管理员角色不可删除");
        }
        Long userCount = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getRoleId, id));
        if (userCount != null && userCount > 0) {
            throw new BusinessException("该角色下还有用户，不能删除");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, id));
        roleMapper.deleteById(id);
    }

    private SysRole getExistingRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        return role;
    }

    /** 校验菜单 ID 列表：不能有空元素，提交的菜单都必须存在 */
    private void validateMenuIds(List<Long> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        Set<Long> distinct = new LinkedHashSet<>();
        for (Long menuId : menuIds) {
            if (menuId == null) {
                throw new BusinessException("菜单ID不能为空");
            }
            distinct.add(menuId);
        }
        Long count = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>().in(SysMenu::getId, distinct));
        if (count == null || count != distinct.size()) {
            throw new BusinessException("菜单不存在");
        }
    }

    /** 覆盖式保存角色菜单：先删旧关系，再插入新关系 */
    private void saveRoleMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        List<Long> distinct = menuIds.stream().filter(Objects::nonNull).distinct().toList();
        for (Long menuId : distinct) {
            roleMenuMapper.insert(new SysRoleMenu(roleId, menuId));
        }
    }
}
