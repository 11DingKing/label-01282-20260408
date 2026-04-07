package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pointmall.common.BusinessException;
import com.pointmall.entity.*;
import com.pointmall.mapper.CategoryMapper;
import com.pointmall.mapper.FavoriteMapper;
import com.pointmall.mapper.ProductMapper;
import com.pointmall.mapper.SearchHistoryMapper;
import com.pointmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final SearchHistoryMapper searchHistoryMapper;
    private final UserMapper userMapper;

    public Page<Product> list(int page, int size, Long categoryId, String sort, String order) {
        return list(page, size, categoryId, sort, order, null);
    }

    public Page<Product> list(int page, int size, Long categoryId, String sort, String order, Long userId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if ("points".equals(sort)) {
            wrapper.orderBy(true, "asc".equals(order), Product::getPointsPrice);
        } else if ("sales".equals(sort)) {
            wrapper.orderByDesc(Product::getSales);
        } else {
            // LV4及以上用户新品优先展示
            if (userId != null) {
                User user = userMapper.selectById(userId);
                if (user != null && user.getLevel() >= 4) {
                    wrapper.orderByDesc(Product::getIsNew);
                }
            }
            wrapper.orderByDesc(Product::getCreatedAt);
        }
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /** 获取新品列表（LV4+优先兑换） */
    public Page<Product> getNewProducts(int page, int size) {
        return productMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .eq(Product::getIsNew, 1)
                        .orderByDesc(Product::getCreatedAt));
    }

    public Map<String, Object> detail(Long id, Long userId) {
        Product product = productMapper.selectById(id);
        if (product == null) throw new BusinessException("商品不存在");
        Map<String, Object> result = new HashMap<>();
        result.put("product", product);
        if (userId != null) {
            boolean favorited = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, id)) > 0;
            result.put("favorited", favorited);
        }
        return result;
    }

    public Page<Product> search(String keyword, int page, int size) {
        return productMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .like(Product::getName, keyword)
                        .orderByDesc(Product::getSales));
    }

    /** 搜索并保存搜索记录 */
    public Page<Product> searchWithHistory(String keyword, int page, int size, Long userId) {
        if (userId != null && keyword != null && !keyword.trim().isEmpty()) {
            // 删除旧的相同关键词记录
            searchHistoryMapper.delete(new LambdaQueryWrapper<SearchHistory>()
                    .eq(SearchHistory::getUserId, userId).eq(SearchHistory::getKeyword, keyword.trim()));
            SearchHistory history = new SearchHistory();
            history.setUserId(userId);
            history.setKeyword(keyword.trim());
            history.setCreatedAt(LocalDateTime.now());
            searchHistoryMapper.insert(history);
            // 只保留最近20条
            List<SearchHistory> all = searchHistoryMapper.selectList(
                    new LambdaQueryWrapper<SearchHistory>().eq(SearchHistory::getUserId, userId)
                            .orderByDesc(SearchHistory::getCreatedAt));
            if (all.size() > 20) {
                for (int i = 20; i < all.size(); i++) {
                    searchHistoryMapper.deleteById(all.get(i).getId());
                }
            }
        }
        return search(keyword, page, size);
    }

    /** 获取搜索历史 */
    public List<String> getSearchHistory(Long userId) {
        List<SearchHistory> list = searchHistoryMapper.selectList(
                new LambdaQueryWrapper<SearchHistory>()
                        .eq(SearchHistory::getUserId, userId)
                        .orderByDesc(SearchHistory::getCreatedAt)
                        .last("LIMIT 10"));
        return list.stream().map(SearchHistory::getKeyword).collect(java.util.stream.Collectors.toList());
    }

    /** 搜索联想 */
    public List<String> getSuggestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return java.util.Collections.emptyList();
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .like(Product::getName, keyword.trim())
                        .select(Product::getName)
                        .last("LIMIT 8"));
        return products.stream().map(Product::getName).collect(java.util.stream.Collectors.toList());
    }

    /** 清除搜索历史 */
    public void clearSearchHistory(Long userId) {
        searchHistoryMapper.delete(new LambdaQueryWrapper<SearchHistory>()
                .eq(SearchHistory::getUserId, userId));
    }

    public List<Category> getCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1).orderByAsc(Category::getSortOrder));
    }

    public void toggleFavorite(Long userId, Long productId) {
        Favorite existing = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
        } else {
            Favorite fav = new Favorite();
            fav.setUserId(userId);
            fav.setProductId(productId);
            fav.setCreatedAt(LocalDateTime.now());
            favoriteMapper.insert(fav);
        }
    }

    public Page<Product> getFavorites(Long userId, int page, int size) {
        List<Favorite> favs = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId));
        if (favs.isEmpty()) return new Page<>();
        List<Long> ids = favs.stream().map(Favorite::getProductId).collect(java.util.stream.Collectors.toList());
        return productMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Product>().in(Product::getId, ids));
    }

    // 管理员
    public void saveProduct(Product product) {
        if (product.getId() == null) {
            product.setStatus(1);
            product.setSales(0);
            product.setDeleted(0);
            product.setCreatedAt(LocalDateTime.now());
            product.setUpdatedAt(LocalDateTime.now());
            productMapper.insert(product);
            log.info("新增商品: {}", product.getName());
        } else {
            product.setUpdatedAt(LocalDateTime.now());
            productMapper.updateById(product);
            log.info("更新商品: id={}", product.getId());
        }
    }

    public void toggleStatus(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BusinessException("商品不存在");
        p.setStatus(p.getStatus() == 1 ? 0 : 1);
        productMapper.updateById(p);
        log.info("商品状态变更: id={}, status={}", id, p.getStatus());
    }

    public void deleteProduct(Long id) {
        productMapper.deleteById(id);
        log.info("删除商品: id={}", id);
    }

    public Page<Product> adminList(int page, int size, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        wrapper.orderByDesc(Product::getCreatedAt);
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public void saveCategory(Category category) {
        if (category.getId() == null) {
            category.setStatus(1);
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
    }
}
