-- 盐城找搭子 - 模拟数据导入脚本
-- 使用方法：mysql -u root -p buddyfinder < mock-data.sql

USE buddyfinder;

-- 清空现有数据（可选，谨慎使用）
-- TRUNCATE TABLE messages;
-- TRUNCATE TABLE applications;
-- TRUNCATE TABLE buddy_requests;
-- TRUNCATE TABLE users;

-- ============================================
-- 1. 用户数据（10个用户）
-- ============================================
INSERT INTO users (username, password, nickname, phone, email, avatar, gender, age, bio, location, status, create_time, update_time) VALUES
('zhangsan', '123456', '张三', '13800138001', 'zhangsan@example.com', 'https://via.placeholder.com/150', 'M', 25, '喜欢运动，特别是篮球和跑步', '亭湖区', 'ACTIVE', NOW(), NOW()),
('lisi', '123456', '李四', '13800138002', 'lisi@example.com', 'https://via.placeholder.com/150', 'F', 23, '美食爱好者，喜欢探店', '盐都区', 'ACTIVE', NOW(), NOW()),
('wangwu', '123456', '王五', '13800138003', 'wangwu@example.com', 'https://via.placeholder.com/150', 'M', 28, '游戏玩家，喜欢LOL和王者荣耀', '大丰区', 'ACTIVE', NOW(), NOW()),
('zhaoliu', '123456', '赵六', '13800138004', 'zhaoliu@example.com', 'https://via.placeholder.com/150', 'F', 26, '旅游达人，喜欢到处走走', '建湖县', 'ACTIVE', NOW(), NOW()),
('sunqi', '123456', '孙七', '13800138005', 'sunqi@example.com', 'https://via.placeholder.com/150', 'M', 24, '电影爱好者，喜欢看各种类型的电影', '射阳县', 'ACTIVE', NOW(), NOW()),
('zhouba', '123456', '周八', '13800138006', 'zhouba@example.com', 'https://via.placeholder.com/150', 'F', 22, '健身达人，每周至少去3次健身房', '阜宁县', 'ACTIVE', NOW(), NOW()),
('wujiu', '123456', '吴九', '13800138007', 'wujiu@example.com', 'https://via.placeholder.com/150', 'M', 27, '摄影爱好者，喜欢拍风景', '滨海县', 'ACTIVE', NOW(), NOW()),
('zhengshi', '123456', '郑十', '13800138008', 'zhengshi@example.com', 'https://via.placeholder.com/150', 'F', 25, '读书爱好者，喜欢在图书馆待一天', '响水县', 'ACTIVE', NOW(), NOW()),
('xiaoming', '123456', '小明', '13800138009', 'xiaoming@example.com', 'https://via.placeholder.com/150', 'M', 21, '学生，喜欢各种户外活动', '亭湖区', 'ACTIVE', NOW(), NOW()),
('xiaohong', '123456', '小红', '13800138010', 'xiaohong@example.com', 'https://via.placeholder.com/150', 'F', 24, '喜欢逛街和购物', '盐都区', 'ACTIVE', NOW(), NOW());

-- ============================================
-- 2. 找搭子需求数据（15个需求）
-- ============================================
INSERT INTO buddy_requests (user_id, title, description, category, location, activity_time, required_count, current_count, gender_requirement, min_age, max_age, status, contact, create_time, update_time) VALUES
-- 运动类
(1, '周末一起打篮球', '周末下午3点，在盐城体育馆打篮球，缺2个人，有基础的来', 'SPORTS', '盐城体育馆', DATE_ADD(NOW(), INTERVAL 2 DAY), 2, 0, 'ALL', 20, 35, 'OPEN', '微信：zhangsan123', NOW(), NOW()),
(6, '夜跑盐城公园', '每天晚上7点，在盐城公园夜跑，一起锻炼身体，缺3个人', 'SPORTS', '盐城公园', DATE_ADD(NOW(), INTERVAL 1 DAY), 3, 1, 'ALL', 18, 30, 'OPEN', '微信：zhouba456', NOW(), NOW()),

-- 游戏类
(3, '开黑打王者荣耀', '晚上8点开黑，段位钻石以上，缺2个队友', 'GAME', '线上', DATE_ADD(NOW(), INTERVAL 1 DAY), 2, 1, 'ALL', 18, 30, 'OPEN', 'QQ：123456789', NOW(), NOW()),
(7, '周末LOL五黑', '周末下午2点，一起打LOL，缺3个队友，段位不限', 'GAME', '线上', DATE_ADD(NOW(), INTERVAL 3 DAY), 3, 0, 'ALL', 18, 35, 'OPEN', '微信：wujiu789', NOW(), NOW()),

