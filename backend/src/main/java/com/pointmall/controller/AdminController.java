package com.pointmall.controller;

import com.pointmall.common.BusinessException;
import com.pointmall.common.Result;
import com.pointmall.entity.*;
import com.pointmall.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    private final GameService gameService;
    private final TaskService taskService;
    private final ShareOrderService shareOrderService;
    private final StatService statService;
    private final SeckillService seckillService;

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) throw new BusinessException(403, "无管理员权限");
    }

    // 数据统计
    @GetMapping("/dashboard")
    public Result<?> dashboard(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(statService.dashboard());
    }

    // 用户管理
    @GetMapping("/users")
    public Result<?> users(HttpServletRequest request,
                           @RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String keyword) {
        checkAdmin(request);
        return Result.success(userService.listUsers(page, size, keyword));
    }

    @PostMapping("/user/points")
    public Result<?> adjustPoints(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        checkAdmin(request);
        Long userId = Long.valueOf(params.get("userId").toString());
        int points = Integer.parseInt(params.get("points").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        userService.adjustPoints(userId, points, remark);
        return Result.success();
    }

    @PostMapping("/user/resetPassword")
    public Result<?> resetPassword(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        checkAdmin(request);
        userService.resetPassword(params.get("userId"));
        return Result.success();
    }

    // 商品管理
    @GetMapping("/products")
    public Result<?> products(HttpServletRequest request,
                              @RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(required = false) String keyword) {
        checkAdmin(request);
        return Result.success(productService.adminList(page, size, keyword));
    }

    @PostMapping("/product/save")
    public Result<?> saveProduct(HttpServletRequest request, @RequestBody Product product) {
        checkAdmin(request);
        productService.saveProduct(product);
        return Result.success();
    }

    @PutMapping("/product/status/{id}")
    public Result<?> toggleProductStatus(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        productService.toggleStatus(id);
        return Result.success();
    }

    @DeleteMapping("/product/{id}")
    public Result<?> deleteProduct(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        productService.deleteProduct(id);
        return Result.success();
    }

    @PostMapping("/category/save")
    public Result<?> saveCategory(HttpServletRequest request, @RequestBody Category category) {
        checkAdmin(request);
        productService.saveCategory(category);
        return Result.success();
    }

    // 订单管理
    @GetMapping("/orders")
    public Result<?> orders(HttpServletRequest request,
                            @RequestParam(required = false) Integer status,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        return Result.success(orderService.listOrders(null, status, page, size));
    }

    @PostMapping("/order/ship")
    public Result<?> ship(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        checkAdmin(request);
        Long orderId = Long.valueOf(params.get("orderId").toString());
        String company = params.get("logisticsCompany").toString();
        String no = params.get("logisticsNo").toString();
        orderService.ship(orderId, company, no);
        return Result.success();
    }

    // 售后管理
    @GetMapping("/afterSales")
    public Result<?> afterSales(HttpServletRequest request,
                                @RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        return Result.success(orderService.listAfterSales(page, size));
    }

    @PostMapping("/afterSale/handle")
    public Result<?> handleAfterSale(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        checkAdmin(request);
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        orderService.handleAfterSale(id, status);
        return Result.success();
    }

    // 游戏管理
    @GetMapping("/game/prizes")
    public Result<?> prizes(HttpServletRequest request, @RequestParam(required = false) Integer gameType) {
        checkAdmin(request);
        return Result.success(gameService.listPrizes(gameType));
    }

    @PostMapping("/game/prize/save")
    public Result<?> savePrize(HttpServletRequest request, @RequestBody GamePrize prize) {
        checkAdmin(request);
        gameService.savePrize(prize);
        return Result.success();
    }

    // 任务管理
    @GetMapping("/tasks")
    public Result<?> tasks(HttpServletRequest request,
                           @RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "20") int size) {
        checkAdmin(request);
        return Result.success(taskService.listTasks(page, size));
    }

    @PostMapping("/task/save")
    public Result<?> saveTask(HttpServletRequest request, @RequestBody Task task) {
        checkAdmin(request);
        taskService.saveTask(task);
        return Result.success();
    }

    // 晒单审核
    @GetMapping("/shares")
    public Result<?> shares(HttpServletRequest request,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) Integer status) {
        checkAdmin(request);
        return Result.success(shareOrderService.adminList(page, size, status));
    }

    @PostMapping("/share/audit")
    public Result<?> auditShare(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        checkAdmin(request);
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        shareOrderService.audit(id, status);
        return Result.success();
    }

    // 积分规则配置
    @GetMapping("/point/configs")
    public Result<?> pointConfigs(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(statService.getPointConfigs());
    }

    @PostMapping("/point/config/update")
    public Result<?> updatePointConfig(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        checkAdmin(request);
        Long id = Long.valueOf(params.get("id").toString());
        Integer value = Integer.valueOf(params.get("configValue").toString());
        statService.updatePointConfig(id, value);
        return Result.success();
    }

    // 每月幸运用户抽选（管理员手动触发）
    @PostMapping("/lucky/draw")
    public Result<?> monthlyLuckyDraw(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(userService.monthlyLuckyDraw());
    }

    // 积分过期预警检查（管理员手动触发）
    @PostMapping("/expiry/check")
    public Result<?> checkExpiryWarnings(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(userService.checkExpiryWarnings());
    }
}
