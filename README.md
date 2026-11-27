# WanderingTraderChime

游商（流浪商人）刷新提示的 Paper 插件：游商一出现，全服每位玩家同时收到音效 + 全屏标题 + 聊天栏坐标广播，按客户端语言自动匹配文案。
A Paper plugin that announces wandering trader spawns: every online player gets a chime sound, a 3-second on-screen title and a colored chat broadcast with coordinates, localized per client language.

- 插件名 / name: **WanderingTraderChime**
- 版本 / version: **1.0.0**
- 命令 / commands: 无（纯被动监听，行为全部由 `config.yml` 控制）

---

## 环境要求 Requirements

| 项目 | 要求 |
| --- | --- |
| 服务端 Server | Paper，`api-version: 26.2`（见 `resources/plugin.yml`） |
| Java | **Java 25**（以 JDK 25 编译，产物为 Java 25 字节码） |
| 依赖 Dependencies | 仅 Paper API（MiniMessage 标题/颜色为 Paper 原生能力） |

---

## 安装 Install

1. 从 [Releases](https://github.com/TerryCr0w/WanderingTraderChime/releases) 下载 `WanderingTraderChime-<version>.jar`，放进服务端 `plugins/` 目录。
2. 启动服务端；配置生成在 `plugins/WanderingTraderChime/config.yml`。
3. 修改配置后重启（或 `/reload`）生效。

---

## 行为 Behavior

游商实体在任意世界出现时（自然刷新、刷怪蛋、命令或插件生成均触发）：

- **音效**：在每个玩家自身位置播放（默认紫水晶铃声），全服无论距离都能听到；
- **全屏标题**：主标题（红）+ 坐标副标题，淡入 0.5s → 停留 3s → 淡出 1s 后自动消失；
- **聊天广播**：带颜色的坐标消息，方便回看/截图；
- **多语言**：按玩家客户端语言取 `zh` / `en` 文案，其余语言回退 `locale-default`；
- **去重**：同一只游商只播报一次；服务器重启后存档里残留的游商不会重复播报。

---

## 配置 config.yml

所有文本支持 [MiniMessage](https://docs.advntr.dev/minimessage/format.html) 标签（如 `<red>` `<aqua>`）与占位符 `{x}` `{y}` `{z}` `{world}`。

| 键 Key | 默认 Default | 说明 |
| --- | --- | --- |
| `locale-default` | `en` | 客户端语言不在文案列表里时的回退语言 |
| `chat.<lang>` | zh / en 两套 | 聊天栏广播模板；设为空字符串则关闭该通道 |
| `title.fade-in-seconds` | `0.5` | 标题淡入秒数 |
| `title.duration-seconds` | `3` | 标题完整停留秒数 |
| `title.fade-out-seconds` | `1` | 标题淡出秒数 |
| `title.main.<lang>` / `title.sub.<lang>` | zh / en 两套 | 全屏标题主/副标题模板 |
| `sound.enabled` | `true` | 是否播放提示音 |
| `sound.name` | `block.amethyst_block.chime` | 音效 ID，可换成任意原版音效 |
| `sound.volume` / `sound.pitch` | `1.0` / `1.0` | 音量 / 音调 |

---

## 构建 Build

本项目为单文件插件，无 Maven/Gradle，使用 `node build.cjs`（需 Node.js 与本地 Paper 服务端目录，环境变量 `MC_SERVER` 可覆盖服务端路径）：

| 命令 | 作用 |
| --- | --- |
| `node build.cjs` | 编译，产物在 `dist/WanderingTraderChime-<version>.jar` |
| `node build.cjs deploy` | 编译并把 jar 复制到服务端 `plugins/`（需重启加载） |

> `build/`（编译中间产物）和 `dist/`（成品 jar）均可由上述命令重建，已在 `.gitignore` 中忽略，不入库。

---

## 许可 License

本项目采用 [MIT License](LICENSE) 开源。可自由使用、修改、分发，保留版权声明即可。
This project is licensed under the [MIT License](LICENSE).
