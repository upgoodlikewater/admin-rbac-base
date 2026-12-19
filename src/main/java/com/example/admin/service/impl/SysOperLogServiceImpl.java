package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.config.AsyncConfig;
import com.example.admin.entity.SysOperLog;
import com.example.admin.mapper.SysOperLogMapper;
import com.example.admin.service.SysOperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl implements SysOperLogService {

    private final SysOperLogMapper operLogMapper;

    @Override
    public IPage<SysOperLog> page(int pageNum, int pageSize, String username, String module, Integer success) {
        Page<SysOperLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysOperLog::getUsername, username);
        }
        if (StringUtils.hasText(module)) {
            wrapper.eq(SysOperLog::getModule, module);
        }
        if (success != null) {
            wrapper.eq(SysOperLog::getSuccess, success);
        }
        wrapper.orderByDesc(SysOperLog::getId);
        return operLogMapper.selectPage(page, wrapper);
    }

    /**
     * 异步写入操作日志：方法在独立线程池执行，异常只记应用日志，不影响业务。
     */
    @Override
    @Async(AsyncConfig.OPER_LOG_EXECUTOR)
    public void saveAsync(SysOperLog operLog) {
        try {
            operLogMapper.insert(operLog);
        } catch (Exception e) {
            log.warn("操作日志异步落库失败：{}", e.getMessage());
        }
    }
}
