# 阶段一：需求分析与总体设计

> 版本：1.0  
> 日期：2026-06-19  
> 状态：待评审

## 1. 建设目标与范围

系统服务于单个科研团队，建立从成员入组、组织归属、培养过程、科研成果、项目任务到毕业归档的完整数据链路，并以 RBAC、数据范围、敏感数据审计和私有文件存储保证可控访问。

阶段一只交付设计，不创建可执行代码。最终系统必须是有真实 API 和持久化数据支撑的中文管理后台，不接受静态占位页面。

### 1.1 核心业务闭环

1. 管理员建立用户、角色、权限和组织结构。
2. 负责人录入成员并分配方向、小组、组织职责与数据权限。
3. 学生维护课题、科研成果和培养材料，负责人审核并跟踪风险。
4. 团队以项目拆解任务，完成分配、执行、审核、退回和提醒。
5. 学生毕业后形成只读档案；授权人员可恢复或留痕更正。
6. 文件统一进入 MinIO，业务表只保存关联；访问均先经过 API 鉴权。
7. 看板只聚合当前用户数据范围内的数据；高风险操作全程留痕。

### 1.2 非功能要求

- 安全：最小权限、服务端鉴权、纵向与横向越权防护、敏感字段加密和脱敏。
- 一致性：关键更新使用事务和乐观锁；提醒、附件引用等操作支持幂等。
- 可维护性：前后端分层、DTO/VO 隔离、统一错误码和统一字典。
- 可部署性：开发/测试/生产配置隔离，Docker Compose 支持本地一键启动。
- 可观测性：登录、操作、敏感访问、下载、导出、组织及权限变更可追溯。
- 时间：数据库时间字段统一存 UTC；API 使用 ISO 8601；前端按 Asia/Shanghai 展示。
- 编码：MySQL 使用 utf8mb4，排序规则建议 utf8mb4_0900_ai_ci。

## 2. 业务假设与待确认项

以下作为后续实现默认值；如评审时调整，阶段二按确认结果执行。

| 编号 | 业务假设 | 默认决策 |
|---|---|---|
| A01 | 租户范围 | 首版为单团队、非多租户；表结构保留未来增加 tenant_id 的演进空间。 |
| A02 | 用户与成员 | 用户是登录主体，成员是业务主体；`sys_user.member_id` 可空且一对一，超级管理员可没有成员档案。 |
| A03 | 组织层级 | “团队负责人/方向负责人/小组负责人/普通成员”是组织职责，不等同于角色；同一成员可拥有多个角色。 |
| A04 | 组织归属 | 成员同一时刻最多归属一个方向和一个小组，小组必须属于该方向；历史通过归属记录保存。 |
| A05 | 负责人 | 一个方向/小组可配置一名主负责人，并允许通过角色授权其他协管人。负责人变更也记组织变更日志。 |
| A06 | 明确授权 | 使用数据授权记录把某用户/角色授权到成员、方向、小组或具体业务对象，带生效和失效时间。 |
| A07 | 权限合并 | 多角色权限取并集；数据范围取授权范围并集，但显式禁止优先于允许。首版不提供字段级拒绝规则。 |
| A08 | 超级管理员 | 拥有系统配置权限和全局运维能力，但敏感明文权限不默认授予；不能绕过查看原因和审计。 |
| A09 | 学生范围 | 课题和培养材料仅适用于硕士生、博士生；老师可作为导师、负责人和审核人。 |
| A10 | 成员删除 | 默认逻辑删除；存在有效账号、任务、项目、课题或归档引用时禁止删除，建议改为离组/归档。 |
| A11 | 归档 | 仅学生且状态为“已毕业”可毕业归档；归档成功后成员状态变为“已归档”，基础信息锁定。 |
| A12 | 归档更正 | 不直接覆盖历史：在事务内更新当前值并保存脱敏后的前后差异、原因、操作者和版本。 |
| A13 | 成果作者 | 内部作者关联成员表并保存顺序；外部作者保存为独立作者行，不用逗号拼接。 |
| A14 | 项目进度 | 默认按未取消子任务权重计算；无任务时允许负责人手填。手动覆盖必须给出原因并留痕。 |
| A15 | 逾期状态 | 定时任务标记，也在查询时动态校正，避免调度延迟造成错误展示。 |
| A16 | 删除附件 | 删除业务记录仅解除引用；文件无有效引用后进入延迟清理队列，默认保留 7 天。 |
| A17 | 文件版本 | 同一业务附件槽位的新上传形成新版本，旧版本保留且不可覆盖对象。 |
| A18 | 在线预览 | 图片/PDF 直接预览；Office 文件首版下载查看，预留 LibreOffice 转 PDF 能力。 |
| A19 | 通知 | 站内消息为必做，邮件使用可插拔接口；相同事件以 `event_type + business_id + recipient + trigger_at` 去重。 |
| A20 | 密钥 | 字段加密使用 AES-256-GCM，主密钥只来自环境变量/密钥服务；生产启动时校验强度。 |
| A21 | Token | Access Token 15 分钟，Refresh Token 7 天；Refresh Token 的摘要及会话状态存 Redis，支持轮换和撤销。 |
| A22 | 登录保护 | 同一账号连续失败 5 次锁定 15 分钟，并结合 IP 限流；阈值由系统配置管理。 |
| A23 | 导入 | Excel 先校验并生成错误报告，确认后批量入库；默认单次最多 2,000 行。 |
| A24 | 导出 | 按当前数据权限导出，敏感字段默认脱敏；文件含导出人、时间、账号水印。 |
| A25 | 经费 | 首版项目经费只记录预算、已用金额、币种和说明，不建设完整财务报销模块。 |
| A26 | 数据保留 | 审计日志默认保留 5 年，登录日志 1 年，可配置但不允许普通管理员删除。 |

