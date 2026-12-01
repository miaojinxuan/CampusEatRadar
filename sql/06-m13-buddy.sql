-- ============================================================
-- M13 标签底座 + 饭搭子
-- 依赖：01-schema.sql（sys_user / dish / stall / canteen）
-- 说明：
--   1. 标签是菜品、评价、饭搭子共用的底座，本脚本写入干饭相关标签；
--   2. tag_rel 多态关联业务对象：1 菜品 / 2 评价 / 3 宝藏 / 4 饭搭子；
--   3. 饭搭子围绕具体菜品发起，buddy_post.dish_id 关联 dish，可空；
--   4. 饭搭子先审后发，buddy_apply 一人一帖一条，站内信仅参与者可见。
--
-- 升级提示：旧版 M13 表结构不含 dish_id，重跑前请先执行
--   DROP TABLE IF EXISTS buddy_message, buddy_apply, buddy_post, tag_rel, tag;
-- 本脚本种子数据可安全重复执行。
-- ============================================================
USE campus_eat;

CREATE TABLE IF NOT EXISTS tag (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name            VARCHAR(20)     NOT NULL COMMENT '展示名',
    normalized_name VARCHAR(20)     NOT NULL COMMENT '规范化名，去空白/全角/大小写',
    scope           TINYINT         NOT NULL DEFAULT 4 COMMENT '1兴趣 2口味 3场景 4通用',
    status          TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1启用 2禁用',
    use_count       INT             NOT NULL DEFAULT 0 COMMENT '被关联次数',
    hot_score       INT             NOT NULL DEFAULT 0 COMMENT '热门分：近7天×2+累计',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_scope_name (scope, normalized_name),
    KEY idx_status_hot (status, hot_score DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签字典';

CREATE TABLE IF NOT EXISTS tag_rel (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    tag_id      BIGINT UNSIGNED NOT NULL,
    target_type TINYINT         NOT NULL COMMENT '1菜品 2评价 3宝藏 4饭搭子',
    target_id   BIGINT UNSIGNED NOT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_target (tag_id, target_type, target_id),
    KEY idx_target (target_type, target_id),
    KEY idx_tag_time (tag_id, create_time)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签关联（多态）';

CREATE TABLE IF NOT EXISTS buddy_post (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id       BIGINT UNSIGNED NOT NULL COMMENT '发起人',
    dish_id       BIGINT UNSIGNED          DEFAULT NULL COMMENT '想一起吃的菜品，可空',
    title         VARCHAR(60)     NOT NULL,
    content       VARCHAR(600)    NOT NULL,
    activity_type TINYINT         NOT NULL DEFAULT 1 COMMENT '1食堂拼桌 2校外探店 3夜宵 4减脂餐',
    location      VARCHAR(40)     NOT NULL COMMENT '地点，仅到楼/门级别',
    start_time    DATETIME        NOT NULL COMMENT '活动开始时间',
    max_members   TINYINT         NOT NULL DEFAULT 4 COMMENT '人数上限（含发起人）',
    joined_count  TINYINT         NOT NULL DEFAULT 1 COMMENT '已加入人数（含发起人）',
    status        TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1招募中 2已满 3已结束 4下线/驳回',
    expire_time   DATETIME        NOT NULL COMMENT '到期自动结束',
    audit_reason  VARCHAR(100)             DEFAULT NULL,
    create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_time (status, start_time),
    KEY idx_user_time (user_id, create_time DESC),
    KEY idx_dish (dish_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '饭搭子招募帖';

CREATE TABLE IF NOT EXISTS buddy_apply (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    post_id     BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL COMMENT '申请人',
    message     VARCHAR(200)             DEFAULT NULL,
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝 3取消',
    handle_time DATETIME                 DEFAULT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_user (post_id, user_id),
    KEY idx_user_status (user_id, status),
    KEY idx_post_status (post_id, status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '饭搭子加入申请';

CREATE TABLE IF NOT EXISTS buddy_message (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    post_id      BIGINT UNSIGNED NOT NULL,
    from_user_id BIGINT UNSIGNED NOT NULL,
    to_user_id   BIGINT UNSIGNED NOT NULL,
    content      VARCHAR(300)    NOT NULL,
    read_time    DATETIME                 DEFAULT NULL,
    create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_post_id (post_id, id),
    KEY idx_to_read (to_user_id, read_time)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '饭搭子站内信';

-- ============================================================
-- 演示用户（密码均为 123456，与 student 相同密文）
-- ============================================================
INSERT INTO sys_user (username, password, nickname, role, status, credit)
VALUES ('xiaoyu',
        '$2a$10$Blvj1ro8QyP4qMFwp37gc.VY2GbDEfygbzneRnHLEyXq.WdCN62O.',
        '小雨', 'STUDENT', 1, 100),
       ('daxiong',
        '$2a$10$Blvj1ro8QyP4qMFwp37gc.VY2GbDEfygbzneRnHLEyXq.WdCN62O.',
        '大熊', 'STUDENT', 1, 96),
       ('linlin',
        '$2a$10$Blvj1ro8QyP4qMFwp37gc.VY2GbDEfygbzneRnHLEyXq.WdCN62O.',
        '林林', 'STUDENT', 1, 92)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

-- ============================================================
-- 20 个干饭标签：兴趣 5 / 口味 6 / 场景 5 / 通用 4
-- 兴趣=吃饭偏好，口味=味道，场景=什么时候吃，通用=一起吃的状态
-- ============================================================
INSERT INTO tag (id, name, normalized_name, scope, status, use_count, hot_score)
VALUES (1, '吃辣', '吃辣', 1, 1, 0, 0),
       (2, '甜党', '甜党', 1, 1, 0, 0),
       (3, '面食控', '面食控', 1, 1, 0, 0),
       (4, '米饭党', '米饭党', 1, 1, 0, 0),
       (5, '尝鲜', '尝鲜', 1, 1, 0, 0),
       (6, '麻辣', '麻辣', 2, 1, 0, 0),
       (7, '清淡', '清淡', 2, 1, 0, 0),
       (8, '酸甜', '酸甜', 2, 1, 0, 0),
       (9, '酱香', '酱香', 2, 1, 0, 0),
       (10, '下饭', '下饭', 2, 1, 0, 0),
       (11, '量大', '量大', 2, 1, 0, 0),
       (12, '拼桌', '拼桌', 3, 1, 0, 0),
       (13, '夜宵', '夜宵', 3, 1, 0, 0),
       (14, '早餐', '早餐', 3, 1, 0, 0),
       (15, '减脂', '减脂', 3, 1, 0, 0),
       (16, '探店', '探店', 3, 1, 0, 0),
       (17, '一人食', '一人食', 4, 1, 0, 0),
       (18, '出餐快', '出餐快', 4, 1, 0, 0),
       (19, '聊天', '聊天', 4, 1, 0, 0),
       (20, '新生', '新生', 4, 1, 0, 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), scope = VALUES(scope), status = VALUES(status);

-- ============================================================
-- 6 条演示饭搭子（5 条招募中 + 1 条待审），全部关联真实菜品
-- 菜品 id 来自 01-schema.sql 种子：3 麻辣香锅 / 10 剁椒鱼头 /
-- 18 小笼包 / 14 鸡胸轻食碗 / 27 烤鸡翅 / 6 酸辣粉
-- ============================================================
INSERT INTO buddy_post
(id, user_id, dish_id, title, content, activity_type, location, start_time, max_members,
 joined_count, status, expire_time)
VALUES (1, (SELECT id FROM sys_user WHERE username = 'xiaoyu'), 3,
        '中午一起吃麻辣香锅', '二食堂四楼，一个人点不了几个菜，想拼一桌。微辣起步，AA 制。',
        1, '二食堂四楼', DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 12 HOUR, 4, 3, 1,
        DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR),
       (2, (SELECT id FROM sys_user WHERE username = 'daxiong'), 10,
        '东门剁椒鱼头探店', '听说这家的鱼头很正宗，想约三个人一起点菜 AA，能吃辣优先。',
        2, '东门', DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 18 HOUR, 4, 2, 1,
        DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 20 HOUR),
       (3, (SELECT id FROM sys_user WHERE username = 'linlin'), 18,
        '早八前一起吃小笼包', '一食堂一楼，七点二十集合，吃完正好去上课。不聊手机，纯干饭。',
        1, '一食堂一楼', DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 7 HOUR, 3, 1, 1,
        DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 9 HOUR),
       (4, (SELECT id FROM sys_user WHERE username = 'student'), 14,
        '减脂期一起打卡轻食', '三食堂轻食窗口，鸡胸轻食碗，互相监督不点炸物。',
        4, '三食堂', DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 12 HOUR, 4, 2, 1,
        DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR),
       (5, (SELECT id FROM sys_user WHERE username = 'xiaoyu'), 27,
        '周末夜宵烤鸡翅', '四食堂烧烤窗口，晚上九点，吃完顺便去操场散步。',
        3, '四食堂', DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL 21 HOUR, 6, 4, 1,
        DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL 23 HOUR),
       (6, (SELECT id FROM sys_user WHERE username = 'daxiong'), 6,
        '酸辣粉拼桌，十分钟出餐', '六号档口，出餐快，想找赶时间的同学一起吃。',
        1, '二食堂二号档口', DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 12 HOUR, 3, 1, 0,
        DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 14 HOUR)
ON DUPLICATE KEY UPDATE dish_id = VALUES(dish_id), title = VALUES(title),
                        content = VALUES(content), activity_type = VALUES(activity_type),
                        location = VALUES(location), start_time = VALUES(start_time),
                        max_members = VALUES(max_members), joined_count = VALUES(joined_count),
                        status = VALUES(status), expire_time = VALUES(expire_time);

-- ============================================================
-- 帖子标签关联（每帖 3 个）
-- ============================================================
INSERT IGNORE INTO tag_rel (tag_id, target_type, target_id)
VALUES (6, 4, 1), (10, 4, 1), (12, 4, 1),
       (5, 4, 2), (16, 4, 2), (19, 4, 2),
       (14, 4, 3), (18, 4, 3), (20, 4, 3),
       (7, 4, 4), (15, 4, 4), (17, 4, 4),
       (13, 4, 5), (6, 4, 5), (12, 4, 5),
       (8, 4, 6), (12, 4, 6), (17, 4, 6);

-- 回填使用次数与热门分
UPDATE tag t
SET use_count = (SELECT COUNT(*) FROM tag_rel r WHERE r.tag_id = t.id),
    hot_score = (SELECT COUNT(*) FROM tag_rel r WHERE r.tag_id = t.id) * 2;

-- 演示申请：student 已通过 post 1；student 待审 post 2
INSERT IGNORE INTO buddy_apply (post_id, user_id, message, status, handle_time)
VALUES (1, (SELECT id FROM sys_user WHERE username = 'student'),
        '我也想吃香锅，中午可以来。', 1, NOW()),
       (2, (SELECT id FROM sys_user WHERE username = 'student'),
        '能吃辣，想试试剁椒鱼头。', 0, NULL);

-- 演示站内信：post 1 作者与已通过成员（重复执行不重复插入）
INSERT INTO buddy_message (post_id, from_user_id, to_user_id, content, create_time)
SELECT 1, a.id, b.id, '明天十二点二食堂四楼，到了喊我。', NOW()
FROM sys_user a, sys_user b
WHERE a.username = 'xiaoyu' AND b.username = 'student'
  AND NOT EXISTS (SELECT 1 FROM buddy_message WHERE post_id = 1);

INSERT INTO buddy_message (post_id, from_user_id, to_user_id, content, create_time)
SELECT 1, a.id, b.id, '收到，我提前十分钟到。', NOW()
FROM sys_user a, sys_user b
WHERE a.username = 'student' AND b.username = 'xiaoyu'
  AND NOT EXISTS (SELECT 1 FROM buddy_message WHERE post_id = 1 AND content LIKE '收到%');
