package com.example.admin.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.example.admin.common.SensitiveMaskUtil;
import com.example.admin.common.annotation.OperLog;
import com.example.admin.entity.SysOperLog;
import com.example.admin.entity.SysUser;
import com.example.admin.mapper.SysUserMapper;
import com.example.admin.service.SysOperLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

/**
 * 操作日志切面：拦截标了 {@link OperLog} 的方法，记录操作人、参数、结果、耗时。
 *
 * <p>关键设计：</p>
 * <ol>
 *     <li>日志对象在当前请求线程里组装（此时才能拿到 Sa-Token 的登录人信息）；</li>
 *     <li>真正落库交给 {@link SysOperLogService#saveAsync} 的异步线程池；</li>
 *     <li>日志失败只打应用日志，不影响业务接口的返回，也不参与业务事务。</li>
 * </ol>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final ObjectMapper objectMapper;
    private final SysOperLogService operLogService;
    private final SysUserMapper userMapper;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        SysOperLog logEntity = new SysOperLog();
        logEntity.setModule(operLog.module());
        logEntity.setOperation(operLog.operation());
        logEntity.setUserId(0L);
        logEntity.setUsername("");
        fillRequestInfo(logEntity);
        fillOperator(logEntity);

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logEntity.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());
        logEntity.setRequestParams(buildParams(joinPoint.getArgs()));

        Throwable exception = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable t) {
            exception = t;
            throw t;
        } finally {
            logEntity.setCostMs((int) (System.currentTimeMillis() - start));
            if (exception != null) {
                logEntity.setSuccess(0);
                logEntity.setErrorMsg(SensitiveMaskUtil.truncate(exception.getMessage(), 1000));
            } else {
                logEntity.setSuccess(1);
            }
            submitAsync(logEntity);
        }
    }

    /** 从当前请求上下文里拿 HTTP 方法、地址、IP */
    private void fillRequestInfo(SysOperLog logEntity) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        logEntity.setRequestMethod(request.getMethod());
        logEntity.setRequestUrl(request.getRequestURI());
        logEntity.setIp(resolveIp(request));
    }

    /** 当前登录人（必须在请求线程取，异步线程里没有 Sa-Token 上下文） */
    private void fillOperator(SysOperLog logEntity) {
        try {
            Object loginId = StpUtil.getLoginIdDefaultNull();
            if (loginId == null) {
                return;
            }
            Long userId = Long.valueOf(String.valueOf(loginId));
            logEntity.setUserId(userId);
            SysUser user = userMapper.selectById(userId);
            if (user != null) {
                logEntity.setUsername(user.getUsername());
            }
        } catch (Exception e) {
            log.debug("操作日志：获取当前登录人失败，忽略", e);
        }
    }

    /** 把方法参数序列化成 JSON 字符串，脱敏并截断 */
    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (arg == null
                    || arg instanceof HttpServletRequest
                    || arg instanceof HttpServletResponse
                    || arg instanceof BindingResult
                    || arg instanceof MultipartFile) {
                continue;
            }
            String text;
            try {
                text = objectMapper.writeValueAsString(arg);
            } catch (Exception e) {
                text = String.valueOf(arg);
            }
            if (sb.length() > 0) {
                sb.append(" | ");
            }
            sb.append(text);
        }
        return SensitiveMaskUtil.truncate(SensitiveMaskUtil.maskJson(sb.toString()), 2000);
    }

    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int idx = forwarded.indexOf(',');
            return (idx > 0 ? forwarded.substring(0, idx) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }

    private void submitAsync(SysOperLog logEntity) {
        try {
            operLogService.saveAsync(logEntity);
        } catch (Exception e) {
            log.warn("提交操作日志失败：{}", e.getMessage());
        }
    }
}
