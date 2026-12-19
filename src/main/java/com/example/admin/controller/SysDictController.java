package com.example.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.admin.common.R;
import com.example.admin.common.annotation.OperLog;
import com.example.admin.dto.DictDTO;
import com.example.admin.entity.SysDict;
import com.example.admin.service.SysDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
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
 * 数据字典管理接口。
 */
@Validated
@Tag(name = "字典管理")
@RestController
@RequestMapping("/system/dicts")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService dictService;

    @Operation(summary = "字典分页")
    @SaCheckPermission("system:dict:list")
    @GetMapping
    public R<IPage<SysDict>> page(@RequestParam(defaultValue = "1") @Min(value = 1, message = "pageNum 必须大于等于 1") int pageNum,
                                  @RequestParam(defaultValue = "10") @Min(value = 1, message = "pageSize 必须大于等于 1") @Max(value = 100, message = "pageSize 不能超过 100") int pageSize,
                                  @RequestParam(required = false) String dictType) {
        return R.ok(dictService.page(pageNum, pageSize, dictType));
    }

    @Operation(summary = "按类型查询启用中的字典项（下拉框用）")
    @SaCheckPermission("system:dict:list")
    @GetMapping("/type/{dictType}")
    public R<List<SysDict>> listByType(@PathVariable String dictType) {
        return R.ok(dictService.listByType(dictType));
    }

    @Operation(summary = "新增字典")
    @SaCheckPermission("system:dict:add")
    @OperLog(module = "字典管理", operation = "新增字典")
    @PostMapping
    public R<Long> create(@Valid @RequestBody DictDTO dto) {
        return R.ok(dictService.create(dto));
    }

    @Operation(summary = "修改字典")
    @SaCheckPermission("system:dict:edit")
    @OperLog(module = "字典管理", operation = "修改字典")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody DictDTO dto) {
        dictService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除字典")
    @SaCheckPermission("system:dict:delete")
    @OperLog(module = "字典管理", operation = "删除字典")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        dictService.delete(id);
        return R.ok();
    }
}
