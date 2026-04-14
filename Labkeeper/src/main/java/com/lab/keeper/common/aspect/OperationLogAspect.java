package com.lab.keeper.common.aspect;

import com.lab.keeper.common.annotation.Log;
import com.lab.keeper.entity.OperationLog;
import com.lab.keeper.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogService operationLogService;

    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint point, Log logAnnotation) throws Throwable {
        OperationLog operationLog = new OperationLog();
        operationLog.setModule(logAnnotation.module());
        operationLog.setAction(logAnnotation.action());

        String className = point.getTarget().getClass().getSimpleName();
        String methodName = point.getSignature().getName();
        operationLog.setMethod(className + "." + methodName);

        try {
            Object[] args = point.getArgs();
            String params = Arrays.toString(args);
            if (params.length() > 500) {
                params = params.substring(0, 500);
            }
            operationLog.setParams(params);
        } catch (Exception e) {
            operationLog.setParams("");
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            operationLog.setUsername(auth.getName());
            if (auth.getCredentials() instanceof Long) {
                operationLog.setUserId((Long) auth.getCredentials());
            }
        }

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIp(getIpAddress(request));
        }

        long startTime = System.currentTimeMillis();
        try {
            Object result = point.proceed();
            operationLog.setStatus(0);
            return result;
        } catch (Throwable e) {
            operationLog.setStatus(1);
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500);
            }
            operationLog.setErrorMsg(errorMsg);
            throw e;
        } finally {
            operationLog.setCostTime(System.currentTimeMillis() - startTime);
            try {
                operationLogService.saveLog(operationLog);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
