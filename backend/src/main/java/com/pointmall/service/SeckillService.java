package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.common.BusinessException;
import com.pointmall.common.Constants;
import com.pointmall.entity.*;
import com.pointmall.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillService {

    private final SeckillConfigMapper seckillConfigMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final OrderInfoMapper orderInfoMapper;
    private final OrderItemMapper orderItemMapper;
    private final AddressMapper addressMapper;

    public List<Map<String, Object>> listActive() {
        LocalTime now = LocalTime.now();
        final String currentSlot;
        if (now.isAfter(LocalTime.of(10, 0)) && now.isBefore(LocalTime.of(16, 0))) currentSlot = "10:00";
        else if (now.isAfter(LocalTime.of(16, 0)) && now.isBefore(LocalTime.of(20, 0))) currentSlot = "16:00";
        else if (now.isAfter(LocalTime.of(20, 0))) currentSlot = "20:00";
        else currentSlot = null;

        List<SeckillConfig> configs = seckillConfigMapper.selectList(
                new LambdaQueryWrapper<SeckillConfig>().eq(SeckillConfig::getStatus, 1));

        return configs.stream().map(config -> {
            Map<String, Object> map = new HashMap<>();
            map.put("seckill", config);
            map.put("product", productMapper.selectById(config.getProductId()));
            map.put("active", config.getTimeSlot().equals(currentSlot));
            return map;
        }).collect(Collectors.toList());
    }

    @Transactional
    public OrderInfo seckillExchange(Long userId, Long seckillId, Long addressId) {
        SeckillConfig config = seckillConfigMapper.selectById(seckillId);
        if (config == null || config.getStatus() != 1) throw new BusinessException("秒杀活动不存在");
        if (config.getSoldCount() >= config.getSeckillStock()) throw new BusinessException("已抢完");

        User user = userMapper.selectById(userId);
        if (user.getPoints() < config.getSeckillPoints()) throw new BusinessException("积分不足");

        Address address = addressMapper.selectById(addressId);
        if (address == null) throw new BusinessException("请选择收货地址");

        Product product = productMapper.selectById(config.getProductId());

        config.setSoldCount(config.getSoldCount() + 1);
        seckillConfigMapper.updateById(config);

        OrderInfo order = new OrderInfo();
        order.setOrderNo("SK" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setTotalPoints(config.getSeckillPoints());
        order.setStatus(Constants.ORDER_PENDING);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        order.setDeleted(0);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderInfoMapper.insert(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getMainImage());
        item.setPointsPrice(config.getSeckillPoints());
        item.setQuantity(1);
        orderItemMapper.insert(item);

        userService.addPoints(user, -config.getSeckillPoints(), Constants.POINT_EXCHANGE, "秒杀兑换: " + product.getName());
        log.info("秒杀兑换: userId={}, productId={}", userId, product.getId());
        return order;
    }
}
