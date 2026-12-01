-- 福工商干饭雷达 数据库初始化
-- MySQL 8.0+，字符集 utf8mb4
CREATE DATABASE IF NOT EXISTS campus_eat
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE campus_eat;

-- ============================================================
-- M1：用户
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username        VARCHAR(32)     NOT NULL COMMENT '登录名',
    password        CHAR(60)        NOT NULL COMMENT 'BCrypt 密文',
    nickname        VARCHAR(32)     NOT NULL COMMENT '昵称',
    phone_enc       VARCHAR(128)             DEFAULT NULL COMMENT '手机号密文（可选）',
    phone_hash      CHAR(64)                 DEFAULT NULL COMMENT '手机号盲索引（可选）',
    role            VARCHAR(16)     NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/ADMIN/STALL',
    stall_id        BIGINT UNSIGNED          DEFAULT NULL COMMENT '档口账号绑定的档口',
    avatar          VARCHAR(255)             DEFAULT NULL,
    credit          INT             NOT NULL DEFAULT 100 COMMENT '信用分',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 禁用',
    login_fail_cnt  TINYINT         NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    lock_until      DATETIME                 DEFAULT NULL COMMENT '锁定截止时间',
    last_login_time DATETIME                 DEFAULT NULL,
    last_login_ip   VARCHAR(64)              DEFAULT NULL,
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role_status (role, status),
    KEY idx_phone_hash (phone_hash)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户';

