package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.entity.ShareOrder;
import com.pointmall.service.ShareOrderService;
import com.pointmall.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/share")
@RequiredArgsConstructor
public class ShareOrderController {

    private final ShareOrderService shareOrderService;
    private final TaskService taskService;

    @PostMapping("/submit")
    public Result<?> submit(HttpServletRequest request, @RequestBody ShareOrder shareOrder) {
        Long userId = (Long) request.getAttribute("userId");
        shareOrderService.submit(userId, shareOrder);
        taskService.updateProgress(userId, "share");
        return Result.success();
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "20") int size) {
        return Result.success(shareOrderService.list(page, size));
    }
}
