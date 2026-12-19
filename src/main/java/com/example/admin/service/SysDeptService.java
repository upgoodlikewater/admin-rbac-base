package com.example.admin.service;

import com.example.admin.dto.DeptDTO;
import com.example.admin.vo.DeptTreeVO;

import java.util.List;

/**
 * 部门管理服务。
 */
public interface SysDeptService {

    /** 部门树 */
    List<DeptTreeVO> tree();

    Long create(DeptDTO dto);

    void update(Long id, DeptDTO dto);

    void delete(Long id);
}
