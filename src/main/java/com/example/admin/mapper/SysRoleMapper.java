package com.example.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.admin.entity.SysRole;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色数据访问接口。
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 查询某用户拥有的正常状态角色。
     */
    @Select("select r.* from sys_role r "
            + "join sys_user_role ur on ur.role_id = r.id "
            + "where ur.user_id = #{userId} and r.status = 1")
    List<SysRole> selectRolesByUserId(Long userId);
}
