package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request, @RequestParam(required = false) Integer type) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(taskService.getUserTasks(userId, type));
    }

    @PostMapping("/claim/{taskId}")
    public Result<?> claim(HttpServletRequest request, @PathVariable Long taskId) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.claimReward(userId, taskId);
        return Result.success();
    }
}
