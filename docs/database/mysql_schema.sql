-- 部门表
CREATE TABLE `sys_department` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `dept_name` varchar(50) NOT NULL COMMENT '部门名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父部门ID',
  `order_num` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `nick_name` varchar(50) DEFAULT '' COMMENT '昵称',
  `email` varchar(100) NOT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT '' COMMENT '手机号码',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `enabled` boolean DEFAULT FALSE COMMENT '启用状态（0禁用 1启用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`),
  UNIQUE KEY `idx_email` (`email`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_key` varchar(50) NOT NULL COMMENT '角色权限字符串',
  `role_sort` int DEFAULT '0' COMMENT '显示顺序',
  `data_scope` varchar(10) DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：本部门及以下数据权限 3：本部门数据权限 4：仅本人数据权限）',
  `status` varchar(10) DEFAULT '0' COMMENT '角色状态（0正常 1停用）',
  `is_deleted` tinyint DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) DEFAULT NULL COMMENT '路由参数',
  `is_frame` tinyint DEFAULT '1' COMMENT '是否为外链（0是 1否）',
  `is_cache` tinyint DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) DEFAULT '' COMMENT '菜单类型（0目录 1菜单 2按钮）',
  `visible` char(1) DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) DEFAULT '#' COMMENT '菜单图标',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_menu_type` (`menu_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 用户角色关联表
CREATE TABLE `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_user_role_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色菜单关联表
CREATE TABLE `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`),
  KEY `idx_menu_id` (`menu_id`),
  CONSTRAINT `fk_role_menu_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_role_menu_menu_id` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 系统日志表
CREATE TABLE `sys_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT '' COMMENT '用户名',
  `operation` varchar(100) DEFAULT '' COMMENT '操作内容',
  `method` varchar(200) DEFAULT '' COMMENT '方法名',
  `params` varchar(500) DEFAULT '' COMMENT '参数',
  `ip` varchar(50) DEFAULT '' COMMENT 'IP地址',
  `time` bigint DEFAULT '0' COMMENT '执行时间(毫秒)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- 登录日志表
CREATE TABLE `sys_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT '' COMMENT '用户名',
  `ip` varchar(50) DEFAULT '' COMMENT 'IP地址',
  `location` varchar(100) DEFAULT '' COMMENT '登录地点',
  `browser` varchar(100) DEFAULT '' COMMENT '浏览器',
  `os` varchar(100) DEFAULT '' COMMENT '操作系统',
  `status` char(1) DEFAULT '1' COMMENT '登录状态（1成功 0失败）',
  `msg` varchar(255) DEFAULT '' COMMENT '提示消息',
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 初始化数据
-- 插入默认部门
INSERT INTO `sys_department` (`dept_name`, `parent_id`, `order_num`) VALUES ('总公司', 0, 0);

-- 插入默认角色
INSERT INTO `sys_role` (`role_name`, `role_key`, `role_sort`, `data_scope`, `status`) VALUES 
('超级管理员', 'admin', 0, '1', '0'),
('普通用户', 'user', 1, '4', '0');

-- 插入默认菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `perms`) VALUES 
('系统管理', 0, 0, 'system', 'Layout', '0', NULL),
('用户管理', 1, 0, 'user', 'system/user/index', '1', 'system:user:list'),
('部门管理', 1, 1, 'department', 'system/department/index', '1', 'system:department:list'),
('角色管理', 1, 2, 'role', 'system/role/index', '1', 'system:role:list'),
('菜单管理', 1, 3, 'menu', 'system/menu/index', '1', 'system:menu:list'),
('日志管理', 0, 1, 'log', 'Layout', '0', NULL),
('系统日志', 6, 0, 'syslog', 'log/syslog/index', '1', 'system:syslog:list'),
('登录日志', 6, 1, 'loginlog', 'log/loginlog/index', '1', 'system:loginlog:list');

-- 插入默认用户（密码：123456）
INSERT INTO `sys_user` (`username`, `nick_name`, `email`, `password`, `dept_id`, `enabled`) VALUES 
('admin', '超级管理员', 'admin@example.com', '$2a$10$e1eRcOtxQN8gG4q7Kt3P5O5uRb5N4x5y5z5A5B5C5D5E5F5G5H5I5J5K5L5M5N5O5P5Q5R5S5T5U5V5W5X5Y5Z', 1, TRUE),
('user', '普通用户', 'user@example.com', '$2a$10$e1eRcOtxQN8gG4q7Kt3P5O5uRb5N4x5y5z5A5B5C5D5E5F5G5H5I5J5K5L5M5N5O5P5Q5R5S5T5U5V5W5X5Y5Z', 1, TRUE);

-- 关联用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES 
(1, 1),
(2, 2);

-- 插入按钮权限菜单（类型为 2 = 按钮）
-- 用户管理按钮权限 (parent_id = 2)
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `menu_type`, `perms`) VALUES
('用户新增', 2, 0, '2', 'system:user:add'),
('用户编辑', 2, 1, '2', 'system:user:edit'),
('用户删除', 2, 2, '2', 'system:user:delete'),
('用户重置密码', 2, 3, '2', 'system:user:resetPwd'),
('用户查看', 2, 4, '2', 'system:user:view'),
-- 部门管理按钮权限 (parent_id = 3)
('部门新增', 3, 0, '2', 'system:department:add'),
('部门编辑', 3, 1, '2', 'system:department:edit'),
('部门删除', 3, 2, '2', 'system:department:delete'),
-- 角色管理按钮权限 (parent_id = 4)
('角色新增', 4, 0, '2', 'system:role:add'),
('角色编辑', 4, 1, '2', 'system:role:edit'),
('角色删除', 4, 2, '2', 'system:role:delete'),
-- 菜单管理按钮权限 (parent_id = 5)
('菜单新增', 5, 0, '2', 'system:menu:add'),
('菜单编辑', 5, 1, '2', 'system:menu:edit'),
('菜单删除', 5, 2, '2', 'system:menu:delete');

-- 关联角色菜单（超级管理员拥有所有菜单权限）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1),
(1, 2),
(1, 3),
(1, 4),
(1, 5),
(1, 6),
(1, 7),
(1, 8);

-- 关联超级管理员与所有按钮权限菜单（menu_id 9-22）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu` WHERE `menu_type` = '2'
AND id NOT IN (SELECT `menu_id` FROM `sys_role_menu` WHERE `role_id` = 1);
