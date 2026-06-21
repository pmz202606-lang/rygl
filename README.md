# 科研团队人员管理系统

面向科研团队的人员、组织、科研过程、项目任务、档案附件与审计一体化管理平台。

## 当前进度

- 阶段一：产品、架构、权限与数据模型设计已确认。
- 阶段二：工程骨架、基础设施、登录认证和系统权限管理已完成。
- 阶段三：成员 CRUD、分类档案、组织架构、组织调整历史、敏感字段加密/脱敏和访问审计已完成。
- 后续：科研项目、成果、任务、文件归档、统计报表和通知中心。

## 技术栈

- Web：Vue 3、TypeScript、Vite、Element Plus、Pinia、Vue Router、Axios
- API：Java 21、Spring Boot 3、Spring Security、JWT、MyBatis-Plus、MySQL
- 基础设施：MySQL 8、Redis、MinIO、Docker Compose

## 本地启动

```powershell
docker compose up -d
cd server
mvn test
mvn package -DskipTests
powershell -NoProfile -ExecutionPolicy Bypass -File ..\scripts\start-local.ps1
cd ..\web
pnpm install
pnpm dev
```

启动脚本首次运行会生成被 Git 忽略的 `.server-secrets.env`，保存 JWT 与敏感数据加密密钥。不要删除或提交该文件，否则已经加密的数据将无法解密。

## 访问地址

- 前端：http://localhost:5173
- API：http://localhost:8080/api/v1
- Swagger：http://localhost:8080/swagger-ui.html
- MinIO 控制台：http://localhost:9001

测试账号应通过环境变量初始化或由“用户管理”页面创建，仓库不包含可用默认密码。详细运行说明见 [阶段三运行手册](docs/phase-3-runbook.md)。