-- 旅游类
(4, '周末去大纵湖游玩', '周末去大纵湖一日游，自驾，缺2个人，AA制', 'TRAVEL', '大纵湖', DATE_ADD(NOW(), INTERVAL 4 DAY), 2, 1, 'ALL', 20, 35, 'OPEN', '微信：zhaoliu123', NOW(), NOW()),
(9, '盐城博物馆参观', '周六上午去盐城博物馆参观，了解盐城历史，缺3个人', 'TRAVEL', '盐城博物馆', DATE_ADD(NOW(), INTERVAL 5 DAY), 3, 0, 'ALL', 18, 40, 'OPEN', '电话：13800138009', NOW(), NOW()),

-- 美食类
(2, '探店新开的火锅店', '新开了一家火锅店，一起去尝尝，缺2个人，AA制', 'FOOD', '亭湖区万达广场', DATE_ADD(NOW(), INTERVAL 1 DAY), 2, 1, 'ALL', 20, 30, 'OPEN', '微信：lisi456', NOW(), NOW()),
(10, '周末烧烤聚餐', '周末下午去公园烧烤，自己带食材，缺3个人', 'FOOD', '盐城公园', DATE_ADD(NOW(), INTERVAL 3 DAY), 3, 0, 'ALL', 20, 35, 'OPEN', '微信：xiaohong789', NOW(), NOW()),

-- 电影类
(5, '看最新上映的电影', '周末晚上去看最新上映的电影，缺2个人，一起买票', 'MOVIE', '盐城万达影城', DATE_ADD(NOW(), INTERVAL 2 DAY), 2, 1, 'ALL', 18, 30, 'OPEN', '微信：sunqi123', NOW(), NOW()),
(8, '经典电影回顾', '周末下午一起看经典老电影，缺3个人，在家看', 'MOVIE', '亭湖区某小区', DATE_ADD(NOW(), INTERVAL 4 DAY), 3, 0, 'ALL', 20, 35, 'OPEN', '微信：zhengshi456', NOW(), NOW()),

-- 其他类
(1, '一起学习编程', '周末一起学习Java编程，互相督促，缺2个人', 'OTHER', '盐城图书馆', DATE_ADD(NOW(), INTERVAL 3 DAY), 2, 0, 'ALL', 20, 30, 'OPEN', '微信：zhangsan123', NOW(), NOW()),
(6, '摄影外拍活动', '周末去盐城湿地公园外拍，缺2个摄影爱好者', 'OTHER', '盐城湿地公园', DATE_ADD(NOW(), INTERVAL 5 DAY), 2, 1, 'ALL', 20, 35, 'OPEN', '微信：zhouba456', NOW(), NOW()),
(4, '周末骑行活动', '周末上午骑行盐城，路线约30公里，缺3个人', 'OTHER', '盐城市区', DATE_ADD(NOW(), INTERVAL 6 DAY), 3, 0, 'ALL', 20, 35, 'OPEN', '微信：zhaoliu123', NOW(), NOW()),
(2, '一起做志愿者', '周末去敬老院做志愿者，缺3个人，有爱心的小伙伴来', 'OTHER', '盐城某敬老院', DATE_ADD(NOW(), INTERVAL 7 DAY), 3, 0, 'ALL', 18, 40, 'OPEN', '微信：lisi456', NOW(), NOW()),
(5, '桌游聚会', '周末下午一起玩桌游，缺4个人，有各种桌游', 'OTHER', '亭湖区某咖啡厅', DATE_ADD(NOW(), INTERVAL 3 DAY), 4, 1, 'ALL', 20, 35, 'OPEN', '微信：sunqi123', NOW(), NOW());

-- ============================================
-- 3. 申请数据（20个申请）
-- ============================================
INSERT INTO applications (buddy_request_id, applicant_id, message, status, create_time, update_time) VALUES
-- 对需求1的申请
(1, 3, '我篮球打得还可以，想一起玩', 'ACCEPTED', NOW(), NOW()),
(1, 7, '我也喜欢打篮球，加我一个', 'PENDING', NOW(), NOW()),

-- 对需求2的申请
(2, 1, '想一起夜跑，锻炼身体', 'ACCEPTED', NOW(), NOW()),
(2, 5, '我也在盐城公园附近，一起跑', 'PENDING', NOW(), NOW()),
(2, 9, '想加入夜跑队伍', 'PENDING', NOW(), NOW()),

-- 对需求3的申请
(3, 7, '王者荣耀钻石段位，求组队', 'ACCEPTED', NOW(), NOW()),
(3, 9, '我也玩王者，一起开黑', 'PENDING', NOW(), NOW()),

-- 对需求4的申请
(4, 1, 'LOL老玩家，一起玩', 'PENDING', NOW(), NOW()),
(4, 3, '我也玩LOL，段位黄金', 'PENDING', NOW(), NOW()),
(4, 5, '周末有空，一起打', 'PENDING', NOW(), NOW()),

-- 对需求5的申请
(5, 2, '想一起去大纵湖，有车', 'ACCEPTED', NOW(), NOW()),
(5, 6, '我也想去，可以AA', 'PENDING', NOW(), NOW()),

