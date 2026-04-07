package com.pointmall.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.common.Constants;
import com.pointmall.entity.Message;
import com.pointmall.entity.PointRecord;
import com.pointmall.entity.User;
import com.pointmall.mapper.MessageMapper;
import com.pointmall.mapper.PointRecordMapper;
import com.pointmall.mapper.UserMapper;
import com.pointmall.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {

    private final PointRecordMapper pointRecordMapper;
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final UserService userService;

    /** 每天早上8点检查积分过期提醒 */
    @Scheduled(cron = "0 0 8 * * ?")
    public void checkPointExpiry() {
        log.info("执行积分过期检查任务");
        LocalDateTime warnDate = LocalDateTime.now().plusDays(7);
        List<PointRecord> expiring = pointRecordMapper.selectList(
                new LambdaQueryWrapper<PointRecord>()
                        .gt(PointRecord::getPoints, 0)
                        .le(PointRecord::getExpireAt, warnDate)
                        .gt(PointRecord::getExpireAt, LocalDateTime.now()));

        expiring.stream().map(PointRecord::getUserId).distinct().forEach(userId -> {
            User user = userMapper.selectById(userId);
            int warnDays = user.getLevel() >= 5 ? 60 : 7;
            Message msg = new Message();
            msg.setUserId(userId);
            msg.setTitle("积分即将过期");
            msg.setContent("您有部分积分将在" + warnDays + "天内过期，请及时使用或完成「延长有效期」任务！点击积分中心可延长30天。");
            msg.setType(1);
            msg.setIsRead(0);
            msg.setCreatedAt(LocalDateTime.now());
            messageMapper.insert(msg);
        });
    }

    /** 每月1号凌晨2点抽取幸运用户 */
    @Scheduled(cron = "0 0 2 1 * ?")
    public void luckyUserDraw() {
        log.info("执行每月幸运用户抽取");
        int luckyCount = 10;
        int luckyPoints = 1000;

        // 获取上月有积分变动的活跃用户
        LocalDateTime lastMonthStart = LocalDateTime.now().minusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<PointRecord> records = pointRecordMapper.selectList(
                new LambdaQueryWrapper<PointRecord>()
                        .ge(PointRecord::getCreatedAt, lastMonthStart)
                        .lt(PointRecord::getCreatedAt, LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)));

        List<Long> activeUserIds = records.stream()
                .map(PointRecord::getUserId)
                .distinct()
                .collect(Collectors.toList());

        if (activeUserIds.isEmpty()) {
            log.info("无活跃用户，跳过幸运用户抽取");
            return;
        }

        // 随机抽取
        Collections.shuffle(activeUserIds);
        List<Long> luckyIds = activeUserIds.subList(0, Math.min(luckyCount, activeUserIds.size()));

        for (Long userId : luckyIds) {
            User user = userMapper.selectById(userId);
            if (user == null || user.getRole() == Constants.ROLE_ADMIN) continue;
            userService.addPoints(user, luckyPoints, Constants.POINT_ADMIN, "每月幸运用户奖励");

            Message msg = new Message();
            msg.setUserId(userId);
            msg.setTitle("🎉 恭喜您成为本月幸运用户！");
            msg.setContent("您被选为本月幸运用户，获得" + luckyPoints + "积分奖励和专属商品兑换券！");
            msg.setType(4);
            msg.setIsRead(0);
            msg.setCreatedAt(LocalDateTime.now());
            messageMapper.insert(msg);
            log.info("幸运用户: userId={}, points={}", userId, luckyPoints);
        }
        log.info("幸运用户抽取完成，共{}人", luckyIds.size());
    }
}
