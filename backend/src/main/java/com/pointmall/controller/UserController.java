package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.TaskService;
import com.pointmall.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TaskService taskService;

    @GetMapping("/info")
    public Result<?> getInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getInfo(userId));
    }

    @PutMapping("/info")
    public Result<?> updateInfo(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.updateInfo(userId, params.get("nickname"), params.get("avatar"), params.get("phone")));
    }

    @PutMapping("/password")
    public Result<?> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, params.get("oldPassword"), params.get("newPassword"));
        return Result.success();
    }

    @PostMapping("/sign")
    public Result<?> sign(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = userService.sign(userId);
        // 驱动签到任务进度
        taskService.updateProgress(userId, "sign");
        return Result.success(result);
    }

    @GetMapping("/points")
    public Result<?> pointRecords(HttpServletRequest request,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getPointRecords(userId, page, size));
    }

    @PostMapping("/points/extend")
    public Result<?> extendPointExpiry(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.extendPointExpiry(userId));
    }
    @GetMapping("/points/expiring")
    public Result<?> getExpiringPoints(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getExpiringPoints(userId));
    }

    @GetMapping("/profile/completion")
    public Result<?> profileCompletion(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getProfileCompletion(userId));
    }

    @GetMapping("/level/privileges")
    public Result<?> levelPrivileges(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getLevelPrivileges(userId));
    }

    @PostMapping("/subsidy/claim")
    public Result<?> claimMonthlySubsidy(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.claimMonthlySubsidy(userId));
    }
}