## 3. 模块关系

```mermaid
flowchart LR
    IAM["身份与权限中心\n用户/角色/权限/数据范围"] --> ORG["组织中心\n方向/小组/归属"]
    IAM --> MEMBER["成员中心\n档案/类型扩展/规划"]
    ORG --> MEMBER
    MEMBER --> TOPIC["科研培养\n课题/成果/进展/材料"]
    MEMBER --> ARCHIVE["毕业归档"]
    MEMBER --> PM["项目与任务\n项目/任务/评论/待办"]
    TOPIC --> FILE["附件中心\n版本/引用/签名访问"]
    ARCHIVE --> FILE
    PM --> FILE
    TOPIC --> NOTICE["消息提醒"]
    ORG --> NOTICE
    PM --> NOTICE
    IAM --> AUDIT["审计安全中心"]
    FILE --> AUDIT
    MEMBER --> AUDIT
    ORG --> AUDIT
    PM --> AUDIT
    MEMBER --> DASH["统计看板"]
    TOPIC --> DASH
    ARCHIVE --> DASH
    PM --> DASH
    IAM -. "数据范围过滤" .-> DASH
    CONFIG["系统配置/字典"] --> IAM
    CONFIG --> NOTICE
    CONFIG --> MEMBER
```

### 3.1 后端领域边界

| 领域 | 主要职责 | 关键规则 |
|---|---|---|
| auth | 登录、刷新、退出、会话撤销、失败限制 | Token 不落日志，刷新令牌轮换 |
| system | 用户、角色、权限、字典、配置 | 角色与组织职责分离 |
| organization | 方向、小组、负责人、成员归属 | 调整归属必须原因+历史记录 |
| member | 主档案、类型扩展、规划、导入导出 | 类型与扩展表一致，敏感信息加密 |
| research | 课题、成果、作者、进展 | 内外部作者规范化建模 |
| training | 开题、中期、毕业材料与审核 | 状态机控制审核流程 |
| archive | 毕业归档、恢复、更正 | 归档只读，更正全审计 |
| project | 项目、项目成员、任务、协作、评论 | 转交/审核/退回均留痕 |
| file | 元数据、版本、业务引用、授权下载 | 私有桶、真实 MIME 校验 |
| notification | 站内信、扫描任务、邮件端口 | 事件幂等，提醒时间可配置 |
| dashboard | 权限范围内的聚合统计 | 禁止先全量查询再在前端过滤 |
| audit | 登录、操作、敏感访问、下载、导出 | 差异摘要不得保存敏感明文 |

