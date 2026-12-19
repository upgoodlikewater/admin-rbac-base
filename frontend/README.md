# admin-rbac-base 前端

作品一 `admin-rbac-base` 配套的前端页面（Vue 3 + Vite + Element Plus + vue-router + axios），**只对接本项目的后端接口**。

## 目录

```
src/
├── main.js            入口：注册 Element Plus、图标、路由
├── App.vue
├── router/index.js    路由 + 登录守卫
├── store/auth.js      登录态、token、hasPerm 权限判断
├── api/               axios 封装 + 各模块接口
│   ├── request.js     自动带 satoken、统一解包 R、401 跳登录
│   ├── auth.js / user.js / role.js / menu.js / dept.js / dict.js / log.js
├── layout/            整体布局：侧边栏（来自 /auth/me 的菜单）+ 顶栏
└── views/             页面
    ├── Login.vue      登录页
    ├── Home.vue       首页（当前用户、角色、权限、菜单预览）
    ├── UserView.vue   用户管理（分页/新增/编辑/删除/重置密码）
    ├── RoleView.vue   角色管理（菜单树分配权限）
    ├── MenuView.vue   菜单/按钮管理
    ├── DeptView.vue   部门管理
    ├── DictView.vue   字典管理
    └── LogView.vue    操作日志
```

## 启动

后端先跑起来（`http://localhost:8080`），然后：

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173 。开发环境下 `/auth` 和 `/system` 由 Vite 代理到 `http://localhost:8080`，不用处理跨域。

演示账号：`admin / Admin@123`（全部功能）、`operator / Operator@123`（只读用户列表 + 操作日志，能直观看到按钮权限被隐藏）。

## 权限是怎么体现在页面上的

- 侧边栏菜单：来自登录后 `/auth/me` 返回的 `menus`，后端已按角色过滤，前端不再硬编码菜单。
- 按钮级：`v-if="auth.hasPerm('system:user:add')"`，管理员返回 `*` 全通过，普通角色只显示自己有的按钮。
- 401（token 过期/无效）：`request.js` 清掉本地登录态并跳回登录页。

## 构建

```bash
npm run build
```

产物在 `dist/`。部署时用 Nginx 把页面和 `/auth`、`/system` 反向代理到后端即可；开发阶段用 `npm run dev` 就够了。
