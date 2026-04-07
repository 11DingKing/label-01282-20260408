package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pointmall.common.BusinessException;
import com.pointmall.common.Constants;
import com.pointmall.entity.ShareOrder;
import com.pointmall.entity.User;
import com.pointmall.mapper.ShareOrderMapper;
import com.pointmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShareOrderService {

    private final ShareOrderMapper shareOrderMapper;
    private final UserMapper userMapper;
    private final UserService userService;

    public void submit(Long userId, ShareOrder shareOrder) {
        // 硬性校验：必须有文字描述（至少10字）
        if (shareOrder.getContent() == null || shareOrder.getContent().trim().length() < 10) {
            throw new BusinessException("晒单内容不能为空，至少需要10个字的文字描述");
        }
        // 硬性校验：至少上传3张图片
        if (shareOrder.getImages() == null || shareOrder.getImages().trim().isEmpty()) {
            throw new BusinessException("请至少上传3张晒单图片");
        }
        String[] imgs = shareOrder.getImages().split(",");
        if (imgs.length < 3) {
            throw new BusinessException("晒单图片不能少于3张，当前仅" + imgs.length + "张");
        }
        shareOrder.setUserId(userId);
        shareOrder.setStatus(0);
        shareOrder.setCreatedAt(LocalDateTime.now());
        shareOrderMapper.insert(shareOrder);
        log.info("提交晒单: userId={}, images={}", userId, imgs.length);
    }

    public Page<Map<String, Object>> list(int page, int size) {
        Page<ShareOrder> soPage = shareOrderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ShareOrder>()
                        .eq(ShareOrder::getStatus, 1)
                        .orderByDesc(ShareOrder::getCreatedAt));

        List<Map<String, Object>> records = soPage.getRecords().stream().map(so -> {
            Map<String, Object> map = new HashMap<>();
            map.put("shareOrder", so);
            User user = userMapper.selectById(so.getUserId());
            if (user != null) {
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
            }
            return map;
        }).collect(Collectors.toList());

        Page<Map<String, Object>> result = new Page<>(page, size, soPage.getTotal());
        result.setRecords(records);
        return result;
    }

    // 管理员审核
    @Transactional
    public void audit(Long id, Integer status) {
        ShareOrder so = shareOrderMapper.selectById(id);
        if (so == null) throw new BusinessException("晒单不存在");
        so.setStatus(status);
        shareOrderMapper.updateById(so);

        if (status == 1) {
            User user = userMapper.selectById(so.getUserId());
            userService.addPoints(user, Constants.SHARE_POINTS, Constants.POINT_SHARE, "晒单审核通过奖励");
        }
        log.info("审核晒单: id={}, status={}", id, status);
    }

    public Page<ShareOrder> adminList(int page, int size, Integer status) {
        LambdaQueryWrapper<ShareOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(ShareOrder::getStatus, status);
        wrapper.orderByDesc(ShareOrder::getCreatedAt);
        return shareOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
