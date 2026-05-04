-- ============================================
-- 社区活动与公共场地预约系统数据库初始化脚本
-- 数据库: community_venue
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS community_venue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE community_venue;

-- ============================================
-- 1. 场地表 (venue)
-- ============================================
CREATE TABLE IF NOT EXISTS venue (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '场地名称',
    type VARCHAR(50) NOT NULL COMMENT '场地类型',
    location VARCHAR(255) COMMENT '位置',
    capacity INT NOT NULL DEFAULT 0 COMMENT '容量',
    facilities JSON COMMENT '设施列表(JSON数组)',
    images JSON COMMENT '图片列表(JSON数组)',
    hourly_fee DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '每小时费用',
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态',
    open_time TIME COMMENT '开放时间',
    close_time TIME COMMENT '关闭时间',
    contact_name VARCHAR(50) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地表';

-- ============================================
-- 2. 场地预约表 (venue_booking)
-- ============================================
CREATE TABLE IF NOT EXISTS venue_booking (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    venue_id BIGINT NOT NULL COMMENT '场地ID',
    booker_id BIGINT NOT NULL COMMENT '预约人ID',
    purpose VARCHAR(500) COMMENT '预约用途',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    attendee_count INT NOT NULL DEFAULT 1 COMMENT '参加人数',
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING' COMMENT '预约状态',
    fee DECIMAL(10, 2) DEFAULT 0 COMMENT '费用',
    paid_at DATETIME COMMENT '支付时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_venue_id (venue_id),
    INDEX idx_booker_id (booker_id),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地预约表';

-- ============================================
-- 3. 社区活动表 (community_activity)
-- ============================================
CREATE TABLE IF NOT EXISTS community_activity (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '活动标题',
    description TEXT COMMENT '活动描述',
    category VARCHAR(50) NOT NULL COMMENT '活动分类',
    cover_image VARCHAR(500) COMMENT '封面图片',
    venue_id BIGINT COMMENT '关联场地ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    max_participants INT NOT NULL DEFAULT 100 COMMENT '人数上限',
    current_participants INT NOT NULL DEFAULT 0 COMMENT '当前报名人数',
    organizer_id BIGINT NOT NULL COMMENT '组织者ID',
    organizer_type VARCHAR(50) NOT NULL DEFAULT 'RESIDENT' COMMENT '组织者类型',
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT' COMMENT '活动状态',
    tags JSON COMMENT '标签列表(JSON数组)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_venue_id (venue_id),
    INDEX idx_organizer_id (organizer_id),
    INDEX idx_start_time (start_time),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区活动表';

-- ============================================
-- 4. 活动报名表 (activity_registration)
-- ============================================
CREATE TABLE IF NOT EXISTS activity_registration (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    participants INT NOT NULL DEFAULT 1 COMMENT '参加人数',
    status VARCHAR(50) NOT NULL DEFAULT 'REGISTERED' COMMENT '报名状态',
    registered_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    check_in_at DATETIME COMMENT '签到时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- ============================================
-- 5. 活动反馈表 (activity_feedback)
-- ============================================
CREATE TABLE IF NOT EXISTS activity_feedback (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    rating INT NOT NULL DEFAULT 5 COMMENT '评分(1-5)',
    content TEXT COMMENT '评价内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动反馈表';

-- ============================================
-- 6. 公告表 (announcement)
-- ============================================
CREATE TABLE IF NOT EXISTS announcement (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    target_scope VARCHAR(50) NOT NULL DEFAULT 'ALL' COMMENT '目标范围',
    target_id BIGINT COMMENT '目标ID(场地或活动ID)',
    published_at DATETIME COMMENT '发布时间',
    expires_at DATETIME COMMENT '过期时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_target_scope (target_scope),
    INDEX idx_target_id (target_id),
    INDEX idx_published_at (published_at),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================
-- 7. 社区成员表 (community_member)
-- ============================================
CREATE TABLE IF NOT EXISTS community_member (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    building_id BIGINT COMMENT '楼栋ID',
    unit_no VARCHAR(20) COMMENT '单元号',
    role VARCHAR(50) NOT NULL DEFAULT 'RESIDENT' COMMENT '角色',
    verified TINYINT DEFAULT 0 COMMENT '是否实名认证',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_user_id (user_id),
    INDEX idx_building_id (building_id),
    INDEX idx_role (role),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区成员表';
