# 森罗物语：鱼宴 · Kaleidoscope Fish Feast

把 Tide 的鱼变成一桌宴席：从砧板分切到热锅、汤锅、蒸锅与油炸锅，覆盖传统鱼菜与深海联动料理。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268+ |
| Java | 21 |

**必需前置：**
- Kaleidoscope Cookery ≥ 1.7.0
- Tide ≥ 2.1.0

推荐搭配 JEI、Jade（已做兼容适配）。

## 主要内容

- **食材处理**：鱼头、鱼肉、鱼骨、鱼籽、鱼皮、鱼杂、鱼丸；砧板按鱼体型分六档产出鱼肉与鱼骨。
- **烹饪方式**：铁锅、汤锅、蒸锅、油炸锅，共 160 余条配方；成菜可放置为可逐口食用的食物方块，吃完归还碗。
- **油炸锅**：需置于热源上，依次加入油脂与食材，手持容器取出；支持油炸漏网、油量 HUD（默认关闭，可在客户端配置开启）与 JEI 配方展示。
- **深海联动**：海星籽、章鱼足、水母丝、海螺肉、虫串与糖葫芦，以及 9 道深海主题菜品。
- **创造物品栏**：独立的「森罗物语：鱼宴」分页，分「食材 / 食物」两区，按住 Shift 可多选分类。

## 安装

将本模组与上述必需前置一同放入 `mods` 文件夹即可。

## 开发

```bash
./gradlew build      # 构建
./gradlew runData    # 重新生成 src/generated/resources 中的标签与配方
```

## 问题反馈

如在使用或开发过程中遇到 Bug、配方异常，或有新功能与新料理建议，欢迎在本仓库（`TeR1R1/Kaleidoscope_FishFeast`）的 **Issues** 页面点击「New Issue」，按场景选择对应的中文表单提交：

- **Bug 报告**：反馈模组缺陷、显示异常、配方失效或游戏崩溃。
- **功能与配方建议**：提出新料理配方、厨具机制、模组联动或平衡性建议。

提交 Bug 报告时，请务必在表单中填写完整的运行环境与前置模组信息：

- **模组版本**：当前使用的 Kaleidoscope Fish Feast 版本号
- **游戏与加载器版本**：Minecraft 1.21.1 与 NeoForge 21.1.268+
- **必需前置版本**：Kaleidoscope Cookery ≥ 1.7.0、Tide ≥ 2.1.0
- **复现信息**：详细的复现步骤、预期行为与实际行为
- **可选排查信息**：是否安装 JEI / Jade，以及相关崩溃报告（`crash-report`）或 `latest.log`

**区分本 Fork 维护问题与上游模组问题：**

- 本仓库（`TeR1R1/Kaleidoscope_FishFeast`）是基于上游仓库 [`Fvue233/Kaleidoscope_FishFeast`](https://github.com/Fvue233/Kaleidoscope_FishFeast) 的维护分支。
- 与本 Fork 维护版本、新增修复、构建脚本或工作流相关的问题，请直接在本仓库提交 Issue。
- 如确认问题同样存在于上游原版模组且属于上游通用功能或历史缺陷，可附带完整复现信息前往[上游仓库 Issues](https://github.com/Fvue233/Kaleidoscope_FishFeast/issues) 反馈。

## 许可

代码与素材均为 All Rights Reserved，详见 [LICENSE.md](LICENSE.md)。

作者：ChinaEX123、Fvue233
