CREATE DATABASE IF NOT EXISTS point_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE point_mall;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL UNIQUE,
  `password` varchar(128) NOT NULL,
  `nickname` varchar(50) DEFAULT '',
  `avatar` varchar(255) DEFAULT '/uploads/default-avatar.png',
  `phone` varchar(20) DEFAULT '',
  `points` int DEFAULT 0,
  `total_points` int DEFAULT 0,
  `level` int DEFAULT 1,
  `role` int DEFAULT 0 COMMENT '0-用户 1-管理员',
  `sign_days` int DEFAULT 0,
  `last_sign_date` datetime DEFAULT NULL,
  `invite_code` varchar(20) DEFAULT '',
  `deleted` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `parent_id` bigint DEFAULT 0,
  `sort_order` int DEFAULT 0,
  `status` int DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品表
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) NOT NULL,
  `category_id` bigint DEFAULT NULL,
  `points_price` int NOT NULL,
  `stock` int DEFAULT 0,
  `exchange_limit` int DEFAULT 0 COMMENT '0-不限制',
  `main_image` varchar(500) DEFAULT '',
  `detail_images` text,
  `description` text,
  `sales` int DEFAULT 0,
  `status` int DEFAULT 1 COMMENT '0-下架 1-上架',
  `is_new` int DEFAULT 0 COMMENT '0-普通 1-新品',
  `deleted` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 积分记录表
DROP TABLE IF EXISTS `point_record`;
CREATE TABLE `point_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `points` int NOT NULL,
  `type` int NOT NULL COMMENT '1-签到 2-邀请 3-任务 4-游戏 5-兑换 6-退还 7-系统 8-资料 9-晒单 10-助力 11-月度补贴',
  `description` varchar(200) DEFAULT '',
  `expire_at` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(30) NOT NULL UNIQUE,
  `user_id` bigint NOT NULL,
  `total_points` int NOT NULL,
  `status` int DEFAULT 0 COMMENT '0-待发货 1-已发货 2-已完成 3-已取消 4-售后中',
  `receiver_name` varchar(50) DEFAULT '',
  `receiver_phone` varchar(20) DEFAULT '',
  `receiver_address` varchar(300) DEFAULT '',
  `logistics_company` varchar(50) DEFAULT '',
  `logistics_no` varchar(50) DEFAULT '',
  `remark` varchar(200) DEFAULT '',
  `deleted` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单项表
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(200) DEFAULT '',
  `product_image` varchar(500) DEFAULT '',
  `points_price` int DEFAULT 0,
  `quantity` int DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 地址表
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `receiver_name` varchar(50) NOT NULL,
  `receiver_phone` varchar(20) NOT NULL,
  `province` varchar(30) DEFAULT '',
  `city` varchar(30) DEFAULT '',
  `district` varchar(30) DEFAULT '',
  `detail` varchar(200) DEFAULT '',
  `is_default` int DEFAULT 0,
  `deleted` int DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 购物车表
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int DEFAULT 1,
  `checked` int DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评价表
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `order_id` bigint DEFAULT NULL,
  `content` text,
  `images` varchar(1000) DEFAULT '',
  `rating` int DEFAULT 5,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 晒单表
DROP TABLE IF EXISTS `share_order`;
CREATE TABLE `share_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint DEFAULT NULL,
  `order_id` bigint DEFAULT NULL,
  `content` text,
  `images` varchar(1000) DEFAULT '',
  `status` int DEFAULT 0 COMMENT '0-待审核 1-通过 2-拒绝',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 游戏记录表
DROP TABLE IF EXISTS `game_record`;
CREATE TABLE `game_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `game_type` int NOT NULL COMMENT '1-大转盘 2-刮刮乐',
  `prize_name` varchar(100) DEFAULT '',
  `prize_points` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 游戏奖品配置表
DROP TABLE IF EXISTS `game_prize`;
CREATE TABLE `game_prize` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `game_type` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `points` int DEFAULT 0,
  `probability` int DEFAULT 0 COMMENT '概率百分比',
  `icon` varchar(100) DEFAULT '',
  `sort_order` int DEFAULT 0,
  `status` int DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 任务表
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `description` varchar(200) DEFAULT '',
  `type` int NOT NULL COMMENT '1-每日 2-每周',
  `reward_points` int DEFAULT 0,
  `target_count` int DEFAULT 1,
  `action` varchar(50) DEFAULT '',
  `status` int DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户任务表
DROP TABLE IF EXISTS `user_task`;
CREATE TABLE `user_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `task_id` bigint NOT NULL,
  `progress` int DEFAULT 0,
  `status` int DEFAULT 0 COMMENT '0-进行中 1-待领取 2-已领取',
  `task_date` date NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_task` (`user_id`, `task_id`, `task_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 助力表
DROP TABLE IF EXISTS `help`;
CREATE TABLE `help` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `help_code` varchar(20) NOT NULL UNIQUE,
  `help_count` int DEFAULT 0,
  `status` int DEFAULT 0,
  `reward_points` int DEFAULT 100,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 优惠券表
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `name` varchar(100) DEFAULT '',
  `type` int DEFAULT 1 COMMENT '1-积分抵扣 2-免积分 3-翻倍卡',
  `value` int DEFAULT 0,
  `product_id` bigint DEFAULT NULL,
  `status` int DEFAULT 0 COMMENT '0-未使用 1-已使用 2-已过期',
  `expire_at` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 消息表
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `title` varchar(100) DEFAULT '',
  `content` varchar(500) DEFAULT '',
  `type` int DEFAULT 3 COMMENT '1-积分 2-订单 3-系统 4-中奖 5-升级',
  `is_read` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 秒杀配置表
DROP TABLE IF EXISTS `seckill_config`;
CREATE TABLE `seckill_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `seckill_points` int NOT NULL,
  `seckill_stock` int DEFAULT 0,
  `sold_count` int DEFAULT 0,
  `time_slot` varchar(10) DEFAULT '10:00',
  `status` int DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 搜索记录表
DROP TABLE IF EXISTS `search_history`;
CREATE TABLE `search_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `keyword` varchar(100) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 物流节点表
DROP TABLE IF EXISTS `logistics_node`;
CREATE TABLE `logistics_node` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `content` varchar(300) NOT NULL,
  `node_time` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 积分规则配置表
