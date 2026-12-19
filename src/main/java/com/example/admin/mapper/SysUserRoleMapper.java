package com.example.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.admin.entity.SysUserRole;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户—角色关联数据访问接口。
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 查询某用户的角色 ID 列表。
     */
    @Select("select role_id from sys_user_role where user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(Long userId);
}
