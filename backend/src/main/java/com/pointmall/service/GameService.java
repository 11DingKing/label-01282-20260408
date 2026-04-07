package com.pointmall.service;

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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {

    private final GamePrizeMapper gamePrizeMapper;
    private final GameRecordMapper gameRecordMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final UserCouponMapper userCouponMapper;
    private final MessageMapper messageMapper;

    /** 分享获得额外次数的存储: userId -> 今日已获得的分享次数 */
    private final java.util.concurrent.ConcurrentHashMap<String, Integer> shareExtraMap = new java.util.concurrent.ConcurrentHashMap<>();

    /** LV6 每月免费无限制抽奖: userId -> "yyyy-MM" -> 是否已使用 */
    private final java.util.concurrent.ConcurrentHashMap<String, Boolean> lv6MonthlyUsedMap = new java.util.concurrent.ConcurrentHashMap<>();

    public Map<String, Object> getWheelInfo(Long userId) {
        List<GamePrize> prizes = gamePrizeMapper.selectList(
                new LambdaQueryWrapper<GamePrize>()
                        .eq(GamePrize::getGameType, Constants.GAME_WHEEL)
                        .eq(GamePrize::getStatus, 1)
                        .orderByAsc(GamePrize::getSortOrder));

        int todayCount = getTodayGameCount(userId, Constants.GAME_WHEEL);
        User user = userMapper.selectById(userId);
        int maxTimes = getMaxWheelTimes(user);

        Map<String, Object> result = new HashMap<>();
        result.put("prizes", prizes);
        result.put("todayCount", todayCount);
        result.put("maxTimes", maxTimes);
        result.put("freeTimes", Constants.WHEEL_FREE_TIMES);
        // 分享额外次数信息
        String shareKey = userId + ":" + LocalDate.now();
        result.put("shareExtraUsed", shareExtraMap.getOrDefault(shareKey, 0));
        result.put("shareExtraMax", 2);
        // LV6月度免费抽奖
        result.put("monthlyFreeAvailable", isMonthlyFreeAvailable(userId));
        return result;
    }

    @Transactional
    public Map<String, Object> playWheel(Long userId) {
        User user = userMapper.selectById(userId);
        int todayCount = getTodayGameCount(userId, Constants.GAME_WHEEL);
        int maxTimes = getMaxWheelTimes(user);

        if (todayCount >= maxTimes) {
            throw new BusinessException("今日抽奖次数已用完");
        }

        List<GamePrize> prizes = gamePrizeMapper.selectList(
                new LambdaQueryWrapper<GamePrize>()
                        .eq(GamePrize::getGameType, Constants.GAME_WHEEL)
                        .eq(GamePrize::getStatus, 1)
                        .orderByAsc(GamePrize::getSortOrder));

        // LV6 保底不出"谢谢参与"
        if (user.getLevel() >= 6) {
            prizes.removeIf(p -> p.getName().contains("谢谢参与"));
        }

        GamePrize prize = drawPrize(prizes);

        // 记录
        GameRecord record = new GameRecord();
        record.setUserId(userId);
        record.setGameType(Constants.GAME_WHEEL);
        record.setPrizeName(prize.getName());
        record.setPrizePoints(prize.getPoints());
        record.setCreatedAt(LocalDateTime.now());
        gameRecordMapper.insert(record);

        // 发放奖励
        if (prize.getPoints() > 0) {
            int points = prize.getPoints();
            // 积分翻倍日（周六）
            if (LocalDate.now().getDayOfWeek().getValue() == 6) points *= 2;
            userService.addPoints(user, points, Constants.POINT_GAME, "大转盘抽奖: " + prize.getName());
        }

        // 积分翻倍卡：下一次签到/任务积分翻倍，发放为优惠券
        if (prize.getName().contains("翻倍卡")) {
            UserCoupon coupon = new UserCoupon();
            coupon.setUserId(userId);
            coupon.setName("积分翻倍卡");
            coupon.setType(3); // type=3 翻倍卡
            coupon.setValue(2); // 2倍
            coupon.setStatus(0);
            coupon.setExpireAt(LocalDateTime.now().plusDays(7));
            coupon.setCreatedAt(LocalDateTime.now());
            userCouponMapper.insert(coupon);

            Message msg = new Message();
            msg.setUserId(userId);
            msg.setTitle("获得积分翻倍卡");
            msg.setContent("恭喜获得积分翻倍卡！下次签到或完成任务时积分自动翻倍，有效期7天");
            msg.setType(4);
            msg.setIsRead(0);
            msg.setCreatedAt(LocalDateTime.now());
            messageMapper.insert(msg);
        }

        // 如果是优惠券类奖品（非翻倍卡）
        if (prize.getName().contains("券") && !prize.getName().contains("翻倍")) {
            UserCoupon coupon = new UserCoupon();
            coupon.setUserId(userId);
            coupon.setName(prize.getName());
            coupon.setType(1);
            coupon.setValue(prize.getPoints() > 0 ? prize.getPoints() : 100);
            coupon.setStatus(0);
            coupon.setExpireAt(LocalDateTime.now().plusDays(30));
            coupon.setCreatedAt(LocalDateTime.now());
            userCouponMapper.insert(coupon);
        }

        log.info("大转盘抽奖: userId={}, prize={}", userId, prize.getName());

        Map<String, Object> result = new HashMap<>();
        result.put("prize", prize);
        result.put("remainTimes", maxTimes - todayCount - 1);
        return result;
    }

    @Transactional
    public Map<String, Object> playScratch(Long userId) {
        User user = userMapper.selectById(userId);
        if (user.getPoints() < Constants.SCRATCH_COST) {
            throw new BusinessException("积分不足，刮刮乐需要" + Constants.SCRATCH_COST + "积分");
        }

        // 扣除积分
        userService.addPoints(user, -Constants.SCRATCH_COST, Constants.POINT_GAME, "刮刮乐消耗");

        List<GamePrize> prizes = gamePrizeMapper.selectList(
                new LambdaQueryWrapper<GamePrize>()
                        .eq(GamePrize::getGameType, Constants.GAME_SCRATCH)
                        .eq(GamePrize::getStatus, 1));

        GamePrize prize = drawPrize(prizes);

        GameRecord record = new GameRecord();
        record.setUserId(userId);
        record.setGameType(Constants.GAME_SCRATCH);
        record.setPrizeName(prize.getName());
        record.setPrizePoints(prize.getPoints());
        record.setCreatedAt(LocalDateTime.now());
        gameRecordMapper.insert(record);

        if (prize.getPoints() > 0) {
            userService.addPoints(user, prize.getPoints(), Constants.POINT_GAME, "刮刮乐中奖: " + prize.getName());
        }

        log.info("刮刮乐: userId={}, prize={}", userId, prize.getName());

        Map<String, Object> result = new HashMap<>();
        result.put("prize", prize);
        return result;
    }

    public Page<GameRecord> getRecords(Long userId, int page, int size) {
        return gameRecordMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<GameRecord>()
                        .eq(GameRecord::getUserId, userId)
                        .orderByDesc(GameRecord::getCreatedAt));
    }

    /** 计算用户每日最大转盘次数（含分享额外次数） */
    private int getMaxWheelTimes(User user) {
        int maxTimes = Constants.WHEEL_MAX_TIMES;
        if (user.getLevel() >= 3) maxTimes += 1;  // LV3+ 额外1次
        // 分享好友额外+2次
        String key = user.getId() + ":" + LocalDate.now();
        int shareExtra = shareExtraMap.getOrDefault(key, 0);
        maxTimes += shareExtra;
        return maxTimes;
    }

    /** 分享好友获得额外抽奖次数（每日最多+2次） */
    public Map<String, Object> shareForExtraTimes(Long userId) {
        String key = userId + ":" + LocalDate.now();
        int current = shareExtraMap.getOrDefault(key, 0);
        if (current >= 2) {
            throw new BusinessException("今日分享次数已达上限（最多+2次）");
        }
        shareExtraMap.put(key, current + 1);
        User user = userMapper.selectById(userId);
        int newMax = getMaxWheelTimes(user);
        int todayCount = getTodayGameCount(userId, Constants.GAME_WHEEL);
        Map<String, Object> result = new HashMap<>();
        result.put("extraTimes", current + 1);
        result.put("maxExtraTimes", 2);
        result.put("remainTimes", newMax - todayCount);
        result.put("message", "分享成功，获得额外1次抽奖机会");
        return result;
    }

    /** LV6 每月1次无限制免费大转盘抽奖（不受每日次数限制） */
    @Transactional
    public Map<String, Object> playWheelMonthlyFree(Long userId) {
        User user = userMapper.selectById(userId);
        if (user.getLevel() < 6) {
            throw new BusinessException("仅LV6至尊会员可使用月度免费抽奖");
        }
        String monthKey = userId + ":" + LocalDate.now().getYear() + "-" + String.format("%02d", LocalDate.now().getMonthValue());
        if (lv6MonthlyUsedMap.getOrDefault(monthKey, false)) {
            throw new BusinessException("本月免费抽奖次数已使用");
        }

        List<GamePrize> prizes = gamePrizeMapper.selectList(
                new LambdaQueryWrapper<GamePrize>()
                        .eq(GamePrize::getGameType, Constants.GAME_WHEEL)
                        .eq(GamePrize::getStatus, 1)
                        .orderByAsc(GamePrize::getSortOrder));
        // LV6 保底不出"谢谢参与"
        prizes.removeIf(p -> p.getName().contains("谢谢参与"));
        GamePrize prize = drawPrize(prizes);

        GameRecord record = new GameRecord();
        record.setUserId(userId);
        record.setGameType(Constants.GAME_WHEEL);
        record.setPrizeName("[月度免费] " + prize.getName());
        record.setPrizePoints(prize.getPoints());
        record.setCreatedAt(LocalDateTime.now());
        gameRecordMapper.insert(record);

        if (prize.getPoints() > 0) {
            int points = prize.getPoints();
            if (LocalDate.now().getDayOfWeek().getValue() == 6) points *= 2;
            userService.addPoints(user, points, Constants.POINT_GAME, "LV6月度免费抽奖: " + prize.getName());
        }

        lv6MonthlyUsedMap.put(monthKey, true);
        log.info("LV6月度免费抽奖: userId={}, prize={}", userId, prize.getName());

        Map<String, Object> result = new HashMap<>();
        result.put("prize", prize);
        result.put("monthlyFreeUsed", true);
        return result;
    }

    /** 检查LV6月度免费抽奖是否可用 */
    public boolean isMonthlyFreeAvailable(Long userId) {
        User user = userMapper.selectById(userId);
        if (user.getLevel() < 6) return false;
        String monthKey = userId + ":" + LocalDate.now().getYear() + "-" + String.format("%02d", LocalDate.now().getMonthValue());
        return !lv6MonthlyUsedMap.getOrDefault(monthKey, false);
    }

    private GamePrize drawPrize(List<GamePrize> prizes) {
        int total = prizes.stream().mapToInt(GamePrize::getProbability).sum();
        int random = new Random().nextInt(total);
        int cumulative = 0;
        for (GamePrize prize : prizes) {
            cumulative += prize.getProbability();
            if (random < cumulative) return prize;
        }
        return prizes.get(prizes.size() - 1);
    }

    private int getTodayGameCount(Long userId, int gameType) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        return Math.toIntExact(gameRecordMapper.selectCount(
                new LambdaQueryWrapper<GameRecord>()
                        .eq(GameRecord::getUserId, userId)
                        .eq(GameRecord::getGameType, gameType)
                        .ge(GameRecord::getCreatedAt, startOfDay)));
    }

    // 管理员
    public List<GamePrize> listPrizes(Integer gameType) {
        LambdaQueryWrapper<GamePrize> wrapper = new LambdaQueryWrapper<>();
        if (gameType != null) wrapper.eq(GamePrize::getGameType, gameType);
        return gamePrizeMapper.selectList(wrapper.orderByAsc(GamePrize::getSortOrder));
    }

    public void savePrize(GamePrize prize) {
        if (prize.getId() == null) {
            gamePrizeMapper.insert(prize);
        } else {
            gamePrizeMapper.updateById(prize);
        }
    }
}