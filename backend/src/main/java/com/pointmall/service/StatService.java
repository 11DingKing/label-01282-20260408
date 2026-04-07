package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.entity.*;
import com.pointmall.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatService {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final PointRecordMapper pointRecordMapper;
    private final PointConfigMapper pointConfigMapper;

    public Map<String, Object> dashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 0)));
        result.put("productCount", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
        result.put("orderCount", orderInfoMapper.selectCount(null));
        result.put("pendingOrders", orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>().eq(OrderInfo::getStatus, 0)));

        // 商品兑换排行
        List<Product> topProducts = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1).orderByDesc(Product::getSales).last("LIMIT 10"));
        result.put("topProducts", topProducts);

        // 用户积分排行
        List<User> topUsers = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, 0).orderByDesc(User::getTotalPoints).last("LIMIT 10"));
        topUsers.forEach(u -> u.setPassword(null));
        result.put("topUsers", topUsers);

        // 积分发放/消耗统计(近7天)
        result.put("pointStats", getPointStats());

        // 活跃用户统计(近7天)
        result.put("activeStats", getActiveUserStats());

        return result;
    }

    /** 近7天积分发放/消耗统计 */
    private List<Map<String, Object>> getPointStats() {
        List<Map<String, Object>> stats = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            List<PointRecord> dayRecords = pointRecordMapper.selectList(
                    new LambdaQueryWrapper<PointRecord>()
                            .ge(PointRecord::getCreatedAt, start)
                            .le(PointRecord::getCreatedAt, end));

            int earned = dayRecords.stream().filter(r -> r.getPoints() > 0).mapToInt(PointRecord::getPoints).sum();
            int spent = dayRecords.stream().filter(r -> r.getPoints() < 0).mapToInt(r -> Math.abs(r.getPoints())).sum();

            Map<String, Object> dayStat = new HashMap<>();
            dayStat.put("date", date.toString());
            dayStat.put("earned", earned);
            dayStat.put("spent", spent);
            stats.add(dayStat);
        }
        return stats;
    }

    /** 近7天活跃用户统计 */
    private List<Map<String, Object>> getActiveUserStats() {
        List<Map<String, Object>> stats = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            long activeCount = pointRecordMapper.selectList(
                    new LambdaQueryWrapper<PointRecord>()
                            .ge(PointRecord::getCreatedAt, start)
                            .le(PointRecord::getCreatedAt, end))
                    .stream().map(PointRecord::getUserId).distinct().count();

            Map<String, Object> dayStat = new HashMap<>();
            dayStat.put("date", date.toString());
            dayStat.put("activeUsers", activeCount);
            stats.add(dayStat);
        }
        return stats;
    }

    /** 获取积分规则配置 */
    public List<PointConfig> getPointConfigs() {
        return pointConfigMapper.selectList(null);
    }

    /** 更新积分规则配置 */
    public void updatePointConfig(Long id, Integer value) {
        PointConfig config = pointConfigMapper.selectById(id);
        if (config != null) {
            config.setConfigValue(value);
            pointConfigMapper.updateById(config);
        }
    }
}
