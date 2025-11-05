-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100) NOT NULL COMMENT '昵称',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    email VARCHAR(100) NOT NULL COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 项目表
CREATE TABLE IF NOT EXISTS projects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '项目标题',
    description TEXT COMMENT '项目描述',
    publisher_id INT NOT NULL COMMENT '发布者ID',
    publisher_name VARCHAR(100) NOT NULL COMMENT '发布者姓名',
    publisher_phone VARCHAR(20) NOT NULL COMMENT '发布者手机号',
    publisher_email VARCHAR(100) NOT NULL COMMENT '发布者邮箱',
    category ENUM('交易', '租赁', '招募') NOT NULL COMMENT '物品类别',
    tags VARCHAR(500) COMMENT '标签，多个用逗号分隔',
    publish_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    location VARCHAR(200) NOT NULL COMMENT '项目地点',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    status ENUM('active', 'completed', 'cancelled') DEFAULT 'active' COMMENT '项目状态',
    audit_status VARCHAR(20) DEFAULT '未审核' COMMENT '审核状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (publisher_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 插入示例数据（先检查是否存在）
INSERT INTO users (username, password, nickname, phone, email, avatar) 
SELECT 'admin', 'admin', '系统管理员', '13800138000', 'admin@example.com', '/images/admin-avatar.jpg'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password, nickname, phone, email, avatar) 
SELECT 'user1', 'user1', '张三', '13800138001', 'zhangsan@example.com', '/images/user1-avatar.jpg'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'user1');

INSERT INTO users (username, password, nickname, phone, email, avatar) 
SELECT 'user2', 'user2', '李四', '13800138002', 'lisi@example.com', '/images/user2-avatar.jpg'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'user2');

INSERT INTO users (username, password, nickname, phone, email, avatar) 
SELECT 'user3', 'user3', '王五', '13800138003', 'wangwu@example.com', '/images/user3-avatar.jpg'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'user3');

-- 插入示例项目数据（使用忽略冲突的方式）
INSERT IGNORE INTO projects (id, title, description, publisher_id, publisher_name, publisher_phone, publisher_email, category, tags, location, amount) VALUES 
(1, '网站开发项目', '需要开发一个企业官网，包含前端和后端功能', 2, '张三', '13800138001', 'zhangsan@example.com', '交易', '网站开发,前端,后端', '北京市朝阳区', 5000.00),
(2, '办公室租赁', 'CBD核心区域办公室，面积100平米，精装修', 3, '李四', '13800138002', 'lisi@example.com', '租赁', '办公室,租赁,CBD', '北京市朝阳区CBD', 3000.00),
(3, '招聘前端工程师', '招聘有经验的前端工程师，熟悉React/Vue', 4, '王五', '13800138003', 'wangwu@example.com', '招募', '招聘,前端,工程师', '北京市海淀区', 15000.00),
(4, '二手设备交易', '九成新办公设备转让，包括电脑、打印机等', 2, '张三', '13800138001', 'zhangsan@example.com', '交易', '二手设备,办公设备', '北京市通州区', 8000.00),
(5, '仓库租赁', '500平米仓库出租，适合仓储物流', 3, '李四', '13800138002', 'lisi@example.com', '租赁', '仓库,租赁,物流', '北京市大兴区', 2000.00);

-- 索引创建暂时注释掉，以避免初始化错误
-- 这些索引可以后续通过数据库管理工具手动添加
-- CREATE INDEX idx_users_username ON users(username);
-- CREATE INDEX idx_users_phone ON users(phone);
-- CREATE INDEX idx_users_email ON users(email);
-- CREATE INDEX idx_projects_category ON projects(category);
-- CREATE INDEX idx_projects_publisher_id ON projects(publisher_id);
-- CREATE INDEX idx_projects_publish_time ON projects(publish_time);
-- CREATE INDEX idx_projects_status ON projects(status);