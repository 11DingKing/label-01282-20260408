package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pointmall.entity.Comment;
import com.pointmall.entity.User;
import com.pointmall.mapper.CommentMapper;
import com.pointmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;

    public Page<Map<String, Object>> listByProduct(Long productId, int page, int size) {
        Page<Comment> commentPage = commentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getProductId, productId)
                        .orderByDesc(Comment::getCreatedAt));

        List<Map<String, Object>> records = commentPage.getRecords().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("comment", c);
            User user = userMapper.selectById(c.getUserId());
            if (user != null) {
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
            }
            return map;
        }).collect(Collectors.toList());

        Page<Map<String, Object>> result = new Page<>(page, size, commentPage.getTotal());
        result.setRecords(records);
        return result;
    }

    public void add(Long userId, Comment comment) {
        comment.setUserId(userId);
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);
    }
}
