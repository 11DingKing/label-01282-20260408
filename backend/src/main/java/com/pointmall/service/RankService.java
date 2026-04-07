package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.entity.OrderInfo;
import com.pointmall.entity.PointRecord;
import com.pointmall.entity.User;
import com.pointmall.mapper.OrderInfoMapper;
import com.pointmall.mapper.PointRecordMapper;
import com.pointmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RankService {

    private final UserMapper userMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final PointRecordMapper pointRecordMapper;

    /**
     * 积分富豪榜 —— 按当月获得积分排名（按月运营）
     */
    public List<Map<String, Object>> pointsRank() {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // 查询本月所有正向积分记录，按用户汇总
        List<PointRecord> monthRecords = pointRecordMapper.selectList(
                new LambdaQueryWrapper<PointRecord>()
                        .gt(PointRecord::getPoints, 0)
                        .ge(PointRecord::getCreatedAt, monthStart));

        Map<Long, Integer> userMonthlyPoints = new HashMap<>();
        for (PointRecord r : monthRecords) {
            userMonthlyPoints.merge(r.getUserId(), r.getPoints(), Integer::sum);
        }

        // 按月度积分降序排列，取前10
        List<Map.Entry<Long, Integer>> sorted = userMonthlyPoints.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : sorted) {
            User u = userMapper.selectById(entry.getKey());
            if (u == null || u.getRole() != 0) continue;
            Map<String, Object> map = new HashMap<>();
            map.put("nickname", u.getNickname());
            map.put("avatar", u.getAvatar());
            map.put("monthlyPoints", entry.getValue());
            map.put("totalPoints", u.getTotalPoints());
            map.put("level", u.getLevel());
            result.add(map);
        }
        return result;
    }

    /**
     * 兑换达人榜 —— 按当月兑换次数排名（按月运营）
     */
    public List<Map<String, Object>> exchangeRank() {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // 查询本月所有非取消订单
        List<OrderInfo> monthOrders = orderInfoMapper.selectList(
                new LambdaQueryWrapper<OrderInfo>()
                        .ne(OrderInfo::getStatus, 3) // 排除已取消
                        .ge(OrderInfo::getCreatedAt, monthStart));

        Map<Long, Long> userOrderCount = monthOrders.stream()
                .collect(Collectors.groupingBy(OrderInfo::getUserId, Collectors.counting()));

        List<Map.Entry<Long, Long>> sorted = userOrderCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : sorted) {
            User u = userMapper.selectById(entry.getKey());
            if (u == null || u.getRole() != 0) continue;
            Map<String, Object> map = new HashMap<>();
            map.put("nickname", u.getNickname());
            map.put("avatar", u.getAvatar());
            map.put("exchangeCount", entry.getValue());
            map.put("level", u.getLevel());
            result.add(map);
        }
        return result;
    }
}
