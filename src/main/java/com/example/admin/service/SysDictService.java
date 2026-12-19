package com.example.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.admin.dto.DictDTO;
import com.example.admin.entity.SysDict;

import java.util.List;

/**
 * 数据字典服务。
 */
public interface SysDictService {

    IPage<SysDict> page(int pageNum, int pageSize, String dictType);

    /** 按类型取启用中的字典项，常用于下拉框 */
    List<SysDict> listByType(String dictType);

    Long create(DictDTO dto);

    void update(Long id, DictDTO dto);

    void delete(Long id);
}
