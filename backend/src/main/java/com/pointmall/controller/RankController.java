package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.RankService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rank")
@RequiredArgsConstructor
public class RankController {

    private final RankService rankService;

    @GetMapping("/points")
    public Result<?> pointsRank() {
        return Result.success(rankService.pointsRank());
    }

    @GetMapping("/exchange")
    public Result<?> exchangeRank() {
        return Result.success(rankService.exchangeRank());
    }
}
