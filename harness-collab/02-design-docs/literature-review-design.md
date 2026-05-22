# Design Doc 模板

> **文档标识：** `DES-20260416-001`（文献综述管理系统设计）  
> **追溯需求：** `REQ-20260416-001`

## 0. 需求与设计映射

| 需求 ID（REQ） | 本设计对应章节 / 方案要点 |
|---|---|
| REQ-20260416-001-A | §3 方案概览 / 文献导入流程；§4 数据模型设计；§5 接口设计（上传接口） |
| REQ-20260416-001-B | §4 数据模型设计（标签、分类）；§5 接口设计（管理接口） |
| REQ-20260416-001-C | §3 方案概览 / 分析流程；§5 接口设计（分析接口） |
| REQ-20260416-001-D | §3 方案概览 / 报告导出流程；§5 接口设计（导出接口） |
| REQ-20260416-001-E | §3.1 扩展方案 / 大纲生成流程；§4.1 扩展数据模型；§5.1 扩展接口（大纲相关） |
| REQ-20260416-001-F | §3.2 扩展方案 / 文献搜索流程；§4.2 扩展数据模型；§5.2 扩展接口（搜索相关） |
| REQ-20260416-001-G | §3.3 扩展方案 / 自动写作流程；§4.3 扩展数据模型；§5.3 扩展接口（写作相关） |
| REQ-20260416-001-H | §5.1 扩展接口（大纲相关） |

## 1. 设计背景
- 需求来源：文献综述效率提升需求。
- 业务上下文：学术研究工具，辅助文献整理。
- 现有系统现状：全新开发，无历史包袱。

## 2. 目标与原则
- 设计目标：构建可扩展的文献管理服务，支持导入、分类、分析、导出。
- 设计原则（可维护/可扩展/低耦合）：
  - 分层架构：Controller-Service-Repository。
  - 模块化：各功能模块独立，便于扩展。
  - 使用成熟开源库：Apache PDFBox、中文NLP工具。

## 3. 方案概览
- 核心方案：基于Spring Boot的Web应用，提供REST API，内置H2数据库（可切换为PostgreSQL），使用PDFBox解析PDF，NLP工具进行文本分析。
- 关键流程：
  1. 文献上传 -> 提取元数据 -> 存储文献实体。
  2. 标签管理 -> 更新文献标签 -> 查询筛选。
  3. 分析请求 -> 调用分析服务 -> 生成统计结果。
  4. 导出请求 -> 组装数据 -> 生成报告文件。
- 影响模块：全部新建。

## 4. 数据模型设计
- 核心实体：
  - `Literature`：id (Long), title (String), authors (List<String>), abstract (String), filePath (String), uploadTime (LocalDateTime), tags (Set<String>), category (String)。
  - `AnalysisResult`：id (Long), literatureId (Long), keywords (List<String>), summary (String), generatedAt (LocalDateTime)。
- 字段变更：无历史兼容问题。
- 兼容性策略：后续新增字段可为空。

## 5. 接口设计
- 新增接口：
  - `POST /api/literature/upload`：上传PDF文件，返回文献ID。
  - `GET /api/literature/{id}`：获取文献详情。
  - `PUT /api/literature/{id}/tags`：更新标签。
  - `GET /api/literature?tag=xx&category=yy`：查询文献列表。
  - `POST /api/literature/{id}/analyze`：触发文献分析。
  - `GET /api/literature/{id}/analysis`：获取分析结果。
  - `POST /api/literature/report`：导出报告（请求体包含文献ID列表）。
- 错误码与异常语义：
  - 400：请求参数错误。
  - 404：文献不存在。
  - 500：内部处理错误。

## 6. 异常与失败处理
- 失败场景：PDF解析失败、文件存储失败、NLP服务不可用。
- 重试/熔断/降级策略：解析失败可重试2次；NLP服务降级为关键词简单提取。
- 幂等策略：上传接口使用文件hash去重。

## 7. 安全与权限
- 鉴权方式：暂无（MVP阶段可开放）。
- 数据脱敏：无需。
- 审计需求：记录上传、分析操作日志。

