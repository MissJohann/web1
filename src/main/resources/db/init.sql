-- 管理系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS managementsystem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE managementsystem;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    full_name VARCHAR(100),
    phone VARCHAR(20),
    role ENUM('admin', 'user') DEFAULT 'user',
    status ENUM('active', 'inactive', 'deleted') DEFAULT 'active',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建项目表
CREATE TABLE IF NOT EXISTS items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category ENUM('技术', '设计', '文档', '其他') DEFAULT '其他',
    type ENUM('任务', '项目', '文档') DEFAULT '任务',
    tags VARCHAR(500),
    status ENUM('active', 'inactive', 'deleted') DEFAULT 'active',
    creator_id INT,
    creator_name VARCHAR(100),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 插入默认管理员用户
INSERT INTO users (username, password, email, full_name, phone, role) VALUES 
('admin', '$2a$10$r.j6.8Q4Vq3o5Y7w8kZzOeB7d6f5g4h3j2k1l9m8n7b6v5c4x3z2y1', 'admin@example.com', '系统管理员', '13800138000', 'admin'),
('user1', '$2a$10$r.j6.8Q4Vq3o5Y7w8kZzOeB7d6f5g4h3j2k1l9m8n7b6v5c4x3z2y1', 'user1@example.com', '测试用户1', '13800138001', 'user'),
('user2', '$2a$10$r.j6.8Q4Vq3o5Y7w8kZzOeB7d6f5g4h3j2k1l9m8n7b6v5c4x3z2y1', 'user2@example.com', '测试用户2', '13800138002', 'user');

-- 插入示例项目数据
INSERT INTO items (title, description, category, type, tags, creator_id, creator_name) VALUES 
('用户登录功能开发', '实现用户登录认证功能，包括密码加密和会话管理', '技术', '项目', '登录,认证,安全', 1, '系统管理员'),
('系统界面设计', '设计管理系统的用户界面，包括登录页和主界面', '设计', '任务', 'UI设计,用户体验', 1, '系统管理员'),
('项目需求文档', '编写项目需求规格说明书', '文档', '文档', '需求分析,文档编写', 2, '测试用户1'),
('数据库优化', '优化数据库查询性能，添加索引', '技术', '任务', '数据库,性能优化', 3, '测试用户2'),
('测试用例编写', '编写系统功能测试用例', '文档', '任务', '测试,质量保证', 2, '测试用户1');

-- 创建索引以提高查询性能
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_items_title ON items(title);
CREATE INDEX idx_items_category ON items(category);
CREATE INDEX idx_items_type ON items(type);
CREATE INDEX idx_items_status ON items(status);
CREATE INDEX idx_items_creator_id ON items(creator_id);
CREATE INDEX idx_items_create_time ON items(create_time);

-- 创建视图用于常用查询
CREATE VIEW user_items_view AS 
SELECT 
    i.*,
    u.username as creator_username,
    u.full_name as creator_full_name
FROM items i
LEFT JOIN users u ON i.creator_id = u.id
WHERE i.status = 'active' AND u.status = 'active';

-- 创建存储过程用于用户统计
DELIMITER //
CREATE PROCEDURE GetUserStatistics()
BEGIN
    SELECT 
        COUNT(*) as total_users,
        COUNT(CASE WHEN role = 'admin' THEN 1 END) as admin_count,
        COUNT(CASE WHEN role = 'user' THEN 1 END) as user_count,
        COUNT(CASE WHEN status = 'active' THEN 1 END) as active_count
    FROM users;
END //
DELIMITER ;

-- 创建存储过程用于项目统计
DELIMITER //
CREATE PROCEDURE GetItemStatistics()
BEGIN
    SELECT 
        COUNT(*) as total_items,
        COUNT(CASE WHEN category = '技术' THEN 1 END) as tech_count,
        COUNT(CASE WHEN category = '设计' THEN 1 END) as design_count,
        COUNT(CASE WHEN category = '文档' THEN 1 END) as doc_count,
        COUNT(CASE WHEN category = '其他' THEN 1 END) as other_count
    FROM items
    WHERE status = 'active';
END //
DELIMITER ;

-- 显示表结构信息
SHOW TABLES;

-- 显示用户表结构
DESCRIBE users;

-- 显示项目表结构
DESCRIBE items;

-- 显示初始数据
SELECT '用户数据:' as info;
SELECT id, username, email, full_name, role, status FROM users;

SELECT '项目数据:' as info;
SELECT id, title, category, type, creator_name, create_time FROM items;