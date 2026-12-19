package com.example.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.admin.entity.SysOperLog;

/**
 * 操作日志服务。
 */
public interface SysOperLogService {

    IPage<SysOperLog> page(int pageNum, int pageSize, String username, String module, Integer success);

    /**
     * 异步落库：由操作日志切面调用，走独立线程池。
     */
    void saveAsync(SysOperLog log);
}
