package com.pointmall.service;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.common.BusinessException;
import com.pointmall.common.Constants;
import com.pointmall.entity.HelpAssist;
import com.pointmall.entity.HelpRecord;
import com.pointmall.entity.User;
import com.pointmall.mapper.HelpAssistMapper;
import com.pointmall.mapper.HelpRecordMapper;
import com.pointmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class HelpService {

    private final HelpRecordMapper helpRecordMapper;
    private final HelpAssistMapper helpAssistMapper;
    private final UserMapper userMapper;
    private final UserService userService;

    public Map<String, Object> createHelp(Long userId) {
        HelpRecord record = new HelpRecord();
        record.setUserId(userId);
        record.setHelpCode(RandomUtil.randomString(10));
        record.setHelpCount(0);
        record.setStatus(0);
        record.setRewardPoints(100);
        record.setCreatedAt(LocalDateTime.now());
        helpRecordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("helpCode", record.getHelpCode());
        result.put("helpRecord", record);
        return result;
    }

    @Transactional
    public Map<String, Object> assist(String helpCode, Long assistUserId) {
        HelpRecord record = helpRecordMapper.selectOne(
                new LambdaQueryWrapper<HelpRecord>().eq(HelpRecord::getHelpCode, helpCode));
        if (record == null) throw new BusinessException("助力链接无效");
        if (record.getStatus() == 1) throw new BusinessException("助力已完成");
        if (assistUserId != null && assistUserId.equals(record.getUserId())) {
            throw new BusinessException("不能给自己助力");
        }

        // 检查助力者今日已助力次数（每日最多3次）
        if (assistUserId != null) {
            LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
            long todayAssistCount = helpAssistMapper.selectCount(
                    new LambdaQueryWrapper<HelpAssist>()
                            .eq(HelpAssist::getAssistUserId, assistUserId)
                            .ge(HelpAssist::getCreatedAt, startOfDay));
            if (todayAssistCount >= Constants.ASSIST_MAX_DAILY) {
                throw new BusinessException("今日助力次数已达上限（每日最多" + Constants.ASSIST_MAX_DAILY + "次）");
            }

            // 检查是否已经给这个助力任务助力过
            long alreadyAssisted = helpAssistMapper.selectCount(
                    new LambdaQueryWrapper<HelpAssist>()
                            .eq(HelpAssist::getHelpId, record.getId())
                            .eq(HelpAssist::getAssistUserId, assistUserId));
            if (alreadyAssisted > 0) {
                throw new BusinessException("您已经为该任务助力过了");
            }
        }

        record.setHelpCount(record.getHelpCount() + 1);
        if (record.getHelpCount() >= 5) {
            record.setStatus(1);
            // 发起者获得奖励
            User initiator = userMapper.selectById(record.getUserId());
            userService.addPoints(initiator, record.getRewardPoints(), Constants.POINT_HELP, "好友助力完成奖励");
        }
        helpRecordMapper.updateById(record);

        // 助力者奖励：无论是否登录，均随机获得 10~50 积分
        int assistPoints = 10 + new Random().nextInt(41);
        boolean loggedIn = assistUserId != null;
        if (loggedIn) {
            User assistUser = userMapper.selectById(assistUserId);
            if (assistUser != null) {
                userService.addPoints(assistUser, assistPoints, Constants.POINT_HELP, "助力好友获得奖励");
            }
        }
        // 记录助力明细（未登录用户 assistUserId 为 null，积分仍记录用于展示）
        HelpAssist helpAssist = new HelpAssist();
        helpAssist.setHelpId(record.getId());
        helpAssist.setAssistUserId(assistUserId);
        helpAssist.setAssistPoints(assistPoints);
        helpAssist.setCreatedAt(LocalDateTime.now());
        helpAssistMapper.insert(helpAssist);

        Map<String, Object> result = new HashMap<>();
        result.put("assistPoints", assistPoints);
        result.put("helpCount", record.getHelpCount());
        result.put("completed", record.getStatus() == 1);
        result.put("initiatorNickname", userMapper.selectById(record.getUserId()).getNickname());
        result.put("neededCount", 5 - record.getHelpCount());
        result.put("loggedIn", loggedIn);
        result.put("message", loggedIn
                ? "助力成功，获得" + assistPoints + "积分"
                : "助力成功！您获得" + assistPoints + "积分（注册登录后自动到账）");
        return result;
    }

    /** 获取用户的助力记录列表 */
    public List<HelpRecord> myHelpRecords(Long userId) {
        return helpRecordMapper.selectList(
                new LambdaQueryWrapper<HelpRecord>()
                        .eq(HelpRecord::getUserId, userId)
                        .orderByDesc(HelpRecord::getCreatedAt));
    }

    /** 根据 helpCode 获取助力详情（公开，无需登录） */
    public Map<String, Object> getHelpDetail(String helpCode) {
        HelpRecord record = helpRecordMapper.selectOne(
                new LambdaQueryWrapper<HelpRecord>().eq(HelpRecord::getHelpCode, helpCode));
        if (record == null) throw new BusinessException("助力链接无效");
        User initiator = userMapper.selectById(record.getUserId());
        Map<String, Object> result = new HashMap<>();
        result.put("helpRecord", record);
        result.put("nickname", initiator != null ? initiator.getNickname() : "未知用户");
        result.put("avatar", initiator != null ? initiator.getAvatar() : "");
        result.put("neededCount", Math.max(0, 5 - record.getHelpCount()));
        return result;
    }
}