-- ============================================================
-- M2：食堂 / 档口 / 菜品
-- ============================================================
CREATE TABLE IF NOT EXISTS canteen (
    id        INT UNSIGNED NOT NULL AUTO_INCREMENT,
    name      VARCHAR(40)  NOT NULL,
    area      VARCHAR(40)           DEFAULT NULL COMMENT '生活区/教学区',
    floors    TINYINT               DEFAULT 1,
    open_time VARCHAR(40)           DEFAULT NULL COMMENT '06:30-21:00',
    status    TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 停用',
    sort      INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '食堂';

CREATE TABLE IF NOT EXISTS stall (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    canteen_id INT UNSIGNED    NOT NULL,
    floor_no   TINYINT         NOT NULL COMMENT '楼层',
    name       VARCHAR(40)     NOT NULL COMMENT '窗口名：三楼川湘小炒',
    category    VARCHAR(20)              DEFAULT NULL COMMENT '盖饭/面食/麻辣烫/饮品',
    description VARCHAR(200)             DEFAULT NULL COMMENT '档口简介',
    manager_id  BIGINT UNSIGNED          DEFAULT NULL COMMENT '档口负责人（角色 STALL）',
    status      TINYINT         NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 停用',
    sort        INT             NOT NULL DEFAULT 0 COMMENT '同楼层排序，越小越靠前',
    dish_cnt   INT             NOT NULL DEFAULT 0 COMMENT '冗余：在售菜品数',
    avg_score  DECIMAL(3, 2)            DEFAULT NULL COMMENT '档口均分，由菜品聚合',
    PRIMARY KEY (id),
    KEY idx_canteen (canteen_id, floor_no)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '档口 / 窗口';

CREATE TABLE IF NOT EXISTS dish (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    stall_id    BIGINT UNSIGNED NOT NULL COMMENT '所属档口',
    name        VARCHAR(60)     NOT NULL COMMENT '菜品名',
    price       DECIMAL(6, 2)   NOT NULL COMMENT '单价',
    meal_type   TINYINT         NOT NULL DEFAULT 1 COMMENT '1早 2午 3晚 4夜宵 5全天',
    meat_type   TINYINT         NOT NULL DEFAULT 2 COMMENT '1纯素 2荤素 3纯荤',
    spicy_level TINYINT         NOT NULL DEFAULT 0 COMMENT '0不辣 1微辣 2中辣 3特辣',
    kcal_min    SMALLINT                 DEFAULT NULL COMMENT '热量区间下限',
    kcal_max    SMALLINT                 DEFAULT NULL COMMENT '热量区间上限',
    tags        VARCHAR(120)             DEFAULT NULL COMMENT '口味标签，逗号分隔',
    allergen    VARCHAR(120)             DEFAULT NULL COMMENT '过敏原',
    image_url   VARCHAR(255)             DEFAULT NULL COMMENT '主图 /upload/...',
    description VARCHAR(300)             DEFAULT NULL,
    score_sum   INT             NOT NULL DEFAULT 0 COMMENT '有效评价分数总和',
    score_cnt   INT             NOT NULL DEFAULT 0 COMMENT '有效评价条数',
    avg_score   DECIMAL(3, 2)            DEFAULT NULL COMMENT '算术均分（展示）',
    bayes_score DECIMAL(3, 2)            DEFAULT NULL COMMENT '贝叶斯加权分（排序）',
    score_time  DATETIME                 DEFAULT NULL COMMENT '上次重算时间',
    status      TINYINT         NOT NULL DEFAULT 1 COMMENT '1上架 0下架 2售罄',
    pick_cnt    INT             NOT NULL DEFAULT 0 COMMENT '被摇中次数',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_stall (stall_id),
    KEY idx_rank (status, bayes_score DESC, score_cnt DESC),
    KEY idx_meal (meal_type, status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜品';

-- ============================================================
-- M3：评价 / 回复
-- ============================================================
CREATE TABLE IF NOT EXISTS review (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    dish_id       BIGINT UNSIGNED NOT NULL,
    stall_id      BIGINT UNSIGNED NOT NULL COMMENT '冗余，便于按档口聚合',
    user_id       BIGINT UNSIGNED NOT NULL,

    score_overall TINYINT         NOT NULL COMMENT '总评 1-5',
    score_taste   TINYINT                  DEFAULT NULL COMMENT '口味 1-5',
    score_portion TINYINT                  DEFAULT NULL COMMENT '分量 1-5',
    score_value   TINYINT                  DEFAULT NULL COMMENT '性价比 1-5',
    score_hygiene TINYINT                  DEFAULT NULL COMMENT '卫生 1-5',

    content       VARCHAR(500)             DEFAULT NULL,
    image_urls    VARCHAR(1000)            DEFAULT NULL COMMENT '多图，逗号分隔',
    tags          VARCHAR(120)             DEFAULT NULL COMMENT '快捷标签，逗号分隔',
    is_anon       TINYINT         NOT NULL DEFAULT 0 COMMENT '1 匿名展示',

    audit_status  TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回 3屏蔽',
    reject_reason VARCHAR(100)             DEFAULT NULL,
    visible_status TINYINT        NOT NULL DEFAULT 0 COMMENT '0正常 1折叠 2置底',
    append_to     BIGINT UNSIGNED          DEFAULT NULL COMMENT '追评指向首评',

    useful_cnt    INT             NOT NULL DEFAULT 0,
    report_cnt    INT             NOT NULL DEFAULT 0,
    like_cnt      INT             NOT NULL DEFAULT 0,
    reply_cnt     INT             NOT NULL DEFAULT 0,

    ip_hash       CHAR(64)                 DEFAULT NULL,
    device_hash   CHAR(64)                 DEFAULT NULL,

    create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT         NOT NULL DEFAULT 0,
    deleted_time  DATETIME                 DEFAULT NULL COMMENT '软删除时间，用于 5 秒撤销',

    PRIMARY KEY (id),
    KEY idx_dish_audit_time (dish_id, audit_status, create_time DESC),
    KEY idx_user_time (user_id, create_time DESC),
    KEY idx_stall (stall_id, audit_status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜品评价';

CREATE TABLE IF NOT EXISTS review_reply (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    review_id   BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL,
    content     VARCHAR(300)    NOT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_review (review_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '档口/管理员对评价的回复';

-- ============================================================
-- M5：摇一摇记录 / 今日食签 / 吃过确认
-- ============================================================
CREATE TABLE IF NOT EXISTS pick_log (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id     BIGINT UNSIGNED NOT NULL,
    dish_id     BIGINT UNSIGNED NOT NULL,
    pick_date   DATE            NOT NULL COMMENT '食签按天聚合',
    meal_type   TINYINT         NOT NULL,
    method      TINYINT         NOT NULL DEFAULT 1 COMMENT '1摇一摇 2转盘 3条件筛选后随机',
    eaten       TINYINT         NOT NULL DEFAULT 0 COMMENT '1=用户确认吃过',
    eaten_time  DATETIME                 DEFAULT NULL,
    feedback    TINYINT         NOT NULL DEFAULT 0 COMMENT '0无 1喜欢 2不喜欢',
    req_id      VARCHAR(40)              DEFAULT NULL COMMENT '前端请求号，做幂等',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_req (req_id),
    KEY idx_user_date (user_id, pick_date, id DESC),
    KEY idx_user_eaten (user_id, eaten, pick_date),
    KEY idx_dish_date (dish_id, pick_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '摇一摇记录 / 食签 / 吃过确认';

-- ============================================================
-- M6：收藏
-- ============================================================
CREATE TABLE IF NOT EXISTS favorite (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id     BIGINT UNSIGNED NOT NULL,
    dish_id     BIGINT UNSIGNED NOT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_dish (user_id, dish_id),
    KEY idx_user_time (user_id, create_time DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜品收藏';

-- ============================================================
-- M8：后台运营（举报 / 申诉 / 公告 / 操作日志）
-- ============================================================
CREATE TABLE IF NOT EXISTS review_report (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    review_id   BIGINT UNSIGNED NOT NULL,
    reporter_id BIGINT UNSIGNED          DEFAULT NULL,
    reason_type TINYINT         NOT NULL DEFAULT 1 COMMENT '1垃圾广告 2人身攻击 3虚假信息 4其他',
    reason      VARCHAR(200)             DEFAULT NULL,
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0待处理 1已折叠 2已删除 3驳回',
    handler_id  BIGINT UNSIGNED          DEFAULT NULL,
    handle_time DATETIME                 DEFAULT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_time (status, create_time DESC),
    KEY idx_review (review_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价举报';

CREATE TABLE IF NOT EXISTS review_appeal (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    review_id   BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL COMMENT '申诉人（评价作者）',
    content     VARCHAR(300)    NOT NULL,
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0待处理 1已通过 2已驳回',
    handler_id  BIGINT UNSIGNED          DEFAULT NULL,
    handle_time DATETIME                 DEFAULT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_time (status, create_time DESC),
    KEY idx_review (review_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价申诉';

CREATE TABLE IF NOT EXISTS sys_notice (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    title       VARCHAR(80)  NOT NULL,
    content     VARCHAR(500) NOT NULL,
    type        TINYINT      NOT NULL DEFAULT 1 COMMENT '1公告 2新档口 3今日特价',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1发布 0下线',
    deleted     TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_time (status, create_time DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '后台公告';

CREATE TABLE IF NOT EXISTS sys_operation_log (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    operator_id   BIGINT UNSIGNED          DEFAULT NULL,
    operator_name VARCHAR(32)              DEFAULT NULL,
    module        VARCHAR(30)     NOT NULL,
    action        VARCHAR(30)     NOT NULL,
    target_id     BIGINT UNSIGNED          DEFAULT NULL,
    detail        VARCHAR(500)             DEFAULT NULL,
    ip            VARCHAR(40)              DEFAULT NULL,
    create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_time (create_time DESC),
    KEY idx_operator (operator_id, create_time DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '后台操作日志';

-- ============================================================
-- M9：站内信（id 同时作为补拉 seq）
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_user_notice (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '同时作为单调递增 seq',
    user_id     BIGINT UNSIGNED NOT NULL,
    type        TINYINT         NOT NULL DEFAULT 4 COMMENT '1审核 2回复 3举报 4系统',
    title       VARCHAR(80)     NOT NULL,
    content     VARCHAR(500)             DEFAULT NULL,
    ref_id      BIGINT UNSIGNED          DEFAULT NULL,
    is_read     TINYINT         NOT NULL DEFAULT 0,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, is_read, id DESC),
    KEY idx_user_id (user_id, id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '站内通知';

-- ============================================================
-- 后续模块（M10 起再补）
-- ============================================================
-- M10：安全与体验加固，不新增业务表
