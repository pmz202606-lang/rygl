# 阶段二运行手册

## 1. 配置

复制 `.env.example` 为 `.env`，为所有 `change-this-*` 项设置强随机值。`JWT_SECRET` 至少 32 字节，生产环境至少 48 字节；`ADMIN_INITIAL_PASSWORD` 仅用于数据库为空时创建管理员。

PowerShell 可用以下方式生成随机值：

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
```

## 2. 启动基础设施

```powershell
docker compose --env-file .env up -d mysql redis minio
docker compose ps
```

MySQL 第一次创建数据卷时自动执行 `infra/mysql/init/001_schema.sql`。已有数据卷需要手动迁移，不应靠重复初始化覆盖生产数据。

## 3. 启动后端

将 `.env` 中变量注入当前终端后：

```powershell
cd server
mvn clean verify
mvn spring-boot:run
```

## 4. 启动前端

```powershell
cd web
pnpm install --frozen-lockfile
pnpm build
pnpm dev
```

## 5. 创建测试账号

首次管理员由 `ADMIN_USERNAME` 和 `ADMIN_INITIAL_PASSWORD` 环境变量创建，密码经 BCrypt 后才写入数据库。登录后通过 `POST /api/v1/users` 创建测试账号，密码只出现在 TLS 请求体中，不写入源码、SQL 或日志：

```powershell
$body = @{ username='permission_tester'; initialPassword=$env:TEST_USER_PASSWORD; displayName='权限测试员'; roleIds=@(1005) } | ConvertTo-Json
Invoke-RestMethod http://localhost:8080/api/v1/users -Method Post -Headers @{Authorization="Bearer $accessToken"} -ContentType application/json -Body $body
```

不要在命令历史中直接写密码；先通过安全方式设置 `$env:TEST_USER_PASSWORD`。

## 6. 地址

- 前端：http://localhost:5173
- API：http://localhost:8080/api/v1
- Swagger：http://localhost:8080/swagger-ui.html
- MinIO API：http://localhost:9000
- MinIO Console：http://localhost:9001

## 7. 已验证安全边界

- 未携带 Token 访问 `/api/v1/auth/me` 返回 HTTP 401。
- `MEMBER` 角色可访问本人会话接口，但访问 `/api/v1/users` 返回 HTTP 403。
- `SUPER_ADMIN` 仅获得初始化 SQL 明确授予的系统权限；默认没有 `member:sensitive:reveal`。
- 用户创建接口只接受有效角色 ID，密码进入数据库前使用 BCrypt 12 轮哈希。
- 启动引导完成前 API 返回 HTTP 503，避免管理员初始化竞态。

当前阶段尚未实现成员业务对象，因此方向、小组、本人和明确授权的数据行过滤将在阶段三随成员与组织模块实现；阶段二已完成数据范围规则的模型、初始化和查询接口。