## 8. 可观测性设计
- 日志：记录关键操作（上传、分析）及错误。
- 指标：导入成功率、平均处理时间、请求量。
- Trace：HTTP请求跟踪。
- 告警阈值：导入失败率>5%，平均响应时间>15秒。

## 9. 测试策略
- 单元测试重点：Service层逻辑，PDF解析组件。
- 集成测试重点：上传、分析、导出端到端流程。
- 回归测试范围：核心功能不变。

## 10. 风险与回滚
- 风险清单：PDFBox版本兼容性，中文NLP准确性。
- 触发条件：解析失败率高，分析结果质量差。
- 回滚步骤：版本回退，数据迁移。
- 回滚验证：核心功能测试通过。

## 11. ADR（架构决策记录）
- 决策项：使用Spring Boot + H2嵌入式数据库。
- 候选方案对比：
  - 方案1：Spring Boot + MySQL（成熟，但需外部依赖）。
  - 方案2：Spring Boot + H2（轻量，适合MVP）。
- 采纳原因：快速原型，减少部署依赖。
- 代价与后续影响：数据量增长后可迁移至PostgreSQL。

## 12. 数据一致性与事务策略
- 一致性模型：强一致性（单库事务）。
- 事务边界：文献创建及更新在事务内。
- 最终一致性补偿策略：暂无分布式事务。

## 13. 扩展方案概览

### 13.1 大纲生成流程
- 用户输入领域、题目、关键词 -> 调用AI服务（如OpenAI GPT）生成大纲 -> 返回层次化大纲（章节、子章节） -> 用户可编辑 -> 保存大纲。
- 备用方案：基于模板生成大纲。

### 13.2 文献搜索流程
- 用户输入搜索词 -> 调用学术搜索引擎API（如Google Scholar、PubMed） -> 获取文献列表（标题、作者、摘要、链接） -> 过滤去重 -> 存储搜索结果。
- 付费/无法下载的文献标记状态并通知用户。

### 13.3 自动写作流程
- 基于大纲章节，结合相关文献内容，调用AI服务生成段落 -> 用户可编辑 -> 保存章节内容。
- 迭代过程：逐章节生成，允许用户调整。

## 14. 扩展数据模型设计

### 14.1 Outline（大纲）
- `id`, `title`, `field`, `keywords`, `structure` (JSON), `userId`, `createdAt`, `updatedAt`.

### 14.2 SearchResult（搜索结果）
- `id`, `query`, `source` (enum), `title`, `authors`, `abstract`, `url`, `accessible` (boolean), `notified` (boolean), `searchedAt`.

### 14.3 WritingTask（写作任务）
- `id`, `outlineId`, `literatureIds`, `progress` (JSON), `currentSection`, `status`, `createdAt`, `updatedAt`.

## 15. 扩展接口设计

### 15.1 大纲相关
- `POST /api/outline/generate`：生成大纲。
- `GET /api/outline/{id}`：获取大纲。
- `PUT /api/outline/{id}`：更新大纲。
- `POST /api/outline/{id}/sections`：添加章节。

### 15.2 搜索相关
- `POST /api/search`：执行搜索。
- `GET /api/search/results`：获取搜索结果。
- `POST /api/search/notify`：设置付费文献通知。

### 15.3 写作相关
- `POST /api/writing/task`：创建写作任务。
- `POST /api/writing/task/{id}/generate`：生成章节内容。
- `PUT /api/writing/task/{id}/section`：更新章节内容。
- `GET /api/writing/task/{id}`：获取任务状态。

## 16. 扩展外部依赖
- AI服务：OpenAI API 或本地LLM。
- 学术搜索引擎API：Google Scholar（需爬虫或第三方API）、PubMed API。
- 通知服务：邮件或站内消息。

## 17. 扩展风险与回滚
- 风险：AI服务成本、搜索API限制、内容质量。
- 回滚：禁用扩展功能，回退到基础版本。

## 18. 完成定义（DoD）
- [ ] 与 `harness-collab/01-product-specs` 中 REQ 条目对齐并可追溯
- [ ] 接口与数据模型变更已明确
- [ ] 风险与回滚可执行
- [ ] 测试策略可落地
- [ ] `harness-collab/03-exec-plans` 中已有对应 TASK 映射