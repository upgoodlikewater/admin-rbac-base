package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜单 / 按钮权限实体，对应表 sys_menu。
 *
 * <p>menu_type：M 目录、C 菜单、F 按钮；按钮通过 perms 字段供 @SaCheckPermission 校验。</p>
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父节点 ID，0 表示根 */
    private Long parentId;

    private String menuName;

    /** 类型：M 目录 / C 菜单 / F 按钮 */
    private String menuType;

    /** 权限标识，如 system:user:add */
    private String perms;

    /** 前端路由地址 */
    private String path;

    /** 前端组件路径 */
    private String component;

    private String icon;

    private Integer sort;

    /** 是否显示：1 显示，0 隐藏 */
    private Integer visible;

    /** 状态：1 正常，0 停用 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
