package com.example.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.example.admin.common.R;
import com.example.admin.common.annotation.OperLog;
import com.example.admin.dto.RoleDTO;
import com.example.admin.service.SysRoleService;
import com.example.admin.vo.RoleVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色管理接口。
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @Operation(summary = "角色列表（带已分配菜单 ID）")
    @SaCheckPermission("system:role:list")
    @GetMapping
    public R<List<RoleVO>> list(@RequestParam(required = false) String roleName) {
        return R.ok(roleService.list(roleName));
    }

    @Operation(summary = "新增角色")
    @SaCheckPermission("system:role:add")
    @OperLog(module = "角色管理", operation = "新增角色")
    @PostMapping
    public R<Long> create(@Valid @RequestBody RoleDTO dto) {
        return R.ok(roleService.create(dto));
    }

    @Operation(summary = "修改角色（menuIds 传 null 不改菜单，空列表清空菜单）")
    @SaCheckPermission("system:role:edit")
    @OperLog(module = "角色管理", operation = "修改角色")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody RoleDTO dto) {
        roleService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除角色")
    @SaCheckPermission("system:role:delete")
    @OperLog(module = "角色管理", operation = "删除角色")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return R.ok();
    }
}
