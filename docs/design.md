# admin-rbac-base 设计说明

> 2026-12-18。范围：架构、表结构、接口与边界。

## 1. 目标与边界

**目标**：一套可直接复用的通用后台底座，覆盖登录鉴权、RBAC 权限和操作日志等常见后台需求。

**边界**：

- 不在本项目范围内：工作流、工单状态机、接口对接、导入导出。
- 不做微服务、多租户、消息队列、复杂数据权限引擎。
- 鉴权只用 Sa-Token，不引 Spring Security。

**交付内容**：可本地启动（MySQL + Redis + 应用）、登录与按钮权限、操作日志异步落库、单元测试与演示数据。

## 2. 架构与目录

单体 Spring Boot，按包分层：

```
controller  →  service  →  mapper  →  MySQL
                  ↓
               Redis（token / 缓存）
```

| 包 | 职责 | 备注 |
|---|---|---|
| `controller` | 接收请求、参数校验、返回统一响应 | 不写业务逻辑 |
| `service` | 业务逻辑、事务边界 | 接口 + impl |
| `mapper` | 数据访问 | 继承 MyBatis-Plus `BaseMapper` |
| `entity` | 表实体 | 字段驼峰，表下划线 |
| `dto` | 请求入参 | 带校验注解 |
| `vo` | 响应出参 | 不直接返回 entity（密码等敏感字段） |
| `config` | 配置类 | MyBatis-Plus 分页、Knife4j、Sa-Token、线程池、Web |
| `common` | 公共能力 | 统一响应 `R<T>`、业务异常、全局异常处理、常量 |
| `security` | 登录态与权限 | Sa-Token 拦截器、`StpInterface` 实现、获取当前用户 |

## 3. 鉴权与权限

### 3.1 选型

使用 **Sa-Token**，token 默认存 Redis，覆盖登录、权限校验与主动踢下线；不引入 Spring Security 的整套过滤链，便于统一鉴权与维护。

### 3.2 登录流程

1. `POST /auth/login` 收 `username` / `password`。
2. 按用户名查用户，校验状态；用 BCrypt 比对密码。
3. `StpUtil.login(userId)`，token 写入 Redis，返回 token。
4. 前端在请求头带 token（Sa-Token 默认 header 名 `satoken`）。
5. 需要登录的接口由 Sa-Token 拦截器统一校验，白名单放行登录、文档等。
6. 权限接口用 `@SaCheckPermission("system:user:add")` 校验按钮权限。

### 3.3 权限加载

- 实现 `StpInterface.getPermissionList(loginId)`：按 `userId → sys_user_role → sys_role_menu → sys_menu.perms` 查权限标识。
- 超级管理员角色（`ADMIN`）按通配权限放行（使用 Sa-Token 通配写法，已有单测覆盖）。
- 用户状态停用、角色停用时不签发/不认可权限。
- 缓存先不做，直接查库；数据量小，实现简单、便于维护。

### 3.4 密码

- 存储 BCrypt 哈希（`$2b$` 格式），不存明文。
- 演示账号密码：`admin / Admin@123`，`operator / Operator@123`；初始化 SQL 里放的是哈希，明文只写在 README 和本文件。
- 登录失败统一返回「账号或密码错误」，不暴露账号是否存在。

## 4. 操作日志

- 注解 `@OperLog(module, operation)`，AOP 切面环绕目标方法。
- 记录字段：操作人 id/账号、模块、操作、请求方法（类.方法）、HTTP 方法、URL、参数（脱敏截断）、IP、成功与否、错误信息、耗时。
- **异步落库**：切面只负责组装日志对象并交给 `@Async` 线程池写入；写日志失败只打应用日志，**不能影响业务结果、不参与业务事务**。
- 脱敏字段：`password`、`oldPassword`、`newPassword`、`token`；超长参数截断到 2000 字符。
- 线程池：核心 2、最大 4、队列 100；队列满时采用 CallerRunsPolicy，避免丢日志。

## 5. 表设计说明

共 8 张表，详情见 `sql/schema.sql`。不建物理外键，关系由应用层维护。

| 表 | 关键点 |
|---|---|
| `sys_dept` | `parent_id` 构成树；不做 `ancestors` 路径字段，数据权限不做 |
| `sys_user` | `username` 唯一；`password` 存 BCrypt；`dept_id` 只是归属 |
| `sys_role` | `role_code` 唯一，`ADMIN` 为超级管理员 |
| `sys_menu` | `menu_type`：M 目录 / C 菜单 / F 按钮；`perms` 是权限标识；`parent_id` 构成树 |
| `sys_user_role` | 联合主键 `(user_id, role_id)` |
| `sys_role_menu` | 联合主键 `(role_id, menu_id)` |
| `sys_dict` | `(dict_type, dict_value)` 唯一；一个类型多行即一组字典 |
| `sys_oper_log` | 只追加；冗余 `username`，删用户后仍可查；`request_params` 脱敏截断；按 `created_at` / `user_id` 建索引 |

**表间关系**：用户 N—N 角色（`sys_user_role`），角色 N—N 权限（`sys_role_menu`），用户 N—1 部门，菜单自关联成树。

## 6. 接口清单

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/auth/login` | 公开 | 登录，返回 token |
| POST | `/auth/logout` | 登录 | 退出 |
| GET | `/auth/me` | 登录 | 当前用户信息 + 权限标识 + 菜单树 |
| GET | `/system/users` | `system:user:list` | 用户分页 |
| POST | `/system/users` | `system:user:add` | 新增用户 |
| PUT | `/system/users/{id}` | `system:user:edit` | 修改用户 |
| DELETE | `/system/users/{id}` | `system:user:delete` | 删除用户 |
| PUT | `/system/users/{id}/password/reset` | `system:user:resetPwd` | 重置密码 |
| GET | `/system/roles` | `system:role:list` | 角色列表/分页 |
| POST | `/system/roles` | `system:role:add` | 新增角色 |
| PUT | `/system/roles/{id}` | `system:role:edit` | 修改角色（含分配菜单） |
| DELETE | `/system/roles/{id}` | `system:role:delete` | 删除角色 |
| GET | `/system/menus/tree` | `system:menu:list` | 菜单树 |
| POST | `/system/menus` | `system:menu:add` | 新增菜单/按钮 |
| PUT | `/system/menus/{id}` | `system:menu:edit` | 修改菜单 |
| DELETE | `/system/menus/{id}` | `system:menu:delete` | 删除菜单（有子节点拒绝） |
| GET / POST / PUT / DELETE | `/system/depts` | `system:dept:*` | 部门树与管理 |
| GET / POST / PUT / DELETE | `/system/dicts` | `system:dict:*` | 字典管理与按类型查询 |
| GET | `/system/oper-logs` | `system:log:list` | 操作日志分页 |

统一响应：`{ "code": 0, "msg": "ok", "data": ... }`；错误码约定：400/401/403/404/409/500。

## 7. 关键设计点

1. **权限模型**：菜单可见（C + 角色关联）与按钮/接口权限（F 的 `perms` + `@SaCheckPermission`）；数据范围控制不在当前范围内。
2. **会话存储**：token 存 Redis，支持主动踢下线与自然过期；相比无状态 JWT 能立即失效，代价是依赖 Redis。
3. **操作日志**：切面组装日志并交给 `@Async` 线程池落库；失败不影响业务；敏感字段脱敏。
4. **菜单树**：一次查全量菜单，在内存中按 `parent_id` 建树，避免 N+1 查询。
5. **密码**：BCrypt 哈希存储；登录失败统一提示，不暴露账号是否存在。
