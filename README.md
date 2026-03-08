# 毕业生闲置物品循环交易平台

基于 Java Spring Boot + Vue 的毕业生闲置物品循环交易平台设计与实现。

## 项目结构

```
杨鑫港/
├── backend/          # Spring Boot 后端
├── sql/              # 数据库脚本
│   ├── init.sql      # 表结构
│   └── data.sql      # 测试数据
├── docs/             # 文档
│   ├── 需求解析.md
│   ├── 数据库设计.md
│   └── API文档.md
├── admin/            # 后台管理端（待对接）
├── frontend/         # 用户端展示（待对接）
└── 任务书.docx
```

## 快速启动

### 1. 数据库准备

```bash
# 创建数据库并导入
mysql -u root -p --default-character-set=utf8mb4 < sql/init.sql
mysql -u root -p --default-character-set=utf8mb4 graduate_secondhand < sql/data.sql
```

修改 `backend/src/main/resources/application.yml` 中的数据库用户名和密码（默认 root/root）。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端运行在 http://localhost:8086

### 3. 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| student1 | 123456 | 普通用户 |

## 已实现功能

- **用户管理**：注册、登录、JWT 认证
- **物品管理**：发布、编辑、删除、分页搜索、分类筛选
- **物品审核**：管理员审核待审核物品
- **交易流程**：下单、支付、发货、确认收货、取消
- **收藏**：添加/取消收藏、收藏列表
- **信用评价**：交易完成后互评
- **多手交易记录**：循环特色，展示物品转手历史
- **公告**：系统公告展示

## 技术栈

- 后端：Spring Boot 3.2、MyBatis-Plus、Spring Security、JWT、MySQL
- 前端：待对接（Vue + 组件库）

## 后续步骤

1. **后台管理端**：拉取 Vue 管理框架（如 vue-element-plus-admin、Geeker-Admin 等），清理示例代码，对接业务 CRUD
2. **用户端展示**：使用 Vue + 组件库实现门户/展示页，对接后端 API
3. **一键启动脚本**：整合后端、管理端、用户端启动逻辑
