-- ============================================
-- 综合记事本系统 - 数据库建表脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS note_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE note_db;

SET NAMES utf8mb4;

-- 笔记本表
CREATE TABLE IF NOT EXISTS notebook (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '笔记本名称',
    description VARCHAR(255) DEFAULT '' COMMENT '描述',
    sort_order INT DEFAULT 0 COMMENT '排序值',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记本表';

-- 标签表
CREATE TABLE IF NOT EXISTS tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '标签名称',
    color VARCHAR(20) DEFAULT '#409EFF' COMMENT '标签颜色',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 笔记表
CREATE TABLE IF NOT EXISTS note (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '笔记标题',
    content LONGTEXT COMMENT '笔记内容（HTML）',
    plain_text TEXT COMMENT '纯文本（用于搜索）',
    notebook_id BIGINT COMMENT '所属笔记本ID',
    is_pinned TINYINT DEFAULT 0 COMMENT '是否置顶 0否 1是',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除 0否 1是',
    deleted_at DATETIME COMMENT '删除时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_notebook_id (notebook_id),
    INDEX idx_is_deleted (is_deleted),
    INDEX idx_is_pinned (is_pinned),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记表';

-- 笔记标签关联表
CREATE TABLE IF NOT EXISTS note_tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    note_id BIGINT NOT NULL COMMENT '笔记ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    UNIQUE KEY uk_note_tag (note_id, tag_id),
    INDEX idx_note_id (note_id),
    INDEX idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记标签关联表';

-- 插入默认笔记本
INSERT INTO notebook (name, description, sort_order) VALUES
('默认笔记本', '系统默认笔记本', 0),
('工作笔记', '记录工作相关内容', 1),
('个人日记', '记录日常生活', 2)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 插入默认标签
INSERT IGNORE INTO tag (name, color) VALUES
('重要', '#F56C6C'),
('工作', '#409EFF'),
('个人', '#67C23A'),
('学习', '#E6A23C'),
('待办', '#909399');
