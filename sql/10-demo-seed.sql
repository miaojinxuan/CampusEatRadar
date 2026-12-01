-- 演示数据补全：公告 / 评价 / 收藏 / 食签 / 记餐 / 校外宝藏 / 饭搭子 / 漂流瓶
-- 说明：所有行使用固定主键或唯一键，可重复执行；评分在末尾按线上口径重算。

USE campus_eat;
SET NAMES utf8mb4;

START TRANSACTION;

-- ============ 1. 公告（首页与公告详情可见） ============
INSERT INTO sys_notice (id, title, content, type, status, deleted, create_time, update_time) VALUES
(101, '12 月食堂营业时间调整', '一食堂早餐档提前至 06:30 开餐；四食堂风味窗口延长至 22:30，夜宵档 21:00 后仍有烧烤与粥品供应。', 1, 1, 0, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),
(102, '三食堂轻食窗口上新', '新增鸡胸轻食碗与缤纷蔬菜沙拉，单份 480 kcal 以内，支持少酱、无酱，减脂期同学可以放心选。', 2, 1, 0, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),
(103, '今日特价：蜜汁叉烧饭 12 元', '一食堂二楼烧腊饭窗口，今日 11:00-13:00 蜜汁叉烧饭特价 12 元，售完即止。', 3, 1, 0, NOW() - INTERVAL 5 HOUR, NOW() - INTERVAL 5 HOUR),
(104, '期末周夜宵档延时至 23:00', '四食堂夜宵粥铺 21:00-23:00 供应皮蛋瘦肉粥、烤红薯，图书馆自习的同学可顺路带走。', 1, 1, 0, NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 2 HOUR)
ON DUPLICATE KEY UPDATE title = VALUES(title), content = VALUES(content), type = VALUES(type),
    status = 1, deleted = 0, update_time = NOW();

-- ============ 2. 评价（固定 ID 1001-1058，评分末尾统一重算） ============
INSERT INTO review (id, dish_id, stall_id, user_id, score_overall, score_taste, score_portion, score_value, score_hygiene,
                    content, tags, is_anon, audit_status, visible_status, useful_cnt, like_cnt, reply_cnt, create_time) VALUES
