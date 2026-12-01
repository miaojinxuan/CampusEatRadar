-- ============================================================
-- M15 漂流瓶（干饭主题）
-- 依赖：01-schema.sql（sys_user / dish / stall / canteen）、
--       06-m13-buddy.sql（tag / tag_rel）
-- 说明：
--   1. 仅本校登录用户可见；匿名只隐藏身份，不隐藏内容审核责任；
--   2. 标签复用 tag_rel，瓶子的 target_type = 6（M14 已占用 5）；
--   3. 作者收瓶/5 条回应封顶后不再进入分发；过期 30 天后清空正文；
--   4. 本脚本可重复执行，演示数据仅在空表时写入。
-- ============================================================
USE campus_eat;

CREATE TABLE IF NOT EXISTS drift_bottle (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id     BIGINT UNSIGNED NOT NULL,
    type        TINYINT         NOT NULL COMMENT '1找饭搭子 2推荐菜 3许愿想吃',
    content     VARCHAR(80)     NOT NULL,
    dish_id     BIGINT UNSIGNED          DEFAULT NULL,
    stall_id    BIGINT UNSIGNED          DEFAULT NULL,
    canteen_id  BIGINT UNSIGNED          DEFAULT NULL,
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1漂流中 2已封顶 3已过期 4已下线',
    reply_cnt   TINYINT         NOT NULL DEFAULT 0,
    report_cnt  TINYINT         NOT NULL DEFAULT 0,
    audit_reason VARCHAR(100)            DEFAULT NULL,
    expire_time DATETIME        NOT NULL,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_expire (status, expire_time),
    KEY idx_user (user_id),
    KEY idx_dish (dish_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '干饭漂流瓶';

CREATE TABLE IF NOT EXISTS drift_bottle_reply (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    bottle_id   BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL,
    content     VARCHAR(60)     NOT NULL,
    dish_id     BIGINT UNSIGNED          DEFAULT NULL,
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1展示 2已隐藏',
    report_cnt  TINYINT         NOT NULL DEFAULT 0,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bottle_user (bottle_id, user_id),
    KEY idx_bottle_status (bottle_id, status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '漂流瓶回应，一瓶一人一条';

CREATE TABLE IF NOT EXISTS drift_bottle_pick (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    bottle_id   BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL,
    pick_date   DATE            NOT NULL,
    acted       TINYINT         NOT NULL DEFAULT 0 COMMENT '0未回应 1已回应 2已举报',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bottle_user (bottle_id, user_id),
    KEY idx_user_date (user_id, pick_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户捞瓶记录，同时做去重';

CREATE TABLE IF NOT EXISTS drift_bottle_report (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    target_type TINYINT         NOT NULL COMMENT '1瓶子 2回应',
    target_id   BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL,
    reason      VARCHAR(50)     NOT NULL,
    handled     TINYINT         NOT NULL DEFAULT 0,
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_target_user (target_type, target_id, user_id),
    KEY idx_handled (handled, create_time)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '漂流瓶/回应举报';

-- ============================================================
-- 演示数据：仅当瓶子表为空时写入，避免重复执行产生脏数据
-- ============================================================
INSERT INTO drift_bottle (user_id, type, content, dish_id, stall_id, canteen_id,
                          status, reply_cnt, report_cnt, expire_time, create_time)
SELECT * FROM (
    SELECT 12 AS user_id, 1 AS type,
           '周五中午想去二食堂吃麻辣香锅，有人一起拼个桌吗？' AS content,
           3 AS dish_id,
           (SELECT stall_id FROM dish WHERE id = 3) AS stall_id,
           (SELECT s.canteen_id FROM dish d JOIN stall s ON s.id = d.stall_id WHERE d.id = 3) AS canteen_id,
           1 AS status, 0 AS reply_cnt, 0 AS report_cnt,
           DATE_ADD(NOW(), INTERVAL 3 DAY) AS expire_time,
           DATE_SUB(NOW(), INTERVAL 2 HOUR) AS create_time
    UNION ALL
    SELECT 13, 2, '三食堂的番茄鸡蛋面汤头很稳，赶早八前来一碗刚好。', 4,
           (SELECT stall_id FROM dish WHERE id = 4),
           (SELECT s.canteen_id FROM dish d JOIN stall s ON s.id = d.stall_id WHERE d.id = 4),
           1, 0, 0, DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 20 HOUR)
    UNION ALL
    SELECT 14, 3, '许愿一食堂能出低脂鸡胸饭，减脂期真的需要。', NULL, NULL, NULL,
           1, 0, 0, DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)
    UNION ALL
    SELECT 2, 2, '香菇滑鸡饭份量实在，鸡肉给得大方，适合中午补一顿。', 1,
           (SELECT stall_id FROM dish WHERE id = 1),
           (SELECT s.canteen_id FROM dish d JOIN stall s ON s.id = d.stall_id WHERE d.id = 1),
           1, 0, 0, DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 HOUR)
) t
WHERE NOT EXISTS (SELECT 1 FROM drift_bottle);

-- 演示标签（target_type=6），按名称找现有标签，不写死 id
INSERT INTO tag_rel (tag_id, target_type, target_id, create_time)
SELECT t.id, 6, b.id, NOW()
FROM tag t
JOIN drift_bottle b ON b.content = '周五中午想去二食堂吃麻辣香锅，有人一起拼个桌吗？'
WHERE t.normalized_name IN ('麻辣', '吃辣')
  AND NOT EXISTS (SELECT 1 FROM tag_rel r
                   WHERE r.target_type = 6 AND r.target_id = b.id AND r.tag_id = t.id);

INSERT INTO tag_rel (tag_id, target_type, target_id, create_time)
SELECT t.id, 6, b.id, NOW()
FROM tag t
JOIN drift_bottle b ON b.content = '三食堂的番茄鸡蛋面汤头很稳，赶早八前来一碗刚好。'
WHERE t.normalized_name IN ('清淡', '面食控')
  AND NOT EXISTS (SELECT 1 FROM tag_rel r
                   WHERE r.target_type = 6 AND r.target_id = b.id AND r.tag_id = t.id);

INSERT INTO tag_rel (tag_id, target_type, target_id, create_time)
SELECT t.id, 6, b.id, NOW()
FROM tag t
JOIN drift_bottle b ON b.content = '许愿一食堂能出低脂鸡胸饭，减脂期真的需要。'
WHERE t.normalized_name IN ('清淡', '便宜')
  AND NOT EXISTS (SELECT 1 FROM tag_rel r
                   WHERE r.target_type = 6 AND r.target_id = b.id AND r.tag_id = t.id);

INSERT INTO tag_rel (tag_id, target_type, target_id, create_time)
SELECT t.id, 6, b.id, NOW()
FROM tag t
JOIN drift_bottle b ON b.content = '香菇滑鸡饭份量实在，鸡肉给得大方，适合中午补一顿。'
WHERE t.normalized_name IN ('下饭', '量大')
  AND NOT EXISTS (SELECT 1 FROM tag_rel r
                   WHERE r.target_type = 6 AND r.target_id = b.id AND r.tag_id = t.id);

-- 演示回应：学生乙已回应大熊的推荐瓶，状态直接展示
INSERT INTO drift_bottle_reply (bottle_id, user_id, content, dish_id, status, create_time)
SELECT b.id, 10, '同意，番茄鸡蛋面早八窗口基本不用等。', 4, 1, DATE_SUB(NOW(), INTERVAL 1 HOUR)
FROM drift_bottle b
WHERE b.content = '三食堂的番茄鸡蛋面汤头很稳，赶早八前来一碗刚好。'
  AND NOT EXISTS (SELECT 1 FROM drift_bottle_reply r
                   WHERE r.bottle_id = b.id AND r.user_id = 10);

UPDATE drift_bottle b
SET reply_cnt = (SELECT COUNT(*) FROM drift_bottle_reply r WHERE r.bottle_id = b.id AND r.status = 1)
WHERE b.content = '三食堂的番茄鸡蛋面汤头很稳，赶早八前来一碗刚好。';
