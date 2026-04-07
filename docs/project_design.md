# 积分福利兑换商城 - 项目描述文档

## 1. 技术架构描述

本项目采用前后端分离的 B/S 架构，前端分为用户端（frontend-user，端口 8081）和管理端（frontend-admin，端口 8082）两个独立 Vue 2.7 应用，均使用 Vue CLI 5 作为构建工具，Babel 进行 ES6+ 转译，Sass/SCSS 作为 CSS 预处理器。前端代码按 views（页面组件）、components（公共组件）、router（路由配置）、store（Vuex 状态管理）、api（Axios 请求封装）、styles（全局样式与 SCSS 变量）进行分层组织，路由采用懒加载（动态 import）策略以优化首屏性能。数据管理方面，全局状态（用户认证信息、购物车数量）通过 Vuex 集中管理并持久化至 localStorage，页面级数据则在各组件 mounted 生命周期中通过 API 调用获取。核心依赖库包括 Element UI 2.15（UI 组件库）、Vue Router 3.6（路由管理）、Vuex 3.6（状态管理）、Axios 0.27（HTTP 客户端）。后端基于 Spring Boot 2.7.18 + Java 8 构建，采用 Controller → Service → Mapper 三层架构，使用 MyBatis-Plus 3.5 作为 ORM 框架操作 MySQL 8.0 数据库，辅以 Lombok 简化实体类编写、Hutool 5.8 提供工具方法、JJWT 0.9 实现 JWT 令牌认证，整体通过 Docker Compose 编排 MySQL、后端、用户前端、管理前端四个容器实现一键部署。

## 2. 数据与交互描述

数据持久化采用 MySQL 8.0 关系型数据库，字符集为 utf8mb4，包含 user、product、order、cart、point_record、game_record、task、message、seckill_config、comment、share_order、favorite、address、help、coupon、user_level、point_config 等 20+ 张业务表，通过 Docker 挂载 schema.sql 和多个 data-*.sql 文件实现数据库自动初始化。敏感信息处理方面，用户密码在后端以加密形式存储，认证令牌（JWT）通过 HS256 签名并设置过期时间，前端将 token 存储于 localStorage 并在每次请求时通过 Axios 拦截器自动附加 Bearer Authorization 头，后端 AuthInterceptor 对 /api/** 路径统一拦截校验（公开接口如登录注册、商品列表等已排除）。表单控制采用 Element UI 的 el-form 组件配合 rules 校验规则实现前端验证，后端通过 spring-boot-starter-validation 进行参数校验。UI 交互方面，登录表单支持 Enter 键快捷提交（@keyup.enter.native），首页轮播图使用 el-carousel 自动播放，大转盘游戏通过 CSS transform rotate 配合 4 秒 cubic-bezier 缓动曲线实现旋转动画，刮刮乐使用 shimmer 光泽动画模拟刮开效果，页面切换采用 fadeInUp/fadeIn 过渡动画，卡片和按钮具有 hover 上浮（translateY）与阴影增强效果，秒杀倒计时通过 setInterval 每秒更新，分类菜单采用淘宝风格的 mouseenter/mouseleave 飞出式二级菜单，回到顶部按钮监听 scroll 事件在滚动超过 400px 后显示并支持 smooth 平滑滚动，401 响应自动触发登出并跳转登录页。

## 3. 项目定位描述

积分福利商城（Point Mall）是一个面向企业员工或平台用户的积分运营系统，核心功能涵盖积分签到、任务赚取、游戏抽奖（大转盘/刮刮乐）、商品兑换、限时秒杀、好友助力、晒单分享、等级特权体系及后台运营管理，采用 Vue 2 + Element UI + Spring Boot + MyBatis-Plus + MySQL 技术栈，通过 Docker Compose 实现容器化部署。

## 4. 界面设计描述

用户端采用电商风格设计，整体以暖橙色为主色调（主色 #FF5000、辅助色 #FF9900、金色点缀 #FFD700），搭配浅灰背景（#F0F0F0）和纯白卡片（#FFFFFF），文字层级分明（主文字 #1A1A2E、次要文字 #555770、辅助文字 #8E8EA0），使用 DM Sans + PingFang SC 字体组合兼顾中英文阅读体验。布局结构参照淘宝电商模式：顶部三层导航栏（用户信息条 + Logo/搜索/购物车主栏 + 橙色渐变分类导航条），首页采用左侧分类栏 + 中部轮播 Banner + 右侧用户面板的经典三栏布局，内容区以 1200px 居中容器承载，商品展示使用 5 列网格布局。组件样式特点包括：12px 大圆角卡片配合柔和阴影（0 1px 8px rgba(0,0,0,0.06)）、按钮采用 135° 渐变填充并带有悬浮上移与发光阴影效果、输入框聚焦时显示主色调 3px 外发光环、进度条和分页器均做了圆角美化处理。管理端则采用专业化深色侧边栏（#0F172A）+ 浅灰内容区（#F1F5F9）的经典后台布局，主色调切换为靛蓝色系（#4F46E5/#6366F1），搭配绿色（#10B981）、琥珀色（#F59E0B）、红色（#EF4444）功能色，使用 Plus Jakarta Sans 字体，侧边栏支持折叠收起，数据概览页通过彩色渐变图标卡片、条形数据表格和排行榜表格构建清晰的信息层级。整体视觉风格现代、层次分明，用户端活泼亲和适合 C 端消费场景，管理端简洁专业适合 B 端运营操作。