-- 香菇滑鸡饭
(1001, 1, 3, 12, 5, 5, 5, 4, 4, '鸡肉给得足，香菇味很浓，酱汁拌饭刚好，不咸。', '酱香,下饭', 0, 1, 0, 4, 6, 0, NOW() - INTERVAL 2 DAY),
(1002, 1, 3, 13, 4, 4, 5, 5, 4, '12 块在食堂算实在，出餐也快，饭点不用等太久。', '出餐快,便宜', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 5 DAY),
(1003, 1, 3, 14, 4, 4, 4, 4, 4, '米饭稍微软了点，整体还是常点的一道。', '家常', 0, 1, 0, 1, 2, 0, NOW() - INTERVAL 11 DAY),
-- 蜜汁叉烧饭
(1004, 2, 3, 10, 4, 4, 4, 4, 4, '叉烧甜咸口，肥瘦相间，配的青菜很解腻。', '甜口,酱香', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 3 DAY),
(1005, 2, 3, 11, 5, 5, 4, 3, 4, '份量对男生刚好，肉再多两片就完美了。', '量大', 1, 1, 0, 2, 5, 0, NOW() - INTERVAL 8 DAY),
(1006, 2, 3, 14, 4, 4, 4, 5, 4, '比校外烧腊店便宜，味道一点不输。', '便宜,下饭', 0, 1, 0, 1, 2, 0, NOW() - INTERVAL 21 DAY),
-- 麻辣香锅
(1007, 3, 4, 12, 5, 5, 5, 4, 4, '自选菜很新鲜，微辣就很够味，记得配碗米饭。', '吃辣,下饭', 0, 1, 0, 6, 9, 0, NOW() - INTERVAL 1 DAY),
(1008, 3, 4, 10, 5, 4, 5, 4, 4, '两个人点一锅刚好吃完，人均 15 左右。', '量大,便宜', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 6 DAY),
(1009, 3, 4, 13, 4, 5, 4, 4, 4, '味道没得说，就是饭点要等一会儿，建议错峰。', '麻辣,香', 1, 1, 0, 2, 3, 0, NOW() - INTERVAL 15 DAY),
-- 红烧牛肉面
(1010, 5, 12, 2, 4, 4, 4, 4, 4, '牛肉块大且炖得烂，汤头偏咸但很香。', '汤浓,面条劲道', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 4 DAY),
(1011, 5, 12, 12, 5, 5, 5, 4, 4, '冬天来一碗很舒服，面量也足。', '热乎,管饱', 0, 1, 0, 4, 6, 0, NOW() - INTERVAL 12 DAY),
(1012, 5, 12, 13, 4, 4, 5, 5, 4, '13 块肉给这么多，性价比可以。', '便宜', 0, 1, 0, 1, 2, 0, NOW() - INTERVAL 25 DAY),
-- 农家小炒肉
(1013, 9, 8, 12, 5, 5, 4, 4, 4, '锅气很足，青椒够辣，下饭神器。', '锅气,吃辣', 0, 1, 0, 5, 7, 0, NOW() - INTERVAL 2 DAY),
(1014, 9, 8, 10, 4, 4, 5, 4, 4, '油稍微多一点，配米饭正好。', '湘菜,下饭', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 10 DAY),
(1015, 9, 8, 13, 4, 4, 4, 4, 3, '肉片偏肥，介意的话慎点。', '微辣', 1, 1, 0, 1, 1, 0, NOW() - INTERVAL 28 DAY),
-- 黄焖鸡米饭
(1016, 11, 9, 2, 4, 4, 5, 4, 4, '汤汁浓，土豆入味，鸡肉不柴。', '酱香,下饭', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 1 DAY),
(1017, 11, 9, 13, 5, 4, 5, 5, 4, '米饭可以免费加，男生也能吃饱。', '量大,便宜', 0, 1, 0, 3, 5, 0, NOW() - INTERVAL 8 DAY),
(1018, 11, 9, 10, 3, 3, 4, 4, 4, '微辣基本不辣，爱吃辣的可以点中辣。', '微辣', 0, 1, 0, 1, 1, 0, NOW() - INTERVAL 20 DAY),
-- 鸡胸轻食碗
(1019, 14, 11, 2, 5, 4, 4, 4, 5, '鸡胸不柴，酱汁分开装，热量标得很清楚。', '低卡,高蛋白', 0, 1, 0, 5, 8, 0, NOW() - INTERVAL 2 DAY),
(1020, 14, 11, 10, 4, 4, 4, 4, 5, '减脂期连吃一周也不腻，蔬菜新鲜。', '减脂,清淡', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 9 DAY),
(1021, 14, 11, 14, 5, 4, 4, 5, 4, '16 块在轻食里算便宜，份量一般。', '便宜', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 22 DAY),
-- 小笼包
(1022, 18, 1, 14, 5, 5, 4, 4, 4, '皮薄汁多，六只刚好，配豆浆很搭。', '早餐,热乎', 0, 1, 0, 5, 7, 0, NOW() - INTERVAL 2 DAY),
(1023, 18, 1, 12, 4, 4, 4, 5, 4, '早八前来一笼，出餐很快。', '出餐快,早餐', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 7 DAY),
(1024, 18, 1, 10, 5, 5, 4, 4, 4, '偶尔皮会破，整体还是喜欢。', '家常', 1, 1, 0, 1, 2, 0, NOW() - INTERVAL 24 DAY),
-- 珍珠奶茶
(1025, 25, 15, 13, 5, 5, 4, 4, 4, '珍珠煮得软糯，甜度可以选，五分糖刚好。', '甜党,甜口', 0, 1, 0, 4, 6, 0, NOW() - INTERVAL 1 DAY),
(1026, 25, 15, 11, 4, 4, 4, 5, 4, '比校外奶茶便宜，下课顺路带一杯。', '便宜', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 6 DAY),
(1027, 25, 15, 14, 4, 4, 4, 4, 4, '茶味偏淡，奶味再重一点会更好。', '甜口', 1, 1, 0, 1, 1, 0, NOW() - INTERVAL 20 DAY),
-- 烤鸡翅
(1028, 27, 16, 13, 5, 5, 4, 3, 4, '现烤的，皮脆肉嫩，撒的料很香。', '夜宵,香', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 2 DAY),
(1029, 27, 16, 10, 4, 4, 4, 3, 4, '三只 12 块略贵，但味道值。', '夜宵', 0, 1, 0, 2, 2, 0, NOW() - INTERVAL 13 DAY),
(1030, 27, 16, 12, 4, 4, 3, 3, 4, '等的时间有点久，建议先点别的垫垫。', '夜宵', 0, 1, 0, 1, 1, 0, NOW() - INTERVAL 30 DAY),
-- 鲜肉馄饨
(1031, 35, 1, 14, 5, 5, 5, 5, 4, '馄饨个头不小，汤里有紫菜虾皮，很鲜。', '早餐,汤浓', 0, 1, 0, 4, 6, 0, NOW() - INTERVAL 1 DAY),
(1032, 35, 1, 13, 4, 4, 4, 5, 4, '早上来一碗暖胃，九块很值。', '早餐,便宜', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 12 DAY),
(1033, 35, 1, 11, 4, 4, 4, 4, 4, '皮稍厚，馅的味道不错。', '清淡', 0, 1, 0, 1, 1, 0, NOW() - INTERVAL 26 DAY),
-- 其余单品各一条
(1034, 4, 2, 11, 5, 5, 4, 5, 4, '番茄味浓，鸡蛋给得大方，酸口很开胃。', '酸甜,开胃', 0, 1, 0, 3, 5, 0, NOW() - INTERVAL 2 DAY),
(1035, 6, 6, 10, 5, 5, 4, 4, 4, '酸辣够劲，粉很筋道，花生米很香。', '酸辣,开胃', 0, 1, 0, 4, 5, 0, NOW() - INTERVAL 1 DAY),
(1036, 7, 6, 13, 4, 4, 5, 4, 4, '砂锅端上来还咕嘟着，汤很鲜。', '热乎,汤浓', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 3 DAY),
(1037, 8, 5, 2, 3, 3, 4, 4, 4, '粒粒分明，配料不少，就是稍微有点油。', '家常,管饱', 0, 1, 0, 1, 1, 0, NOW() - INTERVAL 6 DAY),
(1038, 10, 8, 14, 5, 5, 5, 4, 4, '鱼头新鲜，剁椒够辣，适合三个人分。', '吃辣,湘菜', 0, 1, 0, 4, 6, 0, NOW() - INTERVAL 4 DAY),
(1039, 12, 10, 11, 4, 4, 4, 4, 4, '铁板滋滋响，牛肉嫩，黑椒味足。', '酱香,下饭', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 5 DAY),
(1040, 13, 13, 12, 5, 4, 4, 4, 4, '锅巴很香，拌开之后味道不错。', '韩式,香', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 3 DAY),
(1041, 16, 7, 12, 4, 4, 4, 5, 4, '加蛋加生菜，刷的酱很香，当早餐刚好。', '早餐,便宜', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 6 DAY),
(1042, 17, 17, 13, 5, 5, 4, 5, 4, '粥熬得绵，皮蛋和瘦肉都不少，夜宵首选。', '夜宵,清淡', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 1 DAY),
(1043, 20, 2, 11, 4, 4, 4, 4, 4, '面是现拉的，汤清味正，牛肉片薄但香。', '面条劲道,汤浓', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 4 DAY),
(1044, 21, 4, 2, 4, 4, 4, 4, 4, '鸡肉入味，配菜可以自己选，微辣刚好。', '麻辣,下饭', 0, 1, 0, 2, 2, 0, NOW() - INTERVAL 3 DAY),
(1045, 22, 4, 10, 4, 4, 5, 4, 4, '一个人吃刚好，荤素搭配，汤底够味。', '麻辣,一人食', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 5 DAY),
(1046, 23, 14, 12, 5, 4, 5, 4, 4, '鸡腿外皮酥，肉汁还在，配的酱不错。', '香,管饱', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 2 DAY),
(1047, 26, 15, 2, 4, 4, 4, 5, 4, '柠檬味很足，不齁甜，特别解腻。', '酸甜,清淡', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 3 DAY),
(1048, 29, 16, 14, 4, 4, 4, 5, 4, '加蛋加肠，酱料甜辣，就是夜市的味道。', '夜宵,便宜', 0, 1, 0, 2, 2, 0, NOW() - INTERVAL 5 DAY),
(1049, 31, 5, 2, 4, 4, 4, 4, 4, '家常味道，肉丝不少，青椒很脆。', '家常,下饭', 0, 1, 0, 1, 2, 0, NOW() - INTERVAL 7 DAY),
(1050, 32, 5, 13, 5, 5, 4, 4, 4, '牛腩炖得烂，土豆吸满汤汁，很下饭。', '酱香,管饱', 0, 1, 0, 3, 4, 0, NOW() - INTERVAL 4 DAY),
(1051, 33, 8, 12, 5, 5, 4, 4, 4, '酸菜够酸，鱼片嫩，辣度适中。', '酸辣,吃辣', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 6 DAY),
(1052, 34, 2, 2, 4, 4, 4, 4, 4, '麻酱香，鸡丝不柴，夏天吃很清爽。', '清淡,开胃', 0, 1, 0, 2, 2, 0, NOW() - INTERVAL 8 DAY),
(1053, 37, 3, 12, 4, 4, 4, 5, 4, '卤汁拌饭很香，肉燥肥瘦合适。', '酱香,下饭', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 5 DAY),
(1054, 38, 3, 10, 4, 4, 5, 4, 4, '两种肉都能吃到，适合纠结的人。', '量大,下饭', 0, 1, 0, 1, 2, 0, NOW() - INTERVAL 9 DAY),
(1055, 39, 4, 14, 4, 4, 4, 4, 4, '小份对女生刚好，菜可以自己挑。', '麻辣,一人食', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 3 DAY),
(1056, 40, 15, 2, 5, 4, 4, 5, 4, '冰的很解辣，酸甜适中。', '酸甜,开胃', 0, 1, 0, 2, 3, 0, NOW() - INTERVAL 1 DAY),
(1057, 41, 10, 13, 4, 4, 4, 4, 4, '鸡腿卤得入味，配菜清爽。', '酱香,管饱', 0, 1, 0, 2, 2, 0, NOW() - INTERVAL 4 DAY),
(1058, 42, 10, 12, 3, 3, 4, 5, 4, '青椒炒蛋很家常，蛋给得多。', '家常,便宜', 0, 1, 0, 1, 1, 0, NOW() - INTERVAL 7 DAY)
ON DUPLICATE KEY UPDATE score_overall = VALUES(score_overall), content = VALUES(content),
    tags = VALUES(tags), audit_status = 1, deleted = 0;

