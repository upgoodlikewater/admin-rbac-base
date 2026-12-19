package com.example.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 新增 / 修改角色请求参数。
 */
@Data
public class RoleDTO {

    @NotBlank(message = "角色编码不能为空")
    @Size(max = 64, message = "角色编码长度不能超过 64")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 64, message = "角色名称长度不能超过 64")
    private String roleName;

    @Min(value = 0, message = "排序不能为负数")
    private Integer sort;

    /** 状态：1 正常，0 停用 */
    @Min(value = 0, message = "状态只能是 0 或 1")
    @Max(value = 1, message = "状态只能是 0 或 1")
    private Integer status;

    @Size(max = 255, message = "备注长度不能超过 255")
    private String remark;

    /** 角色拥有的菜单 ID 列表；修改时传 null 表示不改 */
    private List<Long> menuIds;
}
