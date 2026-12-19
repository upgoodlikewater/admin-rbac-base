package com.example.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.admin.dto.ResetPasswordDTO;
import com.example.admin.dto.UserCreateDTO;
import com.example.admin.dto.UserUpdateDTO;
import com.example.admin.vo.UserVO;

/**
 * 用户管理服务。
 */
public interface SysUserService {

    IPage<UserVO> page(int pageNum, int pageSize, String username, String nickname, Integer status);

    UserVO detail(Long id);

    Long create(UserCreateDTO dto);

    void update(Long id, UserUpdateDTO dto);

    void delete(Long id);

    void resetPassword(Long id, ResetPasswordDTO dto);
}
