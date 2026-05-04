-- ============================================
-- 社区活动与公共场地预约系统初始数据
-- ============================================

USE community_venue;

-- ============================================
-- 1. 初始场地数据
-- ============================================
INSERT INTO venue (id, name, type, location, capacity, facilities, images, hourly_fee, status, open_time, close_time, contact_name, contact_phone) VALUES
(1001, '多功能厅A', 'HALL', '1号楼1层', 200, '["投影仪","音响系统","LED显示屏","空调","桌椅"]', '["https://example.com/images/hall1.jpg"]', 500.00, 'AVAILABLE', '08:00:00', '22:00:00', '张管理员', '13800138001'),
(1002, '多功能厅B', 'HALL', '1号楼2层', 150, '["投影仪","音响系统","空调","桌椅"]', '["https://example.com/images/hall2.jpg"]', 400.00, 'AVAILABLE', '08:00:00', '22:00:00', '李管理员', '13800138002'),
(1003, '小型会议室1', 'MEETING_ROOM', '2号楼1层', 20, '["投影仪","白板","空调","会议桌椅"]', '["https://example.com/images/meeting1.jpg"]', 100.00, 'AVAILABLE', '08:00:00', '22:00:00', '王管理员', '13800138003'),
(1004, '小型会议室2', 'MEETING_ROOM', '2号楼1层', 15, '["投影仪","白板","空调","会议桌椅"]', '["https://example.com/images/meeting2.jpg"]', 80.00, 'AVAILABLE', '08:00:00', '22:00:00', '赵管理员', '13800138004'),
(1005, '户外广场', 'OUTDOOR_FIELD', '社区中心', 500, '["音响系统","电源插座"]', '["https://example.com/images/outdoor1.jpg"]', 200.00, 'AVAILABLE', '06:00:00', '22:00:00', '刘管理员', '13800138005'),
(1006, '篮球场', 'SPORTS_COURT', '3号楼东侧', 50, '["篮球架","灯光","休息座椅"]', '["https://example.com/images/basketball.jpg"]', 150.00, 'AVAILABLE', '08:00:00', '22:00:00', '陈管理员', '13800138006'),
(1007, '共享厨房', 'KITCHEN', '4号楼1层', 30, '["电磁炉","微波炉","冰箱","餐桌","基本厨具"]', '["https://example.com/images/kitchen.jpg"]', 120.00, 'AVAILABLE', '08:00:00', '20:00:00', '周管理员', '13800138007'),
(1008, '花园露台', 'GARDEN', '5号楼顶层', 80, '["遮阳伞","桌椅","绿植"]', '["https://example.com/images/garden.jpg"]', 180.00, 'AVAILABLE', '08:00:00', '20:00:00', '吴管理员', '13800138008');

-- ============================================
-- 2. 初始社区成员数据
-- ============================================
INSERT INTO community_member (id, user_id, name, phone, building_id, unit_no, role, verified) VALUES
(2001, 1, '张三', '13900139001', 1, '101', 'ADMIN', 1),
(2002, 2, '李四', '13900139002', 1, '102', 'VOLUNTEER', 1),
(2003, 3, '王五', '13900139003', 2, '201', 'RESIDENT', 1),
(2004, 4, '赵六', '13900139004', 2, '202', 'RESIDENT', 1),
(2005, 5, '钱七', '13900139005', 3, '301', 'RESIDENT', 0);

-- ============================================
-- 3. 初始活动数据
-- ============================================
INSERT INTO community_activity (id, title, description, category, cover_image, venue_id, start_time, end_time, max_participants, current_participants, organizer_id, organizer_type, status, tags) VALUES
(3001, '春季文艺晚会', '社区春季文艺晚会，欢迎各位居民参加', 'CULTURAL', 'https://example.com/images/cultural1.jpg', 1001, DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY + INTERVAL 3 HOUR), 100, 0, 1, 'COMMUNITY', 'REGISTRATION_OPEN', '["文艺","晚会","春季"]'),
(3002, '亲子运动会', '亲子趣味运动会，增进家庭感情', 'SPORTS', 'https://example.com/images/sports1.jpg', 1005, DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY + INTERVAL 4 HOUR), 200, 50, 2, 'VOLUNTEER', 'REGISTRATION_OPEN', '["亲子","运动","趣味"]'),
(3003, '书法培训班', '免费书法培训班，面向所有居民', 'EDUCATIONAL', 'https://example.com/images/edu1.jpg', 1003, DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY + INTERVAL 2 HOUR), 30, 15, 1, 'COMMUNITY', 'DRAFT', '["书法","培训","免费"]'),
(3004, '邻里美食分享会', '分享美食，分享快乐', 'SOCIAL', 'https://example.com/images/social1.jpg', 1007, DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY + INTERVAL 3 HOUR), 50, 20, 3, 'RESIDENT', 'PUBLISHED', '["美食","分享","邻里"]'),
(3005, '环保志愿者活动', '社区环保志愿者招募中', 'VOLUNTEER', 'https://example.com/images/volunteer1.jpg', 1005, DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY + INTERVAL 5 HOUR), 100, 30, 2, 'VOLUNTEER', 'REGISTRATION_OPEN', '["环保","志愿","公益"]');

-- ============================================
-- 4. 初始公告数据
-- ============================================
INSERT INTO announcement (id, title, content, target_scope, target_id, published_at, expires_at) VALUES
(4001, '关于社区春季活动通知', '各位居民：社区将于本月开展春季系列活动，欢迎大家积极参与。具体活动安排如下...', 'ALL', NULL, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
(4002, '场地预约系统升级通知', '场地预约系统将于本周六凌晨进行系统升级，届时预约功能将暂时关闭，请提前做好安排。', 'ALL', NULL, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY));
