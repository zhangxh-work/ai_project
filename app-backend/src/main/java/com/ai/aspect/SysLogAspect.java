package com.ai.aspect;

import com.ai.entity.SysLog;
import com.ai.service.SysLogService;
import com.ai.utils.SecurityUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class SysLogAspect {
    
    @Autowired
    private SysLogService sysLogService;
    
    @Pointcut("execution(* com.ai.controller.*.*(..))")
    public void sysLogPointcut() {
    }
    
    @AfterReturning(pointcut = "sysLogPointcut()")
    public void afterReturning(JoinPoint joinPoint) {
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        
        // 获取用户信息
        Long userId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUser() != null ? SecurityUtils.getCurrentUser().getUsername() : "anonymous";
        
        // 获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();
        String className = joinPoint.getTarget().getClass().getName();
        
        // 获取参数信息
        Object[] args = joinPoint.getArgs();
        String params = "";
        if (args != null && args.length > 0) {
            for (Object arg : args) {
                if (arg != null) {
                    params += arg.toString() + ", ";
                }
            }
            if (!params.isEmpty()) {
                params = params.substring(0, params.length() - 2);
            }
        }
        
        // 创建系统日志
        SysLog sysLog = new SysLog();
        sysLog.setUserId(userId);
        sysLog.setUsername(username);
        sysLog.setOperation(methodName);
        sysLog.setMethod(className + "." + methodName);
        sysLog.setParams(params);
        sysLog.setIp(request.getRemoteAddr());
        sysLog.setCreateTime(LocalDateTime.now());
        
        // 保存系统日志
        sysLogService.save(sysLog);
    }
}