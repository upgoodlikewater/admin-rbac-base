package com.example.admin.vo;

import lombok.Data;

import java.util.List;

/**
 * 部门树节点。
 */
@Data
public class DeptTreeVO {

    private Long id;

    private Long parentId;

    private String deptName;

    private Integer sort;

    private Integer status;

    /** 子节点，叶子节点为 null */
    private List<DeptTreeVO> children;
}
