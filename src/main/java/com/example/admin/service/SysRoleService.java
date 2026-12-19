package com.example.admin.service;

import com.example.admin.dto.RoleDTO;
import com.example.admin.vo.RoleVO;

import java.util.List;

/**
 * 角色管理服务。
 */
public interface SysRoleService {

    List<RoleVO> list(String roleName);

    Long create(RoleDTO dto);

    void update(Long id, RoleDTO dto);

    void delete(Long id);
}
