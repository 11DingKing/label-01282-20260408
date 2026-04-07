package com.pointmall.common;

public class Constants {
    public static final int ROLE_USER = 0;
    public static final int ROLE_ADMIN = 1;

    // 积分类型
    public static final int POINT_SIGN = 1;
    public static final int POINT_INVITE = 2;
    public static final int POINT_TASK = 3;
    public static final int POINT_GAME = 4;
    public static final int POINT_EXCHANGE = 5;
    public static final int POINT_REFUND = 6;
    public static final int POINT_ADMIN = 7;
    public static final int POINT_PROFILE = 8;
    public static final int POINT_SHARE = 9;
    public static final int POINT_HELP = 10;

    // 签到积分
    public static final int SIGN_BASE_POINTS = 50;
    public static final int SIGN_BONUS_POINTS = 200;
    public static final int SIGN_BONUS_DAYS = 7;

    // 邀请积分
    public static final int INVITE_POINTS = 300;

    // 完善资料积分
    public static final int PROFILE_POINTS = 100;

    // 晒单积分
    public static final int SHARE_POINTS = 200;

    // 等级阈值
    public static final int[] LEVEL_THRESHOLDS = {0, 0, 5000, 10000, 20000, 35000, 50000};

    // 订单状态
    public static final int ORDER_PENDING = 0;
    public static final int ORDER_SHIPPED = 1;
    public static final int ORDER_COMPLETED = 2;
    public static final int ORDER_CANCELLED = 3;
    public static final int ORDER_AFTER_SALE = 4;

    // 游戏类型
    public static final int GAME_WHEEL = 1;
    public static final int GAME_SCRATCH = 2;

    // 每日免费抽奖次数
    public static final int WHEEL_FREE_TIMES = 1;
    public static final int WHEEL_MAX_TIMES = 3;
    public static final int SCRATCH_COST = 100;

    // 助力每日最多次数
    public static final int ASSIST_MAX_DAILY = 3;

    // 积分类型 - 月度补贴
    public static final int POINT_SUBSIDY = 11;

    // LV5/LV6 每月积分补贴
    public static final int MONTHLY_SUBSIDY_POINTS = 500;

    // 每月幸运用户数量
    public static final int LUCKY_USER_COUNT = 10;
}
