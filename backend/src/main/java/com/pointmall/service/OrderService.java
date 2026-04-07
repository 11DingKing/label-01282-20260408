package com.pointmall.service;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pointmall.common.BusinessException;
import com.pointmall.common.Constants;
import com.pointmall.entity.*;
import com.pointmall.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderInfoMapper orderInfoMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final AddressMapper addressMapper;
    private final AfterSaleMapper afterSaleMapper;
    private final MessageMapper messageMapper;
    private final LogisticsNodeMapper logisticsNodeMapper;

    @Transactional
    public OrderInfo createFromCart(Long userId, Long addressId, String remark) {
        User user = userMapper.selectById(userId);
        List<Cart> checkedCarts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId).eq(Cart::getChecked, 1));
        if (checkedCarts.isEmpty()) throw new BusinessException("请选择要兑换的商品");

        Address address = addressMapper.selectById(addressId);
        if (address == null) throw new BusinessException("请选择收货地址");

        int totalPoints = 0;
        List<OrderItem> items = new ArrayList<>();
        for (Cart cart : checkedCarts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品[" + (product != null ? product.getName() : "") + "]已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new BusinessException("商品[" + product.getName() + "]库存不足");
            }
            int itemPoints = product.getPointsPrice() * cart.getQuantity();
            // 等级折扣
            if (user.getLevel() >= 2) {
                itemPoints = (int) (itemPoints * 0.95);
            }
            totalPoints += itemPoints;

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPointsPrice(product.getPointsPrice());
            item.setQuantity(cart.getQuantity());
            items.add(item);
        }

        if (user.getPoints() < totalPoints) {
            throw new BusinessException("积分不足，还差" + (totalPoints - user.getPoints()) + "积分");
        }

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalPoints(totalPoints);
        order.setStatus(Constants.ORDER_PENDING);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        order.setRemark(remark);
        order.setDeleted(0);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderInfoMapper.insert(order);

        // 保存订单项 & 扣减库存
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);

            Product product = productMapper.selectById(checkedCarts.get(i).getProductId());
            product.setStock(product.getStock() - checkedCarts.get(i).getQuantity());
            product.setSales(product.getSales() + checkedCarts.get(i).getQuantity());
            productMapper.updateById(product);
        }

        // 扣除积分
        userService.addPoints(user, -totalPoints, Constants.POINT_EXCHANGE, "兑换商品: " + order.getOrderNo());

        // 清除购物车
        cartMapper.delete(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId).eq(Cart::getChecked, 1));

        log.info("创建订单: orderNo={}, userId={}, points={}", order.getOrderNo(), userId, totalPoints);
        return order;
    }

    @Transactional
    public OrderInfo createDirect(Long userId, Long productId, Integer quantity, Long addressId, String remark) {
        User user = userMapper.selectById(userId);
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) throw new BusinessException("商品已下架");
        if (product.getStock() < quantity) throw new BusinessException("库存不足");

        Address address = addressMapper.selectById(addressId);
        if (address == null) throw new BusinessException("请选择收货地址");

        int totalPoints = product.getPointsPrice() * quantity;
        if (user.getLevel() >= 2) totalPoints = (int) (totalPoints * 0.95);
        if (user.getPoints() < totalPoints) throw new BusinessException("积分不足");

        OrderInfo order = new OrderInfo();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalPoints(totalPoints);
        order.setStatus(Constants.ORDER_PENDING);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        order.setRemark(remark);
        order.setDeleted(0);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderInfoMapper.insert(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getMainImage());
        item.setPointsPrice(product.getPointsPrice());
        item.setQuantity(quantity);
        orderItemMapper.insert(item);

        product.setStock(product.getStock() - quantity);
        product.setSales(product.getSales() + quantity);
        productMapper.updateById(product);

        userService.addPoints(user, -totalPoints, Constants.POINT_EXCHANGE, "兑换商品: " + order.getOrderNo());
        log.info("直接兑换订单: orderNo={}", order.getOrderNo());
        return order;
    }

    public Page<Map<String, Object>> listOrders(Long userId, Integer status, int page, int size) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) wrapper.eq(OrderInfo::getUserId, userId);
        if (status != null) wrapper.eq(OrderInfo::getStatus, status);
        wrapper.orderByDesc(OrderInfo::getCreatedAt);
        Page<OrderInfo> orderPage = orderInfoMapper.selectPage(new Page<>(page, size), wrapper);

        List<Map<String, Object>> records = orderPage.getRecords().stream().map(order -> {
            Map<String, Object> map = new HashMap<>();
            map.put("order", order);
            map.put("items", orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
            return map;
        }).collect(Collectors.toList());

        Page<Map<String, Object>> result = new Page<>(page, size, orderPage.getTotal());
        result.setRecords(records);
        return result;
    }

    public Map<String, Object> getDetail(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");
        if (userId != null && !order.getUserId().equals(userId)) throw new BusinessException("无权查看");
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)));
        // 物流轨迹
        if (order.getLogisticsNo() != null && !order.getLogisticsNo().isEmpty()) {
            result.put("logistics", getLogisticsNodes(orderId));
        }
        return result;
    }

    @Transactional
    public void cancel(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new BusinessException("订单不存在");
        if (order.getStatus() != Constants.ORDER_PENDING) throw new BusinessException("只能取消待发货订单");
        order.setStatus(Constants.ORDER_CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderInfoMapper.updateById(order);

        // 返还积分
        User user = userMapper.selectById(userId);
        userService.addPoints(user, order.getTotalPoints(), Constants.POINT_REFUND, "取消订单退还: " + order.getOrderNo());

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        items.forEach(item -> {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null) {
                p.setStock(p.getStock() + item.getQuantity());
                p.setSales(p.getSales() - item.getQuantity());
                productMapper.updateById(p);
            }
        });
        log.info("取消订单: orderNo={}", order.getOrderNo());
    }

    public void confirm(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new BusinessException("订单不存在");
        if (order.getStatus() != Constants.ORDER_SHIPPED) throw new BusinessException("订单未发货");
        order.setStatus(Constants.ORDER_COMPLETED);
        order.setUpdatedAt(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        log.info("确认收货: orderNo={}", order.getOrderNo());
    }

    // 管理员发货
    public void ship(Long orderId, String logisticsCompany, String logisticsNo) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");
        order.setStatus(Constants.ORDER_SHIPPED);
        order.setLogisticsCompany(logisticsCompany);
        order.setLogisticsNo(logisticsNo);
        order.setUpdatedAt(LocalDateTime.now());
        orderInfoMapper.updateById(order);

        // 生成模拟物流节点
        generateLogisticsNodes(orderId, logisticsCompany, order.getReceiverAddress());

        Message msg = new Message();
        msg.setUserId(order.getUserId());
        msg.setTitle("订单已发货");
        msg.setContent("您的订单" + order.getOrderNo() + "已发货，物流公司：" + logisticsCompany + "，运单号：" + logisticsNo);
        msg.setType(2);
        msg.setIsRead(0);
        msg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(msg);
        log.info("订单发货: orderNo={}", order.getOrderNo());
    }

    /** 获取物流轨迹 */
    public List<LogisticsNode> getLogisticsNodes(Long orderId) {
        return logisticsNodeMapper.selectList(
                new LambdaQueryWrapper<LogisticsNode>()
                        .eq(LogisticsNode::getOrderId, orderId)
                        .orderByDesc(LogisticsNode::getNodeTime));
    }

    /** 生成模拟物流轨迹节点 */
    private void generateLogisticsNodes(Long orderId, String company, String address) {
        LocalDateTime now = LocalDateTime.now();
        String city = address != null && address.length() > 3 ? address.substring(0, Math.min(6, address.length())) : "本地";
        String[][] nodes = {
                {"-0", "【" + company + "】您的包裹已由" + city + "仓库发出"},
                {"-2", "【" + company + "】包裹已到达" + city + "转运中心"},
                {"-5", "【" + company + "】包裹已从转运中心发出，正在运往目的地"},
                {"-24", "【" + company + "】包裹已到达目的地城市分拨中心"},
                {"-26", "【" + company + "】包裹正在派送中，请保持电话畅通"},
        };
        for (String[] node : nodes) {
            LogisticsNode ln = new LogisticsNode();
            ln.setOrderId(orderId);
            ln.setContent(node[1]);
            ln.setNodeTime(now.plusHours(Long.parseLong(node[0])));
            logisticsNodeMapper.insert(ln);
        }
    }

    // 售后
    @Transactional
    public void applyAfterSale(Long userId, Long orderId, Integer type, String reason) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new BusinessException("订单不存在");
        AfterSale afterSale = new AfterSale();
        afterSale.setOrderId(orderId);
        afterSale.setUserId(userId);
        afterSale.setType(type);
        afterSale.setReason(reason);
        afterSale.setRefundPoints(order.getTotalPoints());
        afterSale.setCreatedAt(LocalDateTime.now());
        afterSale.setUpdatedAt(LocalDateTime.now());

        // LV4及以上用户售后免审核，自动通过
        User user = userMapper.selectById(userId);
        if (user.getLevel() >= 4) {
            afterSale.setStatus(1); // 直接通过
            afterSaleMapper.insert(afterSale);
            // 返还积分
            userService.addPoints(user, afterSale.getRefundPoints(), Constants.POINT_REFUND, "售后退还积分(等级免审)");
            order.setStatus(Constants.ORDER_CANCELLED);
            orderInfoMapper.updateById(order);
            log.info("LV{}用户售后免审核自动通过: orderId={}", user.getLevel(), orderId);
        } else {
            afterSale.setStatus(0); // 待审核
            afterSaleMapper.insert(afterSale);
            order.setStatus(Constants.ORDER_AFTER_SALE);
            orderInfoMapper.updateById(order);
            log.info("申请售后: orderId={}", orderId);
        }
    }

    @Transactional
    public void handleAfterSale(Long afterSaleId, Integer status) {
        AfterSale afterSale = afterSaleMapper.selectById(afterSaleId);
        if (afterSale == null) throw new BusinessException("售后记录不存在");
        afterSale.setStatus(status);
        afterSale.setUpdatedAt(LocalDateTime.now());
        afterSaleMapper.updateById(afterSale);

        if (status == 1) {
            // 通过，返还积分
            User user = userMapper.selectById(afterSale.getUserId());
            userService.addPoints(user, afterSale.getRefundPoints(), Constants.POINT_REFUND, "售后退还积分");
            OrderInfo order = orderInfoMapper.selectById(afterSale.getOrderId());
            order.setStatus(Constants.ORDER_CANCELLED);
            orderInfoMapper.updateById(order);
        }
        log.info("处理售后: id={}, status={}", afterSaleId, status);
    }

    public Page<AfterSale> listAfterSales(int page, int size) {
        return afterSaleMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<AfterSale>().orderByDesc(AfterSale::getCreatedAt));
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + RandomUtil.randomNumbers(6);
    }
}
