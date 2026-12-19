package com.example.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.example.admin.common.R;
import com.example.admin.common.annotation.OperLog;
import com.example.admin.dto.DeptDTO;
import com.example.admin.service.SysDeptService;
import com.example.admin.vo.DeptTreeVO;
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
 * 部门管理接口。
 */
@Tag(name = "部门管理")
@RestController
@RequestMapping("/system/depts")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService deptService;

    @Operation(summary = "部门树")
    @SaCheckPermission("system:dept:list")
    @GetMapping
    public R<List<DeptTreeVO>> tree() {
        return R.ok(deptService.tree());
    }

    @Operation(summary = "新增部门")
    @SaCheckPermission("system:dept:add")
    @OperLog(module = "部门管理", operation = "新增部门")
    @PostMapping
    public R<Long> create(@Valid @RequestBody DeptDTO dto) {
        return R.ok(deptService.create(dto));
    }

    @Operation(summary = "修改部门")
    @SaCheckPermission("system:dept:edit")
    @OperLog(module = "部门管理", operation = "修改部门")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody DeptDTO dto) {
        deptService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除部门")
    @SaCheckPermission("system:dept:delete")
    @OperLog(module = "部门管理", operation = "删除部门")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        deptService.delete(id);
        return R.ok();
    }
}
