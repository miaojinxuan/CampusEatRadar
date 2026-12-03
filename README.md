# 福工商干饭雷达 · CampusEatRadar

> 面向校园的「干饭决策」系统：把"今天吃什么"从站在食堂门口的五分钟犹豫，压缩到十秒内的一个决定。

<p>
  <img alt="Java" src="https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white">
  <img alt="Spring" src="https://img.shields.io/badge/Spring-6.1-6DB33F?logo=spring&logoColor=white">
  <img alt="MyBatis" src="https://img.shields.io/badge/MyBatis-3.5.16-000000">
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white">
  <img alt="Tomcat" src="https://img.shields.io/badge/Tomcat-11-F8DC75?logo=apachetomcat&logoColor=black">
  <img alt="Maven" src="https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/License-MIT-blue">
</p>

---

## 目录

- [项目简介](#项目简介)
- [功能一览](#功能一览)
- [技术栈](#技术栈)
- [系统架构](#系统架构)
- [数据库设计](#数据库设计)
- [快速开始](#快速开始)
- [3 分钟演示](#3-分钟演示)
- [配置说明](#配置说明)
- [演示账号](#演示账号)
- [项目结构](#项目结构)
- [核心设计要点](#核心设计要点)
- [测试](#测试)
- [路线图](#路线图)
- [License](#license)

---

## 项目简介

学生在饭点面临的真实问题不是"不知道有什么菜"，而是**站在食堂门口、十几分钟内要做决定，且试错成本很高**。

CampusEatRadar 不是又一个食堂点评网站，而是一个**事前决策工具**：

- 用结构化的「食堂 → 档口 → 菜品」三级数据，替代散落在各处的零散信息；
- 用**贝叶斯加权评分**替代简单的平均分，避免"一条五星把新菜顶到第一"；
- 用**六维评分**（口味、分量、性价比、卫生、出餐速度、稳定性）替代一个笼统的总分；
- 用**规则分流 + 风险分 + 人工兜底**的内容审核，降低社区内容的运营成本。

面向三类角色：**学生**（浏览、评价、收藏、摇一摇、饭搭子、漂流瓶、站内通知）、**商家 / 档口**（经营概览、店铺资料、菜品管理、评价回复、通知中心）、**管理员**（审核、举报、申诉、公告、邀请码、导出）。

---

## 功能一览

| 模块 | 功能 | 说明 |
|---|---|---|
| 菜品与榜单 | 食堂/档口/菜品浏览、筛选、搜索、榜单 | 支持按价格、口味、辣度、热量筛选 |
| 评价 | 六维打分、图片评价、回复、有用 | 评价需审核后展示 |
| 收藏 | 列表/详情一键收藏、独立收藏页、取消可撤销 | 一次 IN 查询回填状态，幂等接口，联动口味画像 |
| 菜品角色 | 主食 / 主菜 / 配菜 / 饮品，单选 | 每道菜唯一角色，列表、详情与摇一摇共用 |
| 随机选餐 | 摇一摇 / 食签，按角色组成一餐 | 锚点菜 + 搭配菜，加权随机并记录组合 |
| 校外宝藏 | 校外美食投稿、图片、投票 | 含投稿审核流程 |
| 营养记餐 | 菜品营养档案、记餐、每日汇总 | 热量与营养素快照 |
| 饭搭子 | 招募帖发布、申请、站内信 | 按口味/时段匹配 |
| 干饭画像 | 六维雷达、20 个趣味标签、人格分布 | 基于评价/收藏/记餐行为 |
| 漂流瓶 | 投瓶、捞瓶、回应、举报、过期 | 全链路匿名 |
| 通知中心 | 审核、举报、搭子、漂流瓶、宝藏等站内信 | 未读筛选、单条/全部已读 |
| 商家工作台 | 经营概览、店铺资料、菜品管理、通知中心 | 仅本档口数据；店铺需审核后上线 |
| 注册与邀请 | 管理员邀请码、食堂商家邀请码 | 无状态签名码，商家注册默认待审核 |
| 登录与免登录 | 图形验证码、7 天免登录 | HMAC 签名 Cookie，不依赖数据库 |
| 内容自动审核 | 规则分流 + 风险分 + 三档决策 | 覆盖瓶、瓶回应、评价、评价回复 |
| 后台管理 | 审核队列、举报申诉、用户/档口、公告、邀请码、日志、Excel 导出 | 细粒度权限控制 |

---

## 技术栈

| 层次 | 选型 |
|---|---|
| 表示层 | JSP + Jakarta JSTL + 原生 JavaScript（外置，遵守 CSP） |
| 控制层 | Spring MVC 6.1.21 |
| 持久层 | MyBatis 3.5.16 + PageHelper 5.3.3 |
| 数据库 | MySQL 8.0 + Druid 连接池 |
| 安全 | 图形验证码（内存态）、7 天免登录（签名 Cookie）、BCrypt、拦截器鉴权、二次认证 |
| 构建/部署 | Maven（war 包）+ Tomcat 11 |
| 其他 | EasyExcel 导出、Logback 日志 |

> Spring 6.1 基于 Jakarta EE，Servlet / JSP / JSTL 使用 `jakarta.*` 命名空间，需部署在 Tomcat 10.1+ 或 11。

> 有意不引入 Spring Boot 与 Spring Security 全家桶：课程项目需要显式理解 Spring MVC 的装配、拦截器链路与事务边界。

---

## 系统架构

![系统体系结构图](./img/architecture/系统体系结构图.svg)

![系统功能结构图](./img/architecture/系统功能结构图.svg)

分层遵循 `Controller → Service → Mapper`，请求链路如下：

```
浏览器
  └─ SecurityHeaderFilter（安全响应头 / CSP）
       └─ CharacterEncodingFilter（UTF-8）
            └─ LoginInterceptor（登录态 + 禁用即踢）
                 └─ RoleInterceptor（@RequireRole）
                      └─ ReauthInterceptor（高危操作二次认证）
                           └─ Controller → Service → Mapper → MySQL
```

---

## 数据库设计

![ER图](./img/er/ER图.svg)

- 共 **30 张表**，核心链路：`canteen → stall → dish → review → review_reply`
- 标签采用多态关联：`tag` + `tag_rel(target_type, target_id)`
- 菜品角色复用标签表：`tag(scope=6)` 固定为主食 / 主菜 / 配菜 / 饮品，每道菜只挂一个
- 建表与各模块迁移脚本见 [`sql/`](./sql)

> 完整报告与废稿不入库，设计文档见 [`docs/design/`](./docs/design)。

---

## 快速开始

### 环境要求

| 依赖 | 版本 |
|---|---|
| JDK | 21（LTS；Spring 6.1 最低要求 Java 17） |
| Maven | 3.6+ |
| MySQL | 8.0 |
| Tomcat | 11.x |

### 1. 初始化数据库（一条命令）

Windows：

```powershell
.\scripts\init-db.ps1 -User root -Password 你的密码
```

macOS / Linux：

```bash
bash scripts/init-db.sh root 你的密码
```

脚本会按 `01 → 13` 的顺序执行 `sql/` 下全部脚本，结束时打印表数量，**期望 30**。

> `03-demo.sql` 只保留说明，真实演示数据在 `10-demo-seed.sql`；只需要核心功能时可执行到 `09-m15-auto-moderation.sql`，10 ~ 13 是演示数据与增量迁移。

### 2. 配置数据库连接

复制配置模板，填入你自己的数据库账号密码：

```bash
# Windows
copy src\main\resources\properties\jdbc.properties.example src\main\resources\properties\jdbc.properties

# macOS / Linux
cp src/main/resources/properties/jdbc.properties.example src/main/resources/properties/jdbc.properties
```

```properties
jdbc.url=jdbc:mysql://127.0.0.1:3306/campus_eat?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的密码
```

> `jdbc.properties` 已被 `.gitignore` 忽略，仓库中只保留不含密码的 `jdbc.properties.example`。

### 3. 打包

```bash
mvn clean package -DskipTests
```

产物：`target/campus-eat.war`

### 4. 部署到 Tomcat

把 war 放进 `$CATALINA_BASE/webapps/`，启动后访问：

```
http://localhost:8080/campus-eat/
```

如果需要把上传目录放到 webapp 之外：

```bash
set CATALINA_OPTS=-Dupload.root=D:/data/campus-eat-upload
```

---

## 3 分钟演示

| 步骤 | 打开 / 操作 | 讲解点 |
|---|---|---|
| 1 | `README.md` 系统架构与数据库设计 | 先看体系结构、功能结构、E-R 与流程四类图 |
| 2 | `img/architecture/系统体系结构图.svg` | 五层结构，事务只在 Service 层开启 |
| 3 | `docs/design/` 与 `scripts/` | 设计文档可查，30 张表一条命令建完 |
| 4 | 学生登录 → 摇一摇 → 评价 | 加权随机、一餐组合与自动审核三档分流 |
| 5 | 管理员审核 → 举报处理 → 数据看板 | 行锁审核、驳回理由、申诉与导出 |
| 6 | 档口登录 → 店铺资料 → 通知中心 | 商家只能看到本档口数据，审核后上线 |

---

## 配置说明

主要配置集中在 [`app.properties`](./src/main/resources/properties/app.properties)：

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `bottle.enabled` | `true` | 漂流瓶总开关，关闭后入口隐藏、接口 403 |
| `bottle.expire.cron` | `0 10 4 * * ?` | 漂流瓶每日过期清理 |
| `moderation.auto.enabled` | `true` | 自动审核总开关；关闭后只算分、全部转人工 |
| `moderation.bottle.pass-threshold` | `30` | 瓶正文自动通过线 |
| `moderation.bottle.reject-threshold` | `70` | 瓶正文自动驳回线 |
| `moderation.review.pass-threshold` | `30` | 评价正文自动通过线 |
| `moderation.review-reply.pass-threshold` | `40` | 评价回复自动通过线 |
| `moderation.new-user-days` | `7` | 新账号判定天数 |
| `moderation.low-credit` | `80` | 低信用判定线 |

上传根目录 `upload.root` 通过启动参数注入，默认落在用户主目录，**不写入 webapp**，避免被容器当作静态资源直接执行。

---

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 学生 | `student` | `123456` |
| 学生 | `xiaoyu` | `123456` |
| 档口（商家） | `stall1` | `123456` |

> 演示账号分布在 `sql/02-dict.sql`、`sql/06-m13-buddy.sql`、`sql/10-demo-seed.sql`；生产环境请立即修改密码。

### 邀请码（管理员 / 商家入驻）

后台「邀请码」页可生成两类码，均需选择有效期：

- **管理员码**：新管理员在注册页填写「管理员邀请码（选填）」后注册为 `ADMIN`。
- **食堂商家码**：选择目标食堂生成；注册后角色为 `STALL`、默认待审核，管理员审核通过后，商家在「店铺资料」上传档口，店铺再经管理员审核后上线。

两类码均为无状态签名码（HMAC + 过期时间），不建表、不落库、不记录码原文，页面刷新即消失。

- 签名密钥留空时，首次使用会自动生成到用户主目录的 `.local/share/campus-eat/admin-invite.secret`，不进入仓库。
- 更换密钥后全部历史码立即失效；同 IP 失败 5 次 / 10 分钟会被限流。

---

## 项目结构

```text
CampusEatRadar
├── .editorconfig             # 统一编码、换行与缩进
├── LICENSE                   # MIT
├── CHANGELOG.md              # 按模块记录变更
├── scripts/                  # 一条命令初始化数据库
│   ├── init-db.ps1
│   └── init-db.sh
├── docs/                     # 设计文档（报告、备份、废稿不入库）
│   ├── design/               # 设计方案 md
│   ├── ui-style-gallery/     # UI 样式参考
│   ├── 报告/                 # 课程报告（本地）
│   ├── 备份/                 # 报告备份（本地）
│   └── 废稿/                 # 历史废稿（本地）
├── img/                      # 按论文图号分类
│   ├── architecture/         # 体系结构与功能结构
│   ├── structure/            # 学生 / 管理员 / 档口功能结构
│   ├── flow/                 # 流程图
│   ├── entity/               # 实体属性图
│   └── er/                   # E-R 图
├── sql/                      # 建表与各模块迁移脚本
├── src/main/java/com/fugs/eat
│   ├── algorithm/            # 评分、榜单、分发、画像算法
│   ├── common/               # 结果封装、异常、枚举、常量、缓存
│   ├── controller/           # portal（前台）/ admin（后台）/ merchant（商家）/ api
│   ├── converter/            # 实体 → VO
│   ├── dto/                  # 请求参数
│   ├── entity/               # 数据库实体
│   ├── interceptor/          # 登录、角色、二次认证、SQL 守卫
│   ├── mapper/               # MyBatis 接口
│   ├── moderation/           # 内容审核规则引擎
│   ├── service/              # 业务接口与实现
│   ├── util/                 # 脱敏、IP、图片处理等
│   └── vo/                   # 视图对象
├── src/main/resources
│   ├── mapper/               # MyBatis XML
│   ├── properties/           # jdbc / app 配置
│   └── spring/               # spring-dao / spring-service / spring-mvc
├── src/main/webapp
│   ├── WEB-INF/jsp/          # portal / admin / merchant / auth 页面
│   └── static/               # css / js / 图标
└── pom.xml
```

---

## 核心设计要点

### 1. 贝叶斯加权评分

新菜只有一两条五星时，原始平均分会虚高。使用先验均值 + 置信度平滑，把样本少的菜品往中位数收，避免"一条评价定榜首"。

### 2. 内容自动审核（规则分流 + 人工兜底）

```
文本 → 归一化 → 规则引擎打分（硬阻断 / 软信号 / 上下文 / 正向词）
     → 风险分 0~100 → 按渠道阈值三档决策
     → PASS 自动通过 / MANUAL 转人工 / REJECT 自动驳回
```

- 硬阻断：联系方式、外链、违规词
- 软信号：广告交易词、站外平台、拉群、刷屏符号、新号、低信用、发布过快、完全重复
- 风险分阈值按渠道区分，评价正文更严、评价回复先发后审
- 引擎异常一律降级为人工，绝不自动通过
- 被驳回内容可申诉，回到人工待审

### 3. 四层权限控制

| 层 | 机制 |
|---|---|
| 登录 | `LoginInterceptor`：页面 302 回登录页，`/api/**` 返回 401 JSON |
| 禁用即踢 | 每次请求校验用户状态，禁用后立即失效，无需等会话过期 |
| 角色 | `RoleInterceptor` + `@RequireRole`，方法级优先、类级兜底 |
| 高危操作 | `ReauthInterceptor`：导出等操作需 5 分钟内重新输密码 |

JSP 按角色渲染菜单只是体验，**真正的安全边界在拦截器**。

### 4. 图片上传安全

大小 → 扩展名 → 文件头魔数 → 解码 → 像素上限 → **统一重编码为 JPEG**。重编码既去除了 EXIF（含 GPS），也规避了图片内嵌恶意载荷；文件名固定为 32 位 hex，物理路径不落 webapp。

### 5. 菜品角色与一餐组合

- 角色复用标签表 `tag(scope=6)`，固定为主食 / 主菜 / 配菜 / 饮品，每道菜只保留一个角色，避免标签体系继续膨胀。
- 摇一摇按餐次决定槽位（早餐主食 + 可选饮品；午晚餐主食 + 主菜 + 可选配菜/饮品；夜宵配菜 + 可选主食/饮品），每个槽位内按角色加权抽样，超预算时从组合尾部裁剪；组合写入 `pick_log.combo_ids`，锚点菜仍记录在 `dish_id`，不新增表。
- 加权随机保留最小权重，避免低热度菜品永远摇不到。

### 6. 免登录与站内通知

- 免登录使用 HMAC 签名 Cookie（用户 ID + 过期时间 + 密码哈希），不建表、不存令牌；每次请求仍由登录拦截器校验账号状态，禁用即失效。
- 通知中心统一复用 `sys_user_notice`，评价审核、举报处理、搭子申请/消息、漂流瓶回应、宝藏审核都会写入；个人中心与商家端都支持未读筛选和已读操作，通知失败不回滚主业务。

---

## 测试

```bash
mvn test
```

覆盖：评分与榜单、营养计算、饭搭子匹配、口味画像、漂流瓶分发、内容审核阈值边界与归一化等。

---

## 路线图

- [x] 菜品、榜单、评价、收藏基础闭环
- [x] 校外宝藏、营养记餐、饭搭子
- [x] 干饭画像（六维雷达 + 趣味标签 + 人格分布）
- [x] 干饭漂流瓶（匿名投瓶 / 捞瓶 / 回应 / 举报 / 过期）
- [x] 内容自动审核（四类内容，三档决策）
- [x] 菜品列表直接收藏与独立收藏页
- [x] 管理员邀请码注册
- [x] 商家邀请码与入驻审核（账号 + 店铺两级审核）
- [x] 无数据库图形验证码与 7 天免登录
- [x] 首页卡片整卡跳转（真实食签、公告详情、统计与卖点卡）
- [x] 档口管理（排序、简介、负责人绑定、启停与前台联动）
- [x] 商家工作台（经营概览 / 店铺资料 / 菜品管理 / 通知中心）
- [x] 菜品角色（主食 / 主菜 / 配菜 / 饮品）与摇一摇一餐组合
- [x] 站内通知中心（未读筛选、单条/全部已读）
- [ ] 推荐收敛器（按时间/位置/预算收敛为三张卡，规划中）

---

## License

本项目基于 [MIT License](https://opensource.org/licenses/MIT) 开源，仅用于学习与课程实践。

> 仓库保存源码、SQL、配置与 `docs/design/` 设计文档；构建产物（`target/`）、日志、上传文件、IDE 配置、课程报告与废稿不纳入版本管理。