## 4. 权限模型

### 4.1 判定公式

一次业务访问必须同时满足：

`账号有效 ∧ 功能权限(接口/按钮) ∧ 数据范围 ∧ 资源状态规则 ∧ 字段权限`

- 菜单权限决定可见导航，按钮权限改善交互，但均不能替代接口权限。
- 服务端以权限码校验接口，例如 `member:read`、`member:update`、`member:sensitive:reveal`。
- 数据范围为 `ALL / DIRECTION / GROUP / SELF / CUSTOM`；CUSTOM 用于明确授权。
- 敏感明文查看是独立权限，且必须提交非空原因，写入敏感访问日志。

### 4.2 建议预置角色

| 角色 | 定位 | 默认数据范围 |
|---|---|---|
| SUPER_ADMIN | 平台配置、用户与安全运维 | 系统数据全局；业务敏感字段无明文权限 |
| TEAM_LEADER | 全团队业务负责人 | ALL |
| DIRECTION_LEADER | 研究方向负责人 | DIRECTION |
| GROUP_LEADER | 小组负责人 | GROUP |
| TEACHER | 指导教师/项目负责人 | SELF + 明确授权对象 |
| MEMBER | 普通成员 | SELF + 明确授权对象 |
| AUDITOR | 只读审计人员 | 审计数据 ALL，业务数据无默认访问 |

### 4.3 角色权限矩阵

符号：`管`=增删改审，`读`=只读，`己`=本人/本人负责，`授`=明确授权，`—`=默认无权限。敏感明文权限始终单独授予。

| 资源/操作 | 超管 | 团队负责人 | 方向负责人 | 小组负责人 | 教师 | 普通成员 | 审计员 |
|---|---:|---:|---:|---:|---:|---:|---:|
| 系统配置/字典 | 管 | 读 | — | — | — | — | 读 |
| 用户/角色/权限 | 管 | 角色分配 | — | — | — | — | 读 |
| 研究方向/小组 | 技术维护 | 管 | 本方向读 | 本小组读 | 读 | 读 | 读 |
| 组织归属调整 | — | 全部管 | 本方向管 | 本小组管 | — | — | 读 |
| 成员档案 | 技术维护 | 全部管 | 本方向管 | 本小组管 | 己/授 | 己/授 | 读(脱敏) |
| 敏感字段明文 | — | 授权后查看 | 授权后查看 | — | 己且授权 | 己且授权 | — |
| Excel 导入 | — | 全部 | 本方向 | 本小组 | — | — | — |
| Excel 导出 | 脱敏系统数据 | 全部 | 本方向 | 本小组 | 己/授 | 己 | 审计数据 |
| 课题/科研成果 | 技术维护 | 全部管 | 本方向管 | 本小组管 | 己/指导对象管 | 己管/授读 | 读 |
| 培养材料审核 | — | 全部 | 本方向 | 本小组 | 指导对象 | 提交本人材料 | 读 |
| 毕业归档 | 技术维护 | 管/恢复/更正 | 本方向归档 | 本小组发起 | 己/指导对象发起 | 己读 | 读 |
| 项目 | 技术维护 | 全部管 | 本方向管 | 本小组管 | 己负责项目管 | 参与项目读 | 读 |
| 任务分配/转交 | — | 全部 | 本方向 | 本小组 | 己负责项目 | 己负责任务 | 读 |
| 任务审核/退回 | — | 全部 | 本方向 | 本小组 | 己负责项目 | — | 读 |
| 附件上传/下载 | 技术维护 | 范围内 | 范围内 | 范围内 | 己/授 | 己/授 | 授权下载 |
| 看板统计 | 运维指标 | 全团队 | 本方向 | 本小组 | 己/授 | 己 | 审计指标 |
| 审计日志 | 管理保留策略 | 读业务审计 | — | — | — | 己敏感访问记录 | 全部读 |