-- 对需求7的申请
(7, 4, '喜欢吃火锅，一起啊', 'ACCEPTED', NOW(), NOW()),
(7, 8, '我也想去尝尝', 'PENDING', NOW(), NOW()),

-- 对需求9的申请
(9, 2, '想看新电影，一起买票', 'ACCEPTED', NOW(), NOW()),
(9, 6, '我也想看，一起吧', 'PENDING', NOW(), NOW()),

-- 对需求11的申请
(11, 3, '想一起学习编程', 'PENDING', NOW(), NOW()),
(11, 7, '我也在学Java，一起', 'PENDING', NOW(), NOW()),

-- 对需求12的申请
(12, 1, '喜欢摄影，想一起外拍', 'ACCEPTED', NOW(), NOW()),
(12, 5, '我也喜欢摄影，一起', 'PENDING', NOW(), NOW()),

-- 对需求15的申请
(15, 1, '喜欢玩桌游，一起啊', 'ACCEPTED', NOW(), NOW()),
(15, 3, '我也喜欢桌游', 'PENDING', NOW(), NOW()),
(15, 7, '想一起玩', 'PENDING', NOW(), NOW()),
(15, 9, '加我一个', 'PENDING', NOW(), NOW());

-- ============================================
-- 4. 消息数据（15条消息）
-- ============================================
INSERT INTO messages (sender_id, receiver_id, buddy_request_id, type, content, is_read, create_time) VALUES
-- 系统通知
(NULL, 1, 1, 'SYSTEM', '您的找搭子需求"周末一起打篮球"有新的申请', FALSE, NOW()),
(NULL, 2, 7, 'SYSTEM', '您的找搭子需求"探店新开的火锅店"有新的申请', FALSE, NOW()),
(NULL, 3, 3, 'SYSTEM', '您的找搭子申请"开黑打王者荣耀"已被通过', TRUE, NOW()),
(NULL, 4, 5, 'SYSTEM', '您的找搭子申请"周末去大纵湖游玩"已被通过', TRUE, NOW()),

-- 用户聊天
(1, 3, 1, 'CHAT', '你好，明天下午3点体育馆见', FALSE, DATE_ADD(NOW(), INTERVAL -2 HOUR)),
(3, 1, 1, 'CHAT', '好的，我会准时到的', TRUE, DATE_ADD(NOW(), INTERVAL -1 HOUR)),
(2, 4, 7, 'CHAT', '明天晚上7点万达广场见', FALSE, DATE_ADD(NOW(), INTERVAL -3 HOUR)),
(4, 2, 7, 'CHAT', '好的，不见不散', TRUE, DATE_ADD(NOW(), INTERVAL -2 HOUR)),
(1, 2, 5, 'CHAT', '大纵湖那边风景不错，期待', FALSE, DATE_ADD(NOW(), INTERVAL -1 DAY)),
(2, 1, 5, 'CHAT', '是的，我也很期待', TRUE, DATE_ADD(NOW(), INTERVAL -1 DAY)),
(5, 2, 9, 'CHAT', '电影票我已经买好了', FALSE, DATE_ADD(NOW(), INTERVAL -4 HOUR)),
(2, 5, 9, 'CHAT', '谢谢，到时候见', TRUE, DATE_ADD(NOW(), INTERVAL -3 HOUR)),
(1, 6, 12, 'CHAT', '周末外拍记得带相机', FALSE, DATE_ADD(NOW(), INTERVAL -5 HOUR)),
(6, 1, 12, 'CHAT', '好的，我会带的', TRUE, DATE_ADD(NOW(), INTERVAL -4 HOUR)),
(1, 5, 15, 'CHAT', '桌游聚会记得准时到', FALSE, DATE_ADD(NOW(), INTERVAL -6 HOUR));

-- ============================================
-- 5. 更新找搭子需求的当前人数（根据已通过的申请）
-- ============================================
UPDATE buddy_requests SET current_count = (
    SELECT COUNT(*) FROM applications 
    WHERE applications.buddy_request_id = buddy_requests.id 
    AND applications.status = 'ACCEPTED'
) WHERE id IN (1, 2, 3, 5, 7, 9, 12, 15);

-- 更新已满员的需求状态
UPDATE buddy_requests SET status = 'FULL' 
WHERE current_count >= required_count AND status = 'OPEN';

-- ============================================
-- 数据导入完成提示
-- ============================================
SELECT '数据导入完成！' AS message;
SELECT '用户数量：' AS info, COUNT(*) AS count FROM users;
SELECT '找搭子需求数量：' AS info, COUNT(*) AS count FROM buddy_requests;
SELECT '申请数量：' AS info, COUNT(*) AS count FROM applications;
SELECT '消息数量：' AS info, COUNT(*) AS count FROM messages;

