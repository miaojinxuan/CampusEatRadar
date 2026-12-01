-- 档口管理补充字段：排序与简介（不新增表）
USE campus_eat;

ALTER TABLE stall
    ADD COLUMN description VARCHAR(200) DEFAULT NULL COMMENT '档口简介' AFTER category,
    ADD COLUMN sort        INT          NOT NULL DEFAULT 0 COMMENT '同楼层排序，越小越靠前' AFTER status;

-- 已有数据按 id 给定一个初始顺序，后续可在后台调整
UPDATE stall SET sort = id WHERE sort = 0;
