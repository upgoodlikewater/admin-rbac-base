# admin-rbac-base

通用后台管理底座：登录鉴权 + RBAC 权限 + 操作日志 + 字典/部门。

**状态：初版已完成（2026-12-18），本机可运行、接口已联调。**

## 做什么

- 登录 / 退出（token 存 Redis，支持主动踢下线）
- RBAC：用户、角色、菜单/按钮权限
- 部门、数据字典
- 操作日志（AOP 注解 + 异步落库，参数脱敏）
- 统一响应、全局异常、参数校验、Knife4j 接口文档

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Spring Boot 3.2.x（Java 17） |
| 持久层 | MyBatis-Plus 3.5.x + MySQL 8 |
| 缓存 | Redis 7（登录 token、可选字典缓存） |
| 鉴权 | **Sa-Token 1.38.x**（token 存 Redis；不引入 Spring Security） |
| 接口文档 | Knife4j 4.x（OpenAPI 3） |
| 日志 | AOP 切面 + `@Async` 线程池异步落库 |
| 密码 | BCrypt（只用 `spring-security-crypto` 做加密，不引入整套 Spring Security） |
| 前端（演示） | 现成 Vue3 后台模板，只对接本仓库接口 |

版本号在实现前核对一遍再定稿，不写死。

## 快速开始（本机：MySQL 9.0 + Redis 5.0.14.1 + JDK 17）

1. **导入数据库**：用 Navicat 执行 [sql/schema.sql](sql/schema.sql)，或命令行 `mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql`（建库 `admin_rbac_base`、建 8 张表、写演示数据）。
2. **配置本机密码**：复制 `src/main/resources/application-local.yml.example` 为同目录下的 `application-local.yml`，填上 MySQL 的用户名/密码。这个文件已写进 `.gitignore`，不会提交。
3. **启动 Redis**：`D:\redis\redis-server.exe D:\redis\redis.windows.conf`（装成服务的话就启动 `Redis` 服务）。
4. **启动应用**：IDEA 里直接运行 `AdminApplication`，或命令行 `mvn spring-boot:run`（要求 `JAVA_HOME` 指向 JDK 17）。
5. 打开 http://localhost:8080/doc.html ，先在登录接口拿到 token，再在文档页左侧「Authorize」里只填 token 本身调其他接口；如果调试请求没带上 `satoken` 请求头，就在「文档管理 → 全局参数」里手动加一个 header 参数 `satoken`（值填 token）。
6. **启动前端页面**（`frontend/` 目录，Vue 3 + Vite + Element Plus）：`cd frontend && npm install && npm run dev`，打开 http://localhost:5173 。开发时 Vite 把 `/auth`、`/system` 代理到 8080。前端说明见 [frontend/README.md](frontend/README.md)。

演示账号（首次登录后请改密码）：

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | Admin@123 | 超级管理员（全部权限） |
| operator | Operator@123 | 运营（只读用户列表 + 操作日志） |

## 权限模型

- 用户 N—N 角色；角色 N—N 菜单权限。
- 菜单表三种类型：`M` 目录、`C` 菜单、`F` 按钮。按钮挂在菜单下，`perms` 写权限标识（如 `system:user:add`）。
- 请求带 token → 拦截器校验登录 → 接口上的 `@SaCheckPermission("...")` 校验权限。
- **不做数据权限**（部门只是用户归属展示，不是数据范围控制）。

## 操作日志

- 接口上加 `@OperLog(module = "用户管理", operation = "新增用户")`。
- 切面记录：操作人、模块、操作、请求方法/地址、参数（脱敏、截断）、IP、成功与否、错误信息、耗时。
- **异步落库**：失败只打日志，不阻断业务；密码、oldPassword、token 等字段不进日志。
- 日志表只追加，不修改、不删除（演示删库清表即可）。

## 目录结构

```
admin-rbac-base/
├── README.md
├── docs/
│   └── design.md              设计说明（流程、表关系、要讲清的技术点）
├── sql/
│   └── schema.sql             8 张表 DDL + 演示数据
├── frontend/                  本项目专属前端（Vue 3 + Vite + Element Plus）
│   ├── README.md
│   ├── package.json / vite.config.js / index.html
│   └── src/                   api / router / store / layout / views
├── pom.xml
└── src/main/java/com/example/admin/
    ├── AdminApplication.java
    ├── common/        统一响应 R、业务异常、全局异常处理、常量、分页对象
    ├── config/        MyBatis-Plus 分页/自动填充、Knife4j、Sa-Token、线程池、Web 配置
    ├── controller/    接口层：只收参数、调 service、返回 VO
    ├── service/       业务逻辑与事务边界
    ├── mapper/        继承 BaseMapper 的数据访问接口
    ├── entity/        数据库实体，与 8 张表一一对应
    ├── dto/           请求入参（登录、新增/修改用户、分配角色…）
    ├── vo/            响应出参（当前用户、菜单树、用户列表…）
    └── security/      登录、当前用户、权限查询（Sa-Token 的 StpInterface 实现）
```

