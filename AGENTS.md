# AGENTS.md

本文件为 `TeR1R1/Kaleidoscope_FishFeast`（森罗物语：鱼宴）仓库的开发、构建与 CI/自动合并协作约定。

## 1. 运行与构建环境

| 项目 | 要求 |
| --- | --- |
| JDK | **JDK 21**（CI 使用 Temurin 21） |
| Gradle | **Gradle 9.2.1**（通过仓库内置 `./gradlew` Wrapper 管理） |
| Minecraft / NeoForge | Minecraft 1.21.1 / NeoForge 21.1.268+ |

- `gradle/wrapper/gradle-wrapper.properties` 默认使用 Gradle 官方分发源（`https://services.gradle.org/distributions/gradle-9.2.1-bin.zip`）并启用 `distributionSha256Sum` 完整性校验。
- **请勿将第三方镜像地址提交回仓库**，以免导致海外 GitHub Actions 运行器跨国下载超时。国内网络环境下如需加速，可在本地预先将同版本压缩包放入 `~/.gradle/wrapper/dists` 或在本地临时配置代理/镜像，切勿提交相关改动。
- 升级 Gradle 版本时，必须同步更新 `gradle/wrapper/gradle-wrapper.properties` 中的 `distributionSha256Sum`。

## 2. 本地常用命令

`gradlew` 已在 Git 中配置可执行权限（`100755`），Linux/macOS 环境可直接运行：

```bash
# 查看 Gradle 与 JDK 版本并验证 Wrapper 校验和
./gradlew --version

# 完整构建校验（与 CI 构建步骤完全一致，提交前务必执行）
./gradlew build

# 重新生成 src/generated/resources 中的标签、配方等数据文件
./gradlew runData
```

## 3. CI/CD 与自动合并约定

仓库包含两个相互配合的 GitHub Actions 工作流：

1. **`.github/workflows/build.yml`（统一可复用构建工作流）**
   - 顶层权限固定为只读（`contents: read`）。
   - 支持 `workflow_call`（供 `auto-merge.yml` 调用）、`push`（`master`、`stitch-loop`）、`pull_request`（排除 `master` 与 `stitch-loop`，避免双份构建）及 `workflow_dispatch`。
   - 配置了 `concurrency` 并发控制（仅取消过时的 `pull_request` 运行，不取消主干 `push` 构建）与 `timeout-minutes: 25` 超时保护。
   - 使用 `actions/setup-java@v4`（JDK 21）与 `gradle/actions/setup-gradle@v4`（启用 Gradle 缓存）执行 `./gradlew build`。

2. **`.github/workflows/auto-merge.yml`（PR 校验与 Stitch 自动合并工作流）**
   - 监听发往 `master` 与 `stitch-loop` 的 `pull_request` 事件，顶层权限收紧为 `contents: read`，并启用 `concurrency` 取消同一 PR 的陈旧运行。
   - 按作业隔离读写权限：
     - `validate` 作业：通过 `uses: ./.github/workflows/build.yml` 执行只读构建校验，不持有任何写权限。
     - `auto-merge` 作业：`needs: [validate]`，仅在该作业声明 `contents: write` 与 `pull-requests: write`，且不检出 PR 代码。
   - 自动合并门禁条件（缺一不可）：
     - PR 源分支来自本仓库（非 Fork）；
     - 非草稿（Draft）状态；
     - 源分支名以 `stitch/` 开头；
     - PR 作者为 Stitch 机器人（`google-labs-stitch[bot]` 或 `app/google-labs-stitch`）。
   - 合并前会核对 PR 实时 `headRefOid` 与本次构建校验的 `head.sha` 一致，并使用 `gh pr merge --squash --delete-branch --match-head-commit <sha>` 防止提交漂移；若直接合并失败，会按「合并冲突/提交漂移」「分支保护或检查阻断」「仓库未开启 Auto-merge」三类原因输出诊断日志，仅在分支保护或检查阻断时尝试带 `--match-head-commit` 的 `--auto` 回退。