### 4.4 数据范围实现原则

1. 查询入口统一注入当前主体，不接受前端传入“可见成员 ID”作为可信依据。
2. MyBatis 层通过数据权限拦截器/查询构造器拼接方向、小组、本人和显式授权条件。
3. 更新与删除先按相同数据条件定位资源；影响行数为 0 时返回“不存在或无权访问”，避免枚举资源。
4. CUSTOM 授权建议表：`data_grant(subject_type, subject_id, resource_type, resource_id, actions, valid_from, valid_to)`。
5. 管理员“技术维护”只允许修复账号和系统元数据，不隐式获得业务敏感数据访问权。

## 5. 数据库 ER 设计

### 5.1 设计约定

- 主键使用 `BIGINT`（应用侧雪花 ID）；对外响应使用字符串，避免 JavaScript 精度问题。
- 业务表统一含 `created_by, created_at, updated_by, updated_at, deleted, version`。
- `deleted` 为逻辑删除标记；唯一键需要结合删除策略设计可复用规则。
- 密文列使用 `_ciphertext` 后缀，并保存独立 nonce/tag 所需封装值；查询用不可逆 HMAC 索引列，禁止对明文建索引。
- 表中不保存 MinIO 签名 URL，只保存对象键、桶、版本和文件元数据。
- 高基数、多条件查询采用联合索引，并遵循最左前缀；低区分度状态字段不单独建索引。

### 5.2 核心 ER 图

```mermaid
erDiagram
    SYS_USER ||--o| MEMBER : binds
    SYS_USER }o--o{ SYS_ROLE : USER_ROLE
    SYS_ROLE }o--o{ SYS_PERMISSION : ROLE_PERMISSION
    SYS_ROLE ||--o{ DATA_SCOPE_RULE : defines
    SYS_USER ||--o{ DATA_GRANT : receives

    RESEARCH_DIRECTION ||--o{ RESEARCH_GROUP : contains
    MEMBER ||--o{ MEMBER_ORG_ASSIGNMENT : has_history
    RESEARCH_DIRECTION ||--o{ MEMBER_ORG_ASSIGNMENT : assigns
    RESEARCH_GROUP ||--o{ MEMBER_ORG_ASSIGNMENT : assigns
    MEMBER ||--o{ ORG_CHANGE_LOG : changes
    MEMBER ||--o| MASTER_PROFILE : extends
    MEMBER ||--o| DOCTOR_PROFILE : extends
    MEMBER ||--o| TEACHER_PROFILE : extends
    MEMBER ||--o| RESEARCH_PLAN : owns
    MEMBER ||--o| GRADUATION_ARCHIVE : archives

    MEMBER ||--o{ TOPIC : owns
    TOPIC ||--o{ RESEARCH_OUTPUT : produces
    RESEARCH_OUTPUT ||--o{ OUTPUT_AUTHOR : has
    MEMBER o|--o{ OUTPUT_AUTHOR : internal_author
    RESEARCH_OUTPUT ||--o{ OUTPUT_PROGRESS : tracks
    MEMBER ||--o{ TRAINING_MATERIAL : submits

    PROJECT ||--o{ PROJECT_MEMBER : includes
    MEMBER ||--o{ PROJECT_MEMBER : joins
    PROJECT ||--o{ TASK : contains
    TASK ||--o{ TASK_MEMBER : includes
    MEMBER ||--o{ TASK_MEMBER : joins
    TASK ||--o{ TASK_PROGRESS : tracks
    TASK ||--o{ COMMENT : discusses

    FILE_OBJECT ||--o{ FILE_VERSION : versions
    FILE_VERSION ||--o{ BUSINESS_ATTACHMENT : links
    SYS_USER ||--o{ NOTIFICATION : receives
    SYS_USER ||--o{ LOGIN_LOG : generates
    SYS_USER ||--o{ OPERATION_LOG : operates
    SYS_USER ||--o{ SENSITIVE_ACCESS_LOG : reveals
```

