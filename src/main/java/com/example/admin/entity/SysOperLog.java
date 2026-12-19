package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体，对应表 sys_oper_log（只追加，不修改不删除）。
 */
@Data
@TableName("sys_oper_log")
public class SysOperLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人用户 ID（未登录时为 0） */
    private Long userId;

    /** 操作人账号（冗余存一份，删用户后仍可查） */
    private String username;

    private String module;

    private String operation;

    /** 请求方法：类名.方法名 */
    private String method;

    private String requestMethod;

    private String requestUrl;

    /** 请求参数（脱敏、截断后的 JSON） */
    private String requestParams;

    private String ip;

    /** 是否成功：1 成功，0 失败 */
    private Integer success;

    private String errorMsg;

    /** 耗时（毫秒） */
    private Integer costMs;

    private LocalDateTime createdAt;
}
