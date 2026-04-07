USE point_mall;

-- ==================== 用户数据 ====================
-- 密码: 123456 -> BCrypt hash
-- 密码: admin123 -> BCrypt hash
INSERT INTO `user` (username, password, nickname, avatar, phone, points, total_points, level, role, sign_days, invite_code) VALUES
('admin', '$2a$10$dYIHSDEi.bBbO9T9pI.q5Oeah75nUWi7BDapefPIBKvtA8U.R5.mG', '超级管理员', '/uploads/default-avatar.png', '13800000001', 99999, 99999, 6, 1, 0, 'ADMIN001'),
('admin2', '$2a$10$dYIHSDEi.bBbO9T9pI.q5Oeah75nUWi7BDapefPIBKvtA8U.R5.mG', '运营管理员', '/uploads/default-avatar.png', '13800000002', 99999, 99999, 6, 1, 0, 'ADMIN002'),
('test01', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '积分达人', '/uploads/default-avatar.png', '13900000001', 15000, 18000, 3, 0, 5, 'TEST0001'),
('test02', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '兑换王者', '/uploads/default-avatar.png', '13900000002', 8500, 42000, 5, 0, 12, 'TEST0002'),
('test03', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '新手小白', '/uploads/default-avatar.png', '13900000003', 500, 500, 1, 0, 1, 'TEST0003'),
('test04', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '购物狂人', '/uploads/default-avatar.png', '13900000004', 25000, 55000, 6, 0, 30, 'TEST0004'),
('test05', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '游戏高手', '/uploads/default-avatar.png', '13900000005', 12000, 28000, 4, 0, 8, 'TEST0005'),
('test06', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '签到达人', '/uploads/default-avatar.png', '13900000006', 6000, 9500, 2, 0, 20, 'TEST0006'),
('test07', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '分享之星', '/uploads/default-avatar.png', '13900000007', 3200, 7800, 2, 0, 3, 'TEST0007'),
('test08', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '任务猎人', '/uploads/default-avatar.png', '13900000008', 18000, 36000, 5, 0, 15, 'TEST0008'),
('test09', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '收藏家', '/uploads/default-avatar.png', '13900000009', 4500, 4500, 1, 0, 2, 'TEST0009'),
('test10', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '晒单王', '/uploads/default-avatar.png', '13900000010', 22000, 48000, 5, 0, 25, 'TEST0010'),
('user11', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '快乐用户', '/uploads/default-avatar.png', '13900000011', 1200, 3200, 1, 0, 4, 'USER0011'),
('user12', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '积分新星', '/uploads/default-avatar.png', '13900000012', 7800, 15000, 3, 0, 7, 'USER0012'),
('user13', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '兑换新手', '/uploads/default-avatar.png', '13900000013', 2100, 6500, 2, 0, 6, 'USER0013'),
('user14', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '活跃玩家', '/uploads/default-avatar.png', '13900000014', 31000, 62000, 6, 0, 28, 'USER0014'),
('user15', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '省钱达人', '/uploads/default-avatar.png', '13900000015', 9500, 22000, 4, 0, 10, 'USER0015'),
('user16', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '好运连连', '/uploads/default-avatar.png', '13900000016', 5600, 11000, 3, 0, 9, 'USER0016'),
('user17', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '积分猎手', '/uploads/default-avatar.png', '13900000017', 14000, 30000, 4, 0, 14, 'USER0017'),
('user18', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '兑换达人', '/uploads/default-avatar.png', '13900000018', 80000, 80000, 6, 0, 35, 'USER0018'),
('user19', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '潮流先锋', '/uploads/default-avatar.png', '13900000019', 6800, 13500, 3, 0, 11, 'USER0019'),
('user20', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '美食家', '/uploads/default-avatar.png', '13900000020', 3500, 8200, 2, 0, 6, 'USER0020'),
('user21', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '运动健将', '/uploads/default-avatar.png', '13900000021', 11000, 25000, 4, 0, 13, 'USER0021'),
('user22', '$2a$10$gGEmAegn/jRH/rFtJXJMB.akYjhYfqLlBiIOL.bTMwJFsTZdNFdke', '数码控', '/uploads/default-avatar.png', '13900000022', 16000, 38000, 5, 0, 18, 'USER0022');

-- ==================== 分类数据 ====================
INSERT INTO `category` (name, parent_id, sort_order) VALUES
('电子产品', 0, 1), ('家居用品', 0, 2), ('美妆护肤', 0, 3),
('食品饮料', 0, 4), ('户外出行', 0, 5), ('日用百货', 0, 6),
('手机配件', 1, 1), ('电脑周边', 1, 2), ('智能穿戴', 1, 3),
('厨房用品', 2, 1), ('卧室用品', 2, 2), ('收纳整理', 2, 3),
('面部护肤', 3, 1), ('彩妆', 3, 2), ('个人护理', 3, 3),
('零食', 4, 1), ('饮品', 4, 2), ('保健品', 4, 3),
('运动装备', 5, 1), ('旅行用品', 5, 2), ('户外工具', 5, 3),
('清洁用品', 6, 1), ('文具办公', 6, 2), ('生活杂货', 6, 3);

-- ==================== 用户等级特权数据 ====================
INSERT INTO `user_level` (level, name, min_points, discount, sign_multiplier, wheel_extra_times, new_product_priority, after_sale_auto_approve, point_expire_warn_days, monthly_subsidy, dedicated_service, free_shipping, description) VALUES
(1, '新手', 0, 100, 1, 0, 0, 0, 7, 0, 0, 0, '基础权益，签到+50积分'),
(2, '铜牌', 5000, 95, 1, 0, 0, 0, 7, 0, 0, 0, '兑换享9.5折优惠'),
(3, '银牌', 10000, 95, 2, 1, 0, 0, 7, 0, 0, 0, '签到积分翻倍，大转盘+1次'),
(4, '金牌', 20000, 95, 2, 1, 1, 1, 7, 0, 0, 1, '新品优先兑换，售后免审核，免运费'),
(5, '钻石', 35000, 95, 2, 1, 1, 1, 60, 500, 0, 1, '每月500积分补贴，60天过期预警，免运费'),
(6, '至尊', 50000, 95, 2, 2, 1, 1, 60, 500, 1, 1, '专属客服，幸运用户专属券，免运费');

-- ==================== 积分规则配置 ====================
INSERT INTO `point_config` (config_key, config_value, description) VALUES
('sign_base', 50, '每日签到基础积分'),
('sign_bonus', 200, '连续签到7天额外积分'),
('sign_bonus_days', 7, '连续签到奖励天数'),
('invite_points', 300, '邀请好友双方各得积分'),
('profile_points', 100, '完善资料奖励积分'),
('share_points', 200, '晒单审核通过奖励积分'),
('scratch_cost', 100, '刮刮乐消耗积分'),
('wheel_free_times', 1, '大转盘每日免费次数'),
('wheel_max_times', 3, '大转盘每日最大次数'),
('point_expire_months', 6, '积分有效期(月)'),
('lucky_user_count', 10, '每月幸运用户数量'),
('lucky_user_points', 1000, '幸运用户赠送积分');