-- 清理早期联调留下的测试评价（含手机号 / M3SMOKE 标记）
UPDATE review SET deleted = 1 WHERE id IN (1, 2, 4);

-- 档口/管理员回复（评价详情页可见）
INSERT INTO review_reply (id, review_id, user_id, content, audit_status, create_time) VALUES
(101, 1001, 6, '谢谢反馈，香菇滑鸡的酱汁我们一直现调，欢迎常来。', 1, NOW() - INTERVAL 1 DAY),
(102, 1007, 1, '感谢支持，麻辣香锅自选菜每日补货两次，饭点人多建议错峰。', 1, NOW() - INTERVAL 20 HOUR),
(103, 1019, 6, '轻食碗的酱汁可以单独打包，需要无酱直接和窗口说。', 1, NOW() - INTERVAL 1 DAY),
(104, 1035, 1, '酸辣粉的辣度可调，不能吃辣可以要微辣。', 1, NOW() - INTERVAL 8 HOUR)
ON DUPLICATE KEY UPDATE content = VALUES(content), audit_status = 1;

UPDATE review r
SET r.reply_cnt = (SELECT COUNT(*) FROM review_reply rr WHERE rr.review_id = r.id AND rr.audit_status = 1)
WHERE r.id BETWEEN 1001 AND 1058;