### 5.3 表分组与关键关系

| 分组 | 表 | 关键关系/约束 |
|---|---|---|
| 权限 | sys_user, sys_role, sys_permission, sys_user_role, sys_role_permission | 用户名唯一；关联表双列唯一；权限码唯一 |
| 数据权限 | data_scope_rule, data_grant | 授权主体+资源+动作+有效期唯一，支持用户或角色主体 |
| 组织 | research_direction, research_group, member_org_assignment, org_change_log | 小组隶属方向；同成员仅一个当前有效归属 |
| 成员 | member, master_profile, doctor_profile, teacher_profile, research_plan | 系统编号唯一；扩展表共享 member_id 主键；类型必须匹配 |
| 归档 | graduation_archive, archive_correction | 每个学生一个有效档案；恢复/更正保留事件历史 |
| 科研 | topic, research_output, output_author, output_progress | 课题属于学生；成果可挂课题；作者逐行并带顺序 |
| 培养 | training_material, material_review | 成员+材料类型+培养周期唯一；审核事件独立保存 |
| 项目 | project, project_member, task, task_member, task_progress, comment | 多成员均用关联表；任务权重为 0~100 |
| 文件 | file_object, file_version, business_attachment | 对象逻辑身份、物理版本、业务引用三层分离 |
| 通知 | notification, notification_preference | 幂等键唯一；用户级提醒偏好可覆盖系统默认 |
| 审计 | login_log, operation_log, sensitive_access_log, file_access_log, export_log | 追加写；敏感值仅保存字段名、掩码/摘要和原因 |
| 基础 | dict_type, dict_item, system_config | 字典编码唯一；敏感配置只保存引用，不保存密钥明文 |

### 5.4 状态与字典

- 代码中采用稳定英文 code，界面展示中文 label；业务关键状态同时由 Java 枚举约束。
- 建议字典：成员类型、成员状态、性别、人生规划、成果类型/进度、材料类型/状态、项目类型/状态、任务状态、优先级、风险等级、附件分类。
- 状态流转由服务层状态机校验，禁止任意字符串直接更新。例如任务：待开始→进行中→待审核→已完成；待审核可→已退回；未完成且过期→已逾期；非完成状态可→已取消。

### 5.5 重点索引

| 表 | 建议索引 | 原因 |
|---|---|---|
| member | unique(system_no), (name, deleted), (member_type, status, deleted), (direction_id, group_id, status, deleted) | 编号幂等、列表组合筛选 |
| member_org_assignment | (member_id, effective_to), (direction_id, group_id, effective_to) | 当前归属与历史查询 |
| topic | (owner_member_id, status, deleted), (direction_id, planned_end_date) | 成员详情、方向风险扫描 |
| research_output | (output_type, progress_status, deleted), (topic_id, deleted), unique(doi_normalized, deleted) | 看板、课题详情、DOI 去重 |
| project | (owner_member_id, status, deleted), (project_type, deadline, status) | 负责人和截止筛选 |
| task | (assignee_member_id, status, deadline, deleted), (project_id, status, deleted) | 我的待办、逾期扫描、项目统计 |
| business_attachment | (business_type, business_id, deleted), (file_version_id, deleted) | 业务附件与反向引用 |
| notification | unique(idempotency_key), (recipient_user_id, read_at, created_at) | 去重与未读列表 |
| operation_log | (operator_user_id, created_at), (business_type, business_id, created_at) | 用户和业务对象追踪 |
| sensitive_access_log | (operator_user_id, created_at), (member_id, created_at) | 合规审计 |

