<div align="center">

<img src="common/src/main/resources/assets/lmfb/icon.png" alt="Load My Fxxking Books icon" width="160" />

# Load My Fxxking Books (`lmfb`)

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A?style=flat-square)
![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge-4A90E2?style=flat-square)
![Patchouli](https://img.shields.io/badge/Patchouli-1.20.1--84-8D6E63?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)

**不让一个坏条目毁掉整本 Patchouli 手册。**

[English](README.md) | 简体中文

</div>

Patchouli 在加载手册时，只要任一 JSON、分类、条目或页面报错，整本书都会直接变空。`lmfb` 会逐个拦截这些异常，保住所有正常内容，并把出错的页面替换成**可由资源包自定义的错误提示页**。

> 客户端模组（Fabric / Forge 双端），服务端无需安装。

---

## 工作方式

| 加载阶段 | 原本行为 | 安装 `lmfb` 后 |
| --- | --- | --- |
| JSON 读取与解析（分类 / 条目 / 模板） | 整本书清空 | 跳过坏文件并记录日志 |
| 分类构建（如 `parent` 不存在） | 整本书清空 | 移除坏分类并记录日志 |
| 条目构建 | 整本书清空 | 同时从总表与所属分类移除坏条目 |
| 单页构建（如物品 / 实体 ID 不存在） | 整本书清空 | 仅替换该页为错误提示页，同条目其余页照常可读 |

错误详情统一记录在 `latest.log`，关键字搜索 `lmfb`。

---

## 自定义错误页（资源包 / 单书覆盖）

错误页走 Patchouli 原生 JSON 反序列化，支持 `patchouli:text`、`patchouli:image`、自定义模板等任意页面类型。

### 查找优先级

1. **当前书本自带**（当前语言 → `en_us`）
   - 资源包书：`assets/<book_ns>/patchouli_books/<book_path>/<lang>/error_page.json`
   - 外部书：`patchouli_books/<book_path>/<lang>/error_page.json`
2. **全局覆盖 / 内置默认**（当前语言 → `en_us`，内置 `en_us`、`zh_cn`）
   - `assets/lmfb/patchouli/<lang>/error_page.json`
3. **最终兜底**：若上述 JSON 均缺失或自身损坏，自动回退到最小 `PageText`，不会二次崩书。

### 可用占位符

| 占位符 | 含义 |
| --- | --- |
| `{{book}}` | 书本 ID |
| `{{entry}}` | 条目 ID |
| `{{page}}` | 页码（从 1 开始） |
| `{{page_index}}` | 页面索引（从 0 开始） |
| `{{error_type}}` | 根异常类名 |
| `{{error_message}}` | 根异常消息（已截断，完整堆栈见日志） |

### 示例 `error_page.json`

```json
{
  "type": "patchouli:text",
  "title": "页面加载失败",
  "text": "$(#9e2a2b)第 {{page}} 页加载失败。$()$(br2)$(bold){{error_type}}$()$(br){{error_message}}$(br2)$(#666666)条目：{{entry}}$(br)完整堆栈请查看 latest.log。$()"
}
```

占位符在 Gson AST 层替换，异常消息里的引号、反斜杠与换行不会破坏 JSON；`$(` 会自动转义为 `$ (`，避免意外触发格式化标签。

---

## 前置依赖

| 平台 | 必需依赖 |
| --- | --- |
| **Fabric** | Fabric Loader `>=0.16.9`、Fabric API、Architectury API `>=9.2.14`、Fabric Language Kotlin `>=1.13.7+kotlin.2.2.21`、Patchouli |
| **Forge** | Forge `>=47`、Architectury API `>=9.2.14`、Kotlin for Forge `>=4`、Patchouli |

---

## 构建与运行

需要 **JDK 17**。

```powershell
# 构建 common / fabric / forge
.\gradlew.bat :common:build :fabric:build :forge:build

# 启动开发客户端
.\gradlew.bat :fabric:runClient
.\gradlew.bat :forge:runClient
```

发布包位于 `fabric/build/libs/lmfb-fabric-<version>.jar` 与 `forge/build/libs/lmfb-forge-<version>.jar`。

---

## 自动发版

推送形如 `v*` 的 tag（例如 `v0.1.0`）会自动触发 GitHub Actions：构建 Fabric / Forge 双端 jar 并创建对应 GitHub Release 附带发布包。

---

## License

MIT
