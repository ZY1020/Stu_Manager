# 学生信息管理系统

基于文档要求落地的前后端分离项目，当前版本已经打通登录、权限、首页统计、学生管理、班级管理、教师管理、课程管理、成绩管理等核心模块。

## 技术栈

- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router
- 后端：Spring Boot 3
- 数据：内存写死数据，无需数据库即可启动演示
- 鉴权：基于 token 的简化 RBAC

## 项目结构

```text
Stu_manager/
├─ backend/    Spring Boot 后端
├─ frontend/   Vue 3 前端
└─ README.md
```

## 已实现功能

- 登录与退出
- 角色权限控制
- 首页看板统计
- 学生信息查询、新增、编辑、删除
- 班级、教师、课程信息展示
- 成绩查询、录入、编辑、统计
- 不同角色的数据范围隔离

## 演示账号

| 角色 | 用户名 | 密码 |
|------|------|------|
| 系统管理员 | admin | admin123 |
| 教务老师 | staff | staff123 |
| 任课教师 | teacher | teacher123 |
| 学生 | student | student123 |

## 启动方式

### 1. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口：`http://localhost:8080`

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：`http://localhost:5173`

## 打包构建

### 后端打包

```bash
cd backend
mvn -DskipTests package
```

生成 jar：

```text
backend/target/student-management-backend-0.0.1-SNAPSHOT.jar
```

### 前端打包

```bash
cd frontend
npm run build
```

构建产物：

```text
frontend/dist/
```

## 当前实现说明

- 为了满足“先打通前后端、不接数据库”的要求，所有数据由后端内存仓库初始化。
- 班级人数、成绩统计、角色菜单、权限范围都由后端接口真实返回，不是前端假数据。
- 教师和学生账号看到的是裁剪后的数据范围。

## 后续可扩展方向

- 接入 MySQL，把 `DataStoreService` 替换为真实持久层
- 引入 Spring Security + JWT
- 增加批量导入导出
- 增加宿舍、考勤、家长端等扩展模块