-- ============ 3. 收藏（学生账号 2 的收藏页可见） ============
INSERT IGNORE INTO favorite (user_id, dish_id, create_time) VALUES
(2, 3, NOW() - INTERVAL 6 DAY), (2, 5, NOW() - INTERVAL 5 DAY), (2, 11, NOW() - INTERVAL 4 DAY),
(2, 14, NOW() - INTERVAL 3 DAY), (2, 18, NOW() - INTERVAL 2 DAY), (2, 25, NOW() - INTERVAL 1 DAY),
(2, 27, NOW() - INTERVAL 12 HOUR), (2, 35, NOW() - INTERVAL 6 HOUR),
(19, 3, NOW() - INTERVAL 2 DAY), (19, 14, NOW() - INTERVAL 1 DAY);

-- ============ 4. 食签（连续 7 天，今日食签与连续天数可见） ============
INSERT IGNORE INTO pick_log (user_id, dish_id, pick_date, meal_type, method, eaten, eaten_time, feedback, req_id, create_time) VALUES
(2, 18, CURDATE(), 1, 1, 1, NOW() - INTERVAL 2 HOUR, 1, 'seed-pick-u2-d0-a', NOW() - INTERVAL 5 HOUR),
(2, 14, CURDATE(), 2, 1, 0, NULL, 0, 'seed-pick-u2-d0-b', NOW() - INTERVAL 4 HOUR),
(2, 27, CURDATE(), 4, 1, 0, NULL, 0, 'seed-pick-u2-d0-c', NOW() - INTERVAL 3 HOUR),
(2, 5, CURDATE() - INTERVAL 1 DAY, 2, 1, 1, NOW() - INTERVAL 1 DAY, 1, 'seed-pick-u2-d1-a', NOW() - INTERVAL 1 DAY),
(2, 11, CURDATE() - INTERVAL 1 DAY, 3, 1, 1, NOW() - INTERVAL 1 DAY, 0, 'seed-pick-u2-d1-b', NOW() - INTERVAL 1 DAY),
(2, 3, CURDATE() - INTERVAL 2 DAY, 2, 1, 1, NOW() - INTERVAL 2 DAY, 1, 'seed-pick-u2-d2-a', NOW() - INTERVAL 2 DAY),
(2, 35, CURDATE() - INTERVAL 2 DAY, 1, 1, 0, NULL, 0, 'seed-pick-u2-d2-b', NOW() - INTERVAL 2 DAY),
(2, 14, CURDATE() - INTERVAL 3 DAY, 2, 1, 1, NOW() - INTERVAL 3 DAY, 1, 'seed-pick-u2-d3-a', NOW() - INTERVAL 3 DAY),
(2, 9, CURDATE() - INTERVAL 3 DAY, 3, 1, 0, NULL, 0, 'seed-pick-u2-d3-b', NOW() - INTERVAL 3 DAY),
(2, 25, CURDATE() - INTERVAL 4 DAY, 2, 1, 1, NOW() - INTERVAL 4 DAY, 0, 'seed-pick-u2-d4-a', NOW() - INTERVAL 4 DAY),
(2, 16, CURDATE() - INTERVAL 4 DAY, 1, 1, 0, NULL, 0, 'seed-pick-u2-d4-b', NOW() - INTERVAL 4 DAY),
(2, 23, CURDATE() - INTERVAL 5 DAY, 2, 1, 1, NOW() - INTERVAL 5 DAY, 1, 'seed-pick-u2-d5-a', NOW() - INTERVAL 5 DAY),
(2, 6, CURDATE() - INTERVAL 5 DAY, 3, 1, 0, NULL, 0, 'seed-pick-u2-d5-b', NOW() - INTERVAL 5 DAY),
(2, 18, CURDATE() - INTERVAL 6 DAY, 1, 1, 1, NOW() - INTERVAL 6 DAY, 0, 'seed-pick-u2-d6-a', NOW() - INTERVAL 6 DAY),
(2, 32, CURDATE() - INTERVAL 6 DAY, 2, 1, 0, NULL, 0, 'seed-pick-u2-d6-b', NOW() - INTERVAL 6 DAY),
(19, 3, CURDATE(), 2, 1, 0, NULL, 0, 'seed-pick-u19-d0-a', NOW() - INTERVAL 2 HOUR),
(19, 25, CURDATE(), 2, 1, 0, NULL, 0, 'seed-pick-u19-d0-b', NOW() - INTERVAL 90 MINUTE),
(19, 9, CURDATE(), 3, 1, 0, NULL, 0, 'seed-pick-u19-d0-c', NOW() - INTERVAL 60 MINUTE),
(12, 3, CURDATE(), 2, 1, 0, NULL, 0, 'seed-pick-u12-d0-a', NOW() - INTERVAL 4 HOUR),
(13, 14, CURDATE(), 2, 1, 0, NULL, 0, 'seed-pick-u13-d0-a', NOW() - INTERVAL 3 HOUR),
(14, 18, CURDATE(), 1, 1, 0, NULL, 0, 'seed-pick-u14-d0-a', NOW() - INTERVAL 2 HOUR);

