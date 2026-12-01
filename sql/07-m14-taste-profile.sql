-- ============================================================
-- M14 用户档案自动生成（干饭画像）
-- 依赖：01-schema.sql（sys_user / dish / review / favorite / pick_log）、
--       05-m12-nutrition.sql（meal_log / dish_nutrition）、06-m13-buddy.sql（tag / tag_rel / buddy_*）
-- 说明：
--   1. 画像只存聚合快照，不存明细；明细永远从源表现算，删评价/取消收藏后重算即消失；
--   2. 六维雷达、Top 标签、Top 食堂、时段分布以 JSON 存快照；
--   3. 趣味标签 scope=5，只由画像服务写入，菜品/饭搭子表单不展示；
--   4. 本脚本可重复执行。
-- ============================================================
USE campus_eat;

CREATE TABLE IF NOT EXISTS user_taste_profile (
    user_id        BIGINT UNSIGNED NOT NULL,
    data_count     INT             NOT NULL DEFAULT 0 COMMENT '参与计算的 180 天行为数',
    confidence     TINYINT         NOT NULL DEFAULT 0 COMMENT '0生成中 1初步 2稳定 3完整',
    persona_code   VARCHAR(20)              DEFAULT NULL COMMENT '人格编码',
    persona_name   VARCHAR(20)              DEFAULT NULL COMMENT '人格展示名',
    persona_tag_id BIGINT UNSIGNED          DEFAULT NULL COMMENT '主趣味标签 id',
    spicy_avg      DECIMAL(3, 2)            DEFAULT NULL COMMENT '辣度加权均值 0~3',
    price_avg      DECIMAL(6, 2)            DEFAULT NULL COMMENT '客单价加权均值',
    kcal_avg       INT                      DEFAULT NULL COMMENT '单次热量加权均值',
    health_score   TINYINT                  DEFAULT NULL COMMENT '健康维度 0~100',
    meat_ratio     DECIMAL(4, 3)            DEFAULT NULL COMMENT '荤食权重占比 0~1',
    night_ratio    DECIMAL(4, 3)            DEFAULT NULL COMMENT '21:00-02:00 行为占比',
    novelty        DECIMAL(4, 3)            DEFAULT NULL COMMENT '不同菜品数 / 行为数',
    radar          JSON                     DEFAULT NULL COMMENT '六维：辣力/肉食/性价比/尝鲜/夜宵/健康',
    top_tags       JSON                     DEFAULT NULL COMMENT 'Top6 标签名',
    canteen_top    JSON                     DEFAULT NULL COMMENT 'Top3 食堂',
    meal_time      JSON                     DEFAULT NULL COMMENT '就餐时段分布',
    version        INT             NOT NULL DEFAULT 1,
    hidden         TINYINT         NOT NULL DEFAULT 0 COMMENT '1 不公开画像',
    computed_at    DATETIME        NOT NULL,
    PRIMARY KEY (user_id),
    KEY idx_persona (persona_code),
    KEY idx_hidden (hidden)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户干饭画像快照';

-- ============================================================
-- 20 个趣味标签（scope=5）
-- 不写死 id：依赖 uk(scope, normalized_name) 去重，避免与用户申请的标签 id 冲突。
-- 只由 TasteProfileService 写入 tag_rel(target_type=5)。
-- ============================================================
INSERT INTO tag (name, normalized_name, scope, status, use_count, hot_score)
VALUES ('无辣不欢', '无辣不欢', 5, 1, 0, 0),
       ('甜党本党', '甜党本党', 5, 1, 0, 0),
       ('清淡养生', '清淡养生', 5, 1, 0, 0),
       ('重口爱好者', '重口爱好者', 5, 1, 0, 0),
       ('酸甜口', '酸甜口', 5, 1, 0, 0),
       ('食堂考古学家', '食堂考古学家', 5, 1, 0, 0),
       ('新菜尝鲜官', '新菜尝鲜官', 5, 1, 0, 0),
       ('窗口排队王', '窗口排队王', 5, 1, 0, 0),
       ('错峰干饭人', '错峰干饭人', 5, 1, 0, 0),
       ('光盘行动派', '光盘行动派', 5, 1, 0, 0),
       ('9.9 战神', '9.9战神', 5, 1, 0, 0),
       ('性价比猎手', '性价比猎手', 5, 1, 0, 0),
       ('偶尔奢侈一把', '偶尔奢侈一把', 5, 1, 0, 0),
       ('加个鸡腿', '加个鸡腿', 5, 1, 0, 0),
       ('早八干饭人', '早八干饭人', 5, 1, 0, 0),
       ('夜宵常驻民', '夜宵常驻民', 5, 1, 0, 0),
       ('饭点精确到分', '饭点精确到分', 5, 1, 0, 0),
       ('减脂气氛组', '减脂气氛组', 5, 1, 0, 0),
       ('碳水永动机', '碳水永动机', 5, 1, 0, 0),
       ('蛋白质信徒', '蛋白质信徒', 5, 1, 0, 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), status = 1;
