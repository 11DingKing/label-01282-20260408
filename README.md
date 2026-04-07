# 积分福利兑换商城

纯积分福利兑换商城（无现金交易），技术栈 Java EE（JDK 1.8）+ MySQL + 外置 Tomcat 9，界面仿淘宝官网 PC 端。

---

## 快速启动（Docker 一键部署，推荐）

确保已安装 [Docker](https://www.docker.com/) 和 Docker Compose，然后执行：

```bash
# 克隆项目后，在项目根目录执行
docker-compose up --build -d
```

首次构建约 3-5 分钟（需下载 Maven 依赖和 npm 包），后续启动约 30 秒。

等待所有容器启动完成后访问：

| 服务 | 地址 | 说明 |
|------|------|------|
| 用户端商城 | http://localhost:8081 | 仿淘宝 PC 端界面 |
| 管理后台 | http://localhost:8082 | 商品/订单/用户管理 |
| 后端 API | http://localhost:8080/api/product/list | 验证后端是否正常 |
| MySQL | localhost:13306 | 外部连接用，root/123456 |

启动后数据库自动初始化，包含完整的测试数据，无需手动导入 SQL。

### 查看启动状态

```bash
docker-compose ps          # 查看容器状态，全部 Up 即正常
docker-compose logs -f backend   # 查看后端日志（出现 Tomcat started 即启动成功）
```

### 停止 / 重启 / 清理

```bash
docker-compose stop              # 停止所有服务
docker-compose start             # 重新启动
docker-compose down              # 停止并删除容器（保留数据）
docker-compose down -v           # 停止并删除容器和数据卷（完全重置）
docker-compose up --build -d     # 重新构建并启动（代码修改后）
```

> 如需重新初始化数据库，先执行 `docker-compose down -v` 清除数据卷，再 `docker-compose up --build -d`。

---

## 测试账号

| 角色 | 账号 | 密码 | 等级 | 积分 | 说明 |
|------|------|------|------|------|------|
| 管理员 | admin | admin123 | LV6 | 99999 | 管理后台登录 |
| 管理员2 | admin2 | admin123 | LV6 | 99999 | 管理后台备用 |
| 银牌用户 | test01 | 123456 | LV3 | 15000 | 签到翻倍、转盘+1次 |
| 钻石用户 | test02 | 123456 | LV5 | 8500 | 可领月度补贴 |
| 新手用户 | test03 | 123456 | LV1 | 500 | 新手体验 |
| 至尊用户 | test04 | 123456 | LV6 | 25000 | 全特权体验 |
| 至尊用户 | user18 | 123456 | LV6 | 80000 | 高积分用户 |
| 普通用户 | test05~user22 | 123456 | LV1~LV6 | 不等 | 各等级测试 |

> 登录支持两种方式：账号密码登录、手机号+验证码登录（模拟验证码，发送后直接显示在页面上）。

---

## 质检测试指南

### 一、用户端功能测试（http://localhost:8081）

#### 1. 注册与登录
- 访问首页，点击右上角「登录」
- 测试账号密码登录：输入 `test01` / `123456`，点击登录
- 测试手机号验证码登录：切换到「手机号验证码登录」Tab，输入 `13900000001`，点击获取验证码（页面会提示验证码），输入验证码登录
- 测试注册：点击「立即注册」，支持账号注册和手机号注册两种方式
- 测试忘记密码：点击「忘记密码」，通过手机号+验证码重置

#### 2. 首页浏览
- 左侧分类导航：鼠标悬停显示二级分类飞出菜单
- 中间轮播 Banner
- 右侧用户信息面板（登录后显示头像、等级、积分）
- 快捷入口：每日签到、积分乐园、任务中心、限时秒杀、排行榜、积分规则、等级特权
- 限时秒杀倒计时 + 热门兑换 + 新品兑换 + 等级特权展示

#### 3. 商品浏览与搜索
- 点击顶部搜索框搜索商品（如「键盘」「面膜」）
- 点击「全部分类」查看分类页，支持按分类筛选
- 点击商品进入详情页，查看商品信息、评价列表
- 测试收藏功能：点击商品详情页的收藏按钮

#### 4. 购物车与下单
- 商品详情页点击「加入购物车」
- 进入购物车页面，修改数量、勾选/取消、删除商品
- 点击「去结算」进入订单确认页
- 选择收货地址（已有预置地址），提交订单
- 查看订单列表和订单详情

#### 5. 订单管理
- 「我的订单」页面查看各状态订单（待发货/已发货/已完成/已取消/售后中）
- 待发货订单可取消
- 已发货订单可确认收货
- 已完成订单可评价、可申请售后
- 查看物流信息（已发货/已完成订单有物流节点数据）

#### 6. 积分中心
- 每日签到：点击签到按钮获得积分
- 积分明细：查看积分收支记录
- 积分有效期延长
- 资料完善提示（绑定手机号、上传头像、添加地址）
- 点击「查看完整图文教程」进入积分规则详情页

#### 7. 积分规则页面
- 导航栏点击「积分规则」进入
- 包含：积分获取方式、签到规则详解、积分使用规则、有效期规则、等级特权体系、游戏玩法、常见问题FAQ

#### 8. 积分游戏
- 大转盘：每日免费1次，点击抽奖
- 刮刮乐：消耗100积分，刮开查看奖品
- 查看游戏记录

#### 9. 任务中心
- 查看每日任务和每周任务
- 完成任务后领取积分奖励

#### 10. 限时秒杀
- 查看秒杀商品列表和倒计时
- 点击抢购参与秒杀

#### 11. 排行榜
- 积分排行榜
- 兑换排行榜

#### 12. 晒单广场
- 查看已审核通过的晒单
- 发布新晒单（选择已完成订单）

#### 13. 好友助力
- 创建助力任务，生成助力链接
- 分享链接给好友，好友点击助力

#### 14. 个人中心
- 查看/修改个人信息（昵称、头像、手机号）
- 修改密码
- 管理收货地址（增删改、设默认）
- 查看收藏列表
- 查看消息通知

### 二、管理后台功能测试（http://localhost:8082）

用管理员账号 `admin` / `admin123` 登录。

#### 1. 数据看板
- 查看统计数据：用户总数、商品总数、订单总数、积分发放总量
- 查看图表：近期订单趋势、积分收支统计

#### 2. 用户管理
- 查看用户列表，支持搜索
- 查看用户详情（积分、等级、订单数）

#### 3. 商品管理
- 查看商品列表，支持按分类筛选、搜索
- 新增/编辑商品（名称、分类、积分价格、库存、图片）
- 上架/下架商品

#### 4. 订单管理
- 查看所有订单，支持按状态筛选
- 待发货订单可发货（填写物流公司和单号）
- 查看订单详情

#### 5. 任务管理
- 查看/编辑任务配置

#### 6. 游戏管理
- 查看/编辑游戏奖品配置

#### 7. 晒单审核
- 审核用户提交的晒单（通过/拒绝）

---

## 初始化数据统计

| 数据类型 | 数量 | 说明 |
|----------|------|------|
| 用户 | 24条 | 2个管理员 + 22个普通用户（覆盖LV1~LV6各等级） |
| 商品 | 100条 | 覆盖6大类24小类，价格从190~19990积分 |
| 商品分类 | 24条 | 6个一级分类 + 18个二级分类 |
| 订单 | 50条 | 覆盖待发货/已发货/已完成/已取消/售后中各状态 |
| 订单项 | 50条 | 每个订单对应1个商品 |
| 积分记录 | 104条 | 覆盖签到/邀请/任务/游戏/兑换/晒单/助力等类型 |
| 商品评价 | 81条 | 包含文字评价和图片评价 |
| 晒单 | 50条 | 包含已审核和待审核 |
| 收货地址 | 17条 | 覆盖多个用户的收货地址 |
| 收藏 | 31条 | 多个用户的商品收藏 |
| 购物车 | 22条 | 多个用户的购物车数据 |
| 搜索历史 | 21条 | 多个用户的搜索记录 |
| 物流节点 | 172条 | 已发货/已完成订单的完整物流跟踪信息 |
| 游戏奖品 | 14条 | 大转盘8个 + 刮刮乐6个 |
| 任务 | 7条 | 4个每日任务 + 3个每周任务 |
| 秒杀配置 | 6条 | 3个时段各2个商品 |
| 助力记录 | 5条 | 包含已完成和进行中 |
| 助力明细 | 12条 | 每次助力行为记录 |
| 优惠券 | 3条 | 至尊用户专属券 |
| 消息 | 10条 | 覆盖积分/订单/系统/中奖/升级各类型 |
| 游戏记录 | 10条 | 大转盘和刮刮乐记录 |
| 售后记录 | 2条 | 包含已通过和待审核 |
| 等级配置 | 6条 | LV1~LV6等级特权 |
| 积分规则 | 12条 | 签到/邀请/晒单等规则配置 |

---

## 本地开发部署（不使用 Docker）

### 环境要求

| 组件 | 版本 | 说明 |
|------|------|------|
| JDK | 1.8 | 必须为 JDK 8 |
| Apache Tomcat | 9.0.x | 外置 Tomcat |
| MySQL | 8.0+ | 数据库 |
| Maven | 3.6+ | 构建工具 |
| Node.js | 14+ | 前端构建 |

### 步骤 1：初始化数据库

#### 方式 A：Navicat 一键导入（推荐）

打开 Navicat → 右键连接 → 运行 SQL 文件 → 选择 `backend/src/main/resources/init-all.sql`，一次性完成建库建表和数据初始化。

#### 方式 B：MySQL 命令行分步导入

```sql
source backend/src/main/resources/schema.sql;
source backend/src/main/resources/data.sql;
source backend/src/main/resources/data-products.sql;
source backend/src/main/resources/data-extra.sql;
source backend/src/main/resources/data-records.sql;
source backend/src/main/resources/data-orders.sql;
source backend/src/main/resources/data-comments.sql;
source backend/src/main/resources/data-shares.sql;
source backend/src/main/resources/data-logistics.sql;
```

### 步骤 2：配置数据库连接

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/point_mall?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root        # 改为你的用户名
    password: 123456      # 改为你的密码
```

或通过环境变量覆盖（无需修改文件）：

```bash
export MYSQL_HOST=localhost
export MYSQL_PORT=3306
export MYSQL_USER=root
export MYSQL_PASSWORD=你的密码
```

### 步骤 3：启动后端

#### 方式 A：IDEA + Tomcat（推荐）

1. IDEA 打开 `backend` 目录（项目已提供 `point-mall-backend.iml`，IDEA 自动识别模块配置）
2. Run → Edit Configurations → `+` → Tomcat Server → Local
3. Application server 选择 Tomcat 9 安装目录，HTTP port 设为 `8080`
4. Deployment 标签页 → `+` → Artifact → `point-mall-backend:war exploded`，Application context 设为 `/`
5. 点击运行

#### 方式 B：Maven 打包部署

```bash
cd backend
mvn clean package -DskipTests
cp target/point-mall.war $CATALINA_HOME/webapps/ROOT.war
$CATALINA_HOME/bin/startup.sh
```

#### 方式 C：开发模式

```bash
cd backend
mvn spring-boot:run
```

### 步骤 4：启动前端

```bash
# 用户端（端口 8081）
cd frontend-user
npm install
npm run dev

# 管理后台（端口 8082）
cd frontend-admin
npm install
npm run dev
```

---

## 等级特权体系

| 等级 | 名称 | 累计积分 | 特权 |
|------|------|----------|------|
| LV1 | 新手 | 0 | 基础权益，签到+50积分 |
| LV2 | 铜牌 | 5,000 | 兑换享9.5折 |
| LV3 | 银牌 | 10,000 | 签到积分翻倍，大转盘+1次 |
| LV4 | 金牌 | 20,000 | 新品优先兑换，售后免审核，免运费 |
| LV5 | 钻石 | 35,000 | 每月500积分补贴，60天过期预警，免运费 |
| LV6 | 至尊 | 50,000 | 专属客服，幸运用户专属券，抽奖保底，免运费 |

---

## 核心数据库表

| 表名 | 说明 |
|------|------|
| user | 用户表（含管理员） |
| user_level | 等级特权配置 |
| product / category | 商品表 / 分类表 |
| order / order_item | 订单表 / 订单项 |
| cart | 购物车 |
| point_record / point_config | 积分记录 / 积分规则配置 |
| comment / share_order | 评价 / 晒单 |
| game_prize / game_record | 游戏奖品配置 / 游戏记录 |
| task / user_task | 任务 / 用户任务进度 |
| seckill_config | 秒杀配置 |
| help / help_assist | 助力 / 助力明细 |
| coupon | 优惠券 |
| after_sale | 售后 |
| favorite | 收藏 |
| message | 消息通知 |
| address | 收货地址 |
| search_history | 搜索历史 |
| logistics_node | 物流节点 |

---

## 项目结构

```
├── backend/                          # 后端 Java EE 项目
│   ├── pom.xml                       # Maven 配置（WAR 打包，JDK 1.8）
│   ├── Dockerfile                    # Docker 构建（Tomcat 9 + JDK 8 镜像）
│   └── src/main/
│       ├── java/com/pointmall/
│       │   ├── PointMallApplication.java    # 启动类
│       │   ├── ServletInitializer.java      # WAR 部署入口
│       │   ├── common/                      # 通用类（异常、常量、响应）
│       │   ├── config/                      # 配置（拦截器、JWT、跨域）
│       │   ├── controller/                  # 控制器层
│       │   ├── entity/                      # 实体类
│       │   ├── mapper/                      # MyBatis-Plus Mapper
│       │   └── service/                     # 业务逻辑层
│       └── resources/
│           ├── application.yml              # 应用配置
│           ├── schema.sql                   # 建库建表
│           └── data*.sql                    # 初始化数据（9个文件）
├── frontend-user/                    # 用户端前端（Vue 2 + Element UI）
├── frontend-admin/                   # 管理后台前端（Vue 2 + Element UI）
├── docker-compose.yml                # Docker 一键编排
└── README.md                         # 本文档
```

---

## FAQ

**Q: docker-compose up 后访问页面空白？**
A: 等待所有容器启动完成（约 2-3 分钟），用 `docker-compose logs -f backend` 确认后端已启动。

**Q: 数据库中文显示乱码？**
A: Docker 方式已自动配置 utf8mb4 字符集。本地部署请确保 MySQL 的 `character-set-server=utf8mb4`。

**Q: 如何完全重置数据？**
A: 执行 `docker-compose down -v` 删除数据卷，再 `docker-compose up --build -d` 重新初始化。

**Q: Maven 下载依赖很慢？**
A: 在 `~/.m2/settings.xml` 中配置阿里云镜像：
```xml
<mirror>
  <id>aliyun</id>
  <mirrorOf>central</mirrorOf>
  <url>https://maven.aliyun.com/repository/central</url>
</mirror>
```

**Q: npm install 报错？**
A: 使用淘宝镜像：`npm config set registry https://registry.npmmirror.com`

**Q: 端口被占用？**
A: 修改 `docker-compose.yml` 中的端口映射，如 `8081:80` 改为 `9081:80`。

**Q: 验证码怎么获取？**
A: 本项目使用模拟验证码，点击「获取验证码」后页面会直接提示验证码内容，输入即可。

**Q: 本地开发不想改 application.yml 怎么办？**
A: 通过环境变量覆盖：`export MYSQL_PASSWORD=你的密码`，无需修改配置文件。
