# Execution Plan 模板

> **文档标识：** `EP-20260416-001`

## 0. 追溯链

- **需求根文档 / REQ：** `REQ-20260416-001`（文献综述管理系统）
- **设计文档 / DES：** `DES-20260416-001`（文献综述管理系统设计）

## 1. 任务背景
- 需求来源：提升文献综述效率，自动化文献整理。
- 目标结果：可运行的文献管理服务，支持上传、管理、分析、导出功能。

## 2. 实施范围
- In Scope：Spring Boot应用，H2数据库，PDF解析，标签管理，关键词分析，报告导出。
- Out of Scope：用户认证，协作功能，全文搜索。
- 受影响模块：全部新建。

## 2.1 设计条目 → 任务映射

将 `DES-20260416-001` 中的关键设计项落到可执行任务。

| 设计条目（DES） | 任务 ID |
|---|---|
| DES-20260416-001 §4 数据模型设计 | TASK-002 |
| DES-20260416-001 §5 接口设计（上传接口） | TASK-003, TASK-007 |
| DES-20260416-001 §5 接口设计（管理接口） | TASK-004, TASK-007 |
| DES-20260416-001 §5 接口设计（分析接口） | TASK-005, TASK-007 |
| DES-20260416-001 §5 接口设计（导出接口） | TASK-006, TASK-007 |

## 3. 任务拆分（原子级）

| 任务 ID | 描述 | 前置 |
|---|---|---|
| TASK-001 | 项目初始化：检查pom.xml，确保依赖（Spring Boot, PDFBox, H2, NLP工具） | — |
| TASK-002 | 数据模型与Repository层：创建Literature实体、AnalysisResult实体，JPA Repository | TASK-001 |
| TASK-003 | 文献导入服务：实现PDF解析（Apache PDFBox），元数据提取，存储服务 | TASK-002 |
| TASK-004 | 文献管理服务：实现标签添加、分类、查询服务 | TASK-002 |
| TASK-005 | 文献分析服务：实现关键词提取（简单分词或集成NLP），摘要生成 | TASK-002 |
| TASK-006 | 报告导出服务：实现报告生成（模板引擎如Thymeleaf或PDF生成） | TASK-002 |
| TASK-007 | REST控制器：实现所有API端点，集成各服务 | TASK-003, TASK-004, TASK-005, TASK-006 |
| TASK-008 | 测试与质量门禁：编写单元测试、集成测试，运行mvn verify | 所有任务 |

## 4. 任务依赖
- 前置依赖：TASK-001无依赖，TASK-002依赖TASK-001，其他服务依赖TASK-002。
- 外部依赖：Apache PDFBox，中文NLP库（可选）。
- 风险依赖：PDFBox版本兼容性。

## 5. 验证方案
- 单元测试：各Service层方法。
- 集成测试：API端点测试，数据库交互。
- 回归测试：核心流程不变。
- 验证命令：`mvn clean verify -Pharness-new`

## 6. plan_vs_impl 对照

| 计划项 ID | 计划项摘要 | 实现文件 | 测试证据 | 状态 |
|---|---|---|---|---|
| TASK-001 | 项目初始化 | pom.xml | 依赖解析成功 | 待办 |
| TASK-002 | 数据模型与Repository | src/main/java/.../domain/*.java, repository/*.java | 实体映射测试 | 待办 |
| TASK-003 | 文献导入服务 | src/main/java/.../service/ImportService.java | PDF解析测试 | 待办 |
| TASK-004 | 文献管理服务 | src/main/java/.../service/ManagementService.java | 标签操作测试 | 待办 |
| TASK-005 | 文献分析服务 | src/main/java/.../service/AnalysisService.java | 关键词提取测试 | 待办 |
| TASK-006 | 报告导出服务 | src/main/java/.../service/ReportService.java | 报告生成测试 | 待办 |
| TASK-007 | REST控制器 | src/main/java/.../controller/*.java | API测试 | 待办 |
| TASK-008 | 测试与质量门禁 | src/test/java/.../*Test.java | mvn verify通过 | 待办 |

## 7. 风险与回滚

| 项目 | 内容 |
|---|---|
| 风险描述 | PDF解析库不兼容某些PDF格式；中文NLP效果不佳 |
| 触发条件 | 导入失败率>20%；分析结果质量差 |
| 影响范围 | 文献导入和分析功能 |
| 回滚步骤 | 回退版本，移除相关功能模块 |
| 回滚负责人 | 开发团队 |
| 回滚验证结果 | 核心上传和管理功能正常 |

## 8. 回归清单
- [ ] 核心主流程回归通过
- [ ] 关键异常流程回归通过
- [ ] 历史缺陷相关回归通过

## 9. 发布检查项
- [ ] 发布窗口与变更单已确认
- [ ] 风险通知与回滚预案已确认
- [ ] 监控告警已配置并演练

## 10. 门禁检查记录
- [ ] `mvn clean verify` 通过
- [ ] API 文档已同步
- [ ] `harness-collab/func.md` 已同步
- [ ] 风险与回滚字段已完整填写
- [ ] 发布检查项已全部通过