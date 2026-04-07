package com.pointmall.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pointmall.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    /** 简易滑动窗口限流: IP -> {count, windowStart} */
    private final ConcurrentHashMap<String, long[]> rateLimitMap = new ConcurrentHashMap<>();
    /** 每个IP每分钟最大请求数 */
    private static final int RATE_LIMIT_PER_MINUTE = 120;
    /** 敏感接口（登录/短信/抽奖/秒杀）每分钟最大请求数 */
    private static final int SENSITIVE_RATE_LIMIT = 10;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String clientIp = getClientIp(request);
        String uri = request.getRequestURI();

        // 全局限流
        if (!checkRateLimit(clientIp, RATE_LIMIT_PER_MINUTE)) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(429);
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(429, "请求过于频繁，请稍后再试")));
            return false;
        }

        // 敏感接口限流（登录/短信/抽奖/秒杀）
        if (isSensitiveUri(uri)) {
            String sensitiveKey = clientIp + ":sensitive";
            if (!checkRateLimit(sensitiveKey, SENSITIVE_RATE_LIMIT)) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(429);
                response.getWriter().write(objectMapper.writeValueAsString(Result.error(429, "操作过于频繁，请1分钟后再试")));
                return false;
            }
        }

        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.isValid(token)) {
                request.setAttribute("userId", jwtUtil.getUserId(token));
                request.setAttribute("role", jwtUtil.getRole(token));
                return true;
            }
        }
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, "请先登录")));
        return false;
    }

    /** 滑动窗口限流检查 */
    private boolean checkRateLimit(String key, int maxRequests) {
        long now = System.currentTimeMillis();
        long[] window = rateLimitMap.compute(key, (k, v) -> {
            if (v == null || now - v[1] > 60000) {
                return new long[]{1, now}; // 新窗口
            }
            v[0]++;
            return v;
        });
        return window[0] <= maxRequests;
    }

    /** 判断是否为敏感接口 */
    private boolean isSensitiveUri(String uri) {
        return uri.contains("/auth/login") || uri.contains("/auth/sms")
                || uri.contains("/game/wheel/play") || uri.contains("/game/scratch/play")
                || uri.contains("/seckill/exchange") || uri.contains("/auth/register");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 取第一个IP（可能有多个代理）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
