-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ================= 1. 用户模块 =================

-- 1.1 users 表
CREATE TABLE `users` (
    `user_id` INT UNSIGNED AUTO_INCREMENT COMMENT '用户ID',
    `openid` VARCHAR(64) NOT NULL COMMENT '微信OpenID',
    `nickname` VARCHAR(64) DEFAULT NULL COMMENT '用户昵称',
    `gender` TINYINT UNSIGNED DEFAULT 0 COMMENT '性别 (0未知/1男/2女)',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `zodiac` VARCHAR(20) DEFAULT NULL COMMENT '生肖',
    `constellation` VARCHAR(20) DEFAULT NULL COMMENT '星座',
    `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `status` TINYINT(1) DEFAULT 1 COMMENT '账号状态 (1正常/0封禁)',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `current_style_id` INT UNSIGNED DEFAULT NULL COMMENT '当前偏好风格ID',
    `tags_array` JSON DEFAULT NULL COMMENT '用户标签 (原建议 TEXT[], MySQL 用 JSON)',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 (0:否, 1:是)',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户基础信息表';

-- 1.2 user_profiles 表
CREATE TABLE `user_profiles` (
    `profile_id` INT UNSIGNED AUTO_INCREMENT COMMENT '档案ID',
    `user_id` INT UNSIGNED NOT NULL COMMENT '关联用户ID',
    `full_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `birth_datetime` DATETIME DEFAULT NULL COMMENT '精确出生时间',
    `birth_hour` VARCHAR(10) DEFAULT NULL COMMENT '出生时辰',
    `birth_place` VARCHAR(100) DEFAULT NULL COMMENT '出生地点',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`profile_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    CONSTRAINT `fk_profile_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户详细档案表';

-- 1.3 fortune_records 表
CREATE TABLE `fortune_records` (
    `record_id` BIGINT UNSIGNED AUTO_INCREMENT COMMENT '占卜记录ID',
    `user_id` INT UNSIGNED NOT NULL COMMENT '关联用户ID',
    `question` TEXT COMMENT '提问内容',
    `ai_answer_summary` VARCHAR(500) DEFAULT NULL COMMENT 'AI回答摘要',
    `skill_type` VARCHAR(50) DEFAULT NULL COMMENT '技能类型',
    `request_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '请求时间',
    `full_response` TEXT COMMENT '完整回复内容',
    `context_params` JSON DEFAULT NULL COMMENT '上下文参数 (原建议 JSONB)',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`record_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_request_time` (`request_time`),
    CONSTRAINT `fk_fortune_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='占卜记录表';

-- ================= 2. 后台与权限模块 =================

-- 2.1 admin_users 表 (已移除 role_id，改为多对多关联)
CREATE TABLE `admin_users` (
    `admin_id` INT UNSIGNED AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
    `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `position` VARCHAR(50) DEFAULT NULL COMMENT '岗位职位',
    `status` TINYINT(1) DEFAULT 1 COMMENT '账号状态',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `login_fail_count` INT UNSIGNED DEFAULT 0 COMMENT '登录失败次数',
    `lock_until` DATETIME DEFAULT NULL COMMENT '锁定截止时间',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`admin_id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员用户表';

-- 2.2 roles 表
CREATE TABLE `roles` (
    `role_id` INT UNSIGNED AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `is_system` TINYINT(1) DEFAULT 0 COMMENT '是否系统内置',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`role_id`),
    UNIQUE KEY `uk_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 2.3 permissions 表
CREATE TABLE `permissions` (
    `permission_id` INT UNSIGNED AUTO_INCREMENT COMMENT '权限ID',
    `permission_code` VARCHAR(50) NOT NULL COMMENT '权限编码',
    `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '所属模块',
    `parent_id` INT UNSIGNED DEFAULT NULL COMMENT '父级权限ID',
    `ancestor_ids` JSON DEFAULT NULL COMMENT '祖先路径ID (原建议 INT[], MySQL 用 JSON)',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`permission_id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 2.4 role_permissions 表 (角色与权限的关联)
CREATE TABLE `role_permissions` (
    `id` INT UNSIGNED AUTO_INCREMENT COMMENT '关联ID',
    `role_id` INT UNSIGNED NOT NULL COMMENT '关联角色ID',
    `permission_id` INT UNSIGNED NOT NULL COMMENT '关联权限ID',
    -- 软删除字段 (通常关联表也可加软删除，视业务需求而定，此处按统一要求添加)
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rp_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`permission_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- 2.5 [新增] admin_user_roles 表 (管理员与角色的多对多关联)
CREATE TABLE `admin_user_roles` (
    `id` INT UNSIGNED AUTO_INCREMENT COMMENT '关联ID',
    `admin_id` INT UNSIGNED NOT NULL COMMENT '关联管理员ID',
    `role_id` INT UNSIGNED NOT NULL COMMENT '关联角色ID',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_admin_role` (`admin_id`, `role_id`),
    CONSTRAINT `fk_aur_admin` FOREIGN KEY (`admin_id`) REFERENCES `admin_users` (`admin_id`) ON DELETE CASCADE,
    CONSTRAINT `fk_aur_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员角色关联表';

-- ================= 3. 系统与日志模块 =================

-- 3.1 conversation_styles 表
CREATE TABLE `conversation_styles` (
    `style_id` INT UNSIGNED AUTO_INCREMENT COMMENT '风格ID',
    `style_name` VARCHAR(50) NOT NULL COMMENT '风格名称',
    `style_description` VARCHAR(255) DEFAULT NULL COMMENT '风格描述',
    `system_prompt_template` TEXT COMMENT '系统提示词模板',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    -- 软删除字段
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`style_id`),
    KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话风格配置表';

-- 3.2 operation_logs 表
CREATE TABLE `operation_logs` (
    `log_id` BIGINT UNSIGNED AUTO_INCREMENT COMMENT '日志ID',
    `operator_id` INT UNSIGNED DEFAULT NULL COMMENT '操作人ID (可能是admin_id或user_id)',
    `operator_type` VARCHAR(20) DEFAULT NULL COMMENT '操作人类型 (ADMIN/USER)',
    `action` VARCHAR(50) DEFAULT NULL COMMENT '操作动作',
    `target_id` VARCHAR(64) DEFAULT NULL COMMENT '目标对象ID',
    `old_value` JSON DEFAULT NULL COMMENT '操作前快照',
    `new_value` JSON DEFAULT NULL COMMENT '操作后快照',
    `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    -- 注意：日志表通常不建议物理或逻辑删除，但按您的要求此处仍添加软删除字段
    -- 实际场景中，日志表更多是通过分区或保留策略清理，而非 is_deleted
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`log_id`),
    KEY `idx_operator` (`operator_id`, `operator_type`),
    KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志表';

SET FOREIGN_KEY_CHECKS = 1;