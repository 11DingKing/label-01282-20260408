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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;
    private final UserTaskMapper userTaskMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final UserCouponMapper userCouponMapper;

    public List<Map<String, Object>> getUserTasks(Long userId, Integer type) {
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getStatus, 1)
                .eq(type != null, Task::getType, type));

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        return tasks.stream().map(task -> {
            Map<String, Object> map = new HashMap<>();
            map.put("task", task);

            LocalDate taskDate = task.getType() == 1 ? today : weekStart;
            UserTask userTask = userTaskMapper.selectOne(new LambdaQueryWrapper<UserTask>()
                    .eq(UserTask::getUserId, userId)
                    .eq(UserTask::getTaskId, task.getId())
                    .eq(UserTask::getTaskDate, taskDate));

            if (userTask == null) {
                userTask = new UserTask();
                userTask.setUserId(userId);
                userTask.setTaskId(task.getId());
                userTask.setProgress(0);
                userTask.setStatus(0);
                userTask.setTaskDate(taskDate);
                userTaskMapper.insert(userTask);
            }
            map.put("userTask", userTask);
            return map;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void claimReward(Long userId, Long taskId) {
        LocalDate today = LocalDate.now();
        Task task = taskMapper.selectById(taskId);
        if (task == null) throw new BusinessException("任务不存在");

        LocalDate taskDate = task.getType() == 1 ? today :
                today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        UserTask userTask = userTaskMapper.selectOne(new LambdaQueryWrapper<UserTask>()
                .eq(UserTask::getUserId, userId)
                .eq(UserTask::getTaskId, taskId)
                .eq(UserTask::getTaskDate, taskDate));

        if (userTask == null || userTask.getStatus() != 1) {
            throw new BusinessException("任务未完成或已领取");
        }

        userTask.setStatus(2);
        userTaskMapper.updateById(userTask);

        User user = userMapper.selectById(userId);
        int points = task.getRewardPoints();
        if (LocalDate.now().getDayOfWeek().getValue() == 6) points *= 2;

        // 检查并消费积分翻倍卡
        String desc = "完成任务: " + task.getName();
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
        }

        userService.addPoints(user, points, Constants.POINT_TASK, desc);
        log.info("领取任务奖励: userId={}, taskId={}, points={}", userId, taskId, points);

        // 每日任务领取后，驱动"完成每日任务"周任务进度
        if (task.getType() == 1) {
            updateProgress(userId, "daily_complete");
        }
    }

    public void updateProgress(Long userId, String action) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getAction, action).eq(Task::getStatus, 1));

        for (Task task : tasks) {
            LocalDate taskDate = task.getType() == 1 ? today : weekStart;
            UserTask userTask = userTaskMapper.selectOne(new LambdaQueryWrapper<UserTask>()
                    .eq(UserTask::getUserId, userId)
                    .eq(UserTask::getTaskId, task.getId())
                    .eq(UserTask::getTaskDate, taskDate));

            if (userTask == null) {
                userTask = new UserTask();
                userTask.setUserId(userId);
                userTask.setTaskId(task.getId());
                userTask.setProgress(1);
                userTask.setStatus(1 >= task.getTargetCount() ? 1 : 0);
                userTask.setTaskDate(taskDate);
                userTaskMapper.insert(userTask);
            } else if (userTask.getStatus() == 0) {
                userTask.setProgress(userTask.getProgress() + 1);
                if (userTask.getProgress() >= task.getTargetCount()) {
                    userTask.setStatus(1);
                }
                userTaskMapper.updateById(userTask);
            }
        }
    }

    // 管理员
    public Page<Task> listTasks(int page, int size) {
        return taskMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Task>().orderByAsc(Task::getType, Task::getId));
    }

    public void saveTask(Task task) {
        if (task.getId() == null) {
            task.setStatus(1);
            taskMapper.insert(task);
        } else {
            taskMapper.updateById(task);
        }
    }
}
