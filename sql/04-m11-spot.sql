-- ============================================================
-- M11：校外宝藏美食（UGC 投稿 + 审核）
-- 执行：mysql -uroot -p123456 campus_eat < sql/04-m11-spot.sql
-- ============================================================

CREATE TABLE IF NOT EXISTS food_spot (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name           VARCHAR(60)     NOT NULL COMMENT '店名/摊位名',
    category       TINYINT         NOT NULL DEFAULT 1 COMMENT '1小吃 2正餐 3面食 4饮品 5甜品 6其他',
    area_type      TINYINT         NOT NULL DEFAULT 2 COMMENT '1校内 2校外周边 3外卖',
    address        VARCHAR(120)    NOT NULL COMMENT '地址',
    landmark       VARCHAR(80)              DEFAULT NULL COMMENT '靠近哪个门/地标',
    lat            DECIMAL(9, 6)            DEFAULT NULL,
    lng            DECIMAL(9, 6)            DEFAULT NULL,
    price_avg      DECIMAL(6, 2)            DEFAULT NULL COMMENT '人均',
    open_time      VARCHAR(40)              DEFAULT NULL,
    cover_url      VARCHAR(255)             DEFAULT NULL COMMENT '主图 /upload/...',
    reason         VARCHAR(300)    NOT NULL COMMENT '推荐理由',
    submitter_id   BIGINT UNSIGNED NOT NULL,
    status         TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1发布 2驳回 3合并 4下线',
    reject_reason  VARCHAR(200)             DEFAULT NULL,
    merged_spot_id BIGINT UNSIGNED          DEFAULT NULL,
    want_cnt       INT             NOT NULL DEFAULT 0,
    been_cnt       INT             NOT NULL DEFAULT 0,
    dedup_hash     CHAR(64)        NOT NULL COMMENT '规范化名称+地址 SHA-256',
    handler_id     BIGINT UNSIGNED          DEFAULT NULL,
    handle_time    DATETIME                 DEFAULT NULL,
    create_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted        TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dedup (dedup_hash),
    KEY idx_status_time (status, create_time DESC),
    KEY idx_category (category, status, want_cnt DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '校外宝藏美食投稿';

CREATE TABLE IF NOT EXISTS food_spot_image (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    spot_id    BIGINT UNSIGNED NOT NULL,
    url        VARCHAR(255)    NOT NULL COMMENT '/upload/...',
    sort       INT             NOT NULL DEFAULT 0,
    create_time DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_spot (spot_id, sort)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '宝藏图片';

CREATE TABLE IF NOT EXISTS food_spot_vote (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    spot_id     BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL,
    vote_type   TINYINT         NOT NULL DEFAULT 1 COMMENT '1想去 2吃过',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_spot (user_id, spot_id),
    KEY idx_spot (spot_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '宝藏投票';

-- 演示数据：student 用户 id 由 02-dict.sql 决定，这里按用户名取
INSERT IGNORE INTO food_spot
(name, category, area_type, address, landmark, price_avg, open_time, reason,
 submitter_id, status, want_cnt, been_cnt, dedup_hash)
SELECT '后街炸鸡', 1, 2, '学校东门后街 12 号', '东门出去右转 200 米', 15.00, '11:00-22:30',
       '现炸鸡腿外酥里嫩，学生党性价比很高，晚上十点还在营业。',
       u.id, 1, 12, 8, SHA2('后街炸鸡|学校东门后街12号', 256)
FROM sys_user u WHERE u.username = 'student' LIMIT 1;

INSERT IGNORE INTO food_spot
(name, category, area_type, address, landmark, price_avg, open_time, reason,
 submitter_id, status, want_cnt, been_cnt, dedup_hash)
SELECT '阿婆手工芋圆', 5, 2, '学校南门对面小巷 3 号', '南门水果店旁', 9.00, '12:00-21:00',
       '芋圆现搓现煮，糖水不齁，夏天加冰很舒服。',
       u.id, 1, 9, 6, SHA2('阿婆手工芋圆|学校南门对面小巷3号', 256)
FROM sys_user u WHERE u.username = 'student' LIMIT 1;

INSERT IGNORE INTO food_spot
(name, category, area_type, address, landmark, price_avg, open_time, reason,
 submitter_id, status, want_cnt, been_cnt, dedup_hash)
SELECT '老陈牛肉面', 3, 2, '学校西门美食街 27 号', '西门出去直走到底', 18.00, '06:30-14:00',
       '汤头清亮，牛肉给得多，早八前吃一碗很顶。',
       u.id, 1, 7, 11, SHA2('老陈牛肉面|学校西门美食街27号', 256)
FROM sys_user u WHERE u.username = 'student' LIMIT 1;

INSERT IGNORE INTO food_spot
(name, category, area_type, address, landmark, price_avg, open_time, reason,
 submitter_id, status, want_cnt, been_cnt, dedup_hash)
SELECT '北门烤冷面', 1, 2, '学校北门夜市 5 号摊', '北门夜市入口第二家', 8.00, '17:00-23:30',
       '加蛋加肠才 10 块，酱料偏甜辣，晚自习后必买。',
       u.id, 0, 0, 0, SHA2('北门烤冷面|学校北门夜市5号', 256)
FROM sys_user u WHERE u.username = 'student' LIMIT 1;
