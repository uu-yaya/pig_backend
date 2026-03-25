SET NAMES utf8mb4;
USE pig;

INSERT INTO roles (`role_id`, `role_name`, `description`, `is_system`, `created_time`, `is_deleted`, `deleted_at`)
VALUES
	(1, '超级管理员', '系统内置超级管理员', 1, NOW(), 0, NULL),
	(2, '运营人员', '系统内置运营角色', 1, NOW(), 0, NULL),
	(3, '客服', '系统内置客服角色', 1, NOW(), 0, NULL)
ON DUPLICATE KEY UPDATE
	`role_name` = VALUES(`role_name`),
	`description` = VALUES(`description`),
	`is_system` = VALUES(`is_system`),
	`is_deleted` = 0,
	`deleted_at` = NULL;

INSERT INTO admin_users (`admin_id`, `username`, `password_hash`, `real_name`, `position`, `status`, `last_login_time`, `login_fail_count`, `lock_until`, `is_deleted`, `deleted_at`)
VALUES
	(1, 'admin', '$2a$10$c/Ae0pRjJtMZg3BnvVpO.eIK6WYWVbKTzqgdy3afR7w.vd.xi3Mgy', '超级管理员', '系统管理员', 1, NOW(), 0, NULL, 0, NULL)
ON DUPLICATE KEY UPDATE
	`password_hash` = VALUES(`password_hash`),
	`real_name` = VALUES(`real_name`),
	`position` = VALUES(`position`),
	`status` = 1,
	`login_fail_count` = 0,
	`lock_until` = NULL,
	`is_deleted` = 0,
	`deleted_at` = NULL;

DELETE FROM admin_user_roles WHERE admin_id = 1;
INSERT INTO admin_user_roles (`admin_id`, `role_id`, `is_deleted`, `deleted_at`)
VALUES (1, 1, 0, NULL);

INSERT INTO permissions (`permission_id`, `permission_code`, `permission_name`, `module`, `parent_id`, `ancestor_ids`, `is_deleted`, `deleted_at`)
VALUES
	(100, 'sys_user_view', '员工管理', '系统管理', NULL, NULL, 0, NULL),
	(101, 'sys_user_add', '创建员工账号', '系统管理', 100, JSON_ARRAY(100), 0, NULL),
	(102, 'sys_user_edit', '编辑员工账号', '系统管理', 100, JSON_ARRAY(100), 0, NULL),
	(103, 'sys_user_del', '删除员工账号', '系统管理', 100, JSON_ARRAY(100), 0, NULL),
	(200, 'sys_role_view', '角色管理', '系统管理', NULL, NULL, 0, NULL),
	(201, 'sys_role_add', '创建角色', '系统管理', 200, JSON_ARRAY(200), 0, NULL),
	(202, 'sys_role_edit', '编辑角色', '系统管理', 200, JSON_ARRAY(200), 0, NULL),
	(203, 'sys_role_del', '删除角色', '系统管理', 200, JSON_ARRAY(200), 0, NULL),
	(204, 'sys_role_perm', '配置角色权限', '系统管理', 200, JSON_ARRAY(200), 0, NULL),
	(300, 'biz_dashboard_view', '主页面', '业务管理', NULL, NULL, 0, NULL),
	(400, 'biz_user_view', '用户', '业务管理', NULL, NULL, 0, NULL),
	(401, 'biz_user_detail', '用户详情', '业务管理', 400, JSON_ARRAY(400), 0, NULL),
	(402, 'biz_user_ban', '封禁用户', '业务管理', 400, JSON_ARRAY(400), 0, NULL),
	(403, 'biz_user_unban', '解封用户', '业务管理', 400, JSON_ARRAY(400), 0, NULL),
	(500, 'biz_pet_persona_edit', '宠物人设', '业务管理', NULL, NULL, 0, NULL),
	(600, 'biz_preset_question_manage', '预设问题', '业务管理', NULL, NULL, 0, NULL),
	(700, 'biz_inspiration_publish', '灵感中心发布', '业务管理', NULL, NULL, 0, NULL),
	(701, 'biz_inspiration_unpublish', '灵感中心下架', '业务管理', 700, JSON_ARRAY(700), 0, NULL),
	(800, 'biz_chat_audit_review', '聊天审核', '业务管理', NULL, NULL, 0, NULL),
	(900, 'biz_feedback_reply', '问题反馈回复', '业务管理', NULL, NULL, 0, NULL),
	(1000, 'biz_points_rule_edit', '积分系统规则配置', '业务管理', NULL, NULL, 0, NULL),
	(1001, 'biz_points_adjust', '积分手动增减', '业务管理', 1000, JSON_ARRAY(1000), 0, NULL),
	(1100, 'biz_reserved_manage', '预留位置', '业务管理', NULL, NULL, 0, NULL)
