package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.common.BusinessException;
import com.pointmall.entity.Cart;
import com.pointmall.entity.Product;
import com.pointmall.mapper.CartMapper;
import com.pointmall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public List<Map<String, Object>> list(Long userId) {
        List<Cart> carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        if (carts.isEmpty()) return Collections.emptyList();

        List<Long> productIds = carts.stream().map(Cart::getProductId).collect(Collectors.toList());
        List<Product> products = productMapper.selectBatchIds(productIds);
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));

        return carts.stream().map(cart -> {
            Map<String, Object> item = new HashMap<>();
            item.put("cart", cart);
            item.put("product", productMap.get(cart.getProductId()));
            return item;
        }).collect(Collectors.toList());
    }

    public void add(Long userId, Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        Cart existing = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId).eq(Cart::getProductId, productId));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartMapper.updateById(existing);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setChecked(1);
            cartMapper.insert(cart);
        }
    }

    public void update(Long userId, Long cartId, Integer quantity, Integer checked) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车项不存在");
        }
        if (quantity != null) cart.setQuantity(quantity);
        if (checked != null) cart.setChecked(checked);
        cartMapper.updateById(cart);
    }

    public void delete(Long userId, List<Long> cartIds) {
        cartMapper.delete(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId).in(Cart::getId, cartIds));
    }

    public void checkAll(Long userId, boolean checked) {
        List<Cart> carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        carts.forEach(c -> {
            c.setChecked(checked ? 1 : 0);
            cartMapper.updateById(c);
        });
    }
}