-- 清理 root 账号在功能联调时留下的当日测试食签
DELETE FROM pick_log
WHERE user_id = 19 AND pick_date = CURDATE() AND req_id NOT LIKE 'seed-%';

-- ============ 5. 记餐（学生账号 2 近 7 天营养趋势可见） ============
INSERT IGNORE INTO meal_log (user_id, log_date, meal_type, dish_id, name_snapshot, servings,
                              calories_kcal, protein_g, fat_g, carbs_g, client_id, create_time) VALUES
(2, CURDATE(), 1, 18, '小笼包（6只）', 1.00, 560, 22.0, 26.0, 58.0, 'seed-meal-u2-d0-1', NOW() - INTERVAL 5 HOUR),
(2, CURDATE(), 2, 14, '鸡胸轻食碗', 1.00, 480, 42.0, 12.0, 48.0, 'seed-meal-u2-d0-2', NOW() - INTERVAL 4 HOUR),
(2, CURDATE(), 3, 3, '麻辣香锅', 1.00, 950, 35.0, 58.0, 70.0, 'seed-meal-u2-d0-3', NOW() - INTERVAL 3 HOUR),
(2, CURDATE() - INTERVAL 1 DAY, 1, 35, '鲜肉馄饨', 1.00, 520, 22.0, 18.0, 66.0, 'seed-meal-u2-d1-1', NOW() - INTERVAL 1 DAY),
(2, CURDATE() - INTERVAL 1 DAY, 2, 11, '黄焖鸡米饭', 1.00, 800, 35.0, 28.0, 95.0, 'seed-meal-u2-d1-2', NOW() - INTERVAL 1 DAY),
(2, CURDATE() - INTERVAL 1 DAY, 3, 9, '农家小炒肉', 1.00, 830, 30.0, 52.0, 55.0, 'seed-meal-u2-d1-3', NOW() - INTERVAL 1 DAY),
(2, CURDATE() - INTERVAL 2 DAY, 1, 16, '手抓饼加蛋', 1.00, 520, 15.0, 26.0, 56.0, 'seed-meal-u2-d2-1', NOW() - INTERVAL 2 DAY),
(2, CURDATE() - INTERVAL 2 DAY, 2, 5, '红烧牛肉面', 1.00, 720, 30.0, 20.0, 105.0, 'seed-meal-u2-d2-2', NOW() - INTERVAL 2 DAY),
(2, CURDATE() - INTERVAL 2 DAY, 3, 27, '烤鸡翅（3只）', 1.00, 600, 36.0, 42.0, 12.0, 'seed-meal-u2-d2-3', NOW() - INTERVAL 2 DAY),
(2, CURDATE() - INTERVAL 3 DAY, 1, 18, '小笼包（6只）', 1.00, 560, 22.0, 26.0, 58.0, 'seed-meal-u2-d3-1', NOW() - INTERVAL 3 DAY),
(2, CURDATE() - INTERVAL 3 DAY, 2, 23, '炸鸡腿饭', 1.00, 920, 35.0, 45.0, 88.0, 'seed-meal-u2-d3-2', NOW() - INTERVAL 3 DAY),
(2, CURDATE() - INTERVAL 3 DAY, 3, 14, '鸡胸轻食碗', 1.00, 480, 42.0, 12.0, 48.0, 'seed-meal-u2-d3-3', NOW() - INTERVAL 3 DAY),
(2, CURDATE() - INTERVAL 4 DAY, 1, 35, '鲜肉馄饨', 1.00, 520, 22.0, 18.0, 66.0, 'seed-meal-u2-d4-1', NOW() - INTERVAL 4 DAY),
(2, CURDATE() - INTERVAL 4 DAY, 2, 3, '麻辣香锅', 1.00, 950, 35.0, 58.0, 70.0, 'seed-meal-u2-d4-2', NOW() - INTERVAL 4 DAY),
(2, CURDATE() - INTERVAL 4 DAY, 3, 5, '红烧牛肉面', 1.00, 720, 30.0, 20.0, 105.0, 'seed-meal-u2-d4-3', NOW() - INTERVAL 4 DAY),
(2, CURDATE() - INTERVAL 5 DAY, 1, 16, '手抓饼加蛋', 1.00, 520, 15.0, 26.0, 56.0, 'seed-meal-u2-d5-1', NOW() - INTERVAL 5 DAY),
(2, CURDATE() - INTERVAL 5 DAY, 2, 14, '鸡胸轻食碗', 1.00, 480, 42.0, 12.0, 48.0, 'seed-meal-u2-d5-2', NOW() - INTERVAL 5 DAY),
(2, CURDATE() - INTERVAL 5 DAY, 3, 9, '农家小炒肉', 1.00, 830, 30.0, 52.0, 55.0, 'seed-meal-u2-d5-3', NOW() - INTERVAL 5 DAY),
(2, CURDATE() - INTERVAL 6 DAY, 1, 18, '小笼包（6只）', 1.00, 560, 22.0, 26.0, 58.0, 'seed-meal-u2-d6-1', NOW() - INTERVAL 6 DAY),
(2, CURDATE() - INTERVAL 6 DAY, 2, 11, '黄焖鸡米饭', 1.00, 800, 35.0, 28.0, 95.0, 'seed-meal-u2-d6-2', NOW() - INTERVAL 6 DAY),
(2, CURDATE() - INTERVAL 6 DAY, 3, 5, '红烧牛肉面', 1.00, 720, 30.0, 20.0, 105.0, 'seed-meal-u2-d6-3', NOW() - INTERVAL 6 DAY);

