package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.entity.Comment;
import com.pointmall.service.CommentService;
import com.pointmall.service.OrderService;
import com.pointmall.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CommentService commentService;
    private final TaskService taskService;

    @PostMapping("/create")
    public Result<?> create(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long addressId = Long.valueOf(params.get("addressId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : null;

        Object result;
        if (params.containsKey("productId")) {
            Long productId = Long.valueOf(params.get("productId").toString());
            Integer quantity = params.get("quantity") != null ? Integer.valueOf(params.get("quantity").toString()) : 1;
            result = orderService.createDirect(userId, productId, quantity, addressId, remark);
        } else {
            result = orderService.createFromCart(userId, addressId, remark);
        }
        // 兑换行为驱动任务进度
        taskService.updateProgress(userId, "exchange");
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request,
                          @RequestParam(required = false) Integer status,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.listOrders(userId, status, page, size));
    }

    @GetMapping("/{id}")
    public Result<?> detail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.getDetail(id, userId));
    }

    @PutMapping("/cancel/{id}")
    public Result<?> cancel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancel(id, userId);
        return Result.success();
    }

    @PutMapping("/confirm/{id}")
    public Result<?> confirm(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.confirm(id, userId);
        return Result.success();
    }

    @PostMapping("/after-sale")
    public Result<?> afterSale(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = Long.valueOf(params.get("orderId").toString());
        Integer type = Integer.valueOf(params.get("type").toString());
        String reason = params.get("reason").toString();
        orderService.applyAfterSale(userId, orderId, type, reason);
        return Result.success();
    }

    @PostMapping("/comment")
    public Result<?> comment(HttpServletRequest request, @RequestBody Comment comment) {
        Long userId = (Long) request.getAttribute("userId");
        commentService.add(userId, comment);
        return Result.success();
    }
}