## 核心表（8 张）

| 表 | 作用 |
|---|---|
| `sys_user` | 用户（登录名唯一、BCrypt 密码、所属部门） |
| `sys_role` | 角色（编码唯一） |
| `sys_menu` | 菜单/按钮权限（树形：M 目录 / C 菜单 / F 按钮） |
| `sys_user_role` | 用户—角色关联 |
| `sys_role_menu` | 角色—菜单关联 |
| `sys_dept` | 部门（树形，仅归属展示） |
| `sys_dict` | 数据字典（按 `dict_type` 分组） |
| `sys_oper_log` | 操作日志（只追加） |

## 参数校验与唯一性规则

- **DTO 注解校验**：必填字段 `@NotBlank`；长度 `@Size`；状态类字段 `@Min(0) @Max(1)`；排序 `@Min(0)`；父节点 `@PositiveOrZero`；邮箱 `@Email`；分页 `pageNum >= 1`、`pageSize` 1~100。
- **修改接口约定**（各模块统一）：字段 `null` / 不传 = 不修改；可选字符串字段传 `""` = 清空；必填字段（昵称、角色编码/名称、菜单名称/类型、部门名称、字典类型/文本/值）传了就不能是空白；用户修改接口一个字段都不传会返回「没有需要修改的字段」。
  → 用 Knife4j 调修改接口时，**不打算改的字段请从 JSON 里删掉**；想清空邮箱/手机号就传 `""`。
- **空值约定**：数据库里可选文本列是 `NOT NULL DEFAULT ''`，约定用空字符串 `''` 表示「空」而不是 `NULL`——`NOT NULL` 只是禁止存 `NULL`，`''` 仍然可以存。所以邮箱、手机号什么都不填就能保存；修改时传 `""` 就是清空。
- **唯一性检查**（服务层 + 数据库唯一键双保险）：
  - 用户：`username` 唯一；`roleIds` 必须都是已存在的角色。
  - 角色：`roleCode` 唯一；`menuIds` 必须都是已存在的菜单。
  - 菜单：同一父节点下 `menuName` 唯一；非空 `perms` 全局唯一；`F` 按钮必须有 `perms`；父节点不能是自己或自己的子孙（防成环）。
  - 部门：同一父节点下 `deptName` 唯一；父节点不能是自己或自己的子孙；有子部门或部门下有用户时不能删。
  - 字典：`(dictType, dictValue)` 唯一。
- **删除保护**：不能删除当前登录账号、内置 `admin` 账号、内置 `ADMIN` 角色；角色下还有用户时不能删角色。

## 明确不做

- 不做微服务、不做多租户、不做消息队列
- 不做复杂数据权限引擎
- 不做工作流引擎、不做工单状态机（作品二）
- 不做接口对接 / Excel 导入导出（作品三）
- 不引 Spring Security（鉴权只用 Sa-Token）

## 建议走读顺序（对照代码看流程）

1. `AdminApplication`：启动类，扫描 mapper 包。
2. `AuthController.login` → `AuthServiceImpl.login`：按用户名查人 → BCrypt 比对 → `StpUtil.login` 把 token 写进 Redis。
3. `SaTokenConfig`：拦截器只负责「有没有登录」；接口上的 `@SaCheckPermission` 负责「有没有这个权限」。
4. `StpInterfaceImpl`：告诉 Sa-Token 当前用户有哪些角色/权限，查询链路是 用户 → 角色 → 菜单权限（管理员返回 `*`）。
5. `SysUserServiceImpl`：用户分页/增改删、角色覆盖保存、`@Transactional` 事务边界。
6. `SysMenuServiceImpl.buildTree`：平铺菜单列表怎么组装成树。
7. `OperLogAspect` → `SysOperLogServiceImpl.saveAsync`：切面在请求线程里取登录人和参数；真正的插入交给 `@Async` 线程池，失败不影响业务。
8. `GlobalExceptionHandler`：业务异常、未登录、无权限、参数校验怎么统一成 `R`。

## 测试

```bash
mvn test
```
当前 5 个用例：脱敏工具（3 个）和种子密码哈希（2 个），不依赖数据库/Redis。
接口层面的联调需要先启动 MySQL 和 Redis。

## 文档

- 设计说明：[docs/design.md](docs/design.md)
- 初始化 SQL：[sql/schema.sql](sql/schema.sql)
