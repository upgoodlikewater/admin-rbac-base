package com.example.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增 / 修改字典请求参数。
 */
@Data
public class DictDTO {

    @NotBlank(message = "字典类型不能为空")
    @Size(max = 64, message = "字典类型长度不能超过 64")
    private String dictType;

    @NotBlank(message = "显示文本不能为空")
    @Size(max = 64, message = "显示文本长度不能超过 64")
    private String dictLabel;

    @NotBlank(message = "字典值不能为空")
    @Size(max = 64, message = "字典值长度不能超过 64")
    private String dictValue;

    @Min(value = 0, message = "排序不能为负数")
    private Integer sort;

    /** 状态：1 正常，0 停用 */
    @Min(value = 0, message = "状态只能是 0 或 1")
    @Max(value = 1, message = "状态只能是 0 或 1")
    private Integer status;

    @Size(max = 255, message = "备注长度不能超过 255")
    private String remark;
}
