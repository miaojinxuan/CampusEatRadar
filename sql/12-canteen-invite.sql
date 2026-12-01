-- 商家邀请码升级为「只限定食堂」：给 sys_user 增加 canteen_id，并回填存量商家。
-- 可重复执行：列/索引已存在时跳过。
SET NAMES utf8mb4;

-- 1. 商家所属食堂（仅 STALL 有值）
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'canteen_id'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE sys_user ADD COLUMN canteen_id INT UNSIGNED NULL COMMENT ''商家所属食堂'' AFTER role',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 按食堂 + 角色 + 状态查询待审核商家
SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND INDEX_NAME = 'idx_user_canteen'
);
SET @ddl := IF(@idx_exists = 0,
    'ALTER TABLE sys_user ADD INDEX idx_user_canteen (canteen_id, role, status)',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 存量商家回填食堂：已绑定档口的账号按其档口所属食堂补齐
UPDATE sys_user u
    JOIN stall s ON s.id = u.stall_id
SET u.canteen_id = s.canteen_id
WHERE u.canteen_id IS NULL
  AND u.stall_id IS NOT NULL;

-- 自检
SHOW COLUMNS FROM sys_user LIKE 'canteen_id';
SHOW INDEX FROM sys_user WHERE Key_name = 'idx_user_canteen';
SELECT id, username, role, canteen_id, stall_id, status
FROM sys_user
WHERE role = 'STALL';
