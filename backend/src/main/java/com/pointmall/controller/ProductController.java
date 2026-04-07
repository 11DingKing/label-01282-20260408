package com.pointmall.controller;

import com.pointmall.common.Result;
import com.pointmall.service.CommentService;
import com.pointmall.service.ProductService;
import com.pointmall.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CommentService commentService;
    private final TaskService taskService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "20") int size,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) String sort,
                          @RequestParam(required = false) String order,
                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(productService.list(page, size, categoryId, sort, order, userId));
    }

    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 更新浏览任务
        if (userId != null) {
            taskService.updateProgress(userId, "browse");
        }
        return Result.success(productService.detail(id, userId));
    }

    @GetMapping("/search")
    public Result<?> search(@RequestParam String keyword,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "20") int size,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(productService.searchWithHistory(keyword, page, size, userId));
    }

    @GetMapping("/search/history")
    public Result<?> searchHistory(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(productService.getSearchHistory(userId));
    }

    @DeleteMapping("/search/history")
    public Result<?> clearSearchHistory(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        productService.clearSearchHistory(userId);
        return Result.success();
    }

    @GetMapping("/search/suggest")
    public Result<?> searchSuggest(@RequestParam String keyword) {
        return Result.success(productService.getSuggestions(keyword));
    }

    @GetMapping("/category")
    public Result<?> categories() {
        return Result.success(productService.getCategories());
    }

    @PostMapping("/favorite")
    public Result<?> toggleFavorite(HttpServletRequest request, @RequestParam Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        productService.toggleFavorite(userId, productId);
        return Result.success();
    }

    @GetMapping("/favorites")
    public Result<?> favorites(HttpServletRequest request,
                               @RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(productService.getFavorites(userId, page, size));
    }

    @GetMapping("/comments/{productId}")
    public Result<?> comments(@PathVariable Long productId,
                              @RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int size) {
        return Result.success(commentService.listByProduct(productId, page, size));
    }
}
