package com.example.atm.config;

import com.example.atm.model.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Configuration
public class SecurityBypassConfig {

    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> bearerTokenFilter(ObjectMapper objectMapper) {
        FilterRegistrationBean<OncePerRequestFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {
                String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
                if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
                    String requestId = resolveRequestId(request);
                    request.setAttribute(HeadersFilter.REQUEST_ID_ATTR, requestId);
                    response.setHeader("X-Request-Id", requestId);
                    response.setHeader("X-Effective-Schema-Version", "1.0.1");
                    ErrorResponse error = new ErrorResponse()
                        .traceId(requestId)
                        .code("AUTH.UNAUTHORIZED")
                        .message("Не указан токен доступа (Authorization: Bearer)")
                        .hint("Получите валидный токен и повторите запрос");
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    objectMapper.writeValue(response.getWriter(), error);
                    return;
                }
                filterChain.doFilter(request, response);
            }

            private String resolveRequestId(HttpServletRequest request) {
                String existing = request.getHeader("X-Request-Id");
                if (StringUtils.hasText(existing)) {
                    return existing;
                }
                return UUID.randomUUID().toString();
            }
        });
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
