package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pointmall.entity.Message;
import com.pointmall.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper messageMapper;

    public Page<Message> list(Long userId, int page, int size) {
        return messageMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getUserId, userId)
                        .orderByDesc(Message::getCreatedAt));
    }

    public void markRead(Long userId, Long id) {
        Message msg = messageMapper.selectById(id);
        if (msg != null && msg.getUserId().equals(userId)) {
            msg.setIsRead(1);
            messageMapper.updateById(msg);
        }
    }

    public void markAllRead(Long userId) {
        messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId).eq(Message::getIsRead, 0))
                .forEach(msg -> { msg.setIsRead(1); messageMapper.updateById(msg); });
    }

    public long unreadCount(Long userId) {
        return messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId).eq(Message::getIsRead, 0));
    }
}
