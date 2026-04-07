package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    @GetMapping("/list")
    public Result<?> list() {
        return Result.success(seckillService.listActive());
    }

    @PostMapping("/exchange")
    public Result<?> exchange(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(seckillService.seckillExchange(userId, params.get("seckillId"), params.get("addressId")));
    }
}