-- ============ 6. 校外宝藏：补两家店 + 投票热度 ============
INSERT INTO food_spot (id, name, category, area_type, address, landmark, price_avg, open_time,
                       reason, submitter_id, status, want_cnt, been_cnt, dedup_hash, handler_id, handle_time, create_time) VALUES
(101, '黄记糖水铺', 5, 2, '学校南门美食街 9 号', '南门', 8.00, '12:00-22:30',
 '现煮芋圆和杨枝甘露料很足，下午没课的时候来一碗很解暑。', 10, 1, 0, 0,
 SHA2('黄记糖水铺|学校南门美食街 9 号', 256), 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),
(102, '深夜豆浆铺', 6, 2, '学校北门夜市 2 号摊', '北门', 6.00, '20:00-02:00',
 '豆浆现磨，油条现炸，夜宵档收摊前喝一碗热豆浆很舒服。', 12, 1, 0, 0,
 SHA2('深夜豆浆铺|学校北门夜市 2 号摊', 256), 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY)
ON DUPLICATE KEY UPDATE name = VALUES(name), reason = VALUES(reason), status = 1;

INSERT IGNORE INTO food_spot_vote (spot_id, user_id, vote_type, create_time) VALUES
(1, 2, 2, NOW() - INTERVAL 6 DAY), (1, 10, 2, NOW() - INTERVAL 5 DAY), (1, 11, 1, NOW() - INTERVAL 4 DAY),
(1, 12, 2, NOW() - INTERVAL 3 DAY), (2, 2, 2, NOW() - INTERVAL 5 DAY), (2, 13, 1, NOW() - INTERVAL 4 DAY),
(2, 14, 2, NOW() - INTERVAL 3 DAY), (3, 2, 2, NOW() - INTERVAL 7 DAY), (3, 11, 2, NOW() - INTERVAL 6 DAY),
(3, 12, 1, NOW() - INTERVAL 5 DAY), (3, 13, 2, NOW() - INTERVAL 2 DAY), (4, 12, 1, NOW() - INTERVAL 2 DAY),
(4, 14, 2, NOW() - INTERVAL 1 DAY), (5, 2, 1, NOW() - INTERVAL 4 DAY), (5, 10, 2, NOW() - INTERVAL 3 DAY),
(101, 2, 1, NOW() - INTERVAL 2 DAY), (101, 11, 2, NOW() - INTERVAL 1 DAY), (101, 13, 1, NOW() - INTERVAL 12 HOUR),
(102, 12, 1, NOW() - INTERVAL 1 DAY), (102, 14, 2, NOW() - INTERVAL 6 HOUR);

