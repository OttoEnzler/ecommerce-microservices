package com.ecommerce.gateway.infrastructure.security;

import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationGatewayFilter implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USER_ROLE = "X-User-Role";

    private final JwtValidator jwtValidator;

    public JwtAuthenticationGatewayFilter(JwtValidator jwtValidator) {
        this.jwtValidator = jwtValidator;
    }

    @Override
    public int getOrder() {
        return -1;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        HttpMethod method = exchange.getRequest().getMethod();

        // Step 1: Strip any client-supplied spoofing headers, always
        ServerHttpRequest strippedRequest = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove(HEADER_USER_ID);
                    h.remove(HEADER_USER_ROLE);
                })
                .build();

        // Step 2: Determine if the request is public
        if (isPublic(path, method)) {
            return chain.filter(exchange.mutate().request(strippedRequest).build());
        }

        // Step 3: Protected route — require valid Bearer token
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            return unauthorized(exchange);
        }

        String token = authHeader.substring(BEARER_PREFIX.length());
        try {
            Claims claims = jwtValidator.parseAndValidate(token);

            // Step 4: Inject validated identity headers downstream
            String userId = String.valueOf(claims.get("userId"));
            String role = String.valueOf(claims.get("role"));

            ServerHttpRequest authenticatedRequest = strippedRequest.mutate()
                    .header(HEADER_USER_ID, userId)
                    .header(HEADER_USER_ROLE, role)
                    .build();

            return chain.filter(exchange.mutate().request(authenticatedRequest).build());

        } catch (Exception e) {
            return unauthorized(exchange);
        }
    }

    private boolean isPublic(String path, HttpMethod method) {
        // POST /api/v1/auth/** — login & register
        if (path.startsWith("/api/v1/auth/")) {
            return true;
        }
        // GET /api/v1/products and /api/v1/products/** — read-only catalog browsing.
        // Match the bare list path (no trailing slash) as well as sub-paths.
        if (HttpMethod.GET.equals(method)
                && (path.equals("/api/v1/products") || path.startsWith("/api/v1/products/"))) {
            return true;
        }
        // Swagger / OpenAPI docs — gateway UI, webjars, and routed service docs
        if (path.startsWith("/swagger-ui") || path.startsWith("/webjars/")
                || path.contains("/v3/api-docs")) {
            return true;
        }
        // Actuator health & info
        if (path.startsWith("/actuator/health") || path.startsWith("/actuator/info")) {
            return true;
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
}
