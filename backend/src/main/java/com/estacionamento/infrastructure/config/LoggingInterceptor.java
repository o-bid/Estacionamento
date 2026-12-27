package com.estacionamento.infrastructure.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Registra método, caminho, status e duração de cada requisição da API.
 */
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);
    private static final String START_TIME_ATTR = LoggingInterceptor.class.getName() + ".startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.nanoTime());
        log.info("Requisição recebida: {} {}", request.getMethod(), request.getRequestURI());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        Object startTime = request.getAttribute(START_TIME_ATTR);
        long durationMs = startTime == null
                ? -1
                : (System.nanoTime() - (Long) startTime) / 1_000_000;
        log.info("Requisição finalizada: {} {} -> {} ({} ms)",
                request.getMethod(), request.getRequestURI(), response.getStatus(), durationMs);
    }
}
