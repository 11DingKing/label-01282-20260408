package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.GameService;
import com.pointmall.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private final TaskService taskService;

    @GetMapping("/wheel/info")
    public Result<?> wheelInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(gameService.getWheelInfo(userId));
    }

    @PostMapping("/wheel/play")
    public Result<?> playWheel(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.updateProgress(userId, "game");
        return Result.success(gameService.playWheel(userId));
    }

    @PostMapping("/scratch/play")
    public Result<?> playScratch(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(gameService.playScratch(userId));
    }

    @GetMapping("/records")
    public Result<?> records(HttpServletRequest request,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(gameService.getRecords(userId, page, size));
    }

    @PostMapping("/wheel/share")
    public Result<?> shareForExtraTimes(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(gameService.shareForExtraTimes(userId));
    }

    @PostMapping("/wheel/monthly-free")
    public Result<?> playWheelMonthlyFree(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.updateProgress(userId, "game");
        return Result.success(gameService.playWheelMonthlyFree(userId));
    }
}
