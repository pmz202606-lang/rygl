# 阶段三运行与验收手册

## 已实现

- 成员分页查询、新增、查看、编辑、逻辑删除、归档与恢复
- 硕士生、博士生、团队老师分类扩展档案
- 研究方向和科研小组创建与查询
- 成员组织归属调整、当前归属维护和调整原因审计
- 身份证、银行卡、家长电话 AES-256-GCM 加密存储
- 列表和编辑回显脱敏；明文查看使用独立权限并记录原因、操作者和 IP
- ALL、DIRECTION、GROUP、SELF 和显式授权的数据范围过滤

## 数据库初始化

全新环境执行 `docker compose up -d` 时会自动执行：

- `infra/mysql/init/001_schema.sql`
- `infra/mysql/init/002_member_organization.sql`

已有阶段二数据库需执行第二份迁移一次。生产环境应改用 Flyway 或 Liquibase 管理迁移版本。

## 测试账号创建

首次部署可在启动后端前设置一次性环境变量：

```powershell
$env:ADMIN_USERNAME='admin'
$env:ADMIN_INITIAL_PASSWORD='<不少于 12 位的临时强密码>'
```

系统仅在管理员账号不存在时创建它。后续账号通过“用户管理”创建并分配角色。密码不应写入源码、SQL、Compose 文件或提交到仓库。

## 验证命令

```powershell
cd server
mvn test
mvn package -DskipTests

cd ..\web
pnpm build

cd ..
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-local.ps1
docker compose ps
```

## 权限要点

- `SUPER_ADMIN` 默认没有 `member:sensitive:reveal`，避免系统管理与敏感明文查看职责混用。
- `TEAM_LEADER` 可在业务需要时查看敏感字段；每次查看必须填写原因并写入审计表。
- 方向负责人、小组负责人和普通成员分别受方向、小组和本人数据范围约束。
