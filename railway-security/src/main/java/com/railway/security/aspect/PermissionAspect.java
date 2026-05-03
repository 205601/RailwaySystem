package com.railway.security.aspect;

import com.railway.common.exception.BusinessException;
import com.railway.security.annotation.RequirePermission;
import java.util.Set;
import java.util.stream.Collectors;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PermissionAspect {
    @Around("@annotation(requirePermission)")
    public Object around(ProceedingJoinPoint pjp, RequirePermission requirePermission) throws Throwable {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            throw new BusinessException("无权限访问");
        }
        Set<String> permissions = auth.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toSet());
        if (!permissions.contains(requirePermission.value())) {
            throw new BusinessException("无权限访问");
        }
        return pjp.proceed();
    }
}
