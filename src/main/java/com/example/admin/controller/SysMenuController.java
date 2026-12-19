package com.example.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.example.admin.common.R;
import com.example.admin.common.annotation.OperLog;
import com.example.admin.dto.MenuDTO;
import com.example.admin.service.SysMenuService;
import com.example.admin.vo.MenuTreeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单权限管理接口。
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/system/menus")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @Operation(summary = "全量菜单树（目录 / 菜单 / 按钮）")
    @SaCheckPermission("system:menu:list")
    @GetMapping("/tree")
    public R<List<MenuTreeVO>> tree() {
        return R.ok(menuService.getTree());
    }

    @Operation(summary = "新增菜单或按钮")
    @SaCheckPermission("system:menu:add")
    @OperLog(module = "菜单管理", operation = "新增菜单")
    @PostMapping
    public R<Long> create(@Valid @RequestBody MenuDTO dto) {
        return R.ok(menuService.create(dto));
    }

    @Operation(summary = "修改菜单或按钮")
    @SaCheckPermission("system:menu:edit")
    @OperLog(module = "菜单管理", operation = "修改菜单")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MenuDTO dto) {
        menuService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除菜单或按钮（有子节点时拒绝）")
    @SaCheckPermission("system:menu:delete")
    @OperLog(module = "菜单管理", operation = "删除菜单")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return R.ok();
    }
}
