package com.pointmall.service;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.common.BusinessException;
import com.pointmall.common.Constants;
import com.pointmall.config.JwtUtil;
import com.pointmall.entity.User;
import com.pointmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final TaskService taskService;

    /** 模拟验证码存储: phone -> {code, expireTime} */
    private final ConcurrentHashMap<String, String[]> smsCodeMap = new ConcurrentHashMap<>();

    public Map<String, Object> register(String username, String password, String phone, String inviteCode) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(BCrypt.hashpw(password));
        user.setPhone(phone);
        user.setNickname("用户" + RandomUtil.randomNumbers(6));
        user.setAvatar("/uploads/default-avatar.png");
        user.setPoints(0);
        user.setTotalPoints(0);
        user.setLevel(1);
        user.setRole(Constants.ROLE_USER);
        user.setSignDays(0);
        user.setInviteCode(RandomUtil.randomString(8));
        user.setDeleted(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        log.info("用户注册成功: {}", username);

        // 处理邀请码
        if (inviteCode != null && !inviteCode.isEmpty()) {
            User inviter = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getInviteCode, inviteCode));
            if (inviter != null) {
                inviter.setPoints(inviter.getPoints() + Constants.INVITE_POINTS);
                inviter.setTotalPoints(inviter.getTotalPoints() + Constants.INVITE_POINTS);
                userMapper.updateById(inviter);
                user.setPoints(user.getPoints() + Constants.INVITE_POINTS);
                user.setTotalPoints(user.getTotalPoints() + Constants.INVITE_POINTS);
                userMapper.updateById(user);
                // 驱动邀请者的邀请任务进度
                taskService.updateProgress(inviter.getId(), "invite");
            }
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        return result;
    }

    /** 手机号+验证码注册 */
    public Map<String, Object> registerByPhone(String phone, String code, String inviteCode) {
        verifySmsCode(phone, code);
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getPhone, phone).eq(User::getDeleted, 0)) > 0) {
            throw new BusinessException("该手机号已注册");
        }
        String username = "u_" + phone.substring(phone.length() - 4) + RandomUtil.randomNumbers(4);
        String defaultPwd = BCrypt.hashpw("123456");
        User user = new User();
        user.setUsername(username);
        user.setPassword(defaultPwd);
        user.setPhone(phone);
        user.setNickname("用户" + RandomUtil.randomNumbers(6));
        user.setAvatar("/uploads/default-avatar.png");
        user.setPoints(0);
        user.setTotalPoints(0);
        user.setLevel(1);
        user.setRole(Constants.ROLE_USER);
        user.setSignDays(0);
        user.setInviteCode(RandomUtil.randomString(8));
        user.setDeleted(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        log.info("手机号注册成功: {}", maskPhone(phone));

        if (inviteCode != null && !inviteCode.isEmpty()) {
            User inviter = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getInviteCode, inviteCode));
            if (inviter != null) {
                inviter.setPoints(inviter.getPoints() + Constants.INVITE_POINTS);
                inviter.setTotalPoints(inviter.getTotalPoints() + Constants.INVITE_POINTS);
                userMapper.updateById(inviter);
                user.setPoints(user.getPoints() + Constants.INVITE_POINTS);
                user.setTotalPoints(user.getTotalPoints() + Constants.INVITE_POINTS);
                userMapper.updateById(user);
                // 驱动邀请者的邀请任务进度
                taskService.updateProgress(inviter.getId(), "invite");
            }
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        return result;
    }

    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getRole, Constants.ROLE_USER));
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        log.info("用户登录: {}", username);
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        return result;
    }

    /** 手机号+验证码登录 */
    public Map<String, Object> loginByPhone(String phone, String code) {
        verifySmsCode(phone, code);
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone)
                .eq(User::getRole, Constants.ROLE_USER)
                .eq(User::getDeleted, 0));
        if (user == null) {
            throw new BusinessException("该手机号未注册");
        }
        log.info("手机号验证码登录: {}", maskPhone(phone));
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        return result;
    }

    public Map<String, Object> adminLogin(String username, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getRole, Constants.ROLE_ADMIN));
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new BusinessException("管理员账号或密码错误");
        }
        log.info("管理员登录: {}", username);
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        return result;
    }

    /** 发送验证码(模拟) */
    public String sendSmsCode(String phone) {
        String code = RandomUtil.randomNumbers(6);
        smsCodeMap.put(phone, new String[]{code, String.valueOf(System.currentTimeMillis() + 300000)});
        // 安全规范：验证码属于敏感信息，不记录到日志
        log.info("验证码已发送: phone={}", maskPhone(phone));
        // 模拟环境直接返回验证码方便测试
        return code;
    }

    /** 手机号找回密码 */
    public void resetPasswordByPhone(String phone, String code, String newPassword) {
        verifySmsCode(phone, code);
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone).eq(User::getRole, Constants.ROLE_USER));
        if (user == null) throw new BusinessException("该手机号未注册");
        user.setPassword(BCrypt.hashpw(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        log.info("手机号找回密码: phone={}", maskPhone(phone));
    }

    private void verifySmsCode(String phone, String code) {
        String[] stored = smsCodeMap.get(phone);
        if (stored == null) throw new BusinessException("请先获取验证码");
        if (Long.parseLong(stored[1]) < System.currentTimeMillis()) {
            smsCodeMap.remove(phone);
            throw new BusinessException("验证码已过期");
        }
        if (!stored[0].equals(code)) throw new BusinessException("验证码错误");
        smsCodeMap.remove(phone);
    }

    private User sanitizeUser(User user) {
        user.setPassword(null);
        return user;
    }

    /** 手机号脱敏：138****1234 */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return "***";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
