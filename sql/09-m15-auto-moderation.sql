-- ============================================================
-- M15 内容自动审核（漂流瓶 + 菜品评价）
-- 依赖：01-schema.sql、08-m15-bottle.sql
-- 说明：
--   1. content_moderation 统一记录每个目标最近一次机器/人工决策；
--   2. 业务表补 risk_score / moderation_source / moderated_at，便于后台直接排序；
--   3. review_reply 新增 audit_status，前台只展示审核通过的回复；
--   4. 本脚本为一次性迁移脚本，执行一次即可。
-- ============================================================
USE campus_eat;

CREATE TABLE IF NOT EXISTS content_moderation (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    target_type    TINYINT         NOT NULL COMMENT '1瓶子 2瓶回应 3评价 4评价回复 5饭搭子',
    target_id      BIGINT UNSIGNED NOT NULL,
    user_id        BIGINT UNSIGNED NOT NULL,
    content_hash   CHAR(16)        NOT NULL COMMENT '归一化内容哈希',
    risk_score     TINYINT         NOT NULL COMMENT '0-100',
    decision       TINYINT         NOT NULL COMMENT '1通过 2人工 3驳回',
    source         TINYINT         NOT NULL DEFAULT 1 COMMENT '1自动 2人工 3申诉 4抽样',
    rule_hits      JSON                     DEFAULT NULL COMMENT '命中的规则与分值',
    reason         VARCHAR(200)             DEFAULT NULL,
    engine_version VARCHAR(20)     NOT NULL,
    reviewer_id    BIGINT UNSIGNED          DEFAULT NULL,
    review_action  TINYINT                  DEFAULT NULL,
    review_reason  VARCHAR(200)             DEFAULT NULL,
    created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at    DATETIME                 DEFAULT NULL,
    update_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_target (target_type, target_id),
    KEY idx_queue (decision, risk_score DESC, created_at),
    KEY idx_user (user_id, created_at),
    KEY idx_hash (content_hash, created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '内容自动审核记录';

ALTER TABLE drift_bottle
    ADD COLUMN risk_score TINYINT DEFAULT NULL COMMENT '机器风险分',
    ADD COLUMN moderation_source TINYINT DEFAULT NULL COMMENT '1自动 2人工 3申诉 4抽样',
    ADD COLUMN moderated_at DATETIME DEFAULT NULL;

ALTER TABLE drift_bottle_reply
    ADD COLUMN risk_score TINYINT DEFAULT NULL COMMENT '机器风险分',
    ADD COLUMN moderation_source TINYINT DEFAULT NULL COMMENT '1自动 2人工 3申诉 4抽样',
    ADD COLUMN moderated_at DATETIME DEFAULT NULL;

ALTER TABLE review
    ADD COLUMN risk_score TINYINT DEFAULT NULL COMMENT '机器风险分',
    ADD COLUMN moderation_source TINYINT DEFAULT NULL COMMENT '1自动 2人工 3申诉 4抽样',
    ADD COLUMN moderated_at DATETIME DEFAULT NULL;

ALTER TABLE review_reply
    ADD COLUMN audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1展示 2隐藏 3驳回',
    ADD COLUMN risk_score TINYINT DEFAULT NULL COMMENT '机器风险分',
    ADD COLUMN moderation_source TINYINT DEFAULT NULL COMMENT '1自动 2人工 3申诉 4抽样',
    ADD COLUMN moderated_at DATETIME DEFAULT NULL,
    ADD KEY idx_review_audit (review_id, audit_status);

-- 迁移前已存在的评价回复默认视为已通过，避免历史回复从详情页消失
UPDATE review_reply SET audit_status = 1 WHERE audit_status = 0;
