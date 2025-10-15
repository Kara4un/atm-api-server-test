package com.example.atm.config;

import com.example.atm.service.CostEstimator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class HeadersFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_ATTR = HeadersFilter.class.getName() + ".REQUEST_ID";
    private static final String SCHEMA_VERSION = "1.0.1";

    private final CostEstimator costEstimator;

    public HeadersFilter(CostEstimator costEstimator) {
        this.costEstimator = costEstimator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String requestId = resolveRequestId(request);
        request.setAttribute(REQUEST_ID_ATTR, requestId);
        response.setHeader("X-Request-Id", requestId);
        response.setHeader("X-Effective-Schema-Version", SCHEMA_VERSION);

        if (isSearchOrAggregate(request)) {
            double cost = costEstimator.estimate();
            response.setHeader("X-Query-Cost", String.format(Locale.US, "%.2f", cost));
        }

        if (shouldAddStaleHeader(request)) {
            OffsetDateTime staleSince = OffsetDateTime.now().minusHours(ThreadLocalRandom.current().nextInt(1, 73));
            response.setHeader("X-Data-Stale-Since", staleSince.toString());
        }

        filterChain.doFilter(request, response);
    }

    private boolean shouldAddStaleHeader(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return "POST".equalsIgnoreCase(request.getMethod())
            && uri != null
            && uri.startsWith("/api/v1/det/profiles/")
            && uri.endsWith("/search")
            && ThreadLocalRandom.current().nextBoolean();
    }

    private boolean isSearchOrAggregate(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        if (uri == null) {
            return false;
        }
        return uri.equals("/api/v1/core/data/search")
            || uri.equals("/api/v1/core/data/aggregate")
            || (uri.startsWith("/api/v1/det/profiles/") && uri.endsWith("/search"));
    }

    private String resolveRequestId(HttpServletRequest request) {
        String headerValue = request.getHeader("X-Request-Id");
        if (StringUtils.hasText(headerValue)) {
            return headerValue;
        }
        return UUID.randomUUID().toString();
    }
}
