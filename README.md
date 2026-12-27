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

English | [中文](./README_ZH_CN.md)

⚠️**Warning: The project is in the refactoring phase.**

❗Before reporting a problem, be sure to try the latest [beta version](https://github.com/Hendrix-Shen/MagicLib/releases) to check if the problem still exists.

## Description

To beat magic with magic :(

## Dependencies

| Dependency | Type     | Environment     | Link                                                                                                                                 |
|------------|----------|-----------------|--------------------------------------------------------------------------------------------------------------------------------------|
| MaliLib    | Optional | Client          | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/malilib)                                                                   |
| Mod Menu   | Optional | Client          | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/modmenu) &#124; [Modrinth](https://modrinth.com/mod/modmenu)               |

## Development

### Gradle JVM and experimental target JDK selection

Run Gradle with JDK 25 (`JAVA_HOME` on the command line, **Gradle JVM** in IntelliJ IDEA). Target JDK selection lets selected tasks prefer the JDK matching their subproject's Minecraft version, without changing the Gradle JVM or the compilation target. Enable each category independently by uncommenting its setting in `gradle.properties` or passing `-P<property>=true`:

| Property                                | Tasks                                                                |
|-----------------------------------------|----------------------------------------------------------------------|
| `magiclib.experimental.targetJdk.build` | Java compilation                                                     |
| `magiclib.experimental.targetJdk.run`   | Regular Loom runs, including production client, server and data runs |
| `magiclib.experimental.targetJdk.audit` | Mixin audit runs only                                                |

| Minecraft version | Java version |
|-------------------|--------------|
| 26.1 and later    | 25           |
| 1.20.5 to 1.21.x  | 21           |
| 1.18 to 1.20.4    | 17           |
| 1.17.x            | 16           |
| Before 1.17       | 8            |

The features default to off. When enabled, the project uses the matching `JAVA8_HOME`, `JAVA16_HOME`, `JAVA17_HOME`, `JAVA21_HOME`, or `JAVA25_HOME` exactly. Set the variable to the JDK home (not `bin`) in the shell or IntelliJ Gradle run configuration. If it is missing, invalid, or the wrong major version, project configuration warns before tasks execute and the enabled tasks fall back to Gradle's own JDK. Fallback is not a guarantee of compatibility: old Forge versions may still fail with JDK 25.

For example, to audit Forge 1.17.1 with JDK 16 on Windows:

```powershell
$env:JAVA16_HOME = 'C:/Java/jdk-16'
.\gradlew.bat --configure-on-demand '-Pmagiclib.experimental.targetJdk.audit=true' :magiclib-better-dev:better-dev-1.17.1-forge:runMixinAuditClient
```

On Linux or macOS, export `JAVA16_HOME` and use `./gradlew`. In IntelliJ, set both the environment variable and the `-P` argument on the Gradle run configuration. Gradle's `javaToolchains` reports discovered installations, but target JDK selection uses the named environment variable, not other discovered installations.

For a versioned subproject, run `runMixinAuditClient` or `runMixinAuditServer` using its full Gradle task path. An early exit without an audit completion marker fails the task even if the game exits with code zero. If you agree to the [Minecraft EULA](https://aka.ms/MinecraftEULA), pass `-Pmagiclib.acceptMinecraftEula=true` to create or update `eula.txt` in the selected server run directory. This also works for `runServer`; without the flag, Gradle leaves the file alone.

### Support

Current main development for Minecraft version: 1.16.5

And use `preprocess` to be compatible with all versions.

**Note: We only accept the following versions of issues. Please note that this information is time-sensitive and any version of the issue not listed here will be closed**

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

### Mappings

For Minecraft 1.14 - 1.21.11, we are using the **Mojang official** mappings to de-obfuscate Minecraft and insert patches.

### Document

The English doc and the Chinese doc are aligned line by line.

### Contribute

#### AI Coding

If you use agent coding, please instruct your agents to follow the agents.md we provide so the agent can better understand our project.

All AI-generated content must be human-reviewed. Additionally, you **must** clearly inform us what agent and LLM you used. If you do not agree to this, **please do not** contribute code to us that was generated by AI.

## Disclaimer

The use of this open-source mod dependency library is entirely at the user's own discretion. Any risks, losses, or consequences that may arise during the use of resources shall be solely borne by the user. We shall not be held responsible for any direct or indirect losses resulting from the use of this project.

We solemnly commit that during the use of this project, we will not collect, store, transmit, or upload any personal information, usage data, or other sensitive information of users in any form. All data processing is completed locally to ensure the maximum protection of user privacy security.

For any forks, modified versions, or distributions created by third parties based on this project or distributed through other channels, we do not provide any form of warranty, support, or maintenance services. Users should independently assess the relevant risks when using such third-party versions. The official releases we provide are strictly compiled from the open-source code to generate binary files. During this process, only placeholders and other technical means will be used to replace necessary information such as version numbers at compile time to ensure correct project identification and tracking. No substantive modifications will be made to the source code beyond this.

At the same time, we need to clearly inform users that we cannot guarantee the complete fix of all known or unknown security vulnerabilities, nor can we promise to respond promptly to all feature requests or provide regular updates. Project maintenance and updates will be arranged according to project development status and resource availability. Users should understand this characteristic of open-source projects and make reasonable usage decisions accordingly.

It should be particularly noted that this project repository has no affiliation, authorization, sponsorship, or cooperative relationship with Mojang Studios, Microsoft, and their related products, services, or trademarks. This project is a completely independent open-source project.

If you do not accept any of the above terms and disclaimers, please do not use, install, introduce, or integrate this dependency library into any of your projects, and please immediately delete any related copies stored on your devices or systems, and cease all usage activities.

## License

This project is available under the LGPL-3.0 license. Feel free to learn from it and incorporate it in your own projects.