UPDATE food_spot s
SET s.want_cnt = (SELECT COUNT(*) FROM food_spot_vote v WHERE v.spot_id = s.id AND v.vote_type = 1),
    s.been_cnt = (SELECT COUNT(*) FROM food_spot_vote v WHERE v.spot_id = s.id AND v.vote_type = 2)
WHERE s.status = 1;

-- ============ 7. 饭搭子（招募中，列表与详情可见） ============
INSERT INTO buddy_post (id, user_id, dish_id, title, content, activity_type, location, start_time,
                        max_members, joined_count, status, expire_time, create_time) VALUES
(101, 12, 3, '今天中午二食堂麻辣香锅拼桌',
 '四楼麻辣香锅，自选菜 AA，微辣起步，想凑四个人一起点，菜能多几样。', 1, '二食堂四楼',
 NOW() + INTERVAL 8 HOUR, 4, 2, 1, NOW() + INTERVAL 10 HOUR, NOW() - INTERVAL 2 HOUR),
(102, 13, 27, '今晚四食堂烧烤夜宵局',
 '九点烧烤窗口集合，烤鸡翅和烤冷面都点，吃完去操场走两圈消食。', 3, '四食堂二楼',
 NOW() + INTERVAL 18 HOUR, 5, 2, 1, NOW() + INTERVAL 21 HOUR, NOW() - INTERVAL 3 HOUR),
(103, 14, 18, '明早一食堂小笼包快闪',
 '七点二十集合，一笼小笼包配豆浆，吃完各上各的早八，不耽误。', 1, '一食堂一楼',
 NOW() + INTERVAL 1 DAY, 3, 1, 1, NOW() + INTERVAL 1 DAY + INTERVAL 2 HOUR, NOW() - INTERVAL 5 HOUR),
(104, 2, 14, '减脂期三食堂轻食打卡',
 '鸡胸轻食碗加蔬菜沙拉，互相监督不点炸物，连续打卡三天。', 4, '三食堂',
 NOW() + INTERVAL 1 DAY + INTERVAL 4 HOUR, 4, 2, 1, NOW() + INTERVAL 1 DAY + INTERVAL 6 HOUR, NOW() - INTERVAL 1 HOUR),
(105, 11, 10, '周末东门剁椒鱼头探店',
 '约三个人 AA，能吃辣优先，吃完顺便逛夜市，人均 30 左右。', 2, '东门',
 NOW() + INTERVAL 2 DAY, 4, 1, 1, NOW() + INTERVAL 2 DAY + INTERVAL 2 HOUR, NOW() - INTERVAL 4 HOUR),
(106, 12, 25, '四食堂奶茶拼单第二杯半价',
 '下午三点奶茶窗口拼单，珍珠奶茶第二杯半价，凑够四杯就走。', 1, '四食堂一楼',
 NOW() + INTERVAL 6 HOUR, 4, 2, 1, NOW() + INTERVAL 7 HOUR, NOW() - INTERVAL 30 MINUTE)
ON DUPLICATE KEY UPDATE title = VALUES(title), content = VALUES(content), location = VALUES(location),
    start_time = VALUES(start_time), expire_time = VALUES(expire_time), joined_count = VALUES(joined_count), status = 1;

-- 让历史遗留的过期待审帖不再占审核队列
UPDATE buddy_post SET status = 3 WHERE id = 6 AND status = 0 AND expire_time < NOW();

INSERT IGNORE INTO buddy_apply (post_id, user_id, message, status, create_time) VALUES
(102, 2, '带我一个，能吃辣，九点准时到。', 0, NOW() - INTERVAL 1 HOUR),
(105, 12, '周末有空，鱼头我来负责点。', 0, NOW() - INTERVAL 30 MINUTE);

INSERT IGNORE INTO buddy_message (post_id, from_user_id, to_user_id, content, read_time, create_time) VALUES
(101, 12, 2, '中午四楼见，我先去占位。', NULL, NOW() - INTERVAL 20 MINUTE),
(102, 13, 2, '烧烤窗口在二楼最里面，别走错啦。', NULL, NOW() - INTERVAL 15 MINUTE);

-- ============ 8. 漂流瓶（漂流中，分发候选可见） ============
INSERT INTO drift_bottle (id, user_id, type, content, dish_id, stall_id, canteen_id, status,
                          reply_cnt, report_cnt, expire_time, create_time) VALUES
