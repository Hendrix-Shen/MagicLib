# MagicLib

[![Minecraft](http://cf.way2muchnoise.eu/versions/Minecraft_576459_all.svg?badge_style=flat)](https://www.curseforge.com/minecraft/mc-mods/magiclib/files)
[![License](https://img.shields.io/github/license/Hendrix-Shen/MagicLib?label=License&style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/blob/master/LICENSE)
![Languages](https://img.shields.io/github/languages/top/Hendrix-Shen/MagicLib?style=flat-square)
![Java](https://img.shields.io/badge/Java-8%20%7C%209%20%7C%2010%20%7C%2011%20%7C%2012%20%7C%2013%20%7C%2014%20%7C%2015%20%7C%2016%20%7C%2017%20%7C%2018-orange?style=flat-square)
[![Issues](https://img.shields.io/github/issues/Hendrix-Shen/MagicLib?style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/issues)
[![Pull Requests](https://img.shields.io/github/issues-pr/Hendrix-Shen/MagicLib?style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/pulls)
[![Last Building](https://img.shields.io/github/actions/workflow/status/Hendrix-Shen/MagicLib/CI.yml?label=Last%20build&style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/actions/workflows/CI.yml)
[![Stable Release](https://img.shields.io/github/v/release/Hendrix-Shen/MagicLib?label=Stable%20Release&style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/releases)
[![Development Release Downloads](https://img.shields.io/github/v/release/Hendrix-Shen/MagicLib?include_prereleases&label=Development%20Release&style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/releases)
[![Github Release Downloads](https://img.shields.io/github/downloads/Hendrix-Shen/MagicLib/total?label=Github%20Release%20Downloads&style=flat-square)](https://github.com/Hendrix-Shen/MagicLib/releases)
[![Modrinth Downloads](https://img.shields.io/modrinth/dt/mv1zH6ln?label=Modrinth%20Downloads&logo=Modrinth%20Downloads&style=flat-square)](https://modrinth.com/mod/magiclib)
[![CurseForge Downloads](http://cf.way2muchnoise.eu/576459.svg?badge_style=flat)](https://www.curseforge.com/minecraft/mc-mods/magiclib)

[English](./README.md) | 中文

⚠️ **警告: 该项目处于重构阶段。**

❗在报告问题前，请务必尝试最新[测试版](https://github.com/Hendrix-Shen/MagicLib/releases)，检查问题是否依然存在。

## 描述

要用魔法打败魔法 :(

## 依赖库

| 依赖     | 类型 | 环境   | 链接                                                                                                                   |
|----------|------|--------|------------------------------------------------------------------------------------------------------------------------|
| MaliLib  | 可选 | 客户端 | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/malilib)                                                     |
| Mod Menu | 可选 | 客户端 | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/modmenu) &#124; [Modrinth](https://modrinth.com/mod/modmenu) |

## 开发

### Gradle JVM 与实验性目标 JDK 选择

Gradle 本身 JDK 25（命令行设 `JAVA_HOME`，IntelliJ IDEA 设 **Gradle JVM**）。目标 JDK 选择让启用的任务优先使用与子项目 Minecraft 版本匹配的 JDK，不改变 Gradle JVM 或编译目标。可在 `gradle.properties` 中取消对应注释，或传入 `-P<属性>=true` 独立启用：

| 属性                                    | 作用范围                                     |
|-----------------------------------------|----------------------------------------------|
| `magiclib.experimental.targetJdk.build` | Java 编译                                    |
| `magiclib.experimental.targetJdk.run`   | 普通 Loom 运行，包括客户端、服务端和数据生成 |
| `magiclib.experimental.targetJdk.audit` | 仅 Mixin 审计运行                            |

| Minecraft 版本   | Java 版本 |
|------------------|-----------|
| 26.1 及以上      | 25        |
| 1.20.5 到 1.21.x | 21        |
| 1.18 到 1.20.4   | 17        |
| 1.17.x           | 16        |
| 低于 1.17        | 8         |

此功能默认关闭。启用后，项目严格使用对应的 `JAVA8_HOME`、`JAVA16_HOME`、`JAVA17_HOME`、`JAVA21_HOME` 或 `JAVA25_HOME`。在终端或 IntelliJ Gradle 运行配置中把变量指向 JDK 根目录（不是 `bin`）。变量缺失、路径无效或主版本不符时，项目会在任务执行前告警，已启用的任务回退到 Gradle 自身的 JDK。回退不保证兼容：旧版 Forge 在 JDK 25 上仍可能无法启动。

例如在 Windows 上使用 JDK 16 审计 Forge 1.17.1：

```powershell
$env:JAVA16_HOME = 'C:/Java/jdk-16'
.\gradlew.bat --configure-on-demand '-Pmagiclib.experimental.targetJdk.audit=true' :magiclib-better-dev:better-dev-1.17.1-forge:runMixinAuditClient
```

Linux 或 macOS 上导出 `JAVA16_HOME` 后使用 `./gradlew`。在 IntelliJ 中，把环境变量和 `-P` 参数都加到 Gradle 运行配置里。Gradle 的 `javaToolchains` 可查看已发现的安装，但目标 JDK 选择只使用对应的环境变量，不会选用其他已发现的安装。

请用版本子项目的完整 Gradle 任务路径运行 `runMixinAuditClient` 或 `runMixinAuditServer`。如果游戏在写入本次审计完成标记前退出，即使退出码为零，任务也会失败。如果你同意 [Minecraft EULA](https://aka.ms/MinecraftEULA)，传入 `-Pmagiclib.acceptMinecraftEula=true` 可在选定的服务端运行目录创建或更新 `eula.txt`，`runServer` 同样支持。不传参数时 Gradle 不改该文件。

### 支持

当前主开发版本：1.16.5

并且使用 `预处理` 来兼容各版本。

**注意: 我们仅接受以下版本的议题。请注意该信息的时效性，任何不在此列出的版本议题均会被关闭。**

- Minecraft 1.14.4
- Minecraft 1.15.2
- Minecraft 1.16.5
- Minecraft 1.17.1
- Minecraft 1.18.2
- Minecraft 1.19.2
- Minecraft 1.19.3
- Minecraft 1.19.4
- Minecraft 1.20.1
- Minecraft 1.20.2
- Minecraft 1.20.4
- Minecraft 1.20.6
- Minecraft 1.21.1
- Minecraft 1.21.3
- Minecraft 1.21.4
- Minecraft 1.21.5
- Minecraft 1.21.8
- Minecraft 1.21.10
- Minecraft 1.21.11
- Minecraft 26.1.2
- Minecraft 26.2
- Minecraft 26.3
- Minecraft 26.4.1

### 混淆映射表

对于 Minecraft 1.14 - 1.21.11，我们使用 **Mojang 官方** 混淆映射表来反混淆 Minecraft 并插入补丁程序。

### 文档

英文文档与中文文档是逐行对应的。

### 贡献

#### AI 编码

若您使用代理编码，请您让代理遵守我们提供的 agents.md，以便更好的理解我们的项目。

所有 AI 编码的内容必须经由人工审核。同时，您**必须**清晰地告知我们您所使用的 agent 和大语言模型，若您不同意，**请勿**使用 AI 编码的内容向我们贡献代码。

## 免责声明

本开源模组依赖库的使用完全基于使用者的自主决定，所有资源使用过程中可能产生的任何风险、损失或后果均由使用者自行承担，我们不对因使用本项目而导致的任何直接或间接损失负责。

我们郑重承诺，在本项目的使用过程中，我们不会以任何形式收集、存储、传输或上传使用者的任何个人信息、使用数据或其他敏感信息，所有数据处理均在本地完成，确保使用者的隐私安全得到最大程度的保护。

对于任何第三方基于本项目创建的分支、修改版本或通过其他渠道进行的分发，我们不提供任何形式的保证、支持或维护服务，使用者在使用此类第三方版本时应自行评估相关风险。我们提供的官方发行版严格基于开源代码原样编译生成二进制文件，在此过程中仅会通过占位符等技术手段在编译时替换版本号等必要信息，以确保项目的正确标识和追踪，除此之外不会对源代码进行任何实质性修改。

同时，我们需要明确告知使用者，我们无法保证能够完全修复所有已知或未知的安全漏洞，也无法承诺及时响应所有功能请求或提供定期更新，项目的维护和更新将根据项目发展情况和资源可用性进行安排，使用者应理解开源项目的这一特性并据此做出合理的使用决策。

需要特别说明的是，本项目库与 Mojang Studios、Microsoft 及其相关产品、服务或商标没有任何关联、授权、赞助或合作关系，本项目为完全独立的开源项目。

若您不接受上述任何条款和免责声明，请不要使用、安装、引入或集成本依赖库到您的任何项目中，并请立即删除您设备或系统中已存储的任何相关副本，停止一切使用行为。

## 许可

此项目在 LGPL-3.0许可证 下可用。 从中学习，并将其融入到您自己的项目中。
