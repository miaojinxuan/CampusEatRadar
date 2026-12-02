-- ============================================================
-- M17：菜品角色 + 摇一摇一餐组合
-- 1) 菜品角色复用 tag(scope=6)：主食 / 主菜 / 配菜 / 饮品，每道菜只挂 1 个
-- 2) 清空旧的 dish.tags 口味串与菜品标签关联（只保留角色）
-- 3) pick_log 增加 combo_ids，记录一餐组合里的搭配菜（不新增表）
-- 可重复执行：角色回填前会先清空菜品关联。
-- ============================================================
USE campus_eat;

-- ---------- 1. 角色字典 ----------
INSERT INTO tag (name, normalized_name, scope, status, use_count, hot_score)
VALUES ('主食', '主食', 6, 1, 0, 0),
       ('主菜', '主菜', 6, 1, 0, 0),
       ('配菜', '配菜', 6, 1, 0, 0),
       ('饮品', '饮品', 6, 1, 0, 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), status = 1;

-- ---------- 2. 清空旧口味标签 ----------
DELETE tr
FROM tag_rel tr
WHERE tr.target_type = 1;

UPDATE dish
SET tags = NULL
WHERE deleted = 0;

-- ---------- 3. 按菜名 / 档口分类回填角色（兜底主菜） ----------
INSERT INTO tag_rel (tag_id, target_type, target_id)
SELECT t.id, 1, d.id
FROM dish d
         JOIN stall s ON s.id = d.stall_id
         JOIN tag t ON t.scope = 6
    AND t.name = (CASE
                      WHEN d.name REGEXP '奶茶|咖啡|果茶|柠檬茶|豆浆|酸梅汤|果汁|饮料|可乐|酸奶' THEN '饮品'
                      WHEN s.category = '饮品' THEN '饮品'
                      WHEN d.name REGEXP '沙拉|凉菜|青菜|时蔬|豆腐|茄子|西兰花|生菜|蔬菜' THEN '配菜'
                      WHEN d.name REGEXP '饭|面|粉|粥|包|饼|馒头|红薯|馄饨|饺' THEN '主食'
                      WHEN d.name REGEXP '鱼头|小炒|鸡翅|烤鱼|干锅|红烧|卤|炒肉|牛腩|双拼|香锅|冒菜|麻辣烫' THEN '主菜'
                      ELSE '主菜'
                      END)
WHERE d.deleted = 0;

-- ---------- 4. 一餐组合的搭配菜 ----------
ALTER TABLE pick_log
    ADD COLUMN combo_ids VARCHAR(120) DEFAULT NULL COMMENT '一餐组合的搭配菜 id，逗号分隔（anchor 仍在 dish_id）';