ON DUPLICATE KEY UPDATE
	`permission_code` = VALUES(`permission_code`),
	`permission_name` = VALUES(`permission_name`),
	`module` = VALUES(`module`),
	`parent_id` = VALUES(`parent_id`),
	`ancestor_ids` = VALUES(`ancestor_ids`),
	`is_deleted` = 0,
	`deleted_at` = NULL;

DELETE FROM role_permissions WHERE role_id IN (1, 2, 3);

INSERT INTO role_permissions (`role_id`, `permission_id`, `is_deleted`, `deleted_at`)
VALUES
	(1, 100, 0, NULL),
	(1, 101, 0, NULL),
	(1, 102, 0, NULL),
	(1, 103, 0, NULL),
	(1, 200, 0, NULL),
	(1, 201, 0, NULL),
	(1, 202, 0, NULL),
	(1, 203, 0, NULL),
	(1, 204, 0, NULL),
	(1, 300, 0, NULL),
	(1, 400, 0, NULL),
	(1, 401, 0, NULL),
	(1, 402, 0, NULL),
	(1, 403, 0, NULL),
	(1, 500, 0, NULL),
	(1, 600, 0, NULL),
	(1, 700, 0, NULL),
	(1, 701, 0, NULL),
	(1, 800, 0, NULL),
	(1, 900, 0, NULL),
	(1, 1000, 0, NULL),
	(1, 1001, 0, NULL),
	(1, 1100, 0, NULL),
	(2, 300, 0, NULL),
	(2, 400, 0, NULL),
	(2, 401, 0, NULL),
	(2, 500, 0, NULL),
	(2, 600, 0, NULL),
	(2, 700, 0, NULL),
	(2, 701, 0, NULL),
	(2, 900, 0, NULL),
	(2, 1000, 0, NULL),
	(2, 1001, 0, NULL),
	(3, 300, 0, NULL),
	(3, 400, 0, NULL),
	(3, 401, 0, NULL),
	(3, 800, 0, NULL),
	(3, 900, 0, NULL);

UPDATE sys_menu SET permission = 'sys_user_view' WHERE menu_id = 1100;
UPDATE sys_menu SET permission = 'sys_role_view' WHERE menu_id = 1300;

INSERT INTO sys_menu (`menu_id`, `name`, `en_name`, `permission`, `path`, `parent_id`, `icon`, `visible`, `sort_order`, `keep_alive`, `embedded`, `menu_type`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`)
VALUES
	(3000, '业务管理', 'biz', NULL, '/biz', -1, 'ele-Management', '1', 2, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3100, '主页面', 'dashboard', 'biz_dashboard_view', '/biz/dashboard/index', 3000, 'ele-DataAnalysis', '1', 1, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3200, '用户', 'biz-user', 'biz_user_view', '/biz/user/index', 3000, 'ele-User', '1', 2, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3300, '宠物人设', 'pet-persona', 'biz_pet_persona_edit', '/biz/pet-persona/index', 3000, 'ele-Avatar', '1', 3, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3400, '预设问题', 'preset-question', 'biz_preset_question_manage', '/biz/preset-question/index', 3000, 'ele-ChatDotSquare', '1', 4, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3500, '灵感中心', 'inspiration', 'biz_inspiration_publish', '/biz/inspiration/index', 3000, 'ele-ReadingLamp', '1', 5, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3600, '聊天审核', 'chat-audit', 'biz_chat_audit_review', '/biz/chat-audit/index', 3000, 'ele-Checked', '1', 6, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3700, '问题反馈', 'feedback', 'biz_feedback_reply', '/biz/feedback/index', 3000, 'ele-MessageBox', '1', 7, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3800, '积分系统', 'points', 'biz_points_rule_edit', '/biz/points/index', 3000, 'ele-Coin', '1', 8, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0'),
	(3900, '预留位置', 'reserved', 'biz_reserved_manage', '/biz/reserved/index', 3000, 'ele-Grid', '1', 9, '0', '0', '0', 'admin', NOW(), 'admin', NOW(), '0')
ON DUPLICATE KEY UPDATE
	`name` = VALUES(`name`),
	`en_name` = VALUES(`en_name`),
	`permission` = VALUES(`permission`),
	`path` = VALUES(`path`),
	`parent_id` = VALUES(`parent_id`),
	`icon` = VALUES(`icon`),
	`visible` = VALUES(`visible`),
	`sort_order` = VALUES(`sort_order`),
	`keep_alive` = VALUES(`keep_alive`),
	`embedded` = VALUES(`embedded`),
	`menu_type` = VALUES(`menu_type`),
	`update_by` = VALUES(`update_by`),
	`update_time` = VALUES(`update_time`),
	`del_flag` = '0';
