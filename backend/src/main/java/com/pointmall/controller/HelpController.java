package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.config.JwtUtil;
import com.pointmall.service.HelpService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/help")
@RequiredArgsConstructor
public class HelpController {

    private final HelpService helpService;
    private final JwtUtil jwtUtil;

    @PostMapping("/create")
    public Result<?> create(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(helpService.createHelp(userId));
    }

    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(helpService.myHelpRecords(userId));
    }

    @GetMapping("/detail/{helpCode}")
    public Result<?> detail(@PathVariable String helpCode) {
        return Result.success(helpService.getHelpDetail(helpCode));
    }

    @PostMapping("/assist/{helpCode}")
    public Result<?> assist(HttpServletRequest request, @PathVariable String helpCode) {
        // 助力接口无需登录，但尝试解析token以识别已登录用户
        Long userId = extractUserIdOptional(request);
        return Result.success(helpService.assist(helpCode, userId));
    }

    /** 尝试从请求头解析userId，解析失败返回null（匿名用户） */
    private Long extractUserIdOptional(HttpServletRequest request) {
        // 先检查拦截器是否已设置
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) return userId;
        // 手动解析token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.isValid(token)) {
                return jwtUtil.getUserId(token);
            }
        }
        return null;
    }
}
