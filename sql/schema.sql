-- =============================================================================
-- admin-rbac-base 初始化脚本（MySQL 8.0+）
-- 设计稿 2026-12-18：8 张表 + 演示数据
--
-- 默认账号：
--   admin    / Admin@123    超级管理员
--   operator / Operator@123 运营（只读用户列表 + 操作日志）
--
-- 约定：不建物理外键，关系由应用层维护；密码只存 BCrypt 哈希。
-- =============================================================================

CREATE DATABASE IF NOT EXISTS admin_rbac_base
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;
USE admin_rbac_base;

SET NAMES utf8mb4;

-- 1. 部门
CREATE TABLE IF NOT EXISTS sys_dept (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  parent_id   BIGINT       NOT NULL DEFAULT 0        COMMENT '父部门ID，0 表示根部门',
  dept_name   VARCHAR(64)  NOT NULL                  COMMENT '部门名称',
  sort        INT          NOT NULL DEFAULT 0        COMMENT '显示顺序',
  status      TINYINT      NOT NULL DEFAULT 1        COMMENT '状态：1正常 0停用',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_parent_id (parent_id)
) ENGINE=InnoDB COMMENT='部门表';

-- 2. 用户
CREATE TABLE IF NOT EXISTS sys_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username      VARCHAR(64)  NOT NULL                 COMMENT '登录名',
  password      VARCHAR(100) NOT NULL                 COMMENT '密码（BCrypt 哈希，不存明文）',
  nickname      VARCHAR(64)  NOT NULL DEFAULT ''      COMMENT '昵称/姓名',
  dept_id       BIGINT       NOT NULL DEFAULT 0       COMMENT '所属部门ID，0 表示未分配',
  email         VARCHAR(128) NOT NULL DEFAULT ''      COMMENT '邮箱',
  phone         VARCHAR(32)  NOT NULL DEFAULT ''      COMMENT '手机号',
  status        TINYINT      NOT NULL DEFAULT 1       COMMENT '状态：1正常 0停用',
  last_login_at DATETIME     NULL                     COMMENT '最后登录时间',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  KEY idx_dept_id (dept_id)
) ENGINE=InnoDB COMMENT='用户表';

