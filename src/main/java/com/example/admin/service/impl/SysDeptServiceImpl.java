package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.DeptDTO;
import com.example.admin.entity.SysDept;
import com.example.admin.entity.SysUser;
import com.example.admin.mapper.SysDeptMapper;
import com.example.admin.mapper.SysUserMapper;
import com.example.admin.service.SysDeptService;
import com.example.admin.vo.DeptTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 部门管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl implements SysDeptService {

    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    @Override
    public List<DeptTreeVO> tree() {
        List<SysDept> depts = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .orderByAsc(SysDept::getSort).orderByAsc(SysDept::getId));
        return buildTree(depts);
    }

    @Override
    public Long create(DeptDTO dto) {
        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        if (parentId != 0) {
            requireParent(parentId);
        }
        checkDeptNameUnique(parentId, dto.getDeptName(), null);
        SysDept dept = new SysDept();
        dept.setParentId(parentId);
        dept.setDeptName(dto.getDeptName());
        dept.setSort(dto.getSort() == null ? 0 : dto.getSort());
        dept.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        deptMapper.insert(dept);
        return dept.getId();
    }

    @Override
    public void update(Long id, DeptDTO dto) {
        SysDept existing = getExistingDept(id);
        // 修改接口约定：parentId 不传(null) = 保持原父部门
        Long parentId = dto.getParentId() == null ? existing.getParentId() : dto.getParentId();
        if (parentId != null && parentId != 0) {
            if (parentId.equals(id)) {
                throw new BusinessException("父部门不能是自身");
            }
            requireParent(parentId);
            checkParentNotDescendant(id, parentId);
        }
        checkDeptNameUnique(parentId, dto.getDeptName(), id);
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setDeptName(dto.getDeptName());
        dept.setSort(dto.getSort());
        dept.setStatus(dto.getStatus());
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getExistingDept(id);
        Long children = deptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, id));
        if (children != null && children > 0) {
            throw new BusinessException("存在子部门，不能删除");
        }
        Long users = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, id));
        if (users != null && users > 0) {
            throw new BusinessException("该部门下还有用户，不能删除");
        }
        deptMapper.deleteById(id);
    }

    private void requireParent(Long parentId) {
        if (deptMapper.selectById(parentId) == null) {
            throw new BusinessException("父部门不存在");
        }
    }

    /** 防止把父部门设成自己的子孙节点，造成树结构成环 */
    private void checkParentNotDescendant(Long id, Long parentId) {
        Long cursor = parentId;
        while (cursor != null && cursor != 0) {
            if (cursor.equals(id)) {
                throw new BusinessException("父部门不能是自身的子节点");
            }
            SysDept parent = deptMapper.selectById(cursor);
            cursor = parent == null ? null : parent.getParentId();
        }
    }

    /** 同一父部门下名字不能重复 */
    private void checkDeptNameUnique(Long parentId, String deptName, Long excludeId) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, parentId)
                .eq(SysDept::getDeptName, deptName);
        if (excludeId != null) {
            wrapper.ne(SysDept::getId, excludeId);
        }
        Long count = deptMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("同一父部门下部门名称已存在");
        }
    }

    private SysDept getExistingDept(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(404, "部门不存在");
        }
        return dept;
    }

    private List<DeptTreeVO> buildTree(List<SysDept> depts) {
        Map<Long, DeptTreeVO> nodeMap = new LinkedHashMap<>();
        for (SysDept dept : depts) {
            DeptTreeVO vo = new DeptTreeVO();
            vo.setId(dept.getId());
            vo.setParentId(dept.getParentId());
            vo.setDeptName(dept.getDeptName());
            vo.setSort(dept.getSort());
            vo.setStatus(dept.getStatus());
            nodeMap.put(dept.getId(), vo);
        }
        List<DeptTreeVO> roots = new ArrayList<>();
        for (DeptTreeVO node : nodeMap.values()) {
            Long parentId = node.getParentId();
            DeptTreeVO parent = (parentId == null || parentId == 0) ? null : nodeMap.get(parentId);
            if (parent == null) {
                roots.add(node);
            } else {
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(node);
            }
        }
        return roots;
    }
}
