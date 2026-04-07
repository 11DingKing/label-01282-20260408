package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(cartService.list(userId));
    }

    @PostMapping("/add")
    public Result<?> add(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = params.get("quantity") != null ? Integer.valueOf(params.get("quantity").toString()) : 1;
        cartService.add(userId, productId, quantity);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long cartId = Long.valueOf(params.get("cartId").toString());
        Integer quantity = params.get("quantity") != null ? Integer.valueOf(params.get("quantity").toString()) : null;
        Integer checked = params.get("checked") != null ? Integer.valueOf(params.get("checked").toString()) : null;
        cartService.update(userId, cartId, quantity, checked);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(HttpServletRequest request, @RequestBody Map<String, List<Long>> params) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.delete(userId, params.get("cartIds"));
        return Result.success();
    }

    @PutMapping("/checkAll")
    public Result<?> checkAll(HttpServletRequest request, @RequestParam boolean checked) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.checkAll(userId, checked);
        return Result.success();
    }
}
