package com.example.personalweb.utils;

import com.example.personalweb.entity.OperationLog;
import com.example.personalweb.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LogUtils implements ApplicationContextAware {

    private static OperationLogMapper operationLogMapper;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        operationLogMapper = applicationContext.getBean(OperationLogMapper.class);
    }

    public static void record(String operation, String detail, HttpServletRequest request) {
        try {
            OperationLog logEntry = new OperationLog();
            logEntry.setOperation(operation);
            logEntry.setDetail(detail);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                logEntry.setAdminUserId(1);
                String operator = auth.getName();
                try {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    com.fasterxml.jackson.databind.node.ObjectNode detailNode;
                    if (detail != null && !detail.isEmpty()) {
                        try {
                            detailNode = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(detail);
                        } catch (Exception e) {
                            detailNode = mapper.createObjectNode();
                            detailNode.put("_raw", detail);
                        }
                    } else {
                        detailNode = mapper.createObjectNode();
                    }
                    detailNode.put("_operator", operator);
                    logEntry.setDetail(mapper.writeValueAsString(detailNode));
                } catch (Exception e) {
                    logEntry.setDetail(detail);
                }
            } else {
                logEntry.setAdminUserId(1);
            }

            if (request != null) {
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                logEntry.setIpAddress(ip);
            }

            operationLogMapper.insert(logEntry);
            log.info("操作日志记录: operation={}, detail={}", operation, detail);
        } catch (Exception e) {
            log.error("记录操作日志失败: operation={}", operation, e);
        }
    }
}