DROP TABLE IF EXISTS `point_config`;
CREATE TABLE `point_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(50) NOT NULL UNIQUE,
  `config_value` int NOT NULL DEFAULT 0,
  `description` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 助力记录明细表（记录每次助力行为，用于限制每人每日最多3次）
DROP TABLE IF EXISTS `help_assist`;
CREATE TABLE `help_assist` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `help_id` bigint NOT NULL,
  `assist_user_id` bigint DEFAULT NULL COMMENT '助力者ID，NULL表示未登录匿名用户',
  `assist_points` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_assist_user` (`assist_user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户等级特权表
DROP TABLE IF EXISTS `user_level`;
CREATE TABLE `user_level` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `level` int NOT NULL UNIQUE,
  `name` varchar(20) NOT NULL,
  `min_points` int NOT NULL DEFAULT 0,
  `discount` int DEFAULT 100 COMMENT '折扣百分比，如95表示9.5折',
  `sign_multiplier` int DEFAULT 1 COMMENT '签到积分倍率',
  `wheel_extra_times` int DEFAULT 0 COMMENT '大转盘额外次数',
  `new_product_priority` int DEFAULT 0 COMMENT '新品优先兑换 0-否 1-是',
  `after_sale_auto_approve` int DEFAULT 0 COMMENT '售后免审核 0-否 1-是',
  `point_expire_warn_days` int DEFAULT 7 COMMENT '积分过期预警天数',
  `monthly_subsidy` int DEFAULT 0 COMMENT '每月积分补贴',
  `dedicated_service` int DEFAULT 0 COMMENT '专属客服 0-否 1-是',
  `free_shipping` int DEFAULT 0 COMMENT '免运费 0-否 1-是',
  `description` varchar(200) DEFAULT '',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 售后表
DROP TABLE IF EXISTS `after_sale`;
CREATE TABLE `after_sale` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `type` int DEFAULT 1 COMMENT '1-退货 2-换货',
  `reason` varchar(300) DEFAULT '',
  `status` int DEFAULT 0 COMMENT '0-待审核 1-通过 2-拒绝',
  `refund_points` int DEFAULT 0,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;USE point_mall;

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
USE point_mall;

-- ==================== 商品数据 (100条) ====================
INSERT INTO `product` (name, category_id, points_price, stock, exchange_limit, main_image, description, sales) VALUES
-- 电子产品-手机配件 (1-7)
('苹果原装Lightning数据线', 7, 990, 200, 2, '/api/placeholder/product/1', '苹果原装MFi认证数据线，1米长度，支持快充', 156),
('华为Type-C快充数据线', 7, 790, 300, 3, '/api/placeholder/product/2', '华为原装5A超级快充线，支持40W快充', 203),
('无线充电器10W', 7, 1990, 100, 1, '/api/placeholder/product/3', 'Qi标准无线充电器，兼容苹果安卓', 89),
('手机支架桌面款', 7, 490, 500, 5, '/api/placeholder/product/4', '铝合金材质，可调节角度，稳固防滑', 312),
('蓝牙耳机入耳式', 7, 2990, 80, 1, '/api/placeholder/product/5', '蓝牙5.0，降噪功能，续航8小时', 67),
('手机壳透明防摔', 7, 290, 800, 10, '/api/placeholder/product/6', 'TPU软壳，四角气囊防摔，适配多机型', 445),
('钢化膜高清防指纹', 7, 190, 1000, 10, '/api/placeholder/product/7', '9H硬度，高清透光，防指纹涂层', 567),
-- 电子产品-电脑周边 (8-13)
('无线鼠标静音款', 8, 1490, 150, 2, '/api/placeholder/product/8', '2.4G无线连接，静音按键，人体工学设计', 134),
('机械键盘青轴87键', 8, 4990, 50, 1, '/api/placeholder/product/9', 'Cherry青轴，RGB背光，PBT键帽', 42),
('USB扩展坞4口', 8, 990, 200, 3, '/api/placeholder/product/10', 'USB3.0高速传输，即插即用', 178),
('笔记本散热器', 8, 1990, 100, 1, '/api/placeholder/product/11', '双风扇散热，5档调速，静音设计', 95),
('显示器增高架', 8, 1290, 120, 2, '/api/placeholder/product/12', '竹木材质，带收纳功能，护颈设计', 108),
('鼠标垫超大号', 8, 590, 300, 5, '/api/placeholder/product/13', '800x300mm，锁边设计，天然橡胶底', 256),
-- 电子产品-智能穿戴 (14-16)
('智能手环运动版', 9, 3990, 60, 1, '/api/placeholder/product/14', '心率监测，睡眠追踪，50米防水', 78),
('智能手表经典款', 9, 8990, 30, 1, '/api/placeholder/product/15', 'AMOLED屏幕，GPS定位，14天续航', 35),
('蓝牙智能体重秤', 9, 1990, 80, 1, '/api/placeholder/product/16', '高精度传感器，APP数据同步', 92),
-- 家居用品-厨房 (17-22)
('不锈钢保温杯500ml', 10, 1290, 200, 3, '/api/placeholder/product/17', '316不锈钢内胆，12小时保温', 189),
('陶瓷马克杯北欧风', 10, 490, 400, 5, '/api/placeholder/product/18', '哑光釉面，大容量400ml', 267),
('硅胶厨房铲套装', 10, 790, 150, 2, '/api/placeholder/product/19', '食品级硅胶，不粘锅专用，5件套', 145),
('玻璃密封罐套装', 10, 990, 120, 2, '/api/placeholder/product/20', '高硼硅玻璃，竹盖密封，3件套', 132),
('电动开瓶器', 10, 1590, 80, 1, '/api/placeholder/product/21', '一键开瓶，USB充电，送割箔刀', 76),
('便携榨汁杯', 10, 1990, 100, 1, '/api/placeholder/product/22', '无线便携，6叶刀头，30秒出汁', 88),
-- 家居用品-卧室 (23-27)
('记忆棉枕头', 11, 2990, 80, 1, '/api/placeholder/product/23', '慢回弹记忆棉，人体工学曲线', 65),
('纯棉四件套', 11, 4990, 50, 1, '/api/placeholder/product/24', '60支长绒棉，亲肤透气', 43),
('香薰蜡烛礼盒', 11, 790, 200, 3, '/api/placeholder/product/25', '大豆蜡，4种香型，燃烧40小时', 178),
('LED台灯护眼款', 11, 2490, 70, 1, '/api/placeholder/product/26', '无频闪，3色温调节，USB充电', 82),
('加湿器迷你款', 11, 1490, 100, 2, '/api/placeholder/product/27', '300ml水箱，静音运行，7色夜灯', 115),
-- 家居用品-收纳 (28-30)
('桌面收纳盒多层', 12, 590, 300, 5, '/api/placeholder/product/28', 'ABS材质，多格分类，简约设计', 234),
('衣柜收纳箱3件套', 12, 990, 150, 2, '/api/placeholder/product/29', '牛津布材质，可折叠，带盖防尘', 167),
('化妆品收纳架旋转', 12, 1290, 100, 2, '/api/placeholder/product/30', '360度旋转，亚克力材质，多层设计', 98),
-- 美妆护肤-面部 (31-35)
('补水面膜20片装', 13, 1490, 200, 3, '/api/placeholder/product/31', '玻尿酸精华，深层补水，蚕丝面膜布', 289),
('洁面慕斯氨基酸', 13, 990, 150, 2, '/api/placeholder/product/32', '氨基酸配方，温和清洁，150ml', 198),
('保湿精华液30ml', 13, 2990, 80, 1, '/api/placeholder/product/33', '烟酰胺+透明质酸，提亮保湿', 76),
('防晒霜SPF50', 13, 1990, 120, 2, '/api/placeholder/product/34', '清爽不油腻，防水防汗，50ml', 156),
('眼霜淡化细纹15g', 13, 2490, 60, 1, '/api/placeholder/product/35', '胜肽成分，紧致眼周，淡化黑眼圈', 54),
-- 美妆护肤-彩妆 (36-40)
('口红哑光雾面', 14, 1290, 200, 3, '/api/placeholder/product/36', '丝绒质地，持久不脱色，多色可选', 234),
('气垫BB霜', 14, 1990, 100, 1, '/api/placeholder/product/37', '轻薄遮瑕，自然光泽，含替换芯', 112),
('眉笔防水防汗', 14, 490, 400, 5, '/api/placeholder/product/38', '极细笔芯，自然上色，持久不晕', 345),
('睫毛膏纤长卷翘', 14, 890, 150, 2, '/api/placeholder/product/39', '刷头设计，根根分明，不结块', 187),
('眼影盘12色', 14, 1990, 80, 1, '/api/placeholder/product/40', '哑光+珠光，高显色，大地色系', 95),
-- 美妆护肤-个人护理 (41-44)
('电动牙刷声波款', 15, 2990, 80, 1, '/api/placeholder/product/41', '5种模式，IPX7防水，续航30天', 72),
('洗发水无硅油500ml', 15, 990, 200, 3, '/api/placeholder/product/42', '氨基酸配方，控油蓬松', 178),
('身体乳保湿250ml', 15, 790, 150, 2, '/api/placeholder/product/43', '烟酰胺美白，持久滋润', 145),
('护手霜礼盒5支装', 15, 690, 200, 3, '/api/placeholder/product/44', '5种香型，滋润不油腻', 213),
-- 食品饮料-零食 (45-50)
('坚果礼盒混合装', 16, 1990, 150, 2, '/api/placeholder/product/45', '每日坚果，7种混合，30包装', 198),
('巧克力礼盒装', 16, 1490, 100, 2, '/api/placeholder/product/46', '比利时进口可可，12颗装', 134),
('牛肉干内蒙古风干', 16, 1290, 200, 3, '/api/placeholder/product/47', '手撕风干牛肉，500g装', 267),
('曲奇饼干礼盒', 16, 990, 150, 2, '/api/placeholder/product/48', '黄油曲奇，4种口味，铁盒装', 189),
('果干混合装', 16, 790, 300, 5, '/api/placeholder/product/49', '芒果干+草莓干+蓝莓干，500g', 234),
('薯片大礼包', 16, 590, 400, 5, '/api/placeholder/product/50', '6种口味，12包装', 312),
-- 食品饮料-饮品 (51-54)
('挂耳咖啡礼盒', 17, 1290, 120, 2, '/api/placeholder/product/51', '精品咖啡豆，10包装，多产地', 145),
('花果茶组合装', 17, 890, 200, 3, '/api/placeholder/product/52', '玫瑰+茉莉+桂花，30包', 178),
('蜂蜜柚子茶500g', 17, 690, 150, 2, '/api/placeholder/product/53', '韩国工艺，真实果肉', 198),
('气泡水混合口味', 17, 990, 200, 3, '/api/placeholder/product/54', '0糖0卡，6种口味，12罐装', 223),
-- 食品饮料-保健品 (55-57)
('维生素C片', 18, 790, 200, 3, '/api/placeholder/product/55', '天然VC，100片装，增强免疫', 156),
('鱼油软胶囊', 18, 1990, 80, 1, '/api/placeholder/product/56', '深海鱼油，Omega-3，60粒', 67),
('益生菌粉', 18, 1490, 100, 2, '/api/placeholder/product/57', '100亿活菌，30条装', 89),
-- 户外出行-运动装备 (58-63)
('运动水壶750ml', 19, 790, 200, 3, '/api/placeholder/product/58', 'Tritan材质，防漏设计，刻度标识', 178),
('瑜伽垫加厚10mm', 19, 1490, 100, 1, '/api/placeholder/product/59', 'NBR材质，防滑纹理，送收纳袋', 112),
('跳绳计数款', 19, 490, 300, 5, '/api/placeholder/product/60', '钢丝绳芯，电子计数，可调长度', 245),
('运动毛巾速干', 19, 390, 400, 5, '/api/placeholder/product/61', '冷感速干，吸汗透气，2条装', 289),
('哑铃可调节5kg', 19, 2990, 60, 1, '/api/placeholder/product/62', '包胶哑铃，可拆卸调节重量', 56),
('运动腰包跑步', 19, 590, 200, 3, '/api/placeholder/product/63', '弹力面料，防水拉链，贴身设计', 198),
-- 户外出行-旅行用品 (64-68)
('旅行收纳袋6件套', 20, 790, 200, 3, '/api/placeholder/product/64', '防水面料，分类收纳，节省空间', 167),
('颈枕记忆棉U型', 20, 990, 150, 2, '/api/placeholder/product/65', '慢回弹记忆棉，可拆洗外套', 134),
('便携折叠伞', 20, 690, 300, 5, '/api/placeholder/product/66', '自动开合，防紫外线，8骨抗风', 256),
('行李箱绑带', 20, 290, 500, 10, '/api/placeholder/product/67', '十字打包带，密码锁，加固行李', 345),
('旅行洗漱包', 20, 590, 200, 3, '/api/placeholder/product/68', '防水面料，多隔层，可悬挂', 189),
-- 户外出行-户外工具 (69-71)
('多功能工具刀', 21, 1990, 80, 1, '/api/placeholder/product/69', '11合1功能，不锈钢材质', 67),
('LED手电筒强光', 21, 990, 120, 2, '/api/placeholder/product/70', '3档调光，USB充电，防水', 98),
('指南针户外专业', 21, 490, 200, 3, '/api/placeholder/product/71', '高精度，夜光显示，金属外壳', 134),
-- 日用百货-清洁用品 (72-75)
('洗衣液薰衣草3L', 22, 790, 200, 3, '/api/placeholder/product/72', '深层洁净，持久留香', 234),
('厨房湿巾80抽', 22, 390, 400, 5, '/api/placeholder/product/73', '去油污，食品级成分', 312),
('马桶清洁剂', 22, 290, 500, 10, '/api/placeholder/product/74', '强效去垢，清新香型', 267),
('拖把旋转免手洗', 22, 1990, 80, 1, '/api/placeholder/product/75', '自动脱水，超细纤维拖布', 78),
-- 日用百货-文具办公 (76-80)
('中性笔黑色10支', 23, 190, 800, 10, '/api/placeholder/product/76', '0.5mm笔尖，顺滑书写', 567),
('笔记本A5精装', 23, 390, 400, 5, '/api/placeholder/product/77', '100g纸张，PU皮面，200页', 289),
('桌面日历2025', 23, 290, 300, 5, '/api/placeholder/product/78', '简约设计，月历+记事', 198),
('文件夹A4多层', 23, 490, 200, 3, '/api/placeholder/product/79', '13层分类，风琴式扩展', 156),
('便利贴彩色套装', 23, 190, 600, 10, '/api/placeholder/product/80', '6色组合，强粘性，不留胶', 423),
-- 日用百货-生活杂货 (81-85)
('雨伞长柄自动', 24, 790, 200, 3, '/api/placeholder/product/81', '加大伞面，抗风骨架，自动开合', 167),
('保温饭盒三层', 24, 1290, 100, 2, '/api/placeholder/product/82', '304不锈钢，真空保温6小时', 112),
('环保购物袋折叠', 24, 190, 800, 10, '/api/placeholder/product/83', '防水面料，可折叠收纳', 456),
('钥匙扣创意金属', 24, 290, 500, 10, '/api/placeholder/product/84', '锌合金材质，多款造型', 345),
('毛巾纯棉加厚', 24, 390, 400, 5, '/api/placeholder/product/85', '新疆长绒棉，柔软吸水，2条装', 278),
-- 高积分商品 (86-100)
('蓝牙音箱便携', 7, 5990, 40, 1, '/api/placeholder/product/86', '360度环绕音效，IPX5防水，续航12小时', 34),
('空气炸锅4.5L', 10, 9990, 20, 1, '/api/placeholder/product/87', '无油烹饪，8大菜单，触控面板', 18),
('投影仪家用', 8, 15990, 10, 1, '/api/placeholder/product/88', '1080P高清，自动对焦，内置音箱', 8),
('按摩枕颈椎', 11, 3990, 50, 1, '/api/placeholder/product/89', '揉捏+热敷，3D仿真按摩', 45),
('电动剃须刀', 15, 4990, 40, 1, '/api/placeholder/product/90', '三刀头浮动，全身水洗，USB充电', 38),
('保温壶大容量2L', 10, 2490, 80, 1, '/api/placeholder/product/91', '316不锈钢，24小时保温', 67),
('化妆镜LED带灯', 14, 1290, 100, 2, '/api/placeholder/product/92', '3色光源，10倍放大镜，触控调光', 89),
('运动蓝牙耳机', 9, 3490, 60, 1, '/api/placeholder/product/93', '挂耳式，防水防汗，续航10小时', 52),
('电子秤厨房精准', 10, 590, 200, 3, '/api/placeholder/product/94', '0.1g精度，不锈钢面板，自动去皮', 178),
('懒人沙发豆袋', 11, 4990, 30, 1, '/api/placeholder/product/95', 'EPP填充，可拆洗外套，多色可选', 25),
('迷你缝纫机', 24, 2990, 40, 1, '/api/placeholder/product/96', '家用小型，双线缝纫，脚踏控制', 32),
('望远镜高倍高清', 21, 3990, 30, 1, '/api/placeholder/product/97', '10x42倍率，BAK4棱镜，防水防雾', 28),
('帐篷双人户外', 21, 7990, 15, 1, '/api/placeholder/product/98', '双层防雨，铝合金杆，3秒速开', 12),
('咖啡机胶囊式', 10, 12990, 10, 1, '/api/placeholder/product/99', '19bar高压萃取，一键操作', 9),
('扫地机器人', 24, 19990, 5, 1, '/api/placeholder/product/100', '激光导航，扫拖一体，APP控制', 4);
USE point_mall;

-- ==================== 地址数据 ====================
INSERT INTO `address` (user_id, receiver_name, receiver_phone, province, city, district, detail, is_default) VALUES
(3, '张三', '13900000001', '北京市', '北京市', '朝阳区', '建国路88号SOHO现代城A座1001', 1),
(3, '张三', '13900000001', '上海市', '上海市', '浦东新区', '陆家嘴环路1000号', 0),
(4, '李四', '13900000002', '广东省', '深圳市', '南山区', '科技园南路1号', 1),
(5, '王五', '13900000003', '浙江省', '杭州市', '西湖区', '文三路388号', 1),
(6, '赵六', '13900000004', '江苏省', '南京市', '鼓楼区', '中山北路200号', 1),
(8, '周八', '13900000008', '北京市', '北京市', '海淀区', '中关村大街1号', 1),
(10, '吴十', '13900000010', '上海市', '上海市', '静安区', '南京西路1000号', 1),
(12, '用户12', '13900000012', '广东省', '广州市', '天河区', '体育西路100号', 1),
(14, '用户14', '13900000014', '湖北省', '武汉市', '洪山区', '光谷大道1号', 1),
(15, '用户15', '13900000015', '湖南省', '长沙市', '岳麓区', '麓山南路1号', 1),
(16, '用户16', '13900000016', '福建省', '厦门市', '思明区', '中山路100号', 1),
(17, '用户17', '13900000017', '山东省', '青岛市', '市南区', '香港中路100号', 1),
(18, '用户18', '13900000018', '辽宁省', '大连市', '中山区', '人民路100号', 1),
(19, '用户19', '13900000019', '河北省', '石家庄市', '长安区', '中山东路100号', 1),
(20, '用户20', '13900000020', '安徽省', '合肥市', '蜀山区', '长江西路100号', 1),
(21, '用户21', '13900000021', '江西省', '南昌市', '东湖区', '八一大道100号', 1),
(22, '用户22', '13900000022', '云南省', '昆明市', '五华区', '东风西路100号', 1);

-- ==================== 游戏奖品配置 ====================
INSERT INTO `game_prize` (game_type, name, points, probability, icon, sort_order) VALUES
(1, '50积分', 50, 25, '🎯', 1),
(1, '100积分', 100, 20, '💰', 2),
(1, '200积分', 200, 15, '🎁', 3),
(1, '500积分', 500, 5, '💎', 4),
(1, '100抵扣券', 100, 10, '🎫', 5),
(1, '翻倍卡', 0, 5, '🃏', 6),
(1, '谢谢参与', 0, 15, '😊', 7),
(1, '300积分', 300, 5, '🏆', 8),
(2, '200积分', 200, 30, '💰', 1),
(2, '500积分', 500, 20, '💎', 2),
(2, '800积分', 800, 15, '🎁', 3),
(2, '1000积分', 1000, 10, '🏆', 4),
(2, '新品优先兑换权', 0, 15, '🎫', 5),
(2, '300积分', 300, 10, '🎯', 6);

-- ==================== 任务数据 ====================
INSERT INTO `task` (name, description, type, reward_points, target_count, action) VALUES
('每日签到', '完成每日签到', 1, 50, 1, 'sign'),
('浏览商品', '浏览3个商品详情页', 1, 30, 3, 'browse'),
('分享商品', '分享1个商品给好友', 1, 50, 1, 'share'),
('参与抽奖', '参与1次抽奖游戏', 1, 20, 1, 'game'),
('邀请好友', '邀请1位好友注册', 2, 300, 1, 'invite'),
('兑换商品', '兑换1件商品', 2, 100, 1, 'exchange'),
('完成每日任务', '完成5次每日任务', 2, 200, 5, 'daily_complete');

-- ==================== 秒杀配置 ====================
INSERT INTO `seckill_config` (product_id, seckill_points, seckill_stock, sold_count, time_slot) VALUES
(5, 1490, 10, 3, '10:00'),
(14, 1990, 5, 1, '10:00'),
(23, 1490, 8, 2, '16:00'),
(45, 990, 15, 5, '16:00'),
(86, 2990, 5, 0, '20:00'),
(89, 1990, 8, 1, '20:00');

-- ==================== 标记新品 ====================
UPDATE `product` SET `is_new` = 1 WHERE id IN (1, 5, 9, 14, 15, 22, 30, 45, 60, 75, 86, 89, 95, 100);

-- ==================== LV6幸运用户专属券初始数据 ====================
INSERT INTO `coupon` (user_id, name, type, value, status, expire_at) VALUES
(6, '至尊专属幸运券', 1, 500, 0, DATE_ADD(NOW(), INTERVAL 30 DAY)),
(16, '至尊专属幸运券', 1, 500, 0, DATE_ADD(NOW(), INTERVAL 30 DAY)),
(18, '至尊专属幸运券', 1, 500, 0, DATE_ADD(NOW(), INTERVAL 30 DAY));

-- ==================== 收藏数据 ====================
INSERT INTO `favorite` (user_id, product_id) VALUES
(3, 5), (3, 9), (3, 14), (3, 23), (3, 86),
(4, 3), (4, 22), (4, 31), (4, 45), (4, 88),
(6, 17), (6, 34), (6, 52),
(8, 9), (8, 23), (8, 59), (8, 62),
(10, 31), (10, 37), (10, 52), (10, 66),
(14, 86), (14, 87), (14, 88), (14, 93), (14, 95), (14, 100),
(18, 88), (18, 95), (18, 99), (18, 100);

-- ==================== 购物车数据 ====================
INSERT INTO `cart` (user_id, product_id, quantity, checked) VALUES
(3, 9, 1, 1), (3, 45, 2, 1), (3, 66, 1, 0),
(4, 23, 1, 1), (4, 52, 3, 1),
(5, 4, 1, 1), (5, 7, 2, 1), (5, 50, 1, 1),
(8, 14, 1, 1), (8, 86, 1, 0),
(10, 24, 1, 1), (10, 89, 1, 1),
(12, 31, 2, 1), (12, 41, 1, 1),
(19, 5, 1, 1), (19, 17, 1, 1),
(20, 48, 2, 1), (20, 52, 1, 1),
(21, 59, 1, 1), (21, 62, 1, 1),
(22, 15, 1, 1), (22, 93, 1, 1);

-- ==================== 搜索历史 ====================
INSERT INTO `search_history` (user_id, keyword) VALUES
(3, '无线充电器'), (3, '键盘'), (3, '蓝牙耳机'), (3, '面膜'),
(4, '机械键盘'), (4, '手环'), (4, '坚果'),
(5, '手机壳'), (5, '数据线'),
(8, '枕头'), (8, '瑜伽垫'), (8, '运动'),
(10, '面膜'), (10, '花果茶'), (10, '眉笔'),
(14, '音箱'), (14, '投影仪'), (14, '空气炸锅'),
(18, '扫地机器人'), (18, '咖啡机'), (18, '投影仪');

-- ==================== 物流节点数据 ====================
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(1, '快件已签收，签收人：本人签收', '2026-01-18 14:30:00'),
(1, '快件正在派送中，快递员：王师傅 13800001111', '2026-01-18 09:00:00'),
(1, '快件已到达【北京朝阳营业部】', '2026-01-17 22:00:00'),
(1, '快件已从【深圳转运中心】发出', '2026-01-16 18:00:00'),
(1, '商家已发货，顺丰速运', '2026-01-16 10:00:00'),
(4, '快件已签收，签收人：前台代收', '2026-01-15 16:00:00'),
(4, '快件正在派送中', '2026-01-15 08:30:00'),
(4, '快件已到达【深圳南山营业部】', '2026-01-14 20:00:00'),
(4, '快件已从【上海转运中心】发出', '2026-01-13 15:00:00'),
(4, '商家已发货，京东物流', '2026-01-12 10:00:00'),
(10, '快件已签收，签收人：本人签收', '2026-01-12 11:00:00'),
(10, '快件正在派送中', '2026-01-12 08:00:00'),
(10, '快件已到达【北京海淀营业部】', '2026-01-11 21:00:00'),
(10, '商家已发货，顺丰速运', '2026-01-08 11:00:00'),
(20, '快件已签收，签收人：本人签收', '2026-01-19 15:00:00'),
(20, '快件正在派送中', '2026-01-19 09:00:00'),
(20, '快件已到达【武汉洪山营业部】', '2026-01-18 20:00:00'),
(20, '商家已发货，顺丰速运', '2026-01-15 10:00:00'),
(30, '快件已签收，签收人：本人签收', '2026-01-05 14:00:00'),
(30, '快件正在派送中', '2026-01-05 08:30:00'),
(30, '快件已到达【大连中山营业部】', '2026-01-04 22:00:00'),
(30, '商家已发货，顺丰速运', '2026-01-01 10:00:00');

-- ==================== 助力记录 ====================
INSERT INTO `help` (user_id, help_code, help_count, status, reward_points) VALUES
(3, 'HELP000001', 3, 1, 100),
(4, 'HELP000002', 2, 0, 100),
(8, 'HELP000003', 3, 1, 100),
(10, 'HELP000004', 1, 0, 100),
(14, 'HELP000005', 3, 1, 100);

INSERT INTO `help_assist` (help_id, assist_user_id, assist_points) VALUES
(1, 4, 10), (1, 5, 10), (1, 6, 10),
(2, 3, 10), (2, 8, 10),
(3, 10, 10), (3, 12, 10), (3, 14, 10),
(4, 3, 10),
(5, 18, 10), (5, 17, 10), (5, 16, 10);

-- ==================== 售后记录 ====================
INSERT INTO `after_sale` (order_id, user_id, type, reason, status, refund_points) VALUES
(9, 6, 1, '商品与描述不符，申请退货退积分', 1, 790),
(25, 15, 1, '收到商品有破损，申请退货', 0, 1490);
USE point_mall;

-- ==================== 积分记录 (80+条) ====================
INSERT INTO `point_record` (user_id, points, type, description, expire_at, created_at) VALUES
(3, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-15 08:00:00'),
(3, 50, 1, '每日签到奖励', '2026-08-02', '2026-01-16 08:30:00'),
(3, 50, 1, '每日签到奖励', '2026-08-03', '2026-01-17 09:00:00'),
(3, 250, 1, '每日签到+连续7天奖励', '2026-08-04', '2026-01-18 08:15:00'),
(3, 300, 2, '邀请好友注册奖励', '2026-08-05', '2026-01-19 10:00:00'),
(3, 100, 8, '完善手机号奖励', '2026-08-06', '2026-01-20 11:00:00'),
(3, -1990, 5, '兑换商品: 无线充电器10W', NULL, '2026-01-21 14:00:00'),
(3, 200, 4, '大转盘抽奖: 200积分', '2026-08-07', '2026-01-22 15:00:00'),
(3, 30, 3, '完成任务: 浏览商品', '2026-08-08', '2026-01-23 16:00:00'),
(3, 50, 3, '完成任务: 分享商品', '2026-08-09', '2026-01-24 17:00:00'),
(4, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-10 08:00:00'),
(4, 100, 1, '每日签到翻倍(积分翻倍日)', '2026-08-02', '2026-01-11 08:00:00'),
(4, -4990, 5, '兑换商品: 机械键盘青轴87键', NULL, '2026-01-12 10:00:00'),
(4, -2990, 5, '兑换商品: 智能手环运动版', NULL, '2026-01-13 11:00:00'),
(4, 500, 4, '大转盘抽奖: 500积分', '2026-08-03', '2026-01-14 12:00:00'),
(4, 300, 2, '邀请好友注册奖励', '2026-08-04', '2026-01-15 13:00:00'),
(4, 200, 9, '晒单审核通过奖励', '2026-08-05', '2026-01-16 14:00:00'),
(4, -990, 5, '兑换商品: USB扩展坞4口', NULL, '2026-01-17 15:00:00'),
(5, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-01 08:00:00'),
(5, 100, 8, '完善手机号奖励', '2026-08-02', '2026-02-02 09:00:00'),
(6, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-01 08:00:00'),
(6, 50, 1, '每日签到奖励', '2026-08-02', '2026-01-02 08:00:00'),
(6, 50, 1, '每日签到奖励', '2026-08-03', '2026-01-03 08:00:00'),
(6, 50, 1, '每日签到奖励', '2026-08-04', '2026-01-04 08:00:00'),
(6, 250, 1, '每日签到+连续7天奖励', '2026-08-05', '2026-01-07 08:00:00'),
(6, -1290, 5, '兑换商品: 不锈钢保温杯500ml', NULL, '2026-01-08 10:00:00'),
(6, 300, 2, '邀请好友注册奖励', '2026-08-06', '2026-01-09 11:00:00'),
(7, 50, 3, '完成任务: 分享商品', '2026-08-01', '2026-01-20 10:00:00'),
(7, 50, 3, '完成任务: 分享商品', '2026-08-02', '2026-01-21 10:00:00'),
(7, 200, 9, '晒单审核通过奖励', '2026-08-03', '2026-01-22 11:00:00'),
(8, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-05 08:00:00'),
(8, 100, 3, '完成任务: 兑换商品', '2026-08-02', '2026-01-06 09:00:00'),
(8, 200, 3, '完成任务: 完成5次每日任务', '2026-08-03', '2026-01-07 10:00:00'),
(8, -2990, 5, '兑换商品: 记忆棉枕头', NULL, '2026-01-08 11:00:00'),
(8, 300, 4, '大转盘抽奖: 300积分', '2026-08-04', '2026-01-09 12:00:00'),
(9, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-10 08:00:00'),
(9, 50, 1, '每日签到奖励', '2026-08-02', '2026-02-11 08:00:00'),
(10, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-01 08:00:00'),
(10, 200, 9, '晒单审核通过奖励', '2026-08-02', '2026-01-02 09:00:00'),
(10, 200, 9, '晒单审核通过奖励', '2026-08-03', '2026-01-05 10:00:00'),
(10, -1490, 5, '兑换商品: 补水面膜20片装', NULL, '2026-01-06 11:00:00'),
(10, 500, 4, '大转盘抽奖: 500积分', '2026-08-04', '2026-01-07 12:00:00'),
(10, 100, 10, '好友助力完成奖励', '2026-08-05', '2026-01-08 13:00:00'),
(11, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-15 08:00:00'),
(11, 300, 2, '邀请好友注册奖励', '2026-08-02', '2026-02-16 09:00:00'),
(12, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-20 08:00:00'),
(12, 100, 1, '每日签到翻倍(积分翻倍日)', '2026-08-02', '2026-01-25 08:00:00'),
(12, -990, 5, '兑换商品: 洁面慕斯氨基酸', NULL, '2026-01-26 10:00:00'),
(13, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-01 08:00:00'),
(13, 30, 3, '完成任务: 浏览商品', '2026-08-02', '2026-02-02 09:00:00'),
(14, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-10 08:00:00'),
(14, 50, 1, '每日签到奖励', '2026-08-02', '2026-01-11 08:00:00'),
(14, 250, 1, '每日签到+连续7天奖励', '2026-08-03', '2026-01-14 08:00:00'),
(14, -5990, 5, '兑换商品: 蓝牙音箱便携', NULL, '2026-01-15 10:00:00'),
(14, -9990, 5, '兑换商品: 空气炸锅4.5L', NULL, '2026-01-16 11:00:00'),
(14, 300, 2, '邀请好友注册奖励', '2026-08-04', '2026-01-17 10:00:00'),
(14, 200, 9, '晒单审核通过奖励', '2026-08-05', '2026-01-23 14:00:00'),
(14, -2490, 5, '兑换商品: LED台灯护眼款', NULL, '2026-01-25 10:00:00'),
(15, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-08 08:00:00'),
(15, 100, 3, '完成任务: 兑换商品', '2026-08-02', '2026-01-09 09:00:00'),
(15, -2990, 5, '兑换商品: 电动牙刷声波款', NULL, '2026-01-10 10:00:00'),
(15, 200, 4, '大转盘抽奖: 200积分', '2026-08-03', '2026-01-11 11:00:00'),
(15, -790, 5, '兑换商品: 花果茶组合装', NULL, '2026-01-26 11:00:00'),
(16, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-18 08:00:00'),
(16, 50, 1, '每日签到奖励', '2026-08-02', '2026-01-19 08:00:00'),
(16, -790, 5, '兑换商品: 花果茶组合装', NULL, '2026-01-20 10:00:00'),
(16, 300, 2, '邀请好友注册奖励', '2026-08-03', '2026-01-21 10:00:00'),
(17, 50, 1, '每日签到奖励', '2026-08-01', '2026-01-12 08:00:00'),
(17, 100, 1, '每日签到翻倍(积分翻倍日)', '2026-08-02', '2026-01-13 08:00:00'),
(17, -4990, 5, '兑换商品: 纯棉四件套', NULL, '2026-01-15 10:00:00'),
(17, 200, 9, '晒单审核通过奖励', '2026-08-03', '2026-01-25 14:00:00'),
(17, -1990, 5, '兑换商品: 气垫BB霜', NULL, '2026-01-27 10:00:00'),
(18, 50, 1, '每日签到奖励', '2026-08-01', '2025-12-28 08:00:00'),
(18, 250, 1, '每日签到+连续7天奖励', '2026-08-02', '2026-01-01 08:00:00'),
(18, -15990, 5, '兑换商品: 投影仪家用', NULL, '2026-01-01 10:00:00'),
(18, -19990, 5, '兑换商品: 扫地机器人', NULL, '2026-01-02 11:00:00'),
(18, 1000, 7, '幸运用户赠送积分', '2026-08-03', '2026-02-01 10:00:00'),
(19, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-01 08:00:00'),
(19, 50, 1, '每日签到奖励', '2026-08-02', '2026-02-02 08:00:00'),
(19, -1290, 5, '兑换商品: 不锈钢保温杯500ml', NULL, '2026-02-03 10:00:00'),
(19, 300, 2, '邀请好友注册奖励', '2026-08-03', '2026-02-04 10:00:00'),
(20, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-01 08:00:00'),
(20, 100, 8, '完善手机号奖励', '2026-08-02', '2026-02-02 09:00:00'),
(20, -990, 5, '兑换商品: 洁面慕斯氨基酸', NULL, '2026-02-03 10:00:00'),
(21, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-03 08:00:00'),
(21, 100, 3, '完成任务: 兑换商品', '2026-08-02', '2026-02-04 09:00:00'),
(21, -2990, 5, '兑换商品: 电动牙刷声波款', NULL, '2026-02-05 10:00:00'),
(21, 200, 4, '大转盘抽奖: 200积分', '2026-08-03', '2026-02-06 11:00:00'),
(22, 50, 1, '每日签到奖励', '2026-08-01', '2026-02-01 08:00:00'),
(22, 250, 1, '每日签到+连续7天奖励', '2026-08-02', '2026-02-02 08:00:00'),
(22, -4990, 5, '兑换商品: 机械键盘青轴87键', NULL, '2026-02-03 10:00:00'),
(22, -2990, 5, '兑换商品: 智能手环运动版', NULL, '2026-02-04 11:00:00'),
(22, 500, 4, '大转盘抽奖: 500积分', '2026-08-03', '2026-02-05 12:00:00'),
(22, 200, 9, '晒单审核通过奖励', '2026-08-04', '2026-02-06 14:00:00');

-- ==================== 即将过期的积分记录（用于测试延长有效期功能） ====================
INSERT INTO `point_record` (user_id, points, type, description, expire_at, created_at) VALUES
(3, 200, 7, '系统赠送积分', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 170 DAY)),
(3, 150, 7, '活动赠送积分', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 160 DAY)),
(3, 100, 7, '补偿积分', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 175 DAY)),
(4, 300, 7, '系统赠送积分', DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 165 DAY)),
(8, 250, 7, '活动赠送积分', DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 155 DAY));
USE point_mall;

-- ==================== 订单数据 (50条) ====================
INSERT INTO `order` (order_no, user_id, total_points, status, receiver_name, receiver_phone, receiver_address, logistics_company, logistics_no, created_at) VALUES
('20260115140001123456', 3, 1990, 2, '张三', '13900000001', '北京市北京市朝阳区建国路88号SOHO现代城A座1001', '顺丰速运', 'SF1234567890', '2026-01-15 14:00:00'),
('20260116100002234567', 3, 990, 1, '张三', '13900000001', '北京市北京市朝阳区建国路88号SOHO现代城A座1001', '中通快递', 'ZT9876543210', '2026-01-16 10:00:00'),
('20260117110003345678', 3, 490, 0, '张三', '13900000001', '上海市上海市浦东新区陆家嘴环路1000号', '', '', '2026-01-17 11:00:00'),
('20260112100004456789', 4, 4990, 2, '李四', '13900000002', '广东省深圳市南山区科技园南路1号', '京东物流', 'JD1111111111', '2026-01-12 10:00:00'),
('20260113110005567890', 4, 2990, 2, '李四', '13900000002', '广东省深圳市南山区科技园南路1号', '顺丰速运', 'SF2222222222', '2026-01-13 11:00:00'),
('20260114120006678901', 4, 990, 1, '李四', '13900000002', '广东省深圳市南山区科技园南路1号', '圆通速递', 'YT3333333333', '2026-01-14 12:00:00'),
('20260115130007789012', 4, 1490, 0, '李四', '13900000002', '广东省深圳市南山区科技园南路1号', '', '', '2026-01-15 13:00:00'),
('20260108100008890123', 6, 1290, 2, '赵六', '13900000004', '江苏省南京市鼓楼区中山北路200号', '韵达快递', 'YD4444444444', '2026-01-08 10:00:00'),
('20260109110009901234', 6, 790, 3, '赵六', '13900000004', '江苏省南京市鼓楼区中山北路200号', '', '', '2026-01-09 11:00:00'),
('20260108110010012345', 8, 2990, 2, '周八', '13900000008', '北京市北京市海淀区中关村大街1号', '顺丰速运', 'SF5555555555', '2026-01-08 11:00:00'),
('20260109120011123456', 8, 1990, 1, '周八', '13900000008', '北京市北京市海淀区中关村大街1号', '中通快递', 'ZT6666666666', '2026-01-09 12:00:00'),
('20260110130012234567', 8, 490, 0, '周八', '13900000008', '北京市北京市海淀区中关村大街1号', '', '', '2026-01-10 13:00:00'),
('20260106110013345678', 10, 1490, 2, '吴十', '13900000010', '上海市上海市静安区南京西路1000号', '顺丰速运', 'SF7777777777', '2026-01-06 11:00:00'),
('20260107120014456789', 10, 2990, 1, '吴十', '13900000010', '上海市上海市静安区南京西路1000号', '京东物流', 'JD8888888888', '2026-01-07 12:00:00'),
('20260108130015567890', 10, 790, 0, '吴十', '13900000010', '上海市上海市静安区南京西路1000号', '', '', '2026-01-08 13:00:00'),
('20260201100016678901', 5, 490, 0, '王五', '13900000003', '浙江省杭州市西湖区文三路388号', '', '', '2026-02-01 10:00:00'),
('20260120100017789012', 12, 990, 2, '用户12', '13900000012', '广东省广州市天河区体育西路100号', '圆通速递', 'YT9999999999', '2026-01-20 10:00:00'),
('20260121110018890123', 12, 1290, 1, '用户12', '13900000012', '广东省广州市天河区体育西路100号', '韵达快递', 'YD1010101010', '2026-01-21 11:00:00'),
('20260201100019901234', 13, 590, 0, '用户13', '13900000013', '四川省成都市武侯区天府大道100号', '', '', '2026-02-01 10:00:00'),
('20260115100020012345', 14, 5990, 2, '用户14', '13900000014', '湖北省武汉市洪山区光谷大道1号', '顺丰速运', 'SF1212121212', '2026-01-15 10:00:00'),
('20260116110021123456', 14, 9990, 2, '用户14', '13900000014', '湖北省武汉市洪山区光谷大道1号', '京东物流', 'JD1313131313', '2026-01-16 11:00:00'),
('20260117120022234567', 14, 3990, 1, '用户14', '13900000014', '湖北省武汉市洪山区光谷大道1号', '中通快递', 'ZT1414141414', '2026-01-17 12:00:00'),
('20260118130023345678', 14, 1990, 0, '用户14', '13900000014', '湖北省武汉市洪山区光谷大道1号', '', '', '2026-01-18 13:00:00'),
('20260110100024456789', 15, 2990, 2, '用户15', '13900000015', '湖南省长沙市岳麓区麓山南路1号', '顺丰速运', 'SF1515151515', '2026-01-10 10:00:00'),
('20260111110025567890', 15, 1490, 4, '用户15', '13900000015', '湖南省长沙市岳麓区麓山南路1号', '圆通速递', 'YT1616161616', '2026-01-11 11:00:00'),
('20260120100026678901', 16, 790, 2, '用户16', '13900000016', '福建省厦门市思明区中山路100号', '韵达快递', 'YD1717171717', '2026-01-20 10:00:00'),
('20260121110027789012', 16, 1990, 0, '用户16', '13900000016', '福建省厦门市思明区中山路100号', '', '', '2026-01-21 11:00:00'),
('20260115100028890123', 17, 4990, 2, '用户17', '13900000017', '山东省青岛市市南区香港中路100号', '顺丰速运', 'SF1818181818', '2026-01-15 10:00:00'),
('20260116110029901234', 17, 2490, 1, '用户17', '13900000017', '山东省青岛市市南区香港中路100号', '京东物流', 'JD1919191919', '2026-01-16 11:00:00'),
('20260101100030012345', 18, 15990, 2, '用户18', '13900000018', '辽宁省大连市中山区人民路100号', '顺丰速运', 'SF2020202020', '2026-01-01 10:00:00'),
('20260102110031123456', 18, 19990, 2, '用户18', '13900000018', '辽宁省大连市中山区人民路100号', '京东物流', 'JD2121212121', '2026-01-02 11:00:00'),
('20260203100032234567', 19, 1290, 2, '用户19', '13900000019', '河北省石家庄市长安区中山东路100号', '顺丰速运', 'SF2323232323', '2026-02-03 10:00:00'),
('20260204110033345678', 19, 790, 1, '用户19', '13900000019', '河北省石家庄市长安区中山东路100号', '中通快递', 'ZT2424242424', '2026-02-04 11:00:00'),
('20260205120034456789', 19, 490, 0, '用户19', '13900000019', '河北省石家庄市长安区中山东路100号', '', '', '2026-02-05 12:00:00'),
('20260203100035567890', 20, 990, 2, '用户20', '13900000020', '安徽省合肥市蜀山区长江西路100号', '韵达快递', 'YD2525252525', '2026-02-03 10:00:00'),
('20260204110036678901', 20, 1490, 0, '用户20', '13900000020', '安徽省合肥市蜀山区长江西路100号', '', '', '2026-02-04 11:00:00'),
('20260205100037789012', 21, 2990, 2, '用户21', '13900000021', '江西省南昌市东湖区八一大道100号', '顺丰速运', 'SF2626262626', '2026-02-05 10:00:00'),
('20260206110038890123', 21, 1990, 1, '用户21', '13900000021', '江西省南昌市东湖区八一大道100号', '京东物流', 'JD2727272727', '2026-02-06 11:00:00'),
('20260207120039901234', 21, 790, 0, '用户21', '13900000021', '江西省南昌市东湖区八一大道100号', '', '', '2026-02-07 12:00:00'),
('20260203100040012345', 22, 4990, 2, '用户22', '13900000022', '云南省昆明市五华区东风西路100号', '顺丰速运', 'SF2828282828', '2026-02-03 10:00:00'),
('20260204110041123456', 22, 2990, 2, '用户22', '13900000022', '云南省昆明市五华区东风西路100号', '京东物流', 'JD2929292929', '2026-02-04 11:00:00'),
('20260205120042234567', 22, 1490, 1, '用户22', '13900000022', '云南省昆明市五华区东风西路100号', '圆通速递', 'YT3030303030', '2026-02-05 12:00:00'),
('20260206130043345678', 22, 590, 0, '用户22', '13900000022', '云南省昆明市五华区东风西路100号', '', '', '2026-02-06 13:00:00'),
('20260120100044456789', 3, 2990, 2, '张三', '13900000001', '北京市北京市朝阳区建国路88号SOHO现代城A座1001', '顺丰速运', 'SF3131313131', '2026-01-20 10:00:00'),
('20260121110045567890', 3, 1290, 1, '张三', '13900000001', '北京市北京市朝阳区建国路88号SOHO现代城A座1001', '中通快递', 'ZT3232323232', '2026-01-21 11:00:00'),
('20260122100046678901', 8, 1490, 2, '周八', '13900000008', '北京市北京市海淀区中关村大街1号', '韵达快递', 'YD3333333333', '2026-01-22 10:00:00'),
('20260123110047789012', 10, 990, 2, '吴十', '13900000010', '上海市上海市静安区南京西路1000号', '圆通速递', 'YT3434343434', '2026-01-23 11:00:00'),
('20260125100048890123', 14, 2490, 2, '用户14', '13900000014', '湖北省武汉市洪山区光谷大道1号', '顺丰速运', 'SF3535353535', '2026-01-25 10:00:00'),
('20260126110049901234', 15, 790, 2, '用户15', '13900000015', '湖南省长沙市岳麓区麓山南路1号', '京东物流', 'JD3636363636', '2026-01-26 11:00:00'),
('20260127100050012345', 17, 1990, 2, '用户17', '13900000017', '山东省青岛市市南区香港中路100号', '顺丰速运', 'SF3737373737', '2026-01-27 10:00:00');

-- ==================== 订单项 ====================
INSERT INTO `order_item` (order_id, product_id, product_name, product_image, points_price, quantity) VALUES
(1, 3, '无线充电器10W', '/api/placeholder/product/3', 1990, 1),
(2, 10, 'USB扩展坞4口', '/api/placeholder/product/10', 990, 1),
(3, 4, '手机支架桌面款', '/api/placeholder/product/4', 490, 1),
(4, 9, '机械键盘青轴87键', '/api/placeholder/product/9', 4990, 1),
(5, 14, '智能手环运动版', '/api/placeholder/product/14', 3990, 1),
(6, 10, 'USB扩展坞4口', '/api/placeholder/product/10', 990, 1),
(7, 14, '智能手环运动版', '/api/placeholder/product/14', 1490, 1),
(8, 17, '不锈钢保温杯500ml', '/api/placeholder/product/17', 1290, 1),
(9, 19, '硅胶厨房铲套装', '/api/placeholder/product/19', 790, 1),
(10, 23, '记忆棉枕头', '/api/placeholder/product/23', 2990, 1),
(11, 22, '便携榨汁杯', '/api/placeholder/product/22', 1990, 1),
(12, 4, '手机支架桌面款', '/api/placeholder/product/4', 490, 1),
(13, 31, '补水面膜20片装', '/api/placeholder/product/31', 1490, 1),
(14, 23, '记忆棉枕头', '/api/placeholder/product/23', 2990, 1),
(15, 52, '花果茶组合装', '/api/placeholder/product/52', 890, 1),
(16, 4, '手机支架桌面款', '/api/placeholder/product/4', 490, 1),
(17, 32, '洁面慕斯氨基酸', '/api/placeholder/product/32', 990, 1),
(18, 17, '不锈钢保温杯500ml', '/api/placeholder/product/17', 1290, 1),
(19, 37, '气垫BB霜', '/api/placeholder/product/37', 590, 1),
(20, 86, '蓝牙音箱便携', '/api/placeholder/product/86', 5990, 1),
(21, 87, '空气炸锅4.5L', '/api/placeholder/product/87', 9990, 1),
(22, 89, '按摩枕颈椎', '/api/placeholder/product/89', 3990, 1),
(23, 41, '电动牙刷声波款', '/api/placeholder/product/41', 1990, 1),
(24, 41, '电动牙刷声波款', '/api/placeholder/product/41', 2990, 1),
(25, 31, '补水面膜20片装', '/api/placeholder/product/31', 1490, 1),
(26, 52, '花果茶组合装', '/api/placeholder/product/52', 890, 1),
(27, 50, '薯片大礼包', '/api/placeholder/product/50', 590, 1),
(28, 24, '纯棉四件套', '/api/placeholder/product/24', 4990, 1),
(29, 26, 'LED台灯护眼款', '/api/placeholder/product/26', 2490, 1),
(30, 88, '投影仪家用', '/api/placeholder/product/88', 15990, 1),
(31, 100, '扫地机器人', '/api/placeholder/product/100', 19990, 1),
(32, 17, '不锈钢保温杯500ml', '/api/placeholder/product/17', 1290, 1),
(33, 52, '花果茶组合装', '/api/placeholder/product/52', 890, 1),
(34, 4, '手机支架桌面款', '/api/placeholder/product/4', 490, 1),
(35, 32, '洁面慕斯氨基酸', '/api/placeholder/product/32', 990, 1),
(36, 14, '智能手环运动版', '/api/placeholder/product/14', 1490, 1),
(37, 41, '电动牙刷声波款', '/api/placeholder/product/41', 2990, 1),
(38, 22, '便携榨汁杯', '/api/placeholder/product/22', 1990, 1),
(39, 17, '不锈钢保温杯500ml', '/api/placeholder/product/17', 790, 1),
(40, 9, '机械键盘青轴87键', '/api/placeholder/product/9', 4990, 1),
(41, 14, '智能手环运动版', '/api/placeholder/product/14', 2990, 1),
(42, 26, 'LED台灯护眼款', '/api/placeholder/product/26', 1490, 1),
(43, 50, '薯片大礼包', '/api/placeholder/product/50', 590, 1),
(44, 5, '蓝牙耳机入耳式', '/api/placeholder/product/5', 2990, 1),
(45, 17, '不锈钢保温杯500ml', '/api/placeholder/product/17', 1290, 1),
(46, 14, '智能手环运动版', '/api/placeholder/product/14', 1490, 1),
(47, 10, 'USB扩展坞4口', '/api/placeholder/product/10', 990, 1),
(48, 86, '蓝牙音箱便携', '/api/placeholder/product/86', 2490, 1),
(49, 52, '花果茶组合装', '/api/placeholder/product/52', 890, 1),
(50, 24, '纯棉四件套', '/api/placeholder/product/24', 1990, 1);
USE point_mall;

-- ==================== 评价数据 (80+条) ====================
INSERT INTO `comment` (user_id, product_id, order_id, content, images, rating, created_at) VALUES
(3, 3, 1, '充电速度很快，质量不错，值得兑换！', '/api/placeholder/img/0', 5, '2026-01-20 10:00:00'),
(3, 10, 2, 'USB接口很稳定，传输速度快', '/api/placeholder/img/0', 5, '2026-01-21 11:00:00'),
(4, 9, 4, '手感超棒，打字声音很清脆，程序员必备', '/api/placeholder/img/0', 5, '2026-01-18 10:00:00'),
(4, 14, 5, '运动时佩戴很舒适，数据也很准确', '/api/placeholder/img/0', 4, '2026-01-19 11:00:00'),
(6, 17, 8, '保温效果很好，12小时后还是温的', '/api/placeholder/img/0', 5, '2026-01-15 10:00:00'),
(8, 23, 10, '睡眠质量明显提升，推荐给大家', '/api/placeholder/img/0', 5, '2026-01-15 11:00:00'),
(10, 31, 13, '面膜很服帖，补水效果明显', '/api/placeholder/img/0', 5, '2026-01-12 10:00:00'),
(12, 32, 17, '泡沫很细腻，洗完脸不紧绷', '/api/placeholder/img/0', 4, '2026-01-25 10:00:00'),
(14, 86, 20, '音质超出预期，低音很有力', '/api/placeholder/img/0', 5, '2026-01-20 10:00:00'),
(14, 87, 21, '炸鸡翅超好吃，无油更健康', '/api/placeholder/img/0', 5, '2026-01-22 11:00:00'),
(15, 41, 24, '刷得很干净，续航也很持久', '/api/placeholder/img/0', 5, '2026-01-16 10:00:00'),
(16, 52, 26, '花果茶味道很好，办公室必备', '/api/placeholder/img/0', 4, '2026-01-25 10:00:00'),
(17, 24, 28, '面料很舒服，睡觉很舒适', '/api/placeholder/img/0', 5, '2026-01-20 10:00:00'),
(18, 88, 30, '画面清晰，在家看电影太爽了', '/api/placeholder/img/0', 5, '2026-01-08 10:00:00'),
(18, 100, 31, '扫地很干净，解放双手', '/api/placeholder/img/0', 5, '2026-01-10 11:00:00'),
(3, 4, 3, '支架很稳，角度调节方便', '', 4, '2026-01-22 10:00:00'),
(4, 10, 6, '性价比很高，推荐', '', 5, '2026-01-20 10:00:00'),
(5, 4, 16, '做工精致，很实用', '', 4, '2026-02-05 10:00:00'),
(8, 22, 11, '榨汁很方便，出门带着', '/api/placeholder/img/0', 4, '2026-01-15 10:00:00'),
(10, 23, 14, '枕头很舒服，颈椎好多了', '/api/placeholder/img/0', 5, '2026-01-13 10:00:00'),
(14, 89, 22, '按摩枕力度刚好，缓解颈椎疲劳', '/api/placeholder/img/0', 5, '2026-01-20 14:00:00'),
(15, 31, 25, '面膜补水效果不错，会回购', '/api/placeholder/img/0', 4, '2026-01-18 10:00:00'),
(17, 26, 29, '台灯亮度可调，护眼效果好', '/api/placeholder/img/0', 5, '2026-01-22 10:00:00'),
(18, 99, NULL, '咖啡机操作简单，出品稳定', '/api/placeholder/img/0', 5, '2026-01-20 10:00:00'),
(3, 5, 44, '蓝牙耳机音质不错，降噪给力', '/api/placeholder/img/0', 5, '2026-01-25 10:00:00'),
(4, 31, NULL, '面膜很服帖，用完皮肤滑滑的', '', 4, '2026-01-25 10:00:00'),
(6, 19, 9, '厨房铲套装很实用，不伤锅', '', 4, '2026-01-16 10:00:00'),
(8, 4, 12, '支架稳固，看视频很方便', '', 5, '2026-01-16 10:00:00'),
(10, 52, 15, '花果茶味道清香，很好喝', '/api/placeholder/img/0', 5, '2026-01-14 10:00:00'),
(12, 17, 18, '保温杯保温效果好，颜值高', '/api/placeholder/img/0', 5, '2026-01-26 10:00:00'),
(14, 24, NULL, '四件套面料柔软，睡觉舒服', '/api/placeholder/img/0', 5, '2026-01-28 10:00:00'),
(3, 8, NULL, '鼠标手感不错，静音效果好', '', 4, '2026-01-28 10:00:00'),
(4, 36, NULL, '口红颜色很正，持久度好', '/api/placeholder/img/0', 5, '2026-01-28 10:00:00'),
(6, 45, NULL, '坚果新鲜，种类丰富', '', 4, '2026-01-22 10:00:00'),
(8, 59, NULL, '瑜伽垫厚度合适，防滑好', '/api/placeholder/img/0', 5, '2026-01-22 10:00:00'),
(10, 66, NULL, '折叠伞轻便，抗风能力强', '', 4, '2026-01-20 10:00:00'),
(12, 42, NULL, '洗发水控油效果明显', '', 4, '2026-01-28 10:00:00'),
(14, 93, NULL, '运动耳机佩戴稳固，不掉', '/api/placeholder/img/0', 5, '2026-01-30 10:00:00'),
(15, 58, NULL, '运动水壶不漏水，容量大', '', 4, '2026-01-20 10:00:00'),
(16, 48, NULL, '曲奇饼干酥脆可口', '', 5, '2026-01-28 10:00:00'),
(17, 69, NULL, '多功能工具刀很实用', '/api/placeholder/img/0', 5, '2026-01-28 10:00:00'),
(18, 95, NULL, '懒人沙发坐着很舒服', '/api/placeholder/img/0', 5, '2026-01-20 10:00:00'),
(3, 25, NULL, '香薰蜡烛味道很好闻', '', 4, '2026-02-01 10:00:00'),
(4, 43, NULL, '身体乳滋润不油腻', '', 4, '2026-02-01 10:00:00'),
(6, 28, NULL, '收纳盒分格合理，很实用', '', 5, '2026-02-01 10:00:00'),
(8, 76, NULL, '中性笔书写顺滑', '', 4, '2026-02-01 10:00:00'),
(10, 81, NULL, '雨伞质量好，抗风', '', 4, '2026-02-01 10:00:00'),
(12, 44, NULL, '护手霜香味好闻，不油腻', '/api/placeholder/img/0', 4, '2026-02-01 10:00:00'),
(14, 62, NULL, '哑铃重量可调，很方便', '', 5, '2026-02-01 10:00:00'),
(15, 72, NULL, '洗衣液味道清新，去污力强', '', 4, '2026-02-01 10:00:00'),
(16, 77, NULL, '笔记本纸质好，书写舒适', '', 5, '2026-02-01 10:00:00'),
(17, 51, NULL, '挂耳咖啡香味浓郁', '/api/placeholder/img/0', 5, '2026-02-01 10:00:00'),
(18, 75, NULL, '拖把好用，拖地省力', '', 4, '2026-02-01 10:00:00'),
(3, 46, NULL, '巧克力口感丝滑，送人很有面子', '/api/placeholder/img/0', 5, '2026-02-03 10:00:00'),
(4, 65, NULL, '颈枕回弹好，坐飞机必备', '', 4, '2026-02-03 10:00:00'),
(6, 34, NULL, '防晒霜不油腻，清爽好用', '/api/placeholder/img/0', 4, '2026-02-03 10:00:00'),
(8, 47, NULL, '牛肉干有嚼劲，味道正宗', '', 5, '2026-02-03 10:00:00'),
(10, 38, NULL, '眉笔很细，画出来自然', '', 4, '2026-02-03 10:00:00'),
(12, 60, NULL, '跳绳计数准确，绳子顺滑', '', 5, '2026-02-03 10:00:00'),
(14, 82, NULL, '保温饭盒保温效果好', '/api/placeholder/img/0', 5, '2026-02-03 10:00:00'),
(15, 20, NULL, '密封罐密封性好，颜值高', '', 4, '2026-02-03 10:00:00'),
(16, 83, NULL, '环保购物袋结实耐用', '', 4, '2026-02-03 10:00:00'),
(17, 55, NULL, '维生素C片好吞服', '', 4, '2026-02-03 10:00:00'),
(18, 96, NULL, '缝纫机小巧好用，缝补方便', '/api/placeholder/img/0', 4, '2026-02-03 10:00:00'),
(3, 61, NULL, '运动毛巾吸汗快，速干', '', 4, '2026-02-05 10:00:00'),
(4, 27, NULL, '加湿器静音，夜灯好看', '/api/placeholder/img/0', 5, '2026-02-05 10:00:00'),
(6, 80, NULL, '便利贴粘性好，颜色鲜艳', '', 4, '2026-02-05 10:00:00'),
(8, 64, NULL, '收纳袋分类清晰，旅行必备', '', 5, '2026-02-05 10:00:00'),
(10, 39, NULL, '睫毛膏不结块，卷翘持久', '/api/placeholder/img/0', 4, '2026-02-05 10:00:00'),
(12, 53, NULL, '蜂蜜柚子茶酸甜可口', '', 4, '2026-02-05 10:00:00'),
(14, 70, NULL, 'LED手电筒亮度高，续航久', '', 5, '2026-02-05 10:00:00'),
(15, 29, NULL, '收纳箱容量大，可折叠', '', 4, '2026-02-05 10:00:00'),
(16, 84, NULL, '钥匙扣做工精致', '', 4, '2026-02-05 10:00:00'),
(17, 56, NULL, '鱼油胶囊好吞服，无腥味', '', 4, '2026-02-05 10:00:00'),
(19, 17, 32, '保温杯质量很好，保温持久', '/api/placeholder/img/0', 5, '2026-02-08 10:00:00'),
(20, 32, 35, '洁面慕斯泡沫丰富，温和', '', 4, '2026-02-08 10:00:00'),
(21, 41, 37, '电动牙刷震感舒适，续航长', '/api/placeholder/img/0', 5, '2026-02-10 10:00:00'),
(22, 9, 40, '键盘手感一流，打字很爽', '/api/placeholder/img/0', 5, '2026-02-08 10:00:00'),
(22, 14, 41, '手环功能齐全，性价比高', '/api/placeholder/img/0', 5, '2026-02-09 10:00:00'),
(19, 52, 33, '花果茶包装精美，味道好', '', 4, '2026-02-09 10:00:00'),
(21, 22, 38, '榨汁杯方便携带，出汁快', '/api/placeholder/img/0', 4, '2026-02-11 10:00:00');

-- ==================== 晒单数据 (15条) ====================
INSERT INTO `share_order` (user_id, product_id, order_id, content, images, status, created_at) VALUES
(3, 3, 1, '无线充电器到手啦！放在桌上充电超方便，再也不用找数据线了~', '/api/placeholder/img/0', 1, '2026-01-22 10:00:00'),
(4, 9, 4, '机械键盘真的太爽了！青轴的声音让人上瘾，RGB灯效也很炫', '/api/placeholder/img/0', 1, '2026-01-20 10:00:00'),
(4, 14, 5, '智能手环戴了一周，运动数据很准确，睡眠监测也很有用', '/api/placeholder/img/0', 1, '2026-01-22 11:00:00'),
(6, 17, 8, '保温杯颜值很高，保温效果杠杠的，冬天必备', '/api/placeholder/img/0', 1, '2026-01-18 10:00:00'),
(8, 23, 10, '记忆棉枕头真的改善了我的睡眠质量，强烈推荐', '/api/placeholder/img/0', 1, '2026-01-18 11:00:00'),
(10, 31, 13, '面膜敷完皮肤水润润的，性价比超高', '/api/placeholder/img/0', 1, '2026-01-15 10:00:00'),
(14, 86, 20, '蓝牙音箱音质真的好，户外聚会必备', '/api/placeholder/img/0', 1, '2026-01-23 10:00:00'),
(14, 87, 21, '空气炸锅做出来的食物真的很好吃，健康又美味', '/api/placeholder/img/0', 1, '2026-01-25 11:00:00'),
(18, 88, 30, '投影仪效果超出预期，在家就能享受影院级体验', '/api/placeholder/img/0', 1, '2026-01-12 10:00:00'),
(18, 100, 31, '扫地机器人太智能了，家里干净多了', '/api/placeholder/img/0', 1, '2026-01-15 11:00:00'),
(7, 17, NULL, '保温杯收到了，做工很精致', '/api/placeholder/img/0', 1, '2026-01-25 10:00:00'),
(15, 41, 24, '电动牙刷用了一个月，牙齿明显白了', '/api/placeholder/img/0', 1, '2026-01-25 10:00:00'),
(16, 52, 26, '花果茶颜值高味道好，下午茶首选', '/api/placeholder/img/0', 0, '2026-01-28 10:00:00'),
(17, 24, 28, '四件套质感很好，睡觉很舒服', '/api/placeholder/img/0', 0, '2026-01-25 10:00:00'),
(3, 10, 2, 'USB扩展坞很实用，接口够用', '/api/placeholder/img/0', 1, '2026-01-25 10:00:00');

-- ==================== 消息数据 ====================
INSERT INTO `message` (user_id, title, content, type, is_read, created_at) VALUES
(3, '签到成功', '恭喜您完成今日签到，获得50积分', 1, 1, '2026-01-15 08:00:00'),
(3, '订单已发货', '您的订单20260115140001123456已发货，物流公司：顺丰速运', 2, 1, '2026-01-16 10:00:00'),
(3, '等级提升', '恭喜您升级到LV3！解锁更多特权', 5, 0, '2026-01-19 10:00:00'),
(4, '中奖通知', '恭喜您在大转盘抽中500积分！', 4, 1, '2026-01-14 12:00:00'),
(4, '晒单审核通过', '您的晒单已审核通过，获得200积分奖励', 1, 0, '2026-01-16 14:00:00'),
(6, '积分即将过期', '您有部分积分将在7天内过期，请及时使用', 1, 0, '2026-01-20 08:00:00'),
(8, '订单已完成', '您的订单已确认收货，欢迎评价', 2, 1, '2026-01-15 10:00:00'),
(10, '好友助力成功', '您发起的助力任务已完成，获得100积分', 1, 0, '2026-01-08 13:00:00'),
(14, '等级提升', '恭喜您升级到LV6！享受最高特权', 5, 1, '2026-01-20 10:00:00'),
(18, '幸运用户', '恭喜您被选为本月幸运用户，获得1000积分', 3, 0, '2026-02-01 10:00:00');

-- ==================== 游戏记录 ====================
INSERT INTO `game_record` (user_id, game_type, prize_name, prize_points, created_at) VALUES
(3, 1, '200积分', 200, '2026-01-22 15:00:00'),
(3, 1, '50积分', 50, '2026-01-23 10:00:00'),
(3, 2, '500积分', 500, '2026-01-24 11:00:00'),
(4, 1, '500积分', 500, '2026-01-14 12:00:00'),
(4, 1, '100积分', 100, '2026-01-15 10:00:00'),
(4, 2, '800积分', 800, '2026-01-16 11:00:00'),
(8, 1, '300积分', 300, '2026-01-09 12:00:00'),
(8, 1, '谢谢参与', 0, '2026-01-10 10:00:00'),
(10, 1, '500积分', 500, '2026-01-07 12:00:00'),
(10, 2, '1000积分', 1000, '2026-01-08 11:00:00');
USE point_mall;

-- ==================== 补充晒单数据 (35条，总计50条) ====================
INSERT INTO `share_order` (user_id, product_id, order_id, content, images, status, created_at) VALUES
(3, 4, 3, '手机支架放桌上刚刚好，追剧解放双手，太方便了', '/api/placeholder/img/0', 1, '2026-01-24 10:00:00'),
(8, 22, 11, '便携榨汁杯带去公司，每天一杯鲜榨果汁，同事都羡慕', '/api/placeholder/img/0', 1, '2026-01-20 10:00:00'),
(10, 23, 14, '记忆棉枕头睡了一周，颈椎舒服多了，回购送家人', '/api/placeholder/img/0', 1, '2026-01-16 10:00:00'),
(12, 32, 17, '氨基酸洁面慕斯泡沫绵密，洗完不紧绷，敏感肌放心用', '/api/placeholder/img/0', 1, '2026-01-28 10:00:00'),
(14, 89, 22, '按摩枕力度可调，午休放在椅子上按一按，下午精神满满', '/api/placeholder/img/0', 1, '2026-01-22 14:00:00'),
(15, 31, 25, '面膜精华液很多，敷完脸滑滑的，会持续回购', '/api/placeholder/img/0', 1, '2026-01-20 10:00:00'),
(17, 24, 28, '纯棉四件套摸着很舒服，颜色也好看，卧室焕然一新', '/api/placeholder/img/0', 1, '2026-01-22 10:00:00'),
(17, 26, 29, 'LED台灯三档调光，晚上看书眼睛不累，护眼效果好', '/api/placeholder/img/0', 0, '2026-01-20 10:00:00'),
(19, 17, 32, '保温杯做工精致，早上泡的茶下午还是温的，冬天必备', '/api/placeholder/img/0', 1, '2026-02-10 10:00:00'),
(19, 52, 33, '花果茶包装很精美，泡出来颜色好看味道也好，办公室下午茶首选', '/api/placeholder/img/0', 1, '2026-02-11 10:00:00'),
(20, 32, 35, '洁面慕斯按压出泡，方便又温和，全家都在用', '/api/placeholder/img/0', 1, '2026-02-10 10:00:00'),
(21, 41, 37, '电动牙刷震感舒适，刷完牙齿很干净，比手动刷牙强太多', '/api/placeholder/img/0', 1, '2026-02-12 10:00:00'),
(21, 22, 38, '榨汁杯小巧便携，出汁率高，健身党的好伙伴', '/api/placeholder/img/0', 0, '2026-02-13 10:00:00'),
(22, 9, 40, '机械键盘手感一流，青轴声音清脆，码代码效率翻倍', '/api/placeholder/img/0', 1, '2026-02-10 10:00:00'),
(22, 14, 41, '智能手环功能齐全，运动计步、心率监测、睡眠分析都有', '/api/placeholder/img/0', 1, '2026-02-11 10:00:00'),
(3, 5, 44, '蓝牙耳机降噪效果不错，通勤路上听歌很享受', '/api/placeholder/img/0', 1, '2026-01-28 10:00:00'),
(8, 4, 12, '手机支架角度可调，视频会议时特别实用', '/api/placeholder/img/0', 1, '2026-01-18 10:00:00'),
(10, 52, 15, '花果茶酸甜可口，冲泡方便，每天一杯心情好', '/api/placeholder/img/0', 1, '2026-01-16 10:00:00'),
(12, 17, 18, '保温杯颜值在线，容量刚好，上班带水很方便', '/api/placeholder/img/0', 1, '2026-01-28 10:00:00'),
(4, 10, 6, 'USB扩展坞接口丰富，MacBook用户必备，再也不缺接口了', '/api/placeholder/img/0', 1, '2026-01-22 10:00:00'),
(6, 19, 9, '硅胶厨房铲不伤锅，耐高温，做饭利器', '/api/placeholder/img/0', 1, '2026-01-12 10:00:00'),
(5, 4, 16, '支架做工精致，稳固不晃，看视频追剧必备', '/api/placeholder/img/0', 0, '2026-02-08 10:00:00'),
(3, 8, NULL, '鼠标静音效果好，办公室用不打扰同事，手感也舒适', '', 1, '2026-02-01 10:00:00'),
(4, 36, NULL, '口红颜色超正，持久不脱色，约会必备', '/api/placeholder/img/0', 1, '2026-02-01 10:00:00'),
(6, 45, NULL, '坚果混合装种类丰富，新鲜酥脆，追剧零食首选', '', 1, '2026-01-25 10:00:00'),
(8, 59, NULL, '瑜伽垫厚度刚好，防滑效果好，在家练瑜伽很舒服', '/api/placeholder/img/0', 1, '2026-01-25 10:00:00'),
(10, 66, NULL, '折叠伞轻便小巧，放包里不占地方，下雨天救星', '', 1, '2026-01-22 10:00:00'),
(14, 93, NULL, '运动耳机佩戴稳固，跑步不掉，防水效果也好', '/api/placeholder/img/0', 1, '2026-02-02 10:00:00'),
(18, 95, NULL, '懒人沙发坐着太舒服了，周末窝在里面看书，幸福感爆棚', '/api/placeholder/img/0', 1, '2026-01-22 10:00:00'),
(18, 99, NULL, '咖啡机操作简单，一键出品，每天早上来一杯美式', '/api/placeholder/img/0', 1, '2026-01-25 10:00:00'),
(15, 58, NULL, '运动水壶大容量不漏水，健身房必备', '', 1, '2026-01-22 10:00:00'),
(16, 48, NULL, '曲奇饼干酥脆可口，下午茶配咖啡绝了', '', 0, '2026-01-30 10:00:00'),
(17, 69, NULL, '多功能工具刀做工精致，户外露营超实用', '/api/placeholder/img/0', 1, '2026-02-01 10:00:00'),
(20, 48, NULL, '曲奇饼干包装精美，送人自吃都合适', '', 1, '2026-02-12 10:00:00'),
(21, 59, NULL, '瑜伽垫回弹好，膝盖跪着也不疼，居家健身好帮手', '/api/placeholder/img/0', 1, '2026-02-14 10:00:00');
USE point_mall;

-- ==================== 补充物流节点数据 ====================
-- 为所有已发货(status=1)和已完成(status=2)的订单补充物流轨迹
-- 已有物流节点的订单: 1, 4, 10, 20, 30

-- 订单2: 张三, 中通快递ZT9876543210, status=1(已发货), 2026-01-16
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(2, '快件正在派送中，快递员：李师傅 13800002222', '2026-01-19 09:30:00'),
(2, '快件已到达【北京朝阳分拨中心】', '2026-01-18 22:00:00'),
(2, '快件已从【广州转运中心】发出', '2026-01-17 14:00:00'),
(2, '商家已发货，中通快递', '2026-01-16 10:00:00');

-- 订单5: 李四, 顺丰速运SF2222222222, status=2(已完成), 2026-01-13
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(5, '快件已签收，签收人：本人签收', '2026-01-16 15:00:00'),
(5, '快件正在派送中，快递员：赵师傅 13800003333', '2026-01-16 08:30:00'),
(5, '快件已到达【深圳南山营业部】', '2026-01-15 21:00:00'),
(5, '快件已从【杭州转运中心】发出', '2026-01-14 16:00:00'),
(5, '商家已发货，顺丰速运', '2026-01-13 11:00:00');

-- 订单6: 李四, 圆通速递YT3333333333, status=1(已发货), 2026-01-14
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(6, '快件已到达【深圳南山营业部】，等待派送', '2026-01-17 08:00:00'),
(6, '快件已从【武汉转运中心】发出', '2026-01-16 10:00:00'),
(6, '快件已从【郑州中转站】发出', '2026-01-15 18:00:00'),
(6, '商家已发货，圆通速递', '2026-01-14 12:00:00');

-- 订单8: 赵六, 韵达快递YD4444444444, status=2(已完成), 2026-01-08
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(8, '快件已签收，签收人：门卫代收', '2026-01-11 14:00:00'),
(8, '快件正在派送中，快递员：孙师傅 13800004444', '2026-01-11 08:00:00'),
(8, '快件已到达【南京鼓楼营业部】', '2026-01-10 20:00:00'),
(8, '快件已从【上海转运中心】发出', '2026-01-09 12:00:00'),
(8, '商家已发货，韵达快递', '2026-01-08 10:00:00');

-- 订单11: 周八, 中通快递ZT6666666666, status=1(已发货), 2026-01-09
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(11, '快件正在派送中，快递员：刘师傅 13800005555', '2026-01-12 09:00:00'),
(11, '快件已到达【北京海淀营业部】', '2026-01-11 22:00:00'),
(11, '快件已从【杭州转运中心】发出', '2026-01-10 15:00:00'),
(11, '商家已发货，中通快递', '2026-01-09 12:00:00');

-- 订单13: 吴十, 顺丰速运SF7777777777, status=2(已完成), 2026-01-06
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(13, '快件已签收，签收人：本人签收', '2026-01-09 16:00:00'),
(13, '快件正在派送中，快递员：陈师傅 13800006666', '2026-01-09 08:30:00'),
(13, '快件已到达【上海静安营业部】', '2026-01-08 21:00:00'),
(13, '快件已从【深圳转运中心】发出', '2026-01-07 14:00:00'),
(13, '商家已发货，顺丰速运', '2026-01-06 11:00:00');

-- 订单14: 吴十, 京东物流JD8888888888, status=1(已发货), 2026-01-07
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(14, '快件已到达【上海静安营业部】，等待派送', '2026-01-10 08:00:00'),
(14, '快件已从【广州转运中心】发出', '2026-01-09 10:00:00'),
(14, '快件已从【长沙中转站】发出', '2026-01-08 16:00:00'),
(14, '商家已发货，京东物流', '2026-01-07 12:00:00');

-- 订单17: 用户12, 圆通速递YT9999999999, status=2(已完成), 2026-01-20
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(17, '快件已签收，签收人：前台代收', '2026-01-23 14:30:00'),
(17, '快件正在派送中，快递员：黄师傅 13800007777', '2026-01-23 08:00:00'),
(17, '快件已到达【广州天河营业部】', '2026-01-22 20:00:00'),
(17, '快件已从【杭州转运中心】发出', '2026-01-21 12:00:00'),
(17, '商家已发货，圆通速递', '2026-01-20 10:00:00');

-- 订单18: 用户12, 韵达快递YD1010101010, status=1(已发货), 2026-01-21
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(18, '快件正在派送中，快递员：周师傅 13800008888', '2026-01-24 09:00:00'),
(18, '快件已到达【广州天河营业部】', '2026-01-23 21:00:00'),
(18, '快件已从【武汉转运中心】发出', '2026-01-22 14:00:00'),
(18, '商家已发货，韵达快递', '2026-01-21 11:00:00');

-- 订单21: 用户14, 京东物流JD1313131313, status=2(已完成), 2026-01-16
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(21, '快件已签收，签收人：本人签收', '2026-01-19 15:30:00'),
(21, '快件正在派送中，快递员：吴师傅 13800009999', '2026-01-19 08:00:00'),
(21, '快件已到达【武汉洪山营业部】', '2026-01-18 22:00:00'),
(21, '快件已从【上海转运中心】发出', '2026-01-17 14:00:00'),
(21, '商家已发货，京东物流', '2026-01-16 11:00:00');

-- 订单22: 用户14, 中通快递ZT1414141414, status=1(已发货), 2026-01-17
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(22, '快件正在派送中，快递员：郑师傅 13800010101', '2026-01-20 09:30:00'),
(22, '快件已到达【武汉洪山营业部】', '2026-01-19 21:00:00'),
(22, '快件已从【深圳转运中心】发出', '2026-01-18 15:00:00'),
(22, '商家已发货，中通快递', '2026-01-17 12:00:00');

-- 订单24: 用户15, 顺丰速运SF1515151515, status=2(已完成), 2026-01-10
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(24, '快件已签收，签收人：本人签收', '2026-01-13 14:00:00'),
(24, '快件正在派送中，快递员：钱师傅 13800011111', '2026-01-13 08:30:00'),
(24, '快件已到达【长沙岳麓营业部】', '2026-01-12 20:00:00'),
(24, '快件已从【广州转运中心】发出', '2026-01-11 12:00:00'),
(24, '商家已发货，顺丰速运', '2026-01-10 10:00:00');

-- 订单26: 用户16, 韵达快递YD1717171717, status=2(已完成), 2026-01-20
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(26, '快件已签收，签收人：本人签收', '2026-01-23 15:00:00'),
(26, '快件正在派送中，快递员：冯师傅 13800012222', '2026-01-23 08:00:00'),
(26, '快件已到达【厦门思明营业部】', '2026-01-22 21:00:00'),
(26, '快件已从【杭州转运中心】发出', '2026-01-21 14:00:00'),
(26, '商家已发货，韵达快递', '2026-01-20 10:00:00');

-- 订单28: 用户17, 顺丰速运SF1818181818, status=2(已完成), 2026-01-15
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(28, '快件已签收，签收人：本人签收', '2026-01-18 16:00:00'),
(28, '快件正在派送中，快递员：褚师傅 13800013333', '2026-01-18 08:30:00'),
(28, '快件已到达【青岛市南营业部】', '2026-01-17 22:00:00'),
(28, '快件已从【上海转运中心】发出', '2026-01-16 14:00:00'),
(28, '商家已发货，顺丰速运', '2026-01-15 10:00:00');

-- 订单29: 用户17, 京东物流JD1919191919, status=1(已发货), 2026-01-16
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(29, '快件已到达【青岛市南营业部】，等待派送', '2026-01-19 08:00:00'),
(29, '快件已从【南京转运中心】发出', '2026-01-18 12:00:00'),
(29, '快件已从【合肥中转站】发出', '2026-01-17 18:00:00'),
(29, '商家已发货，京东物流', '2026-01-16 11:00:00');

-- 订单31: 用户18, 京东物流JD2121212121, status=2(已完成), 2026-01-02
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(31, '快件已签收，签收人：本人签收', '2026-01-05 15:00:00'),
(31, '快件正在派送中，快递员：卫师傅 13800014444', '2026-01-05 08:00:00'),
(31, '快件已到达【大连中山营业部】', '2026-01-04 20:00:00'),
(31, '快件已从【北京转运中心】发出', '2026-01-03 14:00:00'),
(31, '商家已发货，京东物流', '2026-01-02 11:00:00');

-- 订单32: 用户19, 顺丰速运SF2323232323, status=2(已完成), 2026-02-03
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(32, '快件已签收，签收人：驿站代收', '2026-02-06 14:00:00'),
(32, '快件正在派送中，快递员：蒋师傅 13800015555', '2026-02-06 08:30:00'),
(32, '快件已到达【石家庄长安营业部】', '2026-02-05 21:00:00'),
(32, '快件已从【郑州转运中心】发出', '2026-02-04 14:00:00'),
(32, '商家已发货，顺丰速运', '2026-02-03 10:00:00');

-- 订单33: 用户19, 中通快递ZT2424242424, status=1(已发货), 2026-02-04
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(33, '快件正在派送中，快递员：沈师傅 13800016666', '2026-02-07 09:00:00'),
(33, '快件已到达【石家庄长安营业部】', '2026-02-06 22:00:00'),
(33, '快件已从【武汉转运中心】发出', '2026-02-05 15:00:00'),
(33, '商家已发货，中通快递', '2026-02-04 11:00:00');

-- 订单35: 用户20, 韵达快递YD2525252525, status=2(已完成), 2026-02-03
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(35, '快件已签收，签收人：本人签收', '2026-02-06 15:30:00'),
(35, '快件正在派送中，快递员：韩师傅 13800017777', '2026-02-06 08:00:00'),
(35, '快件已到达【合肥蜀山营业部】', '2026-02-05 20:00:00'),
(35, '快件已从【杭州转运中心】发出', '2026-02-04 12:00:00'),
(35, '商家已发货，韵达快递', '2026-02-03 10:00:00');

-- 订单37: 用户21, 顺丰速运SF2626262626, status=2(已完成), 2026-02-05
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(37, '快件已签收，签收人：本人签收', '2026-02-08 14:00:00'),
(37, '快件正在派送中，快递员：杨师傅 13800018888', '2026-02-08 08:30:00'),
(37, '快件已到达【南昌东湖营业部】', '2026-02-07 21:00:00'),
(37, '快件已从【深圳转运中心】发出', '2026-02-06 14:00:00'),
(37, '商家已发货，顺丰速运', '2026-02-05 10:00:00');

-- 订单38: 用户21, 京东物流JD2727272727, status=1(已发货), 2026-02-06
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(38, '快件正在派送中，快递员：朱师傅 13800019999', '2026-02-09 09:00:00'),
(38, '快件已到达【南昌东湖营业部】', '2026-02-08 22:00:00'),
(38, '快件已从【上海转运中心】发出', '2026-02-07 15:00:00'),
(38, '商家已发货，京东物流', '2026-02-06 11:00:00');

-- 订单40: 用户22, 顺丰速运SF2828282828, status=2(已完成), 2026-02-03
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(40, '快件已签收，签收人：本人签收', '2026-02-06 16:00:00'),
(40, '快件正在派送中，快递员：秦师傅 13800020101', '2026-02-06 08:00:00'),
(40, '快件已到达【昆明五华营业部】', '2026-02-05 20:00:00'),
(40, '快件已从【成都转运中心】发出', '2026-02-04 14:00:00'),
(40, '快件已从【广州转运中心】发出', '2026-02-03 18:00:00'),
(40, '商家已发货，顺丰速运', '2026-02-03 10:00:00');

-- 订单41: 用户22, 京东物流JD2929292929, status=2(已完成), 2026-02-04
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(41, '快件已签收，签收人：驿站代收', '2026-02-07 15:00:00'),
(41, '快件正在派送中，快递员：尤师傅 13800020202', '2026-02-07 08:30:00'),
(41, '快件已到达【昆明五华营业部】', '2026-02-06 21:00:00'),
(41, '快件已从【重庆转运中心】发出', '2026-02-05 14:00:00'),
(41, '商家已发货，京东物流', '2026-02-04 11:00:00');

-- 订单42: 用户22, 圆通速递YT3030303030, status=1(已发货), 2026-02-05
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(42, '快件已到达【昆明五华营业部】，等待派送', '2026-02-08 08:00:00'),
(42, '快件已从【贵阳转运中心】发出', '2026-02-07 12:00:00'),
(42, '快件已从【长沙中转站】发出', '2026-02-06 18:00:00'),
(42, '商家已发货，圆通速递', '2026-02-05 12:00:00');

-- 订单44: 张三, 顺丰速运SF3131313131, status=2(已完成), 2026-01-20
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(44, '快件已签收，签收人：本人签收', '2026-01-23 14:30:00'),
(44, '快件正在派送中，快递员：许师傅 13800020303', '2026-01-23 08:00:00'),
(44, '快件已到达【北京朝阳营业部】', '2026-01-22 21:00:00'),
(44, '快件已从【武汉转运中心】发出', '2026-01-21 14:00:00'),
(44, '商家已发货，顺丰速运', '2026-01-20 10:00:00');

-- 订单45: 张三, 中通快递ZT3232323232, status=1(已发货), 2026-01-21
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(45, '快件正在派送中，快递员：何师傅 13800020404', '2026-01-24 09:30:00'),
(45, '快件已到达【北京朝阳营业部】', '2026-01-23 22:00:00'),
(45, '快件已从【南京转运中心】发出', '2026-01-22 15:00:00'),
(45, '商家已发货，中通快递', '2026-01-21 11:00:00');

-- 订单46: 周八, 韵达快递YD3333333333, status=2(已完成), 2026-01-22
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(46, '快件已签收，签收人：本人签收', '2026-01-25 15:00:00'),
(46, '快件正在派送中，快递员：吕师傅 13800020505', '2026-01-25 08:00:00'),
(46, '快件已到达【北京海淀营业部】', '2026-01-24 20:00:00'),
(46, '快件已从【郑州转运中心】发出', '2026-01-23 12:00:00'),
(46, '商家已发货，韵达快递', '2026-01-22 10:00:00');

-- 订单47: 吴十, 圆通速递YT3434343434, status=2(已完成), 2026-01-23
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(47, '快件已签收，签收人：前台代收', '2026-01-26 14:00:00'),
(47, '快件正在派送中，快递员：施师傅 13800020606', '2026-01-26 08:30:00'),
(47, '快件已到达【上海静安营业部】', '2026-01-25 21:00:00'),
(47, '快件已从【广州转运中心】发出', '2026-01-24 14:00:00'),
(47, '商家已发货，圆通速递', '2026-01-23 11:00:00');

-- 订单48: 用户14, 顺丰速运SF3535353535, status=2(已完成), 2026-01-25
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(48, '快件已签收，签收人：本人签收', '2026-01-28 15:30:00'),
(48, '快件正在派送中，快递员：张师傅 13800020707', '2026-01-28 08:00:00'),
(48, '快件已到达【武汉洪山营业部】', '2026-01-27 20:00:00'),
(48, '快件已从【杭州转运中心】发出', '2026-01-26 14:00:00'),
(48, '商家已发货，顺丰速运', '2026-01-25 10:00:00');

-- 订单49: 用户15, 京东物流JD3636363636, status=2(已完成), 2026-01-26
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(49, '快件已签收，签收人：驿站代收', '2026-01-29 14:00:00'),
(49, '快件正在派送中，快递员：马师傅 13800020808', '2026-01-29 08:30:00'),
(49, '快件已到达【长沙岳麓营业部】', '2026-01-28 21:00:00'),
(49, '快件已从【深圳转运中心】发出', '2026-01-27 14:00:00'),
(49, '商家已发货，京东物流', '2026-01-26 11:00:00');

-- 订单50: 用户17, 顺丰速运SF3737373737, status=2(已完成), 2026-01-27
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(50, '快件已签收，签收人：本人签收', '2026-01-30 16:00:00'),
(50, '快件正在派送中，快递员：曹师傅 13800020909', '2026-01-30 08:00:00'),
(50, '快件已到达【青岛市南营业部】', '2026-01-29 20:00:00'),
(50, '快件已从【上海转运中心】发出', '2026-01-28 14:00:00'),
(50, '商家已发货，顺丰速运', '2026-01-27 10:00:00');

-- 订单25: 用户15, 圆通速递YT1616161616, status=4(售后中), 2026-01-11
INSERT INTO `logistics_node` (order_id, content, node_time) VALUES
(25, '快件已签收，签收人：本人签收（用户申请售后）', '2026-01-14 14:30:00'),
(25, '快件正在派送中，快递员：魏师傅 13800021010', '2026-01-14 08:00:00'),
(25, '快件已到达【长沙岳麓营业部】', '2026-01-13 20:00:00'),
(25, '快件已从【深圳转运中心】发出', '2026-01-12 14:00:00'),
(25, '商家已发货，圆通速递', '2026-01-11 11:00:00');
