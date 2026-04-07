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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;