package com.example.admin.service;

import com.example.admin.dto.MenuDTO;
import com.example.admin.vo.MenuTreeVO;

import java.util.List;

/**
 * 菜单权限服务。
 */
public interface SysMenuService {

    /** 全量菜单树（管理页使用，包含按钮 F） */
    List<MenuTreeVO> getTree();

    /** 指定用户可见的菜单树（仅目录 M / 菜单 C） */
    List<MenuTreeVO> getUserMenuTree(Long userId, boolean admin);

    Long create(MenuDTO dto);

    void update(Long id, MenuDTO dto);

    void delete(Long id);
}