-- 3. 角色
CREATE TABLE IF NOT EXISTS sys_role (
  id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  role_code  VARCHAR(64)  NOT NULL                 COMMENT '角色编码，如 ADMIN',
  role_name  VARCHAR(64)  NOT NULL                 COMMENT '角色名称',
  sort       INT          NOT NULL DEFAULT 0       COMMENT '显示顺序',
  status     TINYINT      NOT NULL DEFAULT 1       COMMENT '状态：1正常 0停用',
  remark     VARCHAR(255) NOT NULL DEFAULT ''      COMMENT '备注',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB COMMENT='角色表';

-- 4. 菜单权限（树形：M 目录 / C 菜单 / F 按钮）
CREATE TABLE IF NOT EXISTS sys_menu (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  parent_id   BIGINT       NOT NULL DEFAULT 0        COMMENT '父菜单ID，0 表示根',
  menu_name   VARCHAR(64)  NOT NULL                  COMMENT '菜单/按钮名称',
  menu_type   CHAR(1)      NOT NULL                  COMMENT '类型：M 目录 / C 菜单 / F 按钮',
  perms       VARCHAR(128) NOT NULL DEFAULT ''       COMMENT '权限标识，如 system:user:add',
  path        VARCHAR(128) NOT NULL DEFAULT ''       COMMENT '前端路由地址',
  component   VARCHAR(128) NOT NULL DEFAULT ''       COMMENT '前端组件路径',
  icon        VARCHAR(64)  NOT NULL DEFAULT ''       COMMENT '图标',
  sort        INT          NOT NULL DEFAULT 0        COMMENT '显示顺序',
  visible     TINYINT      NOT NULL DEFAULT 1        COMMENT '是否显示：1显示 0隐藏',
  status      TINYINT      NOT NULL DEFAULT 1        COMMENT '状态：1正常 0停用',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_parent_id (parent_id)
) ENGINE=InnoDB COMMENT='菜单权限表';

-- 5. 用户—角色关联
CREATE TABLE IF NOT EXISTS sys_user_role (
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (user_id, role_id),
  KEY idx_role_id (role_id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- 6. 角色—菜单关联
CREATE TABLE IF NOT EXISTS sys_role_menu (
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (role_id, menu_id),
  KEY idx_menu_id (menu_id)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- 7. 数据字典（一个 dict_type 多行即一组字典）
CREATE TABLE IF NOT EXISTS sys_dict (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典ID',
  dict_type   VARCHAR(64)  NOT NULL                  COMMENT '字典类型编码，如 sys_common_status',
  dict_label  VARCHAR(64)  NOT NULL                  COMMENT '显示文本',
  dict_value  VARCHAR(64)  NOT NULL                  COMMENT '字典值',
  sort        INT          NOT NULL DEFAULT 0        COMMENT '显示顺序',
  status      TINYINT      NOT NULL DEFAULT 1        COMMENT '状态：1正常 0停用',
  remark      VARCHAR(255) NOT NULL DEFAULT ''       COMMENT '备注',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_type_value (dict_type, dict_value),
  KEY idx_dict_type (dict_type)
) ENGINE=InnoDB COMMENT='数据字典表';

-- 8. 操作日志（只追加，不修改不删除）
CREATE TABLE IF NOT EXISTS sys_oper_log (
  id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  user_id        BIGINT        NOT NULL DEFAULT 0       COMMENT '操作人用户ID',
  username       VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '操作人账号（冗余）',
  module         VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '模块名称',
  operation      VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '操作名称',
  method         VARCHAR(255)  NOT NULL DEFAULT ''      COMMENT '请求方法：类.方法',
  request_method VARCHAR(10)   NOT NULL DEFAULT ''      COMMENT 'HTTP 方法',
  request_url    VARCHAR(255)  NOT NULL DEFAULT ''      COMMENT '请求地址',
  request_params VARCHAR(2000) NOT NULL DEFAULT ''      COMMENT '请求参数（脱敏、截断）',
  ip             VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '客户端IP',
  success        TINYINT       NOT NULL DEFAULT 1       COMMENT '是否成功：1成功 0失败',
  error_msg      VARCHAR(1000) NOT NULL DEFAULT ''      COMMENT '错误信息',
  cost_ms        INT           NOT NULL DEFAULT 0       COMMENT '耗时（毫秒）',
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='操作日志表';

-- =============================================================================
-- 演示数据
-- =============================================================================

-- 部门
INSERT INTO sys_dept (id, parent_id, dept_name, sort, status) VALUES
  (1, 0, '总公司', 1, 1),
  (2, 1, '研发部', 1, 1),
  (3, 1, '运营部', 2, 1);

-- 角色
INSERT INTO sys_role (id, role_code, role_name, sort, status, remark) VALUES
  (1, 'ADMIN', '超级管理员', 1, 1, '拥有全部权限'),
  (2, 'OPERATOR', '运营', 2, 1, '只读用户列表与操作日志');

-- 用户（密码为 BCrypt 哈希）
-- admin    / Admin@123
-- operator / Operator@123
INSERT INTO sys_user (id, username, password, nickname, dept_id, email, phone, status) VALUES
  (1, 'admin', '$2b$10$yDc/wt9Jzi3V5fZi374Rze0Xtsj.r1VPN3z0ryKqIbG2CdEVX0wEW', '超级管理员', 1, 'admin@example.com', '', 1),
  (2, 'operator', '$2b$10$GRWc87MONF.2jW10oYAg3.FOprKpHBE4iLuPYxAhBBFtmHS8y87b2', '运营小明', 3, 'operator@example.com', '', 1);

-- 用户—角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
  (1, 1),
  (2, 2);

-- 菜单权限（id 1 目录；2/7/11/15/19/23 菜单；其余为按钮）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, perms, path, component, icon, sort, visible, status) VALUES
  (1, 0, '系统管理', 'M', '', '/system', 'Layout', 'Setting', 1, 1, 1),
  (2, 1, '用户管理', 'C', 'system:user:list', '/system/user', 'system/user/index', 'User', 1, 1, 1),
  (3, 2, '新增用户', 'F', 'system:user:add', '', '', '', 1, 1, 1),
  (4, 2, '修改用户', 'F', 'system:user:edit', '', '', '', 2, 1, 1),
  (5, 2, '删除用户', 'F', 'system:user:delete', '', '', '', 3, 1, 1),
  (6, 2, '重置密码', 'F', 'system:user:resetPwd', '', '', '', 4, 1, 1),
  (7, 1, '角色管理', 'C', 'system:role:list', '/system/role', 'system/role/index', 'Avatar', 2, 1, 1),
  (8, 7, '新增角色', 'F', 'system:role:add', '', '', '', 1, 1, 1),
  (9, 7, '修改角色', 'F', 'system:role:edit', '', '', '', 2, 1, 1),
  (10, 7, '删除角色', 'F', 'system:role:delete', '', '', '', 3, 1, 1),
  (11, 1, '菜单管理', 'C', 'system:menu:list', '/system/menu', 'system/menu/index', 'Menu', 3, 1, 1),
  (12, 11, '新增菜单', 'F', 'system:menu:add', '', '', '', 1, 1, 1),
  (13, 11, '修改菜单', 'F', 'system:menu:edit', '', '', '', 2, 1, 1),
  (14, 11, '删除菜单', 'F', 'system:menu:delete', '', '', '', 3, 1, 1),
  (15, 1, '部门管理', 'C', 'system:dept:list', '/system/dept', 'system/dept/index', 'OfficeBuilding', 4, 1, 1),
  (16, 15, '新增部门', 'F', 'system:dept:add', '', '', '', 1, 1, 1),
  (17, 15, '修改部门', 'F', 'system:dept:edit', '', '', '', 2, 1, 1),
  (18, 15, '删除部门', 'F', 'system:dept:delete', '', '', '', 3, 1, 1),
  (19, 1, '字典管理', 'C', 'system:dict:list', '/system/dict', 'system/dict/index', 'Collection', 5, 1, 1),
  (20, 19, '新增字典', 'F', 'system:dict:add', '', '', '', 1, 1, 1),
  (21, 19, '修改字典', 'F', 'system:dict:edit', '', '', '', 2, 1, 1),
  (22, 19, '删除字典', 'F', 'system:dict:delete', '', '', '', 3, 1, 1),
  (23, 1, '操作日志', 'C', 'system:log:list', '/system/log', 'system/log/index', 'Document', 6, 1, 1);

-- 角色—菜单：超级管理员拿全部菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 运营：系统管理目录 + 用户管理菜单 + 操作日志菜单（只有查询权限）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
  (2, 1),
  (2, 2),
  (2, 23);

-- 字典
INSERT INTO sys_dict (dict_type, dict_label, dict_value, sort, status, remark) VALUES
  ('sys_common_status', '正常', '1', 1, 1, '通用状态'),
  ('sys_common_status', '停用', '0', 2, 1, '通用状态'),
  ('sys_menu_type', '目录', 'M', 1, 1, '菜单类型'),
  ('sys_menu_type', '菜单', 'C', 2, 1, '菜单类型'),
  ('sys_menu_type', '按钮', 'F', 3, 1, '菜单类型');