完整 DDL、约束命名和初始化数据将在阶段二交付并通过 MySQL 8 实际执行验证。

## 6. API 与架构约定

### 6.1 总体架构

首版采用模块化单体，而非微服务：领域模块清晰、事务边界简单、部署成本低；规模增长后可按文件、通知、审计等边界拆分。

```mermaid
flowchart TB
    WEB["Vue SPA"] -->|HTTPS / REST| API["Spring Boot API"]
    API --> MYSQL[(MySQL 8)]
    API --> REDIS[(Redis)]
    API --> MINIO[(MinIO Private Bucket)]
    SCHED["Spring Scheduler"] --> API
    API -. "Email Port" .-> MAIL["邮件服务（可选）"]
```

### 6.2 通用规范

- API 前缀 `/api/v1`；分页响应统一为 `items, page, size, total, pages`。
- 统一响应包含 `code, message, data, traceId, timestamp`；HTTP 状态码保持语义一致。
- 前端不保存 Refresh Token 到 localStorage；建议 Access Token 放内存，Refresh Token 使用 Secure/HttpOnly/SameSite Cookie。
- 数据变更 DTO 携带 `version`；冲突返回 HTTP 409 和明确错误码。
- 列表接口永远输出脱敏值；明文敏感信息使用独立 POST reveal 接口提交原因，避免原因进入 URL/访问日志。
- 上传采用 API 鉴权后服务端写 MinIO；大文件可演进为受控预签名上传，完成后仍需服务端校验。

## 7. 页面与交互信息架构

侧栏按“首页、成员与组织、科研培养、项目协作、消息附件、系统管理、审计中心”分组；顶部放全局搜索、待办、消息、用户菜单。

| 页面组 | 页面 | 核心交互 |
|---|---|---|
| 工作台 | 登录、首页看板、我的待办、消息中心 | 权限范围统计、快捷处置 |
| 成员组织 | 成员列表/表单/详情、组织架构、方向、小组、毕业归档 | 动态表单、归属调整向导、敏感查看原因弹窗 |
| 科研培养 | 课题、成果、培养材料 | 进度时间线、状态审核、风险提示 |
| 项目协作 | 项目列表/详情、任务看板 | 列表+看板、转交/审核/退回、时间线 |
| 资料 | 附件中心 | 多文件上传、版本、预览、引用关系 |
| 系统 | 用户、角色权限、系统设置 | 权限树、数据范围、配置校验 |
| 审计 | 登录日志、操作日志、敏感访问/下载/导出日志 | 组合筛选，只读导出 |

成员详情使用十个标签页，按权限懒加载；无权标签不展示，有权但无数据时提供可执行的空状态入口。

## 8. 开发计划与验收门槛

| 阶段 | 主要交付 | 必须验证 |
|---|---|---|
| 1. 总体设计 | 本文档、范围、假设、矩阵、ER、目录 | 文档结构、图表语法、需求覆盖评审 |
| 2. 基础与权限 | 前后端骨架、Compose、DDL、登录、用户角色权限、数据范围 | 全栈构建；容器启动；登录刷新退出；越权测试 |
| 3. 成员与组织 | 成员 CRUD、动态表单、导入导出、组织调整、敏感保护 | 类型校验、并发冲突、范围隔离、加密脱敏审计 |
| 4. 科研培养 | 课题、成果、作者、进展、培养材料审核 | 状态机、作者顺序、审核退回、附件关联 |
| 5. 归档与协作 | 毕业归档、项目、任务、评论、待办 | 归档锁定/恢复、任务流程、逾期和加权进度 |
| 6. 文件消息看板 | MinIO、版本、预览、通知、调度、ECharts | MIME/权限/签名、通知去重、范围内统计 |
| 7. 质量与交付 | 测试、安全检查、部署、备份恢复、使用手册 | 单元/集成/E2E、依赖扫描、生产配置门禁、恢复演练 |

### 8.1 测试策略

