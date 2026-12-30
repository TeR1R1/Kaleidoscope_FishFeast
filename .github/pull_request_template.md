## 变更摘要

<!-- 请简述本次 PR 解决的问题、实现的功能或调整的内容 -->

## 变更类型

- [ ] 缺陷修复（Bug Fix）
- [ ] 新功能或新料理配方（Feature / Recipe）
- [ ] 数据生成更新（Data Generation：`src/generated/resources`）
- [ ] 文档、模板或 CI/工作流调整（Docs / Templates / Workflow）

## 关联 Issue

<!-- 如关联了本仓库 Issue，请使用 Closes #<编号> 或 Fixes #<编号>；无关联可留空或说明“无” -->
Closes #

## 构建与数据生成验证清单

- [ ] 已在 JDK 21 环境下运行 `./gradlew build` 且构建通过
- [ ] 如修改了配方、标签、战利品表或语言文件，已运行 `./gradlew runData` 并提交 `src/generated/resources` 中的最新产物（如本次未涉及可勾选或注明“不适用”）

## 全中文规范与仓库约定自查

- [ ] PR 标题、正文与提交说明（Commit Message）均使用中文
- [ ] 新增或修改的面向用户文档、Issue/PR 模板及提示文本均使用中文
- [ ] 未提交第三方 Gradle 镜像地址或无关临时文件
