package com.example.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.admin.entity.SysMenu;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜单权限数据访问接口。
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 查询某用户拥有的全部权限标识（去重）。
     */
    @Select("select distinct m.perms from sys_menu m "
            + "join sys_role_menu rm on rm.menu_id = m.id "
            + "join sys_user_role ur on ur.role_id = rm.role_id "
            + "join sys_role r on r.id = ur.role_id and r.status = 1 "
            + "join sys_user u on u.id = ur.user_id and u.status = 1 "
            + "where ur.user_id = #{userId} and m.status = 1 and m.perms <> ''")
    List<String> selectPermsByUserId(Long userId);

    /**
     * 查询某用户可见的目录/菜单（M/C），用于渲染左侧菜单树。
     */
    @Select("select distinct m.* from sys_menu m "
            + "join sys_role_menu rm on rm.menu_id = m.id "
            + "join sys_user_role ur on ur.role_id = rm.role_id "
            + "join sys_role r on r.id = ur.role_id and r.status = 1 "
            + "join sys_user u on u.id = ur.user_id and u.status = 1 "
            + "where ur.user_id = #{userId} and m.status = 1 and m.menu_type in ('M','C') "
            + "order by m.sort, m.id")
    List<SysMenu> selectMenusByUserId(Long userId);
}
