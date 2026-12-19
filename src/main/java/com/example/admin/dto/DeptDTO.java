package com.example.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增 / 修改部门请求参数。
 */
@Data
public class DeptDTO {

    /** 父部门 ID，0 表示根；不传按 0 处理 */
    @PositiveOrZero(message = "父部门ID不能为负数")
    private Long parentId;

    @NotBlank(message = "部门名称不能为空")
    @Size(max = 64, message = "部门名称长度不能超过 64")
    private String deptName;

    @Min(value = 0, message = "排序不能为负数")
    private Integer sort;

    /** 状态：1 正常，0 停用 */
    @Min(value = 0, message = "状态只能是 0 或 1")
    @Max(value = 1, message = "状态只能是 0 或 1")
    private Integer status;
}
