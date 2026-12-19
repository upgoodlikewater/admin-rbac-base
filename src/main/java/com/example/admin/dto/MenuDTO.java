package com.example.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增 / 修改菜单（或按钮）请求参数。
 */
@Data
public class MenuDTO {

    /** 父节点 ID，0 表示根；不传按 0 处理 */
    @PositiveOrZero(message = "父菜单ID不能为负数")
    private Long parentId;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 64, message = "菜单名称长度不能超过 64")
    private String menuName;

    /** 类型：M 目录 / C 菜单 / F 按钮 */
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    @Size(max = 128, message = "权限标识长度不能超过 128")
    private String perms;

    @Size(max = 128, message = "路由地址长度不能超过 128")
    private String path;

    @Size(max = 128, message = "组件路径长度不能超过 128")
    private String component;

    @Size(max = 64, message = "图标长度不能超过 64")
    private String icon;

    @Min(value = 0, message = "排序不能为负数")
    private Integer sort;

    /** 是否显示：1 显示，0 隐藏 */
    @Min(value = 0, message = "显示标记只能是 0 或 1")
    @Max(value = 1, message = "显示标记只能是 0 或 1")
    private Integer visible;

    /** 状态：1 正常，0 停用 */
    @Min(value = 0, message = "状态只能是 0 或 1")
    @Max(value = 1, message = "状态只能是 0 或 1")
    private Integer status;
}
