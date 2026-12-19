package com.example.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 修改用户请求参数（不含密码，改密走重置密码接口）。
 *
 * <p>约定：字段为 null / 不传 = 不修改；可选字段（邮箱、手机号）传空字符串 "" = 清空；
 * 昵称是必填字段，传了就不能是空白（服务层校验）。</p>
 */
@Data
public class UserUpdateDTO {

    @Size(max = 64, message = "昵称长度不能超过 64")
    private String nickname;

    @PositiveOrZero(message = "部门ID不能为负数")
    private Long deptId;

    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "邮箱长度不能超过 128")
    private String email;

    @Size(max = 32, message = "手机号长度不能超过 32")
    private String phone;

    /** 状态：1 正常，0 停用 */
    @Min(value = 0, message = "状态只能是 0 或 1")
    @Max(value = 1, message = "状态只能是 0 或 1")
    private Integer status;

    /** 角色 ID 列表；传 null 表示不改角色，空列表表示清空角色 */
    private List<Long> roleIds;
}
