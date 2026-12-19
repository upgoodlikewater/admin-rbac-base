package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.DictDTO;
import com.example.admin.entity.SysDict;
import com.example.admin.mapper.SysDictMapper;
import com.example.admin.service.SysDictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据字典服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {

    private final SysDictMapper dictMapper;

    @Override
    public IPage<SysDict> page(int pageNum, int pageSize, String dictType) {
        Page<SysDict> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dictType)) {
            wrapper.eq(SysDict::getDictType, dictType);
        }
        wrapper.orderByAsc(SysDict::getDictType).orderByAsc(SysDict::getSort).orderByAsc(SysDict::getId);
        return dictMapper.selectPage(page, wrapper);
    }

    @Override
    public List<SysDict> listByType(String dictType) {
        return dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dictType)
                .eq(SysDict::getStatus, 1)
                .orderByAsc(SysDict::getSort).orderByAsc(SysDict::getId));
    }

    @Override
    public Long create(DictDTO dto) {
        checkUnique(dto.getDictType(), dto.getDictValue(), null);
        SysDict dict = toEntity(dto);
        dictMapper.insert(dict);
        return dict.getId();
    }

    @Override
    public void update(Long id, DictDTO dto) {
        getExistingDict(id);
        checkUnique(dto.getDictType(), dto.getDictValue(), id);
        // 修改接口约定：可选字段 null = 不改；"" 表示清空（如备注）
        SysDict dict = new SysDict();
        dict.setId(id);
        dict.setDictType(dto.getDictType());
        dict.setDictLabel(dto.getDictLabel());
        dict.setDictValue(dto.getDictValue());
        if (dto.getSort() != null) {
            dict.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            dict.setStatus(dto.getStatus());
        }
        if (dto.getRemark() != null) {
            dict.setRemark(dto.getRemark());
        }
        dictMapper.updateById(dict);
    }

    @Override
    public void delete(Long id) {
        getExistingDict(id);
        dictMapper.deleteById(id);
    }

    private void checkUnique(String dictType, String dictValue, Long excludeId) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dictType)
                .eq(SysDict::getDictValue, dictValue);
        if (excludeId != null) {
            wrapper.ne(SysDict::getId, excludeId);
        }
        Long count = dictMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("该字典类型下字典值已存在");
        }
    }

    private SysDict getExistingDict(Long id) {
        SysDict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new BusinessException(404, "字典不存在");
        }
        return dict;
    }

    private SysDict toEntity(DictDTO dto) {
        SysDict dict = new SysDict();
        dict.setDictType(dto.getDictType());
        dict.setDictLabel(dto.getDictLabel());
        dict.setDictValue(dto.getDictValue());
        dict.setSort(dto.getSort() == null ? 0 : dto.getSort());
        dict.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        dict.setRemark(dto.getRemark() == null ? "" : dto.getRemark());
        return dict;
    }
}
