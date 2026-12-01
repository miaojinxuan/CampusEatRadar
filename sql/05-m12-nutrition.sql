-- ============================================================
-- M12 饮食营养：菜品营养、记餐、身体档案
-- 依赖：01-schema.sql（dish / sys_user）
-- 说明：
--   1. dish_nutrition 一菜一条，营养值按“标准一份”录入；
--   2. meal_log 保存记餐当时的快照，后台改菜不追溯历史；
--   3. user_nutrition_profile 一人一条，目标值由服务端计算后落库。
-- ============================================================
USE campus_eat;

CREATE TABLE IF NOT EXISTS dish_nutrition (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    dish_id       BIGINT UNSIGNED NOT NULL COMMENT '菜品 ID，一菜一条',
    serving_g     SMALLINT        NOT NULL DEFAULT 400 COMMENT '标准一份重量（克）',
    calories_kcal SMALLINT        NOT NULL COMMENT '一份热量（千卡）',
    protein_g     DECIMAL(5, 1)   NOT NULL DEFAULT 0 COMMENT '蛋白质（克）',
    fat_g         DECIMAL(5, 1)   NOT NULL DEFAULT 0 COMMENT '脂肪（克）',
    carbs_g       DECIMAL(5, 1)   NOT NULL DEFAULT 0 COMMENT '碳水（克）',
    fiber_g       DECIMAL(5, 1)            DEFAULT NULL COMMENT '膳食纤维（克）',
    sodium_mg     SMALLINT                 DEFAULT NULL COMMENT '钠（毫克）',
    source        TINYINT         NOT NULL DEFAULT 3 COMMENT '1成分表 2配方拆解 3同品类估算 4投稿/AI草稿',
    confidence    TINYINT         NOT NULL DEFAULT 2 COMMENT '可信度 1~3，3 最高',
    status        TINYINT         NOT NULL DEFAULT 2 COMMENT '0草稿 1待复核 2已审核',
    submitted_by  BIGINT UNSIGNED          DEFAULT NULL,
    reviewed_by   BIGINT UNSIGNED          DEFAULT NULL,
    create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dish (dish_id),
    KEY idx_status (status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜品营养（按标准一份）';

CREATE TABLE IF NOT EXISTS meal_log (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        BIGINT UNSIGNED NOT NULL,
    log_date       DATE            NOT NULL COMMENT '记餐日期',
    meal_type      TINYINT         NOT NULL COMMENT '1早 2午 3晚 4加餐',
    dish_id        BIGINT UNSIGNED          DEFAULT NULL,
    spot_id        BIGINT UNSIGNED          DEFAULT NULL COMMENT '校外宝藏，P1 预留',
    name_snapshot  VARCHAR(60)     NOT NULL COMMENT '写入时的菜名快照',
    servings       DECIMAL(4, 2)   NOT NULL DEFAULT 1.00 COMMENT '份数，0.25 的整数倍',
    calories_kcal  SMALLINT        NOT NULL COMMENT '快照热量（已乘份数）',
    protein_g      DECIMAL(5, 1)   NOT NULL DEFAULT 0,
    fat_g          DECIMAL(5, 1)   NOT NULL DEFAULT 0,
    carbs_g        DECIMAL(5, 1)   NOT NULL DEFAULT 0,
    client_id      VARCHAR(64)     NOT NULL COMMENT '前端幂等键',
    create_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_client (user_id, client_id),
    KEY idx_user_date (user_id, log_date),
    KEY idx_user_dish (user_id, dish_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户记餐（营养快照）';

CREATE TABLE IF NOT EXISTS user_nutrition_profile (
    user_id         BIGINT UNSIGNED NOT NULL,
    gender          TINYINT         NOT NULL COMMENT '1男 2女',
    birth_year      SMALLINT        NOT NULL,
    height_cm       SMALLINT        NOT NULL,
    weight_kg       DECIMAL(5, 1)   NOT NULL,
    activity_level  TINYINT         NOT NULL DEFAULT 2 COMMENT '1~5，越大越活跃',
    goal            TINYINT         NOT NULL DEFAULT 2 COMMENT '1减脂 2维持 3增肌',
    target_calories INT             NOT NULL COMMENT '目标热量（千卡/天）',
    target_protein  DECIMAL(5, 1)   NOT NULL,
    target_fat      DECIMAL(5, 1)   NOT NULL,
    target_carbs    DECIMAL(5, 1)   NOT NULL,
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户营养档案与目标';

-- ============================================================
-- 42 道演示菜品营养（source=3 同品类估算，confidence=2，status=2 已审核）
-- 数值为按标准份量的合理估算，仅用于课程演示，不作为医学依据。
-- ============================================================
INSERT INTO dish_nutrition
(dish_id, serving_g, calories_kcal, protein_g, fat_g, carbs_g, fiber_g, sodium_mg, source, confidence, status)
VALUES (1, 450, 720, 32.0, 22.0, 98.0, 3.0, 980, 3, 2, 2),
       (2, 450, 800, 30.0, 28.0, 107.0, 2.0, 860, 3, 2, 2),
       (3, 500, 950, 35.0, 58.0, 70.0, 6.0, 1650, 3, 2, 2),
       (4, 550, 620, 22.0, 18.0, 90.0, 3.5, 900, 3, 2, 2),
       (5, 600, 720, 30.0, 20.0, 105.0, 4.0, 1200, 3, 2, 2),
       (6, 450, 560, 12.0, 18.0, 85.0, 4.5, 1100, 3, 2, 2),
       (7, 650, 700, 25.0, 20.0, 105.0, 4.0, 1050, 3, 2, 2),
       (8, 420, 730, 20.0, 26.0, 100.0, 2.5, 950, 3, 2, 2),
       (9, 400, 830, 30.0, 52.0, 55.0, 3.0, 1250, 3, 2, 2),
       (10, 600, 720, 45.0, 51.0, 15.0, 2.0, 1300, 3, 2, 2),
       (11, 500, 800, 35.0, 28.0, 95.0, 3.0, 1150, 3, 2, 2),
       (12, 480, 850, 34.0, 32.0, 105.0, 3.5, 1080, 3, 2, 2),
       (13, 500, 740, 25.0, 24.0, 102.0, 5.0, 980, 3, 2, 2),
       (14, 400, 480, 42.0, 12.0, 48.0, 6.0, 650, 3, 2, 2),
       (15, 300, 300, 8.0, 16.0, 30.0, 6.5, 520, 3, 2, 2),
       (16, 200, 520, 15.0, 26.0, 56.0, 2.0, 780, 3, 2, 2),
       (17, 400, 350, 13.0, 8.0, 55.0, 1.5, 850, 3, 2, 2),
       (18, 240, 560, 22.0, 26.0, 58.0, 2.0, 900, 3, 2, 2),
       (19, 350, 470, 13.0, 20.0, 60.0, 2.5, 600, 3, 2, 2),
       (20, 650, 700, 30.0, 18.0, 102.0, 4.0, 1250, 3, 2, 2),
       (21, 480, 900, 38.0, 48.0, 70.0, 5.0, 1480, 3, 2, 2),
       (22, 500, 820, 30.0, 46.0, 65.0, 6.5, 1600, 3, 2, 2),
       (23, 450, 920, 35.0, 45.0, 88.0, 3.5, 1180, 3, 2, 2),
       (24, 250, 780, 30.0, 38.0, 78.0, 3.0, 1050, 3, 2, 2),
       (25, 500, 380, 4.0, 12.0, 64.0, 0.0, 180, 3, 2, 2),
       (26, 500, 160, 1.0, 0.0, 40.0, 0.5, 30, 3, 2, 2),
       (27, 180, 600, 36.0, 42.0, 12.0, 1.0, 1150, 3, 2, 2),
       (28, 300, 320, 8.0, 22.0, 22.0, 5.5, 980, 3, 2, 2),
       (29, 250, 520, 18.0, 22.0, 60.0, 2.0, 900, 3, 2, 2),
       (30, 250, 220, 14.0, 14.0, 8.0, 2.0, 620, 3, 2, 2),
       (31, 450, 740, 28.0, 24.0, 98.0, 3.5, 1020, 3, 2, 2),
       (32, 480, 850, 36.0, 34.0, 96.0, 4.0, 1100, 3, 2, 2),
       (33, 550, 720, 40.0, 26.0, 76.0, 4.0, 1350, 3, 2, 2),
       (34, 400, 620, 22.0, 20.0, 84.0, 3.0, 880, 3, 2, 2),
       (35, 420, 520, 22.0, 18.0, 66.0, 2.5, 950, 3, 2, 2),
       (36, 250, 250, 4.0, 1.0, 58.0, 4.5, 60, 3, 2, 2),
       (37, 450, 780, 26.0, 28.0, 100.0, 2.5, 1200, 3, 2, 2),
       (38, 500, 900, 42.0, 38.0, 94.0, 3.0, 1280, 3, 2, 2),
       (39, 400, 720, 26.0, 40.0, 65.0, 6.0, 1500, 3, 2, 2),
       (40, 400, 120, 0.0, 0.0, 30.0, 0.0, 40, 3, 2, 2),
       (41, 450, 800, 35.0, 26.0, 96.0, 3.0, 1150, 3, 2, 2),
       (42, 450, 700, 24.0, 24.0, 92.0, 3.0, 980, 3, 2, 2)
ON DUPLICATE KEY UPDATE serving_g     = VALUES(serving_g),
                        calories_kcal = VALUES(calories_kcal),
                        protein_g     = VALUES(protein_g),
                        fat_g         = VALUES(fat_g),
                        carbs_g       = VALUES(carbs_g),
                        fiber_g       = VALUES(fiber_g),
                        sodium_mg     = VALUES(sodium_mg),
                        source        = VALUES(source),
                        confidence    = VALUES(confidence),
                        status        = VALUES(status);
