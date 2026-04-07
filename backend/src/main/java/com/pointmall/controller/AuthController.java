package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return Result.error(400, "用户名和密码不能为空");
        }
        return Result.success(authService.register(username, password, params.get("phone"), params.get("inviteCode")));
    }

    @PostMapping("/register/phone")
    public Result<Map<String, Object>> registerByPhone(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        if (phone == null || phone.isEmpty() || code == null || code.isEmpty()) {
            return Result.error(400, "手机号和验证码不能为空");
        }
        return Result.success(authService.registerByPhone(phone, code, params.get("inviteCode")));
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        return Result.success(authService.login(params.get("username"), params.get("password")));
    }

    @PostMapping("/login/phone")
    public Result<Map<String, Object>> loginByPhone(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        if (phone == null || phone.isEmpty() || code == null || code.isEmpty()) {
            return Result.error(400, "手机号和验证码不能为空");
        }
        return Result.success(authService.loginByPhone(phone, code));
    }

    @PostMapping("/admin/login")
    public Result<Map<String, Object>> adminLogin(@RequestBody Map<String, String> params) {
        return Result.success(authService.adminLogin(params.get("username"), params.get("password")));
    }

    @PostMapping("/sms/send")
    public Result<String> sendSms(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        if (phone == null || phone.isEmpty()) return Result.error(400, "手机号不能为空");
        String code = authService.sendSmsCode(phone);
        return Result.success(code);
    }

    @PostMapping("/resetPassword")
    public Result<?> resetPassword(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        String newPassword = params.get("newPassword");
        if (phone == null || code == null || newPassword == null) {
            return Result.error(400, "参数不完整");
        }
        authService.resetPasswordByPhone(phone, code, newPassword);
        return Result.success();
    }
}
