package com.example.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.admin.common.R;
import com.example.admin.entity.SysOperLog;
import com.example.admin.service.SysOperLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志查询接口（日志只追加，不提供修改/删除接口）。
 */
@Validated
@Tag(name = "操作日志")
@RestController
@RequestMapping("/system/oper-logs")
@RequiredArgsConstructor
public class SysOperLogController {

    private final SysOperLogService operLogService;

    @Operation(summary = "操作日志分页")
    @SaCheckPermission("system:log:list")
    @GetMapping
    public R<IPage<SysOperLog>> page(@RequestParam(defaultValue = "1") @Min(value = 1, message = "pageNum 必须大于等于 1") int pageNum,
                                     @RequestParam(defaultValue = "10") @Min(value = 1, message = "pageSize 必须大于等于 1") @Max(value = 100, message = "pageSize 不能超过 100") int pageSize,
                                     @RequestParam(required = false) String username,
                                     @RequestParam(required = false) String module,
                                     @RequestParam(required = false) Integer success) {
        return R.ok(operLogService.page(pageNum, pageSize, username, module, success));
    }
}
