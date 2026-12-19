package com.example.admin.vo;

import lombok.Data;

import java.util.List;

/**
 * 角色返回对象，带上该角色已分配的菜单 ID。
 */
@Data
public class RoleVO {

    private Long id;

    private String roleCode;

    private String roleName;

    private Integer sort;

    private Integer status;

    private String remark;

    private List<Long> menuIds;
}
