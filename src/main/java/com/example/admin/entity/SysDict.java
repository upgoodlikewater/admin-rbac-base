package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据字典实体，对应表 sys_dict（按 dict_type 分组的键值对）。
 */
@Data
@TableName("sys_dict")
public class SysDict {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 字典类型编码，如 sys_common_status */
    private String dictType;

    /** 显示文本 */
    private String dictLabel;

    /** 字典值 */
    private String dictValue;

    private Integer sort;

    /** 状态：1 正常，0 停用 */
    private Integer status;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