(101, 12, 1, '明早一食堂小笼包，七点二十拼个桌？', 18, 1, 1, 1, 0, 0, NOW() + INTERVAL 2 DAY, NOW() - INTERVAL 2 HOUR),
(102, 13, 2, '三食堂番茄鸡蛋面汤头很稳，早八前来一碗刚好。', 4, 2, 3, 1, 0, 0, NOW() + INTERVAL 3 DAY, NOW() - INTERVAL 4 HOUR),
(103, 14, 3, '许愿四食堂夜宵档加个低脂鸡胸饭，减脂期真的需要。', NULL, NULL, 4, 1, 0, 0, NOW() + INTERVAL 4 DAY, NOW() - INTERVAL 6 HOUR),
(104, 10, 2, '二食堂酸辣粉记得加卤蛋，酸辣开胃。', 6, 6, 2, 1, 0, 0, NOW() + INTERVAL 2 DAY, NOW() - INTERVAL 8 HOUR),
(105, 11, 1, '中午三食堂轻食窗口，有没有一起打卡的？', 14, 11, 3, 1, 0, 0, NOW() + INTERVAL 3 DAY, NOW() - INTERVAL 1 HOUR)
ON DUPLICATE KEY UPDATE content = VALUES(content), expire_time = VALUES(expire_time), status = 1;

INSERT INTO drift_bottle_reply (id, bottle_id, user_id, content, dish_id, status, create_time) VALUES
(101, 101, 13, '我也常去，明早一起。', 18, 1, NOW() - INTERVAL 1 HOUR),
(102, 102, 2, '这家我加过牛肉，更顶。', 5, 1, NOW() - INTERVAL 3 HOUR),
(103, 104, 12, '卤蛋必加，再加点豆皮。', 6, 1, NOW() - INTERVAL 7 HOUR),
(104, 105, 2, '算我一个，我点鸡胸碗。', 14, 1, NOW() - INTERVAL 40 MINUTE)
ON DUPLICATE KEY UPDATE content = VALUES(content), status = 1;

UPDATE drift_bottle b
SET b.reply_cnt = (SELECT COUNT(*) FROM drift_bottle_reply r WHERE r.bottle_id = b.id AND r.status = 1)
WHERE b.id >= 101;

-- ============ 9. 内容审核队列（后台可见待人工复核样例） ============
INSERT INTO content_moderation (target_type, target_id, user_id, content_hash, risk_score, decision, source,
                                rule_hits, reason, engine_version, created_at) VALUES
(3, 1002, 13, SUBSTRING(SHA2('seed-1002', 256), 1, 16), 62, 2, 1,
 JSON_OBJECT('contact', 62), '命中联系方式疑似项，转人工复核', 'demo-1.0', NOW() - INTERVAL 2 HOUR),
(5, 106, 12, SUBSTRING(SHA2('seed-106', 256), 1, 16), 48, 2, 1,
 JSON_OBJECT('ad', 48), '疑似营销表述，转人工复核', 'demo-1.0', NOW() - INTERVAL 1 HOUR)
ON DUPLICATE KEY UPDATE risk_score = VALUES(risk_score), decision = 2, reason = VALUES(reason);

-- ============ 10. 按线上口径重算评分与档口聚合 ============
UPDATE dish d
LEFT JOIN (
    SELECT r.dish_id,
           COUNT(*) AS cnt,
           SUM(r.score_overall) AS sm,
           SUM(r.score_overall * POW(0.5, GREATEST(TIMESTAMPDIFF(MINUTE, r.create_time, NOW()), 0) / 43200)) AS ws,
           SUM(POW(0.5, GREATEST(TIMESTAMPDIFF(MINUTE, r.create_time, NOW()), 0) / 43200)) AS wt
    FROM review r
    WHERE r.audit_status = 1 AND r.deleted = 0
    GROUP BY r.dish_id
) x ON x.dish_id = d.id
LEFT JOIN (
    SELECT d2.meal_type AS mt, AVG(r2.score_overall) AS baseline
    FROM review r2
    JOIN dish d2 ON d2.id = r2.dish_id
    WHERE r2.audit_status = 1 AND r2.deleted = 0 AND d2.deleted = 0 AND d2.status <> 0
    GROUP BY d2.meal_type
) b ON b.mt = d.meal_type
SET d.score_sum = COALESCE(x.sm, 0),
    d.score_cnt = COALESCE(x.cnt, 0),
    d.avg_score = IF(x.cnt IS NULL, NULL, ROUND(x.sm / x.cnt, 2)),
    d.bayes_score = IF(x.cnt IS NULL, NULL,
                       ROUND((x.ws + 10 * COALESCE(b.baseline, 3.5)) / (x.wt + 10), 2)),
    d.score_time = NOW()
WHERE d.deleted = 0;

UPDATE stall s
SET s.dish_cnt = (SELECT COUNT(*) FROM dish d
                  WHERE d.stall_id = s.id AND d.deleted = 0 AND d.status <> 0),
    s.avg_score = (SELECT ROUND(AVG(d.avg_score), 2) FROM dish d
                   WHERE d.stall_id = s.id AND d.deleted = 0 AND d.status <> 0
                     AND d.avg_score IS NOT NULL);

COMMIT;
