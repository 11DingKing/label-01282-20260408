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
import cn.hutool.crypto.digest.BCrypt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PointRecordMapper pointRecordMapper;
    private final MessageMapper messageMapper;
    private final AddressMapper addressMapper;
    private final UserCouponMapper userCouponMapper;

    public User getInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        user.setPassword(null);
        return user;
    }

    public User updateInfo(Long userId, String nickname, String avatar, String phone) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        boolean profileReward = false;
        if (nickname != null) user.setNickname(nickname);
        if (avatar != null) {
            // 首次设置头像奖励
            if (user.getAvatar() == null || user.getAvatar().contains("default-avatar")) {
                profileReward = true;
            }
            user.setAvatar(avatar);
        }
        if (phone != null) {
            if (user.getPhone() == null || user.getPhone().isEmpty()) {
                profileReward = true;
            }
            user.setPhone(phone);
        }
        if (profileReward) {
            addPoints(user, Constants.PROFILE_POINTS, Constants.POINT_PROFILE, "完善资料奖励");
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        log.info("用户更新信息: userId={}", userId);
        user.setPassword(null);
        return user;
    }

    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(BCrypt.hashpw(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        log.info("用户修改密码: userId={}", userId);
    }

    @Transactional
    public Map<String, Object> sign(Long userId) {
        User user = userMapper.selectById(userId);
        LocalDate today = LocalDate.now();
        if (user.getLastSignDate() != null && user.getLastSignDate().toLocalDate().equals(today)) {
            throw new BusinessException("今日已签到");
        }

        // 判断连续签到
        boolean consecutive = user.getLastSignDate() != null
                && user.getLastSignDate().toLocalDate().equals(today.minusDays(1));
        int signDays = consecutive ? user.getSignDays() + 1 : 1;

        int points = Constants.SIGN_BASE_POINTS;
        // 等级>=3签到翻倍
        if (user.getLevel() >= 3) points *= 2;

        String desc = "每日签到奖励";
        // 连续7天额外奖励
        if (signDays % Constants.SIGN_BONUS_DAYS == 0) {
            points += Constants.SIGN_BONUS_POINTS;
            desc += " + 连续签到" + Constants.SIGN_BONUS_DAYS + "天额外奖励";
        }

        // 积分翻倍日(周六)
        if (today.getDayOfWeek().getValue() == 6) {
            points *= 2;
            desc += "(积分翻倍日)";
        }

        // 检查并消费积分翻倍卡
        boolean usedDoubleCard = false;
        UserCoupon doubleCard = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getType, 3)
                        .eq(UserCoupon::getStatus, 0)
                        .gt(UserCoupon::getExpireAt, LocalDateTime.now())
                        .orderByAsc(UserCoupon::getExpireAt)
                        .last("LIMIT 1"));
        if (doubleCard != null) {
            points *= doubleCard.getValue();
            desc += "(使用积分翻倍卡x" + doubleCard.getValue() + ")";
            doubleCard.setStatus(1);
            userCouponMapper.updateById(doubleCard);
            usedDoubleCard = true;
        }

        addPoints(user, points, Constants.POINT_SIGN, desc);
        user.setSignDays(signDays);
        user.setLastSignDate(LocalDateTime.now());
        userMapper.updateById(user);

        Map<String, Object> result = new HashMap<>();
        result.put("points", points);
        result.put("signDays", signDays);
        result.put("totalPoints", user.getPoints());
        result.put("usedDoubleCard", usedDoubleCard);
        return result;
    }

    public Page<PointRecord> getPointRecords(Long userId, int page, int size) {
        return pointRecordMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<PointRecord>()
                        .eq(PointRecord::getUserId, userId)
                        .orderByDesc(PointRecord::getCreatedAt));
    }

    @Transactional
    public void addPoints(User user, int points, int type, String description) {
        user.setPoints(user.getPoints() + points);
        if (points > 0) {
            user.setTotalPoints(user.getTotalPoints() + points);
        }
        userMapper.updateById(user);

        PointRecord record = new PointRecord();
        record.setUserId(user.getId());
        record.setPoints(points);
        record.setType(type);
        record.setDescription(description);
        record.setExpireAt(LocalDateTime.now().plusMonths(6));
        record.setCreatedAt(LocalDateTime.now());
        pointRecordMapper.insert(record);

        // 检查升级
        checkLevelUp(user);
    }

    private void checkLevelUp(User user) {
        int newLevel = 1;
        for (int i = Constants.LEVEL_THRESHOLDS.length - 1; i >= 1; i--) {
            if (user.getTotalPoints() >= Constants.LEVEL_THRESHOLDS[i]) {
                newLevel = i;
                break;
            }
        }
        if (newLevel > user.getLevel()) {
            user.setLevel(newLevel);
            userMapper.updateById(user);
            // 发送升级消息
            Message msg = new Message();
            msg.setUserId(user.getId());
            msg.setTitle("等级提升");
            msg.setContent("恭喜您升级到LV" + newLevel + "！解锁更多特权");
            msg.setType(5);
            msg.setIsRead(0);
            msg.setCreatedAt(LocalDateTime.now());
            messageMapper.insert(msg);
            log.info("用户升级: userId={}, level={}", user.getId(), newLevel);
        }
    }

    // 管理员功能
    public Page<User> listUsers(int page, int size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    @Transactional
    public void adjustPoints(Long userId, int points, String remark) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        addPoints(user, points, Constants.POINT_ADMIN, "管理员调整: " + remark);
        log.info("管理员调整积分: userId={}, points={}, remark={}", userId, points, remark);
    }

    public void resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        user.setPassword(BCrypt.hashpw("123456"));
        userMapper.updateById(user);
        log.info("管理员重置密码: userId={}", userId);
    }

    /** 完成小任务延长积分有效期30天 */
    @Transactional
    public Map<String, Object> extendPointExpiry(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime warnDate = now.plusDays(user.getLevel() >= 5 ? 60 : 7);
        List<PointRecord> expiring = pointRecordMapper.selectList(
                new LambdaQueryWrapper<PointRecord>()
                        .eq(PointRecord::getUserId, userId)
                        .gt(PointRecord::getPoints, 0)
                        .le(PointRecord::getExpireAt, warnDate)
                        .gt(PointRecord::getExpireAt, now));
        if (expiring.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("extendedCount", 0);
            result.put("message", "暂无即将过期的积分，无需延长");
            return result;
        }
        int count = 0;
        for (PointRecord record : expiring) {
            record.setExpireAt(record.getExpireAt().plusDays(30));
            pointRecordMapper.updateById(record);
            count++;
        }
        log.info("延长积分有效期: userId={}, count={}", userId, count);
        Map<String, Object> result = new HashMap<>();
        result.put("extendedCount", count);
        result.put("message", "已成功延长" + count + "笔积分有效期30天");
        return result;
    }
    /** 获取即将过期的积分汇总（供前端弹窗使用） */
    public Map<String, Object> getExpiringPoints(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        LocalDateTime now = LocalDateTime.now();
        int warnDays = user.getLevel() >= 5 ? 60 : 7;
        LocalDateTime warnDate = now.plusDays(warnDays);
        List<PointRecord> expiring = pointRecordMapper.selectList(
                new LambdaQueryWrapper<PointRecord>()
                        .eq(PointRecord::getUserId, userId)
                        .gt(PointRecord::getPoints, 0)
                        .le(PointRecord::getExpireAt, warnDate)
                        .gt(PointRecord::getExpireAt, now));
        int totalPoints = expiring.stream().mapToInt(PointRecord::getPoints).sum();
        Map<String, Object> result = new HashMap<>();
        result.put("count", expiring.size());
        result.put("totalPoints", totalPoints);
        result.put("warnDays", warnDays);
        result.put("hasExpiring", !expiring.isEmpty());
        return result;
    }

    /** 检查资料完善度 */
    public Map<String, Object> getProfileCompletion(Long userId) {
        User user = userMapper.selectById(userId);
        Map<String, Object> result = new HashMap<>();
        boolean hasPhone = user.getPhone() != null && !user.getPhone().isEmpty();
        boolean hasAvatar = user.getAvatar() != null && !user.getAvatar().contains("default-avatar");
        boolean hasAddress = addressMapper.selectCount(
                new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId)) > 0;
        result.put("hasPhone", hasPhone);
        result.put("hasAvatar", hasAvatar);
        result.put("hasAddress", hasAddress);
        result.put("completed", hasPhone && hasAvatar && hasAddress);
        return result;
    }

    /** LV5/LV6 每月积分补贴领取 */
    @Transactional
    public Map<String, Object> claimMonthlySubsidy(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (user.getLevel() < 5) throw new BusinessException("LV5及以上等级才能领取每月积分补贴");

        // 检查本月是否已领取
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long claimed = pointRecordMapper.selectCount(
                new LambdaQueryWrapper<PointRecord>()
                        .eq(PointRecord::getUserId, userId)
                        .eq(PointRecord::getType, Constants.POINT_SUBSIDY)
                        .ge(PointRecord::getCreatedAt, monthStart));
        if (claimed > 0) throw new BusinessException("本月补贴已领取");

        addPoints(user, Constants.MONTHLY_SUBSIDY_POINTS, Constants.POINT_SUBSIDY,
                "LV" + user.getLevel() + "每月积分补贴");

        Map<String, Object> result = new HashMap<>();
        result.put("points", Constants.MONTHLY_SUBSIDY_POINTS);
        result.put("message", "成功领取本月" + Constants.MONTHLY_SUBSIDY_POINTS + "积分补贴");
        return result;
    }

    /** 获取用户等级特权信息 */
    public Map<String, Object> getLevelPrivileges(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        int level = user.getLevel();
        Map<String, Object> result = new HashMap<>();
        result.put("level", level);
        result.put("discount", level >= 2 ? 95 : 100);
        result.put("signMultiplier", level >= 3 ? 2 : 1);
        result.put("wheelExtraTimes", level >= 6 ? 2 : (level >= 3 ? 1 : 0));
        result.put("newProductPriority", level >= 4);
        result.put("afterSaleAutoApprove", level >= 4);
        result.put("pointExpireWarnDays", level >= 5 ? 60 : 7);
        result.put("monthlySubsidy", level >= 5 ? Constants.MONTHLY_SUBSIDY_POINTS : 0);
        result.put("dedicatedService", level >= 6);
        result.put("freeShipping", level >= 4);

        // 检查本月补贴是否已领取
        if (level >= 5) {
            LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            long claimed = pointRecordMapper.selectCount(
                    new LambdaQueryWrapper<PointRecord>()
                            .eq(PointRecord::getUserId, userId)
                            .eq(PointRecord::getType, Constants.POINT_SUBSIDY)
                            .ge(PointRecord::getCreatedAt, monthStart));
            result.put("subsidyClaimed", claimed > 0);
        } else {
            result.put("subsidyClaimed", false);
        }
        return result;
    }

    /** LV6 幸运用户专属券发放 */
    @Transactional
    public void grantLuckyUserCoupon(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getLevel() < 6) return;

        UserCoupon coupon = new UserCoupon();
        coupon.setUserId(userId);
        coupon.setName("至尊专属幸运券");
        coupon.setType(1);
        coupon.setValue(500);
        coupon.setStatus(0);
        coupon.setExpireAt(LocalDateTime.now().plusDays(30));
        coupon.setCreatedAt(LocalDateTime.now());
        userCouponMapper.insert(coupon);

        // 发送消息通知
        Message msg = new Message();
        msg.setUserId(userId);
        msg.setTitle("幸运用户专属券");
        msg.setContent("恭喜您获得至尊专属幸运券（500积分抵扣），有效期30天");
        msg.setType(4);
        msg.setIsRead(0);
        msg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(msg);
        log.info("发放LV6幸运用户专属券: userId={}", userId);
    }

    /**
     * 每月幸运用户抽选 —— 从 LV6 用户中随机抽取 lucky_user_count 名，发放专属券。
     * 由管理员手动触发或定时任务调用，按月去重。
     */
    @Transactional
    public Map<String, Object> monthlyLuckyDraw() {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        // 查询本月已发放过的用户，避免重复
        List<UserCoupon> alreadyGranted = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getName, "至尊专属幸运券")
                        .ge(UserCoupon::getCreatedAt, monthStart));
        java.util.Set<Long> grantedUserIds = alreadyGranted.stream()
                .map(UserCoupon::getUserId).collect(java.util.stream.Collectors.toSet());

        // 获取所有 LV6 用户
        List<User> lv6Users = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getLevel, 6)
                        .eq(User::getRole, 0));
        lv6Users.removeIf(u -> grantedUserIds.contains(u.getId()));

        if (lv6Users.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("count", 0);
            result.put("message", "本月无可抽选的LV6用户");
            return result;
        }

        // 随机抽取（最多 lucky_user_count 名）
        java.util.Collections.shuffle(lv6Users);
        int luckyCount = Math.min(Constants.LUCKY_USER_COUNT, lv6Users.size());
        List<String> luckyNames = new java.util.ArrayList<>();
        for (int i = 0; i < luckyCount; i++) {
            grantLuckyUserCoupon(lv6Users.get(i).getId());
            luckyNames.add(lv6Users.get(i).getNickname());
        }

        log.info("每月幸运用户抽选完成: count={}, users={}", luckyCount, luckyNames);
        Map<String, Object> result = new HashMap<>();
        result.put("count", luckyCount);
        result.put("luckyUsers", luckyNames);
        result.put("message", "成功抽选" + luckyCount + "名幸运用户并发放专属券");
        return result;
    }

    /**
     * 检查并发送积分过期预警消息。
     * 根据用户等级使用不同的预警天数（LV5+ 60天，其他 7天）。
     */
    @Transactional
    public Map<String, Object> checkExpiryWarnings() {
        LocalDateTime now = LocalDateTime.now();
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getRole, 0));
        int notified = 0;
        for (User user : users) {
            int warnDays = user.getLevel() >= 5 ? 60 : 7;
            LocalDateTime warnDate = now.plusDays(warnDays);
            List<PointRecord> expiring = pointRecordMapper.selectList(
                    new LambdaQueryWrapper<PointRecord>()
                            .eq(PointRecord::getUserId, user.getId())
                            .gt(PointRecord::getPoints, 0)
                            .le(PointRecord::getExpireAt, warnDate)
                            .gt(PointRecord::getExpireAt, now));
            if (!expiring.isEmpty()) {
                int totalExpiring = expiring.stream().mapToInt(PointRecord::getPoints).sum();
                // 检查今天是否已发过预警消息
                LocalDateTime todayStart = LocalDate.now().atStartOfDay();
                long todayWarned = messageMapper.selectCount(
                        new LambdaQueryWrapper<Message>()
                                .eq(Message::getUserId, user.getId())
                                .eq(Message::getTitle, "积分即将过期")
                                .ge(Message::getCreatedAt, todayStart));
                if (todayWarned == 0) {
                    Message msg = new Message();
                    msg.setUserId(user.getId());
                    msg.setTitle("积分即将过期");
                    msg.setContent("您有" + totalExpiring + "积分将在" + warnDays + "天内过期，请及时使用或完成任务延长有效期");
                    msg.setType(1);
                    msg.setIsRead(0);
                    msg.setCreatedAt(LocalDateTime.now());
                    messageMapper.insert(msg);
                    notified++;
                }
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("notifiedCount", notified);
        return result;
    }
}
