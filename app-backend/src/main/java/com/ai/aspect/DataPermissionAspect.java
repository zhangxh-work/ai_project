package com.ai.aspect;

import com.ai.annotation.DataPermission;
import com.ai.utils.SecurityUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class DataPermissionAspect {
    
    @Pointcut("@annotation(com.ai.annotation.DataPermission)")
    public void dataPermissionPointcut() {
    }
    
    @Before("dataPermissionPointcut()")
    public void before(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DataPermission dataPermission = method.getAnnotation(DataPermission.class);
        
        String dataScope = SecurityUtils.getCurrentUserDataScope();
        Long deptId = SecurityUtils.getCurrentUserDeptId();
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 这里可以根据数据权限范围和注解配置，构建并添加相应的查询条件
        // 具体实现可以根据项目的持久层框架（如MyBatis、JPA等）进行调整
        // 示例：如果使用MyBatis，可以通过ThreadLocal或参数传递的方式添加查询条件
        
        System.out.println("DataPermissionAspect: dataScope=" + dataScope + ", deptId=" + deptId + ", userId=" + userId);
        System.out.println("DataPermissionAspect: deptAlias=" + dataPermission.deptAlias() + ", userAlias=" + dataPermission.userAlias());
        
        // 实际项目中，这里需要根据数据权限范围和注解配置，构建并添加相应的查询条件
        // 例如：
        // 1：全部数据权限 - 不添加条件
        // 2：本部门及以下数据权限 - 添加部门树查询条件
        // 3：本部门数据权限 - 添加部门ID等于当前用户部门ID的条件
        // 4：仅本人数据权限 - 添加用户ID等于当前用户ID的条件
    }
}