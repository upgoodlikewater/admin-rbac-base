package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.MenuDTO;
import com.example.admin.entity.SysMenu;
import com.example.admin.entity.SysRoleMenu;
import com.example.admin.mapper.SysMenuMapper;
import com.example.admin.mapper.SysRoleMenuMapper;
import com.example.admin.service.SysMenuService;
import com.example.admin.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单权限服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl implements SysMenuService {

    private static final Set<String> MENU_TYPES = Set.of("M", "C", "F");

    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<MenuTreeVO> getTree() {
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId));
        return buildTree(menus);
    }

    @Override
    public List<MenuTreeVO> getUserMenuTree(Long userId, boolean admin) {
        List<SysMenu> menus;
        if (admin) {
            menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .eq(SysMenu::getStatus, 1)
                    .in(SysMenu::getMenuType, "M", "C")
                    .orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId));
        } else {
            menus = menuMapper.selectMenusByUserId(userId);
        }
        return buildTree(menus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(MenuDTO dto) {
        checkMenuType(dto.getMenuType());
        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        if (parentId != 0) {
            requireParent(parentId);
        }
        validateMenuFields(dto.getMenuType(), dto.getPerms());
        checkMenuNameUnique(parentId, dto.getMenuName(), null);
        checkPermsUnique(dto.getPerms(), null);

        SysMenu menu = toEntity(dto);
        menu.setParentId(parentId);
        menuMapper.insert(menu);
        return menu.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, MenuDTO dto) {
        SysMenu existing = getExistingMenu(id);
        checkMenuType(dto.getMenuType());
        // 修改接口约定：字段不传(null) = 保持原值；可选字符串传 "" = 清空
        Long parentId = dto.getParentId() == null ? existing.getParentId() : dto.getParentId();
        if (parentId != null && parentId != 0) {
            if (parentId.equals(id)) {
                throw new BusinessException("父菜单不能是自身");
            }
            requireParent(parentId);
            checkParentNotDescendant(id, parentId);
        }
        String effectivePerms = dto.getPerms() != null ? dto.getPerms() : existing.getPerms();
        validateMenuFields(dto.getMenuType(), effectivePerms);
        checkMenuNameUnique(parentId, dto.getMenuName(), id);
        checkPermsUnique(dto.getPerms(), id);

        SysMenu menu = new SysMenu();
        menu.setId(id);
        menu.setParentId(parentId);
        menu.setMenuName(dto.getMenuName());
        menu.setMenuType(dto.getMenuType());
        // 下面这些可选字段：null 不更新（MyBatis-Plus 会忽略 null），"" 就是清空
        if (dto.getPerms() != null) {
            menu.setPerms(dto.getPerms());
        }
        if (dto.getPath() != null) {
            menu.setPath(dto.getPath());
        }
        if (dto.getComponent() != null) {
            menu.setComponent(dto.getComponent());
        }
        if (dto.getIcon() != null) {
            menu.setIcon(dto.getIcon());
        }
        if (dto.getSort() != null) {
            menu.setSort(dto.getSort());
        }
        if (dto.getVisible() != null) {
            menu.setVisible(dto.getVisible());
        }
        if (dto.getStatus() != null) {
            menu.setStatus(dto.getStatus());
        }
        menuMapper.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getExistingMenu(id);
        Long children = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
        if (children != null && children > 0) {
            throw new BusinessException("存在子菜单，不能删除");
        }
        // 先把角色与这个菜单的关联清掉，避免留悬空关系
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getMenuId, id));
        menuMapper.deleteById(id);
    }

    private void checkMenuType(String menuType) {
        if (menuType == null || !MENU_TYPES.contains(menuType)) {
            throw new BusinessException("菜单类型只能是 M(目录) / C(菜单) / F(按钮)");
        }
    }

    /** 按钮类型必须有权限标识，否则 @SaCheckPermission 没有东西可校验 */
    private void validateMenuFields(String menuType, String perms) {
        if ("F".equals(menuType) && !StringUtils.hasText(perms)) {
            throw new BusinessException("按钮类型必须填写权限标识");
        }
    }

    private void requireParent(Long parentId) {
        if (menuMapper.selectById(parentId) == null) {
            throw new BusinessException("父菜单不存在");
        }
    }

    /** 防止把父菜单设成自己的子孙节点，造成树结构成环 */
    private void checkParentNotDescendant(Long id, Long parentId) {
        Long cursor = parentId;
        while (cursor != null && cursor != 0) {
            if (cursor.equals(id)) {
                throw new BusinessException("父菜单不能是自身的子节点");
            }
            SysMenu parent = menuMapper.selectById(cursor);
            cursor = parent == null ? null : parent.getParentId();
        }
    }

    /** 同一父节点下菜单名称不能重复 */
    private void checkMenuNameUnique(Long parentId, String menuName, Long excludeId) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, parentId)
                .eq(SysMenu::getMenuName, menuName);
        if (excludeId != null) {
            wrapper.ne(SysMenu::getId, excludeId);
        }
        Long count = menuMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("同一父节点下菜单名称已存在");
        }
    }

    /** 权限标识全局唯一（空字符串不算） */
    private void checkPermsUnique(String perms, Long excludeId) {
        if (!StringUtils.hasText(perms)) {
            return;
        }
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getPerms, perms);
        if (excludeId != null) {
            wrapper.ne(SysMenu::getId, excludeId);
        }
        Long count = menuMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("权限标识已存在");
        }
    }

    private SysMenu getExistingMenu(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(404, "菜单不存在");
        }
        return menu;
    }

    /** DTO → 实体，默认值在这里补齐 */
    private SysMenu toEntity(MenuDTO dto) {
        SysMenu menu = new SysMenu();
        menu.setMenuName(dto.getMenuName());
        menu.setMenuType(dto.getMenuType());
        menu.setPerms(dto.getPerms() == null ? "" : dto.getPerms());
        menu.setPath(dto.getPath() == null ? "" : dto.getPath());
        menu.setComponent(dto.getComponent() == null ? "" : dto.getComponent());
        menu.setIcon(dto.getIcon() == null ? "" : dto.getIcon());
        menu.setSort(dto.getSort() == null ? 0 : dto.getSort());
        menu.setVisible(dto.getVisible() == null ? 1 : dto.getVisible());
        menu.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return menu;
    }

    /**
     * 把平铺菜单列表组装成树：一次遍历建 map，第二次遍历挂父节点；找不到父节点的当作根节点。
     */
    private List<MenuTreeVO> buildTree(List<SysMenu> menus) {
        Map<Long, MenuTreeVO> nodeMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            nodeMap.put(menu.getId(), toVO(menu));
        }
        List<MenuTreeVO> roots = new ArrayList<>();
        for (MenuTreeVO node : nodeMap.values()) {
            Long parentId = node.getParentId();
            MenuTreeVO parent = (parentId == null || parentId == 0) ? null : nodeMap.get(parentId);
            if (parent == null) {
                roots.add(node);
            } else {
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    private MenuTreeVO toVO(SysMenu menu) {
        MenuTreeVO vo = new MenuTreeVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setMenuName(menu.getMenuName());
        vo.setMenuType(menu.getMenuType());
        vo.setPerms(menu.getPerms());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setIcon(menu.getIcon());
        vo.setSort(menu.getSort());
        vo.setVisible(menu.getVisible());
        vo.setStatus(menu.getStatus());
        return vo;
    }
}