- 后端：JUnit 5、Spring Boot Test、Testcontainers（MySQL/Redis/MinIO）。
- 前端：Vitest + Vue Test Utils；关键路径用 Playwright。
- 权限测试使用矩阵化参数用例，覆盖同组织、跨小组、跨方向、本人、明确授权和无授权。
- 安全测试重点覆盖 IDOR、敏感字段泄露、恶意文件、公式注入、XSS、Token 重放与刷新轮换。
- 每阶段以 `mvn verify`、`npm run type-check`、`npm run test`、`npm run build` 和 Compose 健康检查为门禁。

## 9. 计划项目目录

```text
research-team-system/
├─ README.md
├─ .env.example
├─ compose.yaml
├─ docs/
│  ├─ phase-1-design.md
│  ├─ api/
│  ├─ deployment/
│  ├─ security/
│  └─ user-guide/
├─ infra/
│  ├─ mysql/init/
│  ├─ minio/
│  └─ backup/
├─ server/
│  ├─ pom.xml
│  └─ src/
│     ├─ main/java/.../
│     │  ├─ common/          # 响应、异常、审计基类、工具
│     │  ├─ config/          # Security、MyBatis、OpenAPI 等
│     │  └─ modules/
│     │     ├─ auth/
│     │     ├─ system/
│     │     ├─ organization/
│     │     ├─ member/
│     │     ├─ research/
│     │     ├─ training/
│     │     ├─ archive/
│     │     ├─ project/
│     │     ├─ file/
│     │     ├─ notification/
│     │     ├─ dashboard/
│     │     └─ audit/
│     ├─ main/resources/
│     │  ├─ application.yml
│     │  ├─ application-dev.yml
│     │  ├─ application-test.yml
│     │  ├─ application-prod.yml
│     │  └─ mapper/
│     └─ test/
└─ web/
   ├─ package.json
   ├─ vite.config.ts
   └─ src/
      ├─ api/
      ├─ assets/
      ├─ components/
      ├─ composables/
      ├─ directives/
      ├─ layouts/
      ├─ router/
      ├─ stores/
      ├─ styles/
      ├─ types/
      ├─ utils/
      └─ views/
         ├─ dashboard/
         ├─ member/
         ├─ organization/
         ├─ research/
         ├─ training/
         ├─ archive/
         ├─ project/
         ├─ notification/
         ├─ file/
         ├─ system/
         └─ audit/
```

后端每个领域模块内部按 `controller / service / mapper / entity / dto / query / vo / converter` 分层；模块之间通过服务接口或领域事件协作，不跨模块直接调用 Mapper。

## 10. 风险与应对

| 风险 | 影响 | 对策 |
|---|---|---|
| 数据范围规则分散 | 易发生横向越权 | 统一权限组件、查询与写操作复用同一资源判定、矩阵测试 |
| 敏感数据进入日志/导出 | 合规风险 | 日志脱敏过滤、独立 reveal API、导出策略和自动化泄露测试 |
| 归档后仍被修改 | 档案失真 | 服务层只读门禁、授权恢复/更正命令、乐观锁与审计事件 |
| 附件孤儿或误删 | 数据丢失 | 元数据/版本/引用分层、延迟回收、引用计数核对任务 |
| 通知重复 | 用户疲劳 | 业务幂等键唯一约束、扫描游标与重试策略 |
| 复杂筛选性能下降 | 页面响应慢 | 权限条件前推 SQL、联合索引、聚合缓存、慢 SQL 监控 |
| 模块一次性过多 | 交付失控 | 严格阶段门禁，每阶段形成可运行垂直切片 |

## 11. 阶段一验收清单

- [x] 梳理功能和非功能需求
- [x] 给出可执行的业务默认假设
- [x] 绘制模块关系及总体架构
- [x] 设计角色、功能权限和数据范围矩阵
- [x] 设计核心 ER 关系、表分组和重点索引
- [x] 输出分阶段开发计划、测试策略和项目目录
- [ ] 需求方确认假设及阶段二开工

