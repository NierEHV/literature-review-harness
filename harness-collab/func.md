# 功能资产总表（func.md）

> **路径：** 本模板以 `harness-collab/func.md` 为权威；迁入他仓时参见根目录 `harness-collab/README.md` 中的 func 约定。

## 使用说明

- 任何业务代码开发前，先查询本文件，评估复用可能性。
- 新增能力后，必须补录服务、方法、参数、返回值、调用方。
- 修改能力后，必须更新对应条目与版本记录。
- **关联追溯**：条目与 `01-product-specs` 中的 **REQ-…**、以及 **`04-api-docs/modules/`** 下具体接口说明路径（若有）保持一致，便于 plan_vs_impl 审计。

## Service 层

| 服务名 | 方法 | 功能描述 | 入参 | 出参 | 关联追溯（REQ / API 文档路径） | 备注 |
|---|---|---|---|---|---|---|
| `WelcomeService` | `welcome()` | 模板示例：固定返回欢迎语，供单测/JaCoCo 基线 | 无 | `String` | 无（非业务需求）；代码 `src/main/java/.../service/WelcomeService.java` | 业务项目可复制后替换为真实用例 |
| `ImportService` | `importPdf(MultipartFile file)` | 上传PDF文件并提取元数据存储 | `MultipartFile` | `Literature` | `REQ-20260416-001-A`；代码 `src/main/java/com/example/literature/service/ImportService.java` | 使用PDFBox解析 |
| `ManagementService` | `findById(Long id)` | 根据ID获取文献 | `Long` | `Optional<Literature>` | `REQ-20260416-001-B` |  |
| `ManagementService` | `addTags(Long literatureId, Set<String> tags)` | 为文献添加标签 | `Long, Set<String>` | `Literature` | `REQ-20260416-001-B` |  |
| `ManagementService` | `setCategory(Long literatureId, String category)` | 设置文献分类 | `Long, String` | `Literature` | `REQ-20260416-001-B` |  |
| `AnalysisService` | `analyze(Long literatureId)` | 分析文献，生成关键词和摘要 | `Long` | `AnalysisResult` | `REQ-20260416-001-C` | 简单关键词提取 |
| `ReportService` | `generateReport(List<Long> literatureIds)` | 生成文献综述报告 | `List<Long>` | `String` | `REQ-20260416-001-D` | 文本报告 |
| （待补充） | （待补充） | （待补充） | （待补充） | （待补充） | 例：`REQ-…-E`；`04-api-docs/modules/<模块>/xxx.md` | （待补充） |

## Manager 层

| 组件名 | 方法 | 功能描述 | 入参 | 出参 | 关联追溯（REQ / API 文档路径） | 备注 |
|---|---|---|---|---|---|---|
| （待补充） | （待补充） | （待补充） | （待补充） | （待补充） |  | （待补充） |

## Mapper 层

| Mapper | SQL/方法 | 功能描述 | 入参 | 出参 | 关联追溯（REQ） | 备注 |
|---|---|---|---|---|---|---|
| （待补充） | （待补充） | （待补充） | （待补充） | （待补充） |  | （待补充） |

## 枚举类

| 枚举名 | 业务含义 | 值定义 | 关联追溯（REQ） | 备注 |
|---|---|---|---|---|
| （待补充） | （待补充） | （待补充） |  | （待补充） |

## 工具组件

| 组件名 | 方法 | 功能描述 | 输入 | 输出 | 关联追溯（REQ） | 备注 |
|---|---|---|---|---|---|---|
| （待补充） | （待补充） | （待补充） | （待补充） | （待补充） |  | （待补充） |

## 变更记录

以下为团队自用留痕：重大能力变更请在对应分层表格中同步更新条目，并在下表记一笔摘要（可按需增删列）。

| 日期 | 变更人 | 摘要（能力或分层表变更、关联 REQ 等） |
|---|---|---|
| 2026-04-06 | — | 模板：`func.md` 位于 `harness-collab/`，协作产出编号目录 `01-`…`06-adapters`，API 正文在 `04-api-docs/`。 |
| 2026-04-06 | — | 登记模板示例 `WelcomeService`；CI 文档弱校验脚本与 ArchUnit 可选 profile 落地，见根 `README` / `quality-gates.md`。 |
| 2026-04-16 | AI | 新增文献综述管理系统服务：ImportService、ManagementService、AnalysisService、ReportService，关联需求 REQ-20260416-001-A/B/C/D。 |
|  |  |  |